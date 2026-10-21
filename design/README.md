# Design Assets

Source of truth for every visual asset in Revyu. This folder is the **editable master** —
the copies the app actually ships live in `app/src/main/res/drawable/`.

> **Rule:** edit here → copy into `res/drawable/` → bump the app version. The `res/drawable/`
> copies are what get compiled; nothing in this folder is read at runtime.

## Layout

| Folder | Contents |
|---|---|
| `headers/light/` | Top-header artwork for the light theme (one per screen). |
| `headers/dark/` | Dark-theme variants of the same headers. |
| `mascots/<variant>/` | Cat mascot art, 3 expressions each (`cheer`, `lay`, `study`). |
| `branding/` | App logo, mascot lockup, launcher icon vectors. |
| `screens/` | Full-screen mockups / flow references. |
| `icons/` | Widget icon vectors and widget background shapes (copied from `res/drawable/`). |
| `palette_colors.xml` | The XML palette mirroring `app/src/main/res/values/colors.xml`. |

## Headers

Each screen's header has a light and a dark version. The app swaps them in
`ui/components/RevyuTopHeader.kt` based on the active theme.

| File | Screen | Used at |
|---|---|---|
| `revyu_header.png` / `revyu_header_dm.png` | Smart Calendar (Home) | `ui/home/SmartCalendarScreen.kt` |
| `reviewer_header.png` / `reviewer_header_dm.png` | Reviewer tab | `ui/reviewer/ReviewerTabScreen.kt` |
| `widgets_header.png` / `widgets_header_dm.png` | Widgets tab | `ui/widgets/WidgetsTabScreen.kt` |
| `history_header.png` / `history_header_dm.png` | History tab | `ui/history/HistoryTabScreen.kt` |
| `settings_header.png` / `settings_header_dm.png` | Settings tab | `ui/settings/SettingsTabScreen.kt` |

Runtime resource names: `revyu_header`, `revyu_header_dm`, `reviewer_header`,
`reviewer_header_dm`, `widgets_header`, `widgets_header_dm`, `history_header`,
`history_header_dm`, `settings_header`, `settings_header_dm`.

## Mascots

Four coat variants × three expressions = 12 files.

| Folder | Runtime resources | Accent it serves |
|---|---|---|
| `orange/` | `cat_orange_cheer`, `cat_orange_lay`, `cat_orange_study` | Orange (default) |
| `tuxedo/` | `cat_tuxedo_cheer`, `cat_tuxedo_lay`, `cat_tuxedo_study` | Purple |
| `white/` | `cat_white_cheer`, `cat_white_lay`, `cat_white_study` | Green |
| `tabby/` | `cat_tabby_cheer`, `cat_tabby_lay`, `cat_tabby_study` | Blue |

The coat name is **not** the same as the accent it serves — the mapping lives in
`core/preferences/AppSettings.kt` (`AccentColor.getCatDrawableRes`). Keep this table
in sync when a mascot is added.

## Branding

| File | Notes |
|---|---|
| `revyu_logo.png` | Login screen logo (`R.drawable.revyu_logo`). |
| `mascot.png` | Opening screen mascot (`R.drawable.mascot`). **Byte-identical to `revyu_logo.png`** — one file, two names. Consolidating them is an open cleanup item. |
| `launcher/ic_launcher_background.xml`, `launcher/ic_launcher_foreground.xml` | Adaptive launcher icon, mirrored from `res/drawable/`. |

## Screens

| File | Contents |
|---|---|
| `homescreen_revyu.png` | Home screen mockup. |
| `workflow_revyu.png` | End-to-end create → generate → review flow. |

## Icons

Vector sources for the home-screen widgets: `ic_widget_book`, `ic_widget_calendar`,
`ic_widget_check`, `ic_widget_clock`, `ic_widget_cross`, `ic_widget_exam`, plus the
background shapes `widget_card_bg`, `widget_button_bg`, `widget_exam_card_bg`,
`widget_pill_bg`, `widget_root_bg`, `widget_dot_navy`.

## Palette

The app palette lives in code at `core/theme/Color.kt`; the XML subset is mirrored in
`palette_colors.xml`:

| Name | Hex |
|---|---|
| Paper | `#FAF7F0` |
| Ink Navy | `#1B2A4A` |
| Highlighter Yellow | `#F4C430` |
| Folder Coral | `#E8674B` |

Typefaces (Baloo 2 + Quicksand) live in `app/src/main/res/font/`.
