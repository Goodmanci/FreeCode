My Finance v4.7 (Modern UI refresh on top of v4.6; no database or logic changes) - package com.myfinance.offline
BUILD: AndroidIDE > Open Folder > select this folder > let Gradle sync > Build > Run.
Package name unchanged: com.myfinance.offline. versionCode 4.
Uses AGP 8.1.4 / Gradle 8.2 / compileSdk 34 / minSdk 24. No external dependencies, no INTERNET permission.
NOTE: gradle-wrapper.jar is not included; AndroidIDE supplies its own Gradle.
Future versions must keep the package name and add Db.onUpgrade migrations (never drop tables).

UPGRADING FROM v1, v2 or v3: install over the old app (same package name, higher versionCode 4).
Database goes 1/2/3 -> 4 by migration (adds two receipt columns only; existing data untouched).
BACK UP FIRST: More > Backup & Restore > Create backup file (keep a copy outside the phone).

v3 adds
- Money lent & borrowed (Debt manager): repayments recorded separately, outstanding balance, status
  (Open / Partially repaid / Settled), due dates + overdue flag, optional account (only that account's
  balance moves; never counted as income or expense), soft delete + Recycle Bin.
- Savings goals: target, target date, contributions, withdrawals, progress bar, history. Goals are
  earmarks and do not move money between accounts (so nothing is double-counted).
- Calendar: month view, days with activity marked, tap a day for its transactions and totals.
- Advanced search/filters on Transactions: date range, amount range, category, account, currency,
  payment method, type, text (note, category, account, method, reference, amount).
- Optional reference number on transactions.
- CSV statement import (More > Backup & Restore): file picker, auto + manual column mapping, preview,
  per-row validation with reasons, duplicate detection (reference or account+type+amount+day),
  nothing imported until confirmed. All-or-nothing insert.
- UPI refunds linked to the original payment (full or partial) and UPI reconciliation against a CSV
  statement (match by UTR, else direction+amount+day); reports unmatched lines both ways.
- Undo / Redo bar on every page (transactions, accounts, categories, budgets, recurring, debts,
  repayments, goals). Each change stores a before/after snapshot; reviewable under Activity history.
  If a change cannot be reversed safely the app says why and changes nothing.
- Recycle Bin now also holds deleted debts and goals.
- Backup/restore and CSV export include the new data (restore also accepts v1 and v2 backups).

v4 adds (Security and Polish stage)
- App lock: optional 4-8 digit PIN (salted PBKDF2 hash, never plain text, kept outside the database so it is never in backups),
  wrong-PIN delay (after 5 tries, 30 s doubling to 15 min), lock timeout (every reopen / 1 / 5 / 15 min), recovery code shown once,
  optional fingerprint/face unlock (Android 9+ framework API, PIN always works), option to hide the app in recent apps / block screenshots.
  HONEST LIMIT: the lock keeps other people out of the app; it does not encrypt the database file.
  If PIN and recovery code are both lost the only way in is Android Settings > Apps > Clear data (erases all data), then restore a backup.
- Light theme (More > Theme) next to the dark default; restyled buttons.
- Custom date range for the dashboard and reports period selector.
- Receipts / attachments: transaction > More... > Attach receipt (Android file picker, copied into app-private storage, 25 MB limit),
  view images in-app, save a copy of any file, replace/remove. Detached files stay until the transaction is permanently deleted.
- Backups: JSON (records + receipt references only) or ZIP (records + receipt files). Restore accepts .json (v1-v4) and .zip. Both are verified after writing.
- Automatic local backup: pick a folder (Storage Access Framework), daily or weekly, newest 7 kept, verified after writing, result shown honestly.
  It runs when the app is opened and a backup is due (no background service). Auto backups are JSON (no receipt files).
- Export (More > Export data, or Backup page): transactions (filter by date range, type, account, category, currency, method), UPI records, debts and
  repayments, savings-goal history, budget report; each as CSV, Excel (.xlsx) or PDF. Original currencies kept, nothing converted.
- Reports: doughnut chart for expense categories and payment methods, income-vs-expense bar chart and net-savings line chart. Exact figures always listed below.
- Android configChanges set so rotating the phone no longer re-creates the screen (and no longer re-locks).

Known limits (not done yet)
- UPI add/edit/delete and imported CSV rows are still not on the undo stack (they are in Activity history; delete via Recycle Bin).
- Undo history is not saved inside backup files.
- Category icons/colours and transaction tags are not implemented. Biometric unlock needs a device with an enrolled fingerprint/face.
- PDF export is a plain table report (no charts).
- Compile status: Java was syntax-checked only (javac parse, no Android SDK available here). NOT compiled with Gradle. Build it in AndroidIDE and report any error.

