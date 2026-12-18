# Soft Relief → Soft Ledger Architecture & Integration Map

Package: `com.myfinance.offline` (`versionCode 65`, `versionName 10.0-neo`)

## 1. Core Architectural Finding
Soft Relief (`RELIEF` / `RELIEF2`) and Soft Ledger (`NEO3`, Theme 4) already share the **exact same Android application codebase**. Every refined internal class, SQLite database layer, financial calculation engine, chart renderer, export/import module, and security layer runs directly behind Soft Ledger's visual layer — zero features are duplicated or stubbed out.

## 2. File-by-File Transfer & Preservation Map

| Source File | Role | Status for Soft Ledger (Theme 4) |
| --- | --- | --- |
| `Db.java` | SQLite schema, CRUD, budgets, debts, goals, recurring, UPI, audit/activity log, currency conversion (`conv`), undo/redo snapshots | **100% shared directly** — zero visual coupling, zero changes needed |
| `ChartDataEngine.java` | Aggregations, time-series calculations, period ranges, peak calculations | **100% shared directly** — zero changes needed |
| `Charts.java` | Custom Canvas chart rendering (bars, lines, donuts, 3D bar, cumulative pace) | **100% shared directly** — dynamically reads Soft Ledger `BG`/`CARD`/`GOLD`/`GREEN`/`RED`/`TXT`/`DIM` |
| `BidirectionalTileSync.java` | Home tile expand/collapse height & scroll sync | **100% shared directly** |
| `Exporter.java` | CSV, Excel (`.xlsx`), PDF export generation | **100% shared directly** |
| `Csv.java` | CSV parsing, column mapping, reconciliation | **100% shared directly** |
| `Security.java` | App lock PIN hashing, timeout, `FLAG_SECURE` screen protection | **100% shared directly** |
| `SoftRelief.java` | SDF dual-offset shadow & face renderer | **Shared foundation** — swaps `SURFACE_L` (`#E9EDF2`), `SURFACE_D` (`#23262B`), and `FACE_THUMB` (`#EEF1F6`/`#282B31`) when `MainActivity.NEO3` is true |
| `AppFont.java` | Bundled Inter & Manrope typeface loader | **Enhanced for Soft Ledger** — `AppFont.display()` returns **Manrope** (600/700/800) and `AppFont.body()` returns **Inter** (400/500/600/700) for `NEO3`; Themes 1–3 keep Inter unchanged |
| `MainActivity.java` | All screens, navigation, dialogs, pickers, theme engine, settings, backup/restore | **Shared foundation + Theme 4 UI/motion polish**: isolated `NEO3` palette, `Soft Ledger` naming in Settings & picker, radio-ring selection modal/bottom sheet with currency badges & theme swatches, styled `Spinner` popups, calm `SL_EASE` motion, `reducedMotion()` support |
| `res/values/styles.xml` | Android XML themes & dialog styles | **Isolated Theme 4 styles added** (`MF.Theme.SoftLedger.Light/Dark`, `MF.Dialog.SoftLedger.Light/Dark`, `MFDialogAnim.SoftLedger`, `MFSheetAnim.SoftLedger`) with explicit `parent` attributes for `aapt2` |
| `res/anim/mf_sl_*.xml` & `res/interpolator/mf_sl_interpolator.xml` | Soft Ledger dialog & bottom-sheet animations | **New Theme 4-only motion resources** (`cubic-bezier(0.22, 1, 0.36, 1)`) |
| `res/drawable/mf_sl_*.xml` | Soft Ledger dialog & sheet surface drawables | **New Theme 4-only drawables** (`#E9EDF2` / `#23262B`, `24dp` corners, subtle hairline stroke) |

## 3. Fixes Applied in This Pass
1. **Bottom-sheet animation & layout timing (`MainActivity.java` `pick()`)**: Moved `Gravity.BOTTOM` and `MFSheetAnim.SoftLedger` setup **before** `dlg.show()` and re-applied sheet properties after `styleTBDialog()` inside `onShowListener`, preventing the center-to-bottom jump and ensuring the slide-up animation plays on open.
2. **Soft Ledger thumb surface token (`SoftRelief.java`)**: Switched `FACE_THUMB` in light mode to `#EEF1F6` (matching HTML `--surface-elev`) when `MainActivity.NEO3` is active instead of Soft Relief's `#F1F2F7`.
3. **Full static verification**: XML parsing, explicit `aapt2` style parents, `interpolator/` directory placement, Java structural balance, and HTML JS syntax check (`node --check`).

## 4. Known Build/Test Limitations in This Sandbox
- `javac`, `gradle`, `aapt2`, `sdkmanager`, and `adb` are **not installed** in this environment, so APK compilation, device installation, and live Espresso/visual screenshot runs must be performed in Android Studio or your local Gradle build environment.
