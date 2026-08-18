# AI Railway Complaint Classification & Management System

An end-to-end production-ready web application that automates railway complaint classification, priority prediction, department routing, status tracking, and analytics visualization.

---

## 🛠 Tech Stack

- **Frontend**: HTML5, CSS3, Bootstrap 5, JavaScript (ES6+), Chart.js, FontAwesome / Bootstrap Icons
- **Backend**: Java 17, Spring Boot 3, Spring Security, Spring Data JPA, JWT Authentication (jjwt), BCrypt
- **AI Microservice**: Python 3.9+, FastAPI, Scikit-learn (TF-IDF Vectorizer + Logistic Regression), Joblib, Uvicorn
- **Database**: MySQL 8.0+

---

## 📁 Directory Structure

```
ai-railway-complaint-system/
├── database/
│   └── schema.sql                  # Complete MySQL database creation & seed script
├── ai-service/
│   ├── main.py                     # FastAPI server (/predict & /health endpoints)
│   ├── model_trainer.py            # Model training script (TF-IDF + Logistic Regression)
│   ├── requirements.txt            # Python dependencies
│   └── models/                     # Saved binary artifacts (.pkl)
├── backend/
│   ├── pom.xml                     # Spring Boot Maven configuration
│   └── src/
│       └── main/
│           ├── java/com/railway/complaint/
│           │   ├── RailwayComplaintApplication.java
│           │   ├── config/          # SecurityConfig, JwtUtil, JwtFilter, CorsConfig, DataInitializer
│           │   ├── controller/      # AuthController, ComplaintController, NotificationController, AnalyticsController, AiTestController
│           │   ├── dto/             # Request/Response DTOs
│           │   ├── model/           # User, Complaint, Notification JPA entities
│           │   ├── repository/      # Spring Data Repositories
│           │   └── service/         # UserService, ComplaintService, AiClientService, NotificationService, AnalyticsService
│           └── resources/
│               └── application.properties
└── frontend/
    ├── index.html                  # Landing Page & Auth Modals
    ├── passenger-dashboard.html    # Passenger Portal (Submit, Track Stepper, Notifications)
    ├── admin-dashboard.html        # Admin Dashboard (Analytics Charts, Filter/Search Table, Status Update Modal)
    ├── css/
    │   └── styles.css              # Modern glassmorphism & responsive styles
    └── js/
        ├── app.js                  # API fetch client & toast helper
        ├── auth.js                 # Authentication logic
        ├── passenger.js            # Passenger UI logic
        └── admin.js                # Admin dashboard & Chart.js logic
```

---

## 🚀 Setup & Execution Guide

### 1. Database Setup (MySQL)
1. Ensure MySQL server is running on `localhost:3306`.
2. Execute `database/schema.sql` in MySQL Workbench, DBeaver, or via MySQL CLI:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
*(Default database name: `railway_complaint_db`)*

---

### 2. AI Microservice Setup (Python FastAPI)
1. Navigate to the `ai-service/` folder:
   ```bash
   cd ai-service
   ```
2. Install dependencies:
   ```bash
   pip install -r requirements.txt
   ```
3. (Optional) Train the Scikit-learn model manually:
   ```bash
   python model_trainer.py
   ```
4. Start the FastAPI microservice server:
   ```bash
   python main.py
   ```
   *(Server starts on `http://localhost:8000`. Swagger API docs available at `http://localhost:8000/docs`)*

---

### 3. Backend Setup (Java Spring Boot)
1. Navigate to the `backend/` directory:
   ```bash
   cd backend
   ```
2. Configure database credentials in `src/main/resources/application.properties` if your MySQL username/password differs (`root`/`root`).
3. Build and run the Spring Boot application:
   ```bash
   mvn clean spring-boot:run
   ```
   *(Backend REST API runs on `http://localhost:8080`)*

---

### 4. Frontend Setup
1. Open `frontend/index.html` directly in your browser, or serve via any static web server (e.g. VS Code Live Server, `npx serve frontend`, or Python `python -m http.server 5500` inside `frontend/`).

---

## 🔑 Default Credentials & Test Flow

### Pre-Seeded Accounts:
- **System Admin**: `admin@railway.gov.in` / `admin123`
- **Passenger**: `passenger@example.com` / `passenger123`

---

## 🎯 Complaint Flow Demonstration

1. **Register / Login** as Passenger at `http://localhost:5500/index.html` or login with pre-seeded credentials.
2. Click **Lodge New Complaint**. Enter complaint details (e.g., "AC cooling failed in Coach B2" or "Food served was stale").
3. Click **Preview AI Classification** to see live NLP model predictions.
4. Submit complaint. The Spring Boot backend calls Python FastAPI AI Service, receives prediction (`Category`, `Priority`, `Department`, `Confidence Score`), persists to MySQL, and sends a notification.
5. Login as **Admin** (`admin@railway.gov.in` / `admin123`).
6. View dynamic analytics on Chart.js charts, search & filter complaints.
7. Click **Process** on any complaint to update status (`IN_PROGRESS`, `RESOLVED`, `REJECTED`), re-assign department, or add admin remarks.
8. Switch back to Passenger Portal to view live tracking stepper status progression and notification updates!
