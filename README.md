# Atrium

A school desk for teachers, students, and parents. One API serves the website and the Flutter app.

- **Web:** Next.js. Notes use a word-style editor (fonts, colour, lists, alignment, links).
- **App:** Flutter, for Windows, Android, and the browser.
- **API:** Spring Boot on Java 21. The service is written in Kotlin, with a small Java helper that checks whether two periods overlap.

## What you can do

- Students keep their own subjects, write notes, and plan a study table.
- Teachers share a note with a class, run the period planner, and book parent meetings.
- Everyone in a class can join a discussion.
- The timetable is the week that the period planner produced.
- Parents see meetings, the class timetable, and notes a teacher has shared.

## Sample desks

Password for every sample account: `atrium123`

| Person | Email | Role |
| --- | --- | --- |
| Meera Rao | rao@atrium.school | Teacher |
| Arun Iyer | iyer@atrium.school | Teacher |
| Aanya Shah | aanya@atrium.school | Student, class 10-A |
| Kabir Menon | kabir@atrium.school | Student, class 10-A |
| Vikram Shah | vikram@atrium.school | Parent of Aanya |

## Run it

Use three terminals. Start the API first.

### 1. API (port 8080)

Java is installed, but it may not be on your PATH. From `backend`:

```powershell
.\run.ps1
```

The first run downloads Gradle. Sample data is created in `backend/data`. Delete that folder to load the sample school again.

### 2. Website (port 3000)

```powershell
cd web
npm install
npm run dev
```

Open http://localhost:3000 and choose a sample desk.

### 3. Flutter

```powershell
cd mobile
flutter run -d windows
```

The app calls `http://localhost:8080`. On an Android emulator, change `mobile/lib/config.dart` to `http://10.0.2.2:8080`.

Notes are stored as a Quill document, so a note written on the website opens in the app.
