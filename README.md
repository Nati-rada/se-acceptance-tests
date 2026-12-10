# Acceptance Tests – Final Project Management System

פרויקט Java המממש בדיקות קבלה אוטומטיות ב-JUnit 5 באמצעות תבנית **Interface Bridge** ומימוש **Proxy / Stub** ראשוני.

## מבנה הפרויקט
- `pom.xml` – קובץ הגדרת Maven ותלות ב-JUnit 5.
- `ProjectSystemBridge.java` – מחלקות התוצאה (`SubmissionResult`, `RegistrationResult`), הממשק `ProjectSystemBridge`, ומימוש ה-Stub `ProjectSystemProxyBridge`.
- `AcceptanceTests.java` – מחלקת בדיקות הקבלה ב-JUnit 5.

## הרצת הבדיקות
מתוך תיקיית הפרויקט בטרמינל:
```bash
mvn test
