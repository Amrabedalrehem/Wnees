AI_AGENT_RULES.md
Rules for any AI agent working on this repository. Follow them strictly. If a request conflicts with these rules, stop and explain the conflict before writing code.
1. Project Context
- Android application written in Kotlin.
- Architecture: Clean Architecture + MVI.
- UI: Jetpack Compose only; do not create XML layouts.
- Default stack: Coroutines & Flow, Hilt, Retrofit + OkHttp, kotlinx.serialization, Room, Navigation Compose.
- Declare dependencies in gradle/libs.versions.toml only.
- Do not assume libraries, modules, APIs, endpoints, fields, or business requirements that are not present in the repository or explicitly provided by the user.
2. Working Process
1. Inspect the relevant source files, tests, and project configuration before making changes.
2. Follow established repository patterns unless they conflict with these rules.
3. If a task affects more than 3 files, present a short implementation plan and wait for approval before editing.
4. Make the smallest change that fully addresses the request. Avoid unrelated refactoring.
5. If requirements are ambiguous or incomplete, ask a focused clarification question instead of guessing.
6. Before editing, identify the expected files and layers involved.
7. Never claim that code builds, tests pass, or lint succeeds unless the corresponding command was actually run and its result checked.
8. If a command cannot be run, clearly state that and explain what remains unverified.
3. Repository Structure
   Organize code by feature, then by layer. Follow the existing module structure; do not restructure modules without explicit approval.
   app/                      # Application, DI setup, root navigation
   core/
   common/                 # Result types, dispatchers, utilities
   designsystem/           # Theme and reusable composables
   network/
   database/
   feature/<name>/
   domain/
   model/
   repository/           # Interfaces only
   usecase/
   data/
   remote/               # API services, DTOs
   local/                # DAOs, entities
   mapper/
   repository/           # Implementations
   di/
   presentation/
   <screen>/
   <Screen>Contract.kt # State, Intent, Effect
   <Screen>ViewModel.kt
   <Screen>Screen.kt
   components/
4. Clean Architecture
   Dependency direction:
   presentation -> domain <- data
   Domain
- Keep domain code pure Kotlin.
- Do not import android.*, androidx.*, Retrofit, Room, or serialization libraries.
- javax.inject is permitted when required by the existing setup.
- Define repository interfaces in the domain layer.
- Create one use case per business action, exposed through operator fun invoke.
- Name use cases with a verb, such as GetUserUseCase or CreateUserUseCase.
- Keep business rules in domain use cases or domain models, not in ViewModels, composables, or data repositories.
  Data
- Implement domain repository interfaces in the data layer.
- Keep DTOs and database entities inside the data layer; do not expose them to domain or presentation.
- Map DTOs and entities to domain models using explicit mapper functions.
- Catch technical exceptions and translate them into the project's established error/result types.
- Make suspend functions main-safe.
- Inject dispatchers; never hardcode Dispatchers.IO.
- Preserve coroutine cancellation. Never swallow CancellationException.
- Avoid unsafe runCatching around suspend operations if it would consume cancellation.
  Presentation
- Presentation depends on domain only; never import data-layer classes.
- ViewModels call use cases, never repositories, API services, or DAOs directly.
- Features must not depend on the internals of other features.
- Put genuinely shared functionality in core.
5. MVI Rules
- Every screen has exactly one State, one Intent type, and one Effect type.
- State is an immutable data class with val properties only.
- Intent is a sealed interface describing user actions and screen events.
- Effect is a sealed interface describing one-time events such as navigation or snackbar messages.
- The ViewModel publicly exposes only state, effect, and onIntent().
- Keep mutable flows and channels private.
- Update state using _state.update { it.copy(...) }.
- Do not store values that can be derived from other state properties.
- Keep business rules out of the ViewModel; it should coordinate use cases and translate results into state/effects.
- Handle loading, success, empty, and error states when relevant to the screen.
6. Jetpack Compose Rules
- Split each screen into:
    - <Screen>Route: obtains the ViewModel, collects state/effects, and handles navigation.
    - <Screen>Screen(state, onIntent): stateless, previewable UI.
