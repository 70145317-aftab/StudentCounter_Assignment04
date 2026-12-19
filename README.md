# Student Counter Application — MAD Assignment 04

Course: CS02310 Mobile Application Development  
Stack: Android Studio, Java, XML, Firebase Cloud Firestore.

## Features
- Student Name and Section input with empty-field validation.
- Sequential IDs: Student-01, Student-02, ...
- Persistent counter in `metadata/studentCounter`.
- Firestore transaction writes the student and increments the counter atomically.
- Separate screen to retrieve and display all student records.
- Empty collection and read/write failure messages.

## Firebase setup (required)
1. Create a Firebase project at https://console.firebase.google.com/.
2. Register an Android app with package ID exactly `com.example.studentcounter`.
3. Download `google-services.json` and put it inside this project's `app/` folder.
4. Enable Cloud Firestore in Firebase Console.
5. Configure Firestore rules for your classroom testing. Do not leave open test rules in production.
6. Open the extracted project in Android Studio, wait for Gradle sync, then run on a device/emulator with internet.

`google-services.json` is intentionally excluded and ignored by Git because it is specific to your Firebase project. Never commit credentials or local configuration.

## Firestore data structure
`students/Student-01`: `name`, `section`, `sequence`, `createdAt`  
`metadata/studentCounter`: `nextNumber`

The counter stores the next available number. The transaction reads the counter, creates the matching student document, and updates the counter in one atomic commit. Failed writes do not advance the counter. It persists after closing/reopening because it is stored in Firestore.

## Required verification
- Save three records and verify Student-01, Student-02, Student-03 in Firestore.
- Close/reopen the app, save another record and verify Student-04.
- View Students and check all IDs, names and sections.
- Try an empty field and confirm saving is blocked.

## Screenshots
![Input Screen](screenshots/input.png)
![Students List](screenshots/list.png)
![Firebase Console](screenshots/firebase.png)

## Source map
- `MainActivity.java`: validation and transactional Firestore save.
- `StudentsActivity.java`: reads and displays all student documents.
- `activity_main.xml`: input form.
- `activity_students.xml`: records display.
- `AndroidManifest.xml`: activities and Internet permission.
