# mathPro

An offline-first Android app built with **Kotlin + Jetpack Compose** for elementary school students (Grades K–5) to learn, practice, and master math.

## Features
- **Grades K–5 Dynamic Scaling:** Switch between Grade K, 1, 2, 3, 4, and 5 at any time to scale number ranges, multi-digit operations, remainders (Grades 4–5), and negative subtraction (Grade 5).
- **5 Skills:** Addition, Subtraction, Multiplication, Division, and customizable Mixed Practice.
- **Learn Mode:** Interactive, step-by-step visual mini-lessons with dot/apple groups, take-away counters, number lines, multiplication arrays, division sharing buckets, and place-value columns.
- **Play Mode:** Two free-response mini-games (**Math Rocket** & **Number Builder**) with **Relaxed (Untimed)** and **Timed Challenge** modes plus collectible stickers.
- **Quiz Mode (No Multiple Choice):** Configurable 5, 10, or 15-question sessions using a large built-in kid-friendly numeric keypad.
- **Step-by-Step Mistake Diagnosis:** Explains *why* an incorrect answer is off (wrong operation, off-by-one, carrying/borrowing slips, sign errors, remainder errors) and walks students through the solution step by step with visual aids.
- **Parent / Student Progress Dashboard:** Local SQLite tracking for a 7-day practice time bar chart, daily streak, skill mastery badges (*New / Learning / Practicing / Mastered*), and one-tap Weak Spot recommendations.
- **Offline-First & Responsive:** Zero backend or login required, synthesized offline sound effects with mute toggle, and adaptive phone/tablet layouts.

## Build & Install
```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```
