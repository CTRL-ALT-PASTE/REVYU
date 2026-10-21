# Resources

Source material that Revyu is built from or documents. These are **inputs and references**,
not runtime assets — nothing here ships in the APK.

| Folder | File | What it is |
|---|---|---|
| `school-calendar/` | `LLCC_Academic_Calendar_AY_2026-2027.md` | Lapu-Lapu City College academic calendar for AY 2026–2027, transcribed by hand. This is the source for the bundled calendar JSON. |
| `study-load/` | `study_load_original.pdf` | The original LLCC Study Load PDF used to develop and test the Study Load parser. |
| `thesis/` | `REVYU-Vincent.docx` | The Revyu thesis / capstone document. |
| `reports/` | `QReportCh1-3.docx` | Chapter 1–3 quarterly report. |

## Bundled calendar

`planning/PLAN.md` specifies that the calendar above is converted to
`app/src/main/assets/llcc_calendar/llcc_AY2026-2027.json` and loaded by
`core/util/schoolcalendar/BundledSchoolCalendar.kt`. The `assets/` folder does not exist
yet — that is the next implementation step.

## Handling notes

- The calendar `.md` uses Windows-1252 punctuation (en-dashes, accented names). Read it as
  `cp1252`, not UTF-8, when scripting conversions.
- The Study Load PDF is 15 MB. It is committed for reproducibility of the parser tests
  (`app/src/test/.../LLCCStudyLoadRealPdfTest.kt`) and can be deleted locally at any time.
