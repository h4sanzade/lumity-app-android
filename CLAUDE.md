# Builder Network — Android Kotlin Development Spec

**Target:** Senior-level, production-grade Android application
**Platform:** Android (Kotlin, Jetpack Compose)
**Backend:** Spring Boot (Java) — REST API, JWT auth
**Architecture:** Clean Architecture + MVVM + Unidirectional Data Flow (UDF)
**Min SDK:** 26 (Android 8.0) · **Target SDK:** latest stable
**Purpose of this doc:** This is the authoritative spec for Claude Code. Follow it exactly. Where ambiguity exists, prefer the safer, more testable, more maintainable option and note the assumption in a code comment.

---

## 1. Product Summary

**Builder Network** — a platform where builders (developers, designers, PMs) find teammates for hackathons and startups, and where anyone (not just a special "organizer" role) can post either:
1. **Event Post** — a hackathon/program announcement.
2. **Team Post** — a role/teammate search, optionally linked to an Event, or standalone (startup co-founder / hire search).

No special "Organizer" role — any authenticated user can create both post types. Matching in MVP is simple filter/browse by role + skill (no AI scoring in v1).

---

## 2. Architecture

### 2.1 Layers (strict separation, no leakage across layers)
```
presentation/   → Compose UI, ViewModels, UiState, Navigation
domain/         → Use Cases, domain models, repository interfaces (pure Kotlin, no Android deps)
data/           → Repository impls, remote (Retrofit/Ktor), local (Room), mappers
di/             → Hilt modules
core/           → common utils, design system, extensions, result wrappers
```

- **Dependency rule:** presentation → domain ← data. Domain has zero Android/framework imports.
- **DI:** Hilt. Every ViewModel `@HiltViewModel`, injected via constructor.
- **Async:** Kotlin Coroutines + Flow. No callbacks, no RxJava.
- **State:** each screen has one `UiState` data class (immutable, `sealed interface` for Loading/Success/Error where appropriate) exposed via `StateFlow`. No mutable public state in ViewModel.
- **Navigation:** Jetpack Navigation Compose, type-safe routes (sealed class/object per destination), no string-only routes without a wrapper.
- **Result handling:** wrap all repository/use-case outputs in a sealed `Result<T>` (`Success`, `Error(exception, message)`, `Loading`) — never leak raw exceptions to UI.

### 2.2 Modularization (if project grows past MVP, plan for it now)
Start single-module (`:app`) for MVP speed, but keep package structure so it can be split later into `:core`, `:feature-auth`, `:feature-feed`, `:feature-posts`, `:feature-profile` without rewrites. Do not let feature packages import each other directly — go through domain interfaces.

---

## 3. Security Requirements (non-negotiable)

1. **Token storage:** Never store JWT/refresh tokens in `SharedPreferences` in plaintext. Use `EncryptedSharedPreferences` (Jetpack Security Crypto) or Android `Keystore`-backed storage.
2. **Network:** Enforce HTTPS only (`cleartextTrafficPermitted=false` in network security config). Add certificate pinning for the production API host via OkHttp `CertificatePinner`.
3. **Token refresh:** Implement silent refresh via OkHttp `Authenticator` — on 401, attempt refresh token exchange once, retry original request, and if refresh fails, force logout + clear all local session/cache data.
4. **Input validation:** All user input validated both client-side (immediate feedback) and assume server re-validates (never trust client-only validation for security-critical fields).
5. **No secrets in code:** API base URLs, keys go in `local.properties` / `BuildConfig`, never hardcoded in source, never committed. Add `local.properties` to `.gitignore` (verify).
6. **Logging:** No PII, tokens, or passwords in `Log.*` calls. Strip verbose logging in release builds via ProGuard/R8 rule or `Timber` with a no-op release tree.
7. **ProGuard/R8:** Enable `minifyEnabled true` and `shrinkResources true` for release builds. Ship consumer rules for any published module.
8. **Deep links / intents:** Validate and sanitize any data coming from deep links or implicit intents before use.
9. **WebView (if used for OAuth):** Disable JS unless required, disable file access, validate redirect URIs against an allowlist.
10. **Biometric/App lock (optional v2):** Support `BiometricPrompt` as an app-lock layer if user opts in.
11. **Session invalidation:** "Logout all devices" must actually invalidate refresh tokens server-side (client sends the request — backend responsibility to note in API contract).
12. **Dependency hygiene:** Pin dependency versions, run `./gradlew dependencyCheckAnalyze` (or equivalent) periodically; avoid unmaintained libraries.

---

## 4. Performance Requirements

1. **Compose:**
   - Use `remember`/`derivedStateOf` correctly; avoid unnecessary recomposition (stable/immutable data classes for UI state, `@Immutable`/`@Stable` annotations where applicable).
   - Use `LazyColumn`/`LazyVerticalGrid` with stable `key = { it.id }` for lists (Feed, Applicants list).
   - Avoid heavy work (formatting, filtering) inside composable bodies — hoist to ViewModel or `remember(key) { }`.
