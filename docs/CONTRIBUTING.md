# Contributing to Revyu

## Ground rules

- **Kotlin + Jetpack Compose + Material 3**, single activity, MVVM.
- **Manual DI** on purpose — `di/AppContainer.kt` is a hand-rolled service locator. Do not
  add Hilt or any other annotation processor; keeping the toolchain free of processors is
  deliberate, and it's the most common cause of a first Android Studio sync failing.
- **Room, local only.** No backend. Uploaded files are reduced to extracted plain text at
  upload time and stored in the database; the original bytes are discarded.
- **No secrets in the repo.** API keys live in `EncryptedSharedPreferences` on-device.
  `secrets.properties` and `local.properties` are gitignored — keep it that way.

## Branching and commits

- Branch off `main` with a descriptive name: `feature/vault-config`, `fix/study-load-parse`.
- Small, focused commits. Write the message in the imperative:
  `fix(parser): handle "TBA" slots in the study-load table`.
- Conventional Commit prefixes work well: `feat`, `fix`, `refactor`, `docs`, `test`, `chore`.

## Before you open a pull request

```bash
.\gradlew.bat :app:testDebugUnitTest     # unit tests must pass
.\gradlew.bat :app:assembleDebug         # it must build
```

Then check your work against the checklist:

- [ ] New UI follows the theme tokens in `core/theme/` — no hard-coded colors or font sizes.
- [ ] Any new screen is registered in `core/navigation/RevyuDestinations.kt` and, if it's a
      tab root, in the bottom bar.
- [ ] New artwork was added to `design/` **and** copied into `app/src/main/res/drawable/`.
- [ ] Parsers and mappers have unit tests under `app/src/test/`.
- [ ] `docs/FEATURES.md` and/or `docs/ARCHITECTURE.md` updated if behaviour changed.
- [ ] Nothing sensitive in the diff — check `git diff` for keys, tokens, or personal files.

## Code layout

```
app/src/main/java/com/revyu/app/
├── core/        calendar engine, util (parsers, PDF renderer), theme, prefs, navigation
├── data/        Room entities/DAOs, repositories, remote (OpenRouter), prompts
├── di/          AppContainer (manual DI) + ComposeDI (LocalAppContainer)
├── ui/          screens, grouped by feature
├── widget/      home-screen widgets (AppWidgetProvider + renderers)
└── work/        WorkManager workers (calendar check, widget refresh)
```

New code goes in the layer that owns it. A screen never talks to a DAO directly — it goes
through a repository in `data/repository/`, injected via `di/AppContainer.kt`.

## Tests

Unit tests live in `app/src/test/java/com/revyu/app/` and mirror the production package
structure. Pure logic is the target: parsers, mappers, validators, scheduling, widget
session flows. Anything that needs the Android framework is out of scope — keep that logic
in pure Kotlin classes so it stays testable.

## Docs

| Doc | Covers |
|---|---|
| `README.md` (repo root) | What Revyu is, how to run it, known trade-offs. |
| `docs/GETTING_STARTED.md` | Detailed setup and the first-run flow. |
| `docs/FEATURES.md` | Every feature: what it does for the user and how it works. |
| `docs/ARCHITECTURE.md` | Layers, data model, parsers, AI pipeline, calendar engine, widgets, DI. |
| `design/README.md` | Every visual asset, and which screen consumes it. |

Personal notes, planning, and thesis material live in the separate Obsidian vault, not in
this repository.