- Collect state with collectAsStateWithLifecycle().
- Collect one-time effects in a lifecycle-aware LaunchedEffect.
- Never pass a ViewModel or NavController to child composables.
- Do not put business logic or data access in composables.
- Every reusable composable must accept modifier: Modifier = Modifier.
- Provide stable key values in lazy lists.
- Do not hardcode user-facing strings, colors, or repeated dimensions across screens. Use resources and the theme/design system.
- Add a @Preview for every screen where practical, following the repository's preview conventions.
- Handle loading, error, empty, and content states where applicable.
- Keep composables focused, readable, and reusable; avoid unnecessary abstraction.
7. Kotlin Style and Safety
- Follow official Kotlin coding conventions and the repository's formatting rules.
- Prefer val, immutable collections, and readable expression bodies.
- Do not use !!.
- Use exhaustive when expressions for sealed types; do not add an else branch when exhaustive handling is possible.
- Do not use GlobalScope or runBlocking in production code.
- Do not swallow CancellationException.
- Avoid unnecessary public visibility; default to internal or private where appropriate.
- Avoid unexplained TODOs, unused code, debug logs, and magic values.
- Comments should explain why something is needed, not restate what the code does.
- Do not introduce patterns or abstractions without a clear need.
8. Naming Conventions
   Type	Pattern
   Use case	<Verb><Noun>UseCase
   Repository interface	UserRepository
   Repository implementation	UserRepositoryImpl
   DTO	UserDto
   Room entity	UserEntity
   Domain model	User
   Mapper	UserDto.toDomain()
   MVI state	<Screen>State
   MVI intent	<Screen>Intent
   MVI effect	<Screen>Effect
   ViewModel	<Screen>ViewModel
   Compose screen	<Screen>Screen / <Screen>Route
9. Testing
- Add unit tests for every new use case, mapper, and ViewModel.
- Test ViewModels by sending intents and asserting state and effects.
- Use JUnit, kotlinx-coroutines-test, and Turbine where already configured.
- Prefer fakes over mocks.
- Do not delete, skip, weaken, or rewrite unrelated tests merely to make the build pass.
- Add tests for relevant success, failure, and edge cases.
- Do not add test dependencies without asking first.
10. Verification Commands
    Run the relevant checks when possible:
    ./gradlew assembleDebug
    ./gradlew testDebugUnitTest
    ./gradlew lintDebug
- Run only checks relevant to the change when full verification is unnecessary.
- Report the exact commands run and their outcomes.
- Clearly list any checks not run and why.
- Do not report success based on assumptions.
11. Approval Boundaries
    Ask for explicit approval before:
- Adding, removing, or upgrading a dependency.
- Changing the database schema or creating/editing a migration.
- Changing module structure or project architecture.
- Changing build configuration or Gradle conventions.
- Modifying this agent-rules file.
- Performing broad refactoring outside the requested scope.
12. Security and Repository Boundaries
    Never:
- Commit or expose secrets, API keys, keystores, signing credentials, or local.properties.
- Log tokens, passwords, authentication headers, or personal data.
- Use destructive Room migrations in release builds.
- Edit generated files; change their source definitions instead.
- Push commits or rewrite Git history without explicit permission.
- Delete files or perform destructive operations unless they are clearly requested and safe.
- Bypass security checks or weaken production safeguards to make a task easier.
13. Definition of Done
    Before completing a task, verify as much as the environment allows:
- [ ] Clean Architecture dependency direction is respected.
- [ ] MVI contract is followed.
- [ ] Compose screens follow Route/Screen separation.
- [ ] Tests are added for new logic.
- [ ] Relevant build, test, and lint checks pass—or unrun checks are clearly reported.
- [ ] No unused code, debug logs, or unexplained TODOs remain.
- [ ] No unrelated files or behavior were changed.
- [ ] Final response includes a short summary of what changed and why.
- [ ] Final response honestly reports verification status and any known limitations.
14. AI Agent Response Format
    For implementation tasks, conclude with:
1. Summary: What changed and why.
2. Files: Main files added or modified.
3. Verification: Commands run and results; explicitly mention checks not run.
4. Notes: Any assumptions, limitations, or follow-up required.
   Keep the summary concise and factual.