Older known limits (v3)
- Imported CSV rows are not individually undoable (remove via delete -> Recycle Bin).
- UPI add/edit/delete are in Activity history but not on the undo stack.
- Undo history is not saved inside backup files.
- Not yet: receipts/attachments, PIN/biometric lock, PDF/Excel export, auto local backups, light theme.
- Compile status: syntax-checked only; not compiled against the Android SDK. Build it in AndroidIDE and report any Gradle error.

This single project includes everything from v1 (foundation), v2 (budgets, recurring, reports, UPI, backup) and v3.
Install over an older My Finance app (same package) to keep your data. Back up first.

v4.7 UI refresh (visual only; data, database version and features untouched)
- New palette: deep navy dark theme and clean light theme with an indigo accent (the old gold accent is gone).
- Cards are rounded with real elevation shadows; the total balance is a gradient hero card with a count-up animation.
- Floating bottom navigation bar with vector icons, accent pill for the selected tab and a small bounce.
- Header uses vector icon buttons (back / undo / redo) and a pill search field with a search icon.
- Buttons: ripple effect, press-scale feedback, gradient primary buttons, tinted income / expense / other chips.
- Text fields and dropdowns: rounded filled style with an accent focus outline and a chevron on dropdowns.
- Dialogs: rounded, themed for dark and light, animated open / close, sentence-case buttons.
- Transaction rows have a coloured direction badge; the More page is grouped into menu cards with icons.
- Pages fade and slide in block by block; progress bars grow in; charts animate (rounded bars, smooth gradient line, rounded doughnut).
- New files: res/values/styles.xml, res/anim/*, res/drawable/* (vector icons, dialog backgrounds). Still no external libraries.
- Compile status: NOT compiled (no Android SDK / javac in the build environment used). Bracket balance and XML well-formedness were checked only.
  Build in AndroidIDE and report any error line.

v10.46 Aurora Gradient theme (4th option under Settings > Theme; Liquid Glass, AMOLED and White untouched)
- Palette per supplied prompt (navy #101225 base, violet/blue/cyan accents, mint income, coral expense), gradient hero card, Aurora-tinted 3D chart platform.
- Code changes only in MainActivity.java (applyTheme, theme picker, solidDark() helper) and Charts.java (aurora-only colours). No data/DB/logic changes.
- Not compiled here (no Android SDK). Build in AndroidIDE: Open Folder > Build > Run.

v10.48 Adaptive Neumorphism themes + Expense Breakdown pie chart
- Settings > Theme: Neumorphism System default / Light / Dark added (existing 4 themes untouched). System follows Android appearance, choice persists.
- Insights > Expenses: new "Expense Breakdown - Pie Chart" added below the existing chart(s); same data/period as the existing category table. Existing 3D/Radar/Doughnut, bar and line charts unchanged.
- Not compiled (no Android SDK here). Build in AndroidIDE.

v10.50: Neumorphism Dark is now true AMOLED black; tapped tiles/buttons pop before opening (Neumorphism themes); tile waves clipped to raised surface.

Neumorphic Theme 2 (added; visual only, nothing else changed)
- More > Theme now also lists: Neumorphic Theme 2 . System default / Light / Dark. Existing themes are untouched and still available.
- Built from the reference sheet: pressed (inner shadow) and raised (drop shadow) surfaces in 3 tiers (-2/2 blur 4, -6/6 blur 12, -10/10 blur 20, 25% opacity), sunken/raised cards, inset inputs and toggles, new light (#ECEDF5) and dark (#25272C) palettes.
- Font depth: text gets a two-tone emboss (light highlight top-left + soft shadow bottom-right), slightly heavier small text, and deeper icon shadows.
- Not touched: 3D chart (Charts.java), ripple effect, and the expand/collapse dropdown on the two Home items (BidirectionalTileSync). Theme 2 reuses the neolight/neodark keys internally so these behave exactly as before.
- Only file edited: MainActivity.java (theme helpers, picker list, depth text). No new icons or assets were added.
- Compile status: NOT compiled (no Android SDK here). Build in AndroidIDE and report any error line.

Soft Relief 2 theme (added; visual only)
- Settings > Theme now lists: Soft Relief 2, Soft Relief 2 · Light and Soft Relief 2 · Dark (the plain entry follows the system light/dark setting).
- Implements the "Neumorphic UI Elements — Light & Dark Reference Match" sheet: surfaces #EBECF2 / #F1F2F7 (light) and #23262B / #282B31 (dark),
  text #4B5060 / #6C7284 (light) and #C2C6D1 / #8B909E (dark), highlight/shadow opacities from the reference.
- Shadow levels use the reference offsets/blur: -2/2 blur 4, -6/6 blur 12, -10/10 blur 20 and wide -5/5 blur 10 for elevated and pressed elements.
  Same parameters are used for the convex / flat / concave circles and for sunken cards and input fields.
- Soft Relief 2 uses flat (non-embossed) text like the reference, pill-shaped input fields, 10 dp buttons and 18 dp cards.
- Soft Relief 2 shares the Soft Relief screens/layout; existing themes are untouched. No database, backup or business-logic changes.
- Root build.gradle added: it sets the Android Gradle Plugin version (8.2.2). settings.gradle,
  app/build.gradle and Gradle 8.2 are unchanged.
- A prebuilt debug APK is in the repository root: MyFinance-softrelief2-debug.apk
  (versionCode 65, minSdk 24, targetSdk 34).
- This APK is signed with a debug key from the build machine. Uninstall the old app first,
  or Android will reject the install with 'App not installed'.
- The project compiles with JDK 17, Android SDK platform 34, build-tools 34.0.0 and Gradle 8.2.

Soft Relief 2 follow-up: true flat relief, Manrope font, wider spacing
- Removed the Android system elevation shadow from Soft Relief 2 elements. It drew a grey box
  behind the transparent relief faces (the grey budget/savings tiles) and was clipped into
  straight edges (the hard edge under the bottom bar). Soft Relief 2 now uses only its own
  rounded blurred shadows. All other themes are unchanged.
- Budget and savings rings now sit on a round soft-relief badge. The ring draws only the
  progress arc and the wallet icon.
- Bottom bar uses a smaller shadow level and wider margins so the shadow is never cut off.
- Cards, input fields, buttons, quick tiles, budget/savings tiles and lists have more space.
- Font changed from Plus Jakarta Sans to Manrope (Regular, Medium, SemiBold, Bold) with tuned
  weights and letter spacing. The old Plus Jakarta Sans files were deleted.
- No old APK or duplicate source files exist in this repository; there was nothing else to delete.
- Root build.gradle added: it sets the Android Gradle Plugin version (8.2.2). settings.gradle,
  app/build.gradle and Gradle 8.2 are unchanged.
- A prebuilt debug APK is in the repository root: MyFinance-softrelief2-debug.apk
  (versionCode 65, minSdk 24, targetSdk 34).
- This APK is signed with a debug key from the build machine. Uninstall the old app first,
  or Android will reject the install with 'App not installed'.
- The project compiles with JDK 17, Android SDK platform 34, build-tools 34.0.0 and Gradle 8.2.

Soft Relief 2 exact reference match (font, press states, switch)
- Font switched from Manrope to Inter (Regular, Medium, SemiBold, Bold), the font of the
  reference HTML sheet. Manrope files were removed; OFL.txt is the Inter license.
- Every clickable raised element now shows the pressed (inner shadow) face while the finger
  is down and returns to the raised (drop shadow) face on release. Press scales to 0.975
  (reference .neu-btn:active value).
- Checkbox rows in Soft Relief 2 now use the reference toggle switch: 58x28 pill track with
  the 3/6 inset shadow, 22dp raised thumb that slides with the 0.24s spring curve, and
  On/Off labels that cross-fade. Other themes keep the old tick box.
- Input fields keep the pill shape and deepen their inset shadow (3/7 -> 4/9) on focus.
- Verified on the Mobilebox phone in Light and Dark: Home, Backup & Restore dialog, switch
  On/Off, pressed tile state, and the Add income dialog.
- Palette check: canvas #EBECF2 light, #23262B dark, text #4B5060 / #C2C6D1, muted #6C7284 / #8B909E,
  exactly as in the reference HTML.

Espresso UI tests (added; app code and theme untouched)
- Test file: app/src/sharedTest/java/com/myfinance/offline/SoftRelief2UiTest.java
- Same Espresso test code runs two ways:
  1. On the JVM with Robolectric (no phone needed): cd MyFinance && gradle testDebugUnitTest
     (app/src/test/resources/robolectric.properties sets SDK 34; gradle.properties sets android.useAndroidX=true)
  2. On a phone or emulator (instrumented): install app-debug.apk and app-debug-androidTest.apk, then run
     adb shell am instrument -w com.myfinance.offline.test/androidx.test.runner.AndroidJUnitRunner
- Test APK: MyFinance-softrelief2-androidTest-debug.apk in the repository root (install it next to the app APK).
- The tests turn off the "Backup & Restore" startup prompt, then check:
  the Home title, TOTAL BALANCE and the four bottom tabs; tapping Budgets, Insights, Profile and Home opens
  each screen and shows its labels (Savings, the four Insights tabs, PROFILE DETAILS, TOTAL BALANCE).

Neumorphic 3 theme (added; visual only)
- Settings > Theme now lists Neumorphic 3 (Auto / Light / Dark) with Manrope font, raised plates,
  recessed wells and engraved/raised text, matching the website palette. Fresh installs default to it;
  existing themes are untouched and no data/backup logic changed.
- Compiled with JDK 17, Android SDK platform 34, build-tools 34.0.0 and Gradle 8.2 (assembleDebug):
  MyFinance-softrelief2-debug.apk (versionCode 65, versionName 10.0-neo) and
  MyFinance-softrelief2-androidTest-debug.apk are in the repository root and public/.
- JVM tests pass: gradle testDebugUnitTest (2 tests, 0 failures).
