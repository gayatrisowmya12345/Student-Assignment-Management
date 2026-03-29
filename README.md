# Backend - Student Assignment Management System

## Demo accounts
- Admin: `admin@studenttracker.com` / `Admin@123`
- Approved Professor: `professor@studenttracker.com` / `Professor@123`
- Pending Professor: `pendingprof@studenttracker.com` / `Professor@123`
- Student: `student@studenttracker.com` / `Student@123`

## Run in IntelliJ
1. Install Java 17 and MySQL.
2. Update `src/main/resources/application.properties` if your MySQL username or password is different.
3. Open the `backend` folder in IntelliJ as a Maven project.
4. Wait for Maven import to finish.
5. Run `StudentAssignmentManagementApplication.java`.
6. Backend starts on `http://localhost:8080`.

## Notes
- Email and SMS are disabled by default so the app starts without secrets.
- Turn them on later by adding your real mail and Twilio credentials.