2. **Images:** Use Coil for image loading with memory+disk cache, proper `size()`/`crossfade`, placeholder + error states. Never load full-resolution images into small avatar slots — use `ImageRequest` sizing.
3. **Network:**
   - Paginate all list endpoints (Feed, Applicants) — use Paging 3 library, not manual offset tracking.
   - Use OkHttp connection pooling + response caching where sensible (e.g., static reference data).
   - Debounce search/filter input (300ms) before firing network calls.
4. **Local cache:** Room as single source of truth for Feed/Posts where offline-first behavior is desired; network is the writer, Room is what UI observes (`Flow` from DAO).
5. **Cold start:** Keep `Application.onCreate()` light; defer non-critical init (analytics, etc.) via `WorkManager` or lazy init.
6. **Baseline profiles:** Plan to add a Baseline Profile before release for faster startup/scroll performance (can be deferred past MVP but keep architecture compatible).
7. **Memory:** Avoid leaking `Context`/`Activity` references in singletons; use `@ApplicationContext` in Hilt where a Context is truly needed.

---

## 5. Tech Stack

| Concern | Choice |
|---|---|
| UI | Jetpack Compose + Material 3 |
| DI | Hilt |
| Async | Coroutines + Flow |
| Networking | Retrofit + OkHttp + Moshi (or kotlinx.serialization) |
| Local DB | Room |
| Pagination | Paging 3 |
| Image loading | Coil |
| Navigation | Navigation Compose |
| Secure storage | Jetpack Security Crypto (EncryptedSharedPreferences) / Keystore |
| Testing | JUnit5, MockK, Turbine (Flow testing), Compose UI Test, Espresso (if needed) |
| Logging | Timber |
| Build | Gradle Kotlin DSL, version catalogs (`libs.versions.toml`) |

Use **version catalogs** (`gradle/libs.versions.toml`) for all dependency versions — no hardcoded version strings scattered in module `build.gradle.kts` files.

---

## 6. Domain Model

```kotlin
data class User(
    val id: String,
    val firstName: String,
    val lastName: String,
    val username: String,
    val email: String,
    val country: String?,
    val roles: List<String>,       // e.g. ["Android", "Backend"]
    val skills: List<Skill>,
    val githubUrl: String?,
    val portfolioUrl: String?,
    val bio: String?,
    val avatarUrl: String?,
    val createdAt: Instant
)

data class Skill(
    val name: String,              // "Kotlin Multiplatform"
    val level: Int                 // 1-5
)

sealed interface Post {
    val id: String
    val authorId: String
    val createdAt: Instant

    data class EventPost(
        override val id: String,
        override val authorId: String,
        override val createdAt: Instant,
        val title: String,
        val description: String,
        val startDate: Instant,
        val endDate: Instant?,
        val locationType: LocationType,   // ONLINE, OFFLINE, HYBRID
        val locationDetail: String?,
        val externalLink: String?,        // Luma/Telegram link
        val teamPostIds: List<String>     // team posts linked to this event
    ) : Post

    data class TeamPost(
        override val id: String,
        override val authorId: String,
        override val createdAt: Instant,
        val teamType: TeamType,           // HACKATHON, STARTUP_COFOUNDER, HIRE
        val title: String,
        val description: String,
        val rolesNeeded: List<String>,
        val skillsNeeded: List<String>,
        val linkedEventId: String?,
        val status: PostStatus            // OPEN, CLOSED, FILLED
    ) : Post
}

enum class LocationType { ONLINE, OFFLINE, HYBRID }
enum class TeamType { HACKATHON, STARTUP_COFOUNDER, HIRE }
enum class PostStatus { OPEN, CLOSED, FILLED }

data class Application(
    val id: String,
    val teamPostId: String,
    val applicantId: String,
    val message: String?,
    val status: ApplicationStatus,   // PENDING, ACCEPTED, REJECTED
    val createdAt: Instant
)

enum class ApplicationStatus { PENDING, ACCEPTED, REJECTED }
```

---

## 7. API Contract (MVP)

Base path: `/api/v1`

### Auth (see Auth Module Spec — already defined separately; reuse it)
- `POST /auth/login`
- `POST /auth/register`
- `POST /verify-email`
- `POST /resend-code`
- `POST /forgot-password`
- `POST /reset-password`

### Users
- `GET /users/me` — current profile
- `PATCH /users/me` — update profile
- `GET /users/{id}` — public profile

### Posts
- `GET /posts?type={event|team}&role={}&skill={}&page={}&size={}` — paginated, filterable feed
- `POST /posts/event` — create event post
- `POST /posts/team` — create team post
- `GET /posts/{id}` — post detail
- `PATCH /posts/{id}` — edit own post
- `DELETE /posts/{id}` — delete own post
- `GET /posts/event/{eventId}/teams` — team posts linked to an event ("30 teams searching members")

