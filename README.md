# Vizitki — Android Studio (Java), Figma-aligned edition

This project is rebuilt to follow the seven-screen Figma plugin design system: 390×844 reference canvas, white background, Inter-like sans typography, purple primary actions, lavender/pink/mint/blue pastel cards, 18–24 dp rounded corners, and the same screen order and content hierarchy.

## Screen correspondence

| Figma plugin frame | Android screen | Main elements |
|---|---|---|
| 01 — Вход | `auth` | ВИЗИТКИ label, large headline, lavender statement panel, email/password fields, purple sign-in button, registration link |
| 02 — Главная | `home` | welcome heading, purple share banner, two side-by-side quick tiles, recent cards |
| 03 — Мои визитки | `list` | title/subtitle, search field, pastel business-card rows, add button |
| 04 — Создание визитки | `add` | name, role, company, phone, email, website fields and pastel color swatches |
| 05 — Просмотр визитки | `detail` | centered pastel card, contact details, QR and edit actions |
| 06 — QR-код | `qr` | real generated QR from the selected contact's vCard, share action |
| 07 — Профиль | `profile` | profile panel and settings rows |

## Open on Windows
1. Extract the ZIP to a new folder.
2. Android Studio → **File → Open** → choose `Vizitki_Android_Studio`.
3. Set **Gradle JDK** to Android Studio's Embedded JDK (`...\\Android Studio\\jbr`).
4. Keep **Gradle user home** as the normal user `.gradle` directory (for example `C:\\Users\\YOUR_USER\\.gradle`).
5. Sync Gradle. The wrapper is Gradle 8.9 and Android Gradle Plugin 8.7.3.

## Functionality
Local registration/login, create/edit/delete cards, contact list, profile editing, vCard QR generation and sharing. Data is stored locally with SharedPreferences.

## Notes
The Figma plugin frames are the visual reference; Android uses native Android widgets, so text wrapping can vary slightly with device font scale and screen density. A real device build was not run in this environment. First Gradle sync requires internet to download dependencies.
