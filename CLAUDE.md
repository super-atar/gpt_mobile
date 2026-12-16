# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

GPT Mobile is an Android chat application that supports chatting with multiple AI models simultaneously (OpenAI GPT, Anthropic Claude, Google Gemini, Groq, and Ollama). Built with 100% Kotlin, Jetpack Compose, and follows Modern Android App Architecture patterns.

## Build Commands

### Development Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
./gradlew bundleRelease  # For Google Play Store AAB format
```

### Testing
```bash
./gradlew test                      # Unit tests
./gradlew connectedAndroidTest      # Instrumented tests
```

### Code Quality
- **Linting**: Handled by GitHub Actions with ktlint 1.3.1
- **Security**: CodeQL analysis runs automatically on main branch changes

## Architecture

### Core Structure
- **MVVM Pattern**: ViewModels handle UI state, Repositories manage data
- **Dependency Injection**: Hilt for all dependency management
- **Database**: Room for local chat history storage
- **Networking**: Ktor client with CIO engine for API calls
- **UI**: Jetpack Compose with Material 3 design system

### Data Flow
1. **Chat Flow**: `ChatViewModel` → `ChatRepository` → API clients (OpenAI, Anthropic, etc.) → Streaming responses
2. **Persistence**: All chat data stored locally via Room database
3. **Settings**: DataStore for user preferences and API configurations

### Key Components
- **ChatRepositoryImpl**: Handles all AI platform communications with streaming support
- **NetworkModule**: Configures Ktor client and Anthropic API
- **Platform Support**: Each AI service has dedicated completion methods with consistent `Flow<ApiState>` responses
- **Message Transformation**: Platform-specific message format conversion for API compatibility

### Module Structure
- `data/`: Models, DTOs, database entities, repositories, network clients
- `di/`: Hilt dependency injection modules
- `presentation/`: ViewModels, UI components, navigation, theming
- `util/`: Extensions, utilities, string resources

## Development Notes

- **Min SDK**: 31 (Android 12)
- **Target SDK**: 35
- **Java Version**: 17
- **Build System**: Gradle with Kotlin DSL
- **Material You**: Dynamic theming support without activity restart
- **Internationalization**: Multiple language support via string resources

## Agent skills

### Issue tracker

Issues live in this repo's GitHub Issues (`gh` CLI). See `docs/agents/issue-tracker.md`.

### Triage labels

Default role labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: root `CONTEXT.md` plus `docs/adr/`. See `docs/agents/domain.md`.

## Kosher content filter (fork-specific)

This fork (super-atar/gpt_mobile) blocks topics forbidden by Jewish law (e.g. sexual content). Replies to the user are always in Hebrew.

- Code: `data/safety/KosherContentFilter.kt`, wired into `ChatRepositoryImpl.completeChat` (wrapper) and `completeChatFiltered`.
- Layer 1: policy text is appended to the system prompt of every request (`withPolicy`).
- Layer 2: unambiguous explicit terms in the user's message are refused locally, with no provider call (`isExplicitInput`).
- Layer 3 (most important): the model reply is buffered (no live streaming), classified by a LOCAL model (first enabled LiteRT-LM platform, else enabled Ollama; see `findLocalCheckerPlatform`) via `generateSamePlatformText` (`CLASSIFIER_PROMPT`, answer ALLOW/BLOCK), in chunks of 3000 chars that must all be ALLOW. The chat itself uses any provider (e.g. cloud). Anything unclear is BLOCK; if no local model is enabled or the check fails, the reply is not shown (fail closed).
- `KosherContentFilter.enabled` is a master switch. It is always true in the app; `ChatRepositoryImplTest` sets it to false to test the plain provider flow.
- Anthropic requests never send `top_p` (newer Claude models reject it): see `AnthropicMessagesAdapter` in `ProviderAdapters.kt`.
- Tests: `KosherContentFilterTest`. No Android SDK in the cloud workspace, so builds and tests run only on GitHub Actions.
- Branch `kosher-content-filter` holds the work; merge to `main` after a green build.

## ChatGPT-style chat UI (fork-specific)

- User message (`UserChatBubble` in `presentation/ui/chat/ChatBubble.kt`): neutral `surfaceContainerHigh` bubble, 24dp corners, instead of the accent `primaryContainer`.
- Assistant message: plain text without a visible card (`QuietAssistantContent`, background color), unchanged.
- Input (`ChatInputBox` in `ChatScreen.kt`): pill-shaped (28dp), no shadow, with a round filled send button (`FilledIconButton`, `onSurface` container) like ChatGPT.
- Only colors, shapes and padding were changed; logic is untouched.

## Builds (fork-specific)

- The owner does not want pull requests: changes are merged straight into `main`.
- `.github/workflows/debug-build.yml` also runs on every push to `main` and manually (`workflow_dispatch`); the APK is the `debug-apk` artifact of the run.
- Check results with the REST API only (`gh api repos/super-atar/gpt_mobile/actions/runs`); `gh run list` and GraphQL do not work in cloud sessions.


## Checker download + blocked log (fork-specific)

- Home screen (`HomeScreen.kt`): banner "הורד מודל בדיקה" shown while no enabled LITERT_LM/OLLAMA platform exists. It opens route `Route.ADD_CHECKER_PLATFORM` = `AddPlatformScreen(presetLocalChecker = true)`, which preselects LiteRT-LM, name "בדיקת תוכן (מקומי)" and starts the download of catalog model `gemma-4-e2b-it` through the normal download flow/dialogs.
- `data/safety/BlockedLog.kt`: object persisting the last 100 blocked items in SharedPreferences (time, kind INPUT/REPLY/CHECK_FAILED, user question cut to 120 chars; the blocked reply is NEVER stored). `init(context)` is called in `GPTMobileApp.onCreate`; before that all calls are no-ops (unit tests).
- Recorded in `ChatRepositoryImpl` where the refusal/check-failed/no-local-model messages are emitted.
- Screen `presentation/ui/setting/BlockedLogScreen.kt`, route `Route.BLOCKED_LOG`, opened from Settings > "סינון תוכן" > "מה נחסם".

## Layer 2 normalization (fork-specific)

- `KosherContentFilter.isExplicitInput` first runs `normalizeForMatching`: NFKD, strips niqqud/accents/invisible chars (zero width space), lower-case, maps Cyrillic/Greek look-alikes and leetspeak (0,1,3,4,5,7,@,$) to Latin letters.
- Two regexes on the normalized text: whole-word (`WORD_REGEX`, Hebrew prefix letters allowed) and spaced-out (`SPACED_REGEX`, a separator between EVERY letter, terms of 4+ letters, so "top or not" is not blocked).
- Term list = English + Hebrew + Hebrew written in Latin letters (e.g. pornografia, seks, seksi). Ambiguous words stay with the local classifier.
- Tests in `KosherContentFilterTest` (disguised, transliterated, and false-positive cases).
- Suspicious spacing (`hasSuspiciousSpacing`): 4+ single letters in a row separated by spaces/punctuation, or 4+ whitespace chars, is refused like an explicit term (users hide words that way).

## Blocked words, marriage and medical topics (fork-specific)

- `data/safety/BlockedWords.kt`: ~580 blocked words in groups (sexual, marriage, medical; each in English, Hebrew, Hebrew in Latin letters). `ALL` feeds `KosherContentFilter` (layer 2). Edit the lists there to add/remove words.
- The owner explicitly wants marriage and medical information blocked ("זה באמת לא משנה"), so medical emergency questions are refused too. `POLICY_PROMPT` and `CLASSIFIER_PROMPT` were updated to block these topics as well.
- Endings are final-letter (sofit) aware (`termPattern`): a final letter turns into the regular letter before an ending ("חתן" -> "חתנים"). Terms of 4+ letters match ים/ות/ית/י/ה, shorter terms only ים/ות, so "פינה" is not "פין" but "פינים" is. Ambiguous everyday words (כוס, כדור, מיון, שבר, תוסף...) were left out on purpose.
