# Getting Started

Everything needed to get Revyu running locally and understand the first-run flow.

## Requirements

- **Android Studio** — recent stable release (Koala / 2024.1 or newer).
- **JDK 17** as the Gradle JDK (Settings → Build Tools → Gradle → Gradle JDK).
- A device or emulator on **API 26+** (Android 8.0 or newer).
- The Gradle wrapper is included and pinned, so no separate Gradle install is needed.

## Opening the project

1. **Android Studio** → File → Open → select the repository root (the folder containing
   `settings.gradle.kts`).
2. Let Gradle sync. The first sync downloads dependencies — give it a few minutes.
3. Run on a device or emulator with API 26+.

**From the command line**

```bash
# Windows PowerShell
$env:JAVA_HOME="C:\path\to\jdk17"

.\gradlew.bat :app:testDebugUnitTest    # run the unit tests (92 tests)
.\gradlew.bat :app:assembleDebug        # build the debug APK
```

The debug APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

> `docs/README.md` mentions bare `gradle` commands; the wrapper (`gradlew` / `gradlew.bat`)
> is the supported path since it pins the Gradle version.

## Before you can generate anything

Revyu needs a free **OpenRouter** API key (starts with `sk-or-`):
<https://openrouter.ai/keys>. The app asks for it on first launch and stores it
encrypted on-device via `EncryptedSharedPreferences` — you won't re-enter it.

The model in use is `nvidia/nemotron-3-ultra-550b-a55b:free` on the free tier.

## First-run flow

1. Enter your OpenRouter API key.
2. **Upload your Study Load** (PDF / DOCX / TXT / MD). Revyu parses it into subjects and a
   weekly schedule. Because the parser is heuristic, you always land on an **editable table**
   before anything is saved — fix it there if the parse was off. You can also skip the file
   entirely and add subjects manually.
3. From Home, tap a subject → the **+** button → upload material → customize the Reviewer
   (layout / font / margins) → customize practice questions (count / types) → Generate.
4. Once generated you get:
   - **Reviewer** — PDF preview, open and share
   - **Flashcards** — tap to flip
   - **Questions** — tap to reveal the answer
   - **Start Exam Mode** — timed quiz
5. **Smart Calendar** surfaces on Home automatically and also runs a daily background check
   (WorkManager) that notifies you when an upcoming subject still has an unfinished Exam Mode.

## Where things live

| I want to change… | Go to |
|---|---|
| A screen's layout | `app/src/main/java/com/revyu/app/ui/<feature>/` |
| Colors, type, shapes | `app/src/main/java/com/revyu/app/core/theme/` |
| Header / mascot artwork | `design/` → copy into `app/src/main/res/drawable/` |
| Database tables | `app/src/main/java/com/revyu/app/data/local/entities/` |
| AI prompts | `app/src/main/java/com/revyu/app/data/prompt/PromptBuilder.kt` |
| Routes | `app/src/main/java/com/revyu/app/core/navigation/RevyuDestinations.kt` |

## If the first build doesn't go clean

1. **File → Invalidate Caches / Restart** if sync hangs or reports phantom errors.
2. Confirm the bundled JDK is 17.
3. A dependency that fails to resolve is almost always a transient Maven Central hiccup —
   re-sync.
4. If Room's annotation processing (KSP) errors on a fresh checkout, do a full
   **Build → Clean Project** then **Build → Rebuild Project**.

## Known trade-offs

- The **Study Load parser is heuristic** (regex-based day/time detection). It is always paired
  with the editable review screen so a bad parse never blocks you — but don't expect perfect
  first-pass accuracy on an unusual layout.
- The **Reviewer PDF renderer** is a from-scratch multi-column text layout engine built on
  `PdfDocument`/`Canvas`. It is functional and on-brand, but it is not a typesetting engine;
  long or unusually structured content may paginate roughly.
- The **free tier is slow and rate-limits** under load. That's expected — the retry/backoff
  interceptor and the "still busy, try again" error state are built around it.