### Applications
- `POST /posts/team/{teamPostId}/apply` — body: `{ message }`
- `GET /posts/team/{teamPostId}/applications` — author-only, list applicants
- `PATCH /applications/{id}` — body: `{ status: ACCEPTED|REJECTED }`, author-only
- `GET /users/me/applications` — my sent applications + statuses

All list endpoints: standard `{ items: [...], page, size, totalElements, totalPages }` envelope. All error responses: `{ code, message }` — client maps `code` to a localized user-facing string, never displays raw `message` from server directly in production UI unless explicitly allowlisted.

---

## 8. Core Screens (MVP)

1. **Auth flow** — per existing Auth Module Spec (Splash, Welcome, Login, Register, Email Verification, Forgot Password).
2. **Feed** — paginated list, tabs or filter chips: `All / Events / Teams`, filter by role + skill, search bar (debounced).
3. **Post Detail** — Event detail (shows linked Team Posts) or Team Post detail (shows Apply button if not author, or Applicants list if author).
4. **Create Post** — single flow with a type switcher (Event / Team), form per §6 fields, client-side validation before submit.
5. **Applicants List** (author view) — list of applicants with profile summary, Accept/Reject actions, status badges.
6. **My Applications** (applicant view) — list of posts applied to + current status.
7. **Profile** — view/edit own profile (roles, skills, links, bio, avatar), view others' public profile (read-only).
8. **Settings** — logout, logout all devices, account deletion request.

### UI consistency rule
Reuse the same design tokens (colors, typography, radius, spacing) defined in the Auth Module Spec across every screen listed above. One shared `Theme.kt` / `DesignTokens.kt` — no screen-local hardcoded dimens or colors. One shared component set: `PrimaryButton`, `SecondaryButton`, `AuthTextField`/`AppTextField`, `SkillChip`, `RoleChip`, `EmptyState`, `LoadingState`, `ErrorState` (retry-enabled).

---

## 9. Error & Empty States (apply everywhere, not just auth)
Every list/data screen must implement all four states explicitly:
- **Loading** — skeleton shimmer (not spinner) for lists; spinner only for button-triggered actions.
- **Empty** — friendly illustration + message + primary action (e.g., "No teams found — Create one").
- **Error** — message + Retry button, network errors distinguished from server errors.
- **Success** — actual content.

---

## 10. Testing Requirements (senior-level bar)
- **Domain layer:** 100% use-case unit test coverage target (pure Kotlin, fast, no Android deps needed — use JUnit5 + MockK).
- **ViewModel layer:** test state transitions via `Turbine` against fake/mocked repositories.
- **Repository layer:** test mapping logic (DTO → domain) and error mapping (HTTP errors → domain `Result.Error`).
- **UI layer:** Compose UI tests for critical flows (Login, Create Post, Apply) using semantics-based test tags — no reliance on text matching alone (supports localization later).
- **No hitting real network in tests** — use `MockWebServer` (OkHttp) for integration-style repository tests.

---

## 11. Code Quality / Conventions
- **Kotlin style:** official Kotlin style guide, enforced via `ktlint` or `detekt` in CI/pre-commit.
- **Naming:** UseCases end in `UseCase` (e.g. `ApplyToTeamPostUseCase`), Repos end in `Repository`, DTOs end in `Dto`, domain models are plain names.
- **Immutability:** prefer `val` everywhere; UI state classes fully immutable, updated via `.copy()`.
- **No magic numbers/strings:** extract to constants or design tokens.
- **Comments:** only where intent isn't obvious from code; do not narrate obvious lines.
- **Commit hygiene:** small, scoped commits; Claude Code should group changes logically per feature, not one giant commit.

---

## 12. Build Order (recommended sequence for Claude Code)
1. Project scaffold: Gradle setup, version catalog, Hilt, base theme/design tokens, navigation graph skeleton.
2. Networking layer: Retrofit client, auth interceptor/authenticator, secure token storage.
3. Auth feature (per Auth Module Spec): Splash → Welcome → Login → Register → Email Verification → Forgot Password.
4. Domain models + repository interfaces (Users, Posts, Applications).
5. Feed feature: paginated list + filters.
6. Post Detail + Create Post feature.
7. Applications feature (apply, applicants list, accept/reject).
8. Profile feature.
9. Settings + logout/session management.
10. Polish pass: error/empty states everywhere, ProGuard rules, performance check (recomposition counts, Paging correctness), security checklist review against §3.

---

## 13. Out of Scope for MVP (do not build yet)
- AI-based match scoring (%)
- Reputation/rating system
- Premium subscription / paywall
- iOS app (SwiftUI — separate track, not part of this spec)
- Push notifications (can stub the interface but don't wire FCM yet unless requested)
