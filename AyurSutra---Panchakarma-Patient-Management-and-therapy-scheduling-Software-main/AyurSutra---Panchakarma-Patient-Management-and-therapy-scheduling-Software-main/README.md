# AYURSUTRA

**Logic First** — AI-powered Healthcare Platform connecting Doctors, Administrators, and Patients to modernize Panchakarma therapy delivery.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Key Features](#key-features)
3. [How It Addresses the Problem](#how-it-addresses-the-problem)
4. [Innovation & Uniqueness](#innovation--uniqueness)
5. [Technical Architecture](#technical-architecture)
6. [Technologies Used](#technologies-used)
7. [Getting Started (Developer Setup)](#getting-started-developer-setup)

   * [Backend (Node.js + MongoDB)](#backend-nodejs--mongodb)
   * [Web Portal (Doctors & Admins)](#web-portal-doctors--admins)
   * [Mobile App (Kotlin - Android)](#mobile-app-kotlin---android)
   * [AI Agent (Python)](#ai-agent-python)
8. [Notifications & Integrations](#notifications--integrations)
9. [Feasibility, Risks & Mitigations](#feasibility-risks--mitigations)
10. [Impact & Benefits](#impact--benefits)
11. [Deployment & Scaling Recommendations](#deployment--scaling-recommendations)
12. [Contributing](#contributing)
13. [License](#license)
14. [Contact](#contact)

---

## Project Overview

AYURSUTRA is an AI-powered healthcare platform that modernizes traditional Panchakarma therapy delivery by connecting doctors, administrators, and patients through a web portal and a mobile application. An intelligent Python agent recommends personalized therapy schedules and monitors recovery outcomes while multi-channel notifications ensure every patient—smartphone or basic keypad mobile—stays engaged.

---

## Key Features

* Role-based Web Portal for Doctors & Administrators (schedule, update, monitor sessions)
* Patient Mobile App (Android) to view personalized therapy plans, reminders, progress tracking and feedback
* Intelligent Agent (Python) for personalized therapy scheduling and recovery monitoring
* Multi-channel notifications: in-app, push, SMS, email, and voice calls (Twilio)
* Real-time dashboards and visual progress tracking
* Inclusive design supporting smartphones and basic keypad mobiles

---

## How It Addresses the Problem

* Replaces manual scheduling with AI-powered automated planning
* Standardizes therapy quality across centers
* Boosts patient engagement via reminders and real-time progress tracking

---

## Innovation & Uniqueness

* Blends traditional Panchakarma with modern AI and digital therapeutics
* Real-time dashboards and recovery tracking for clinicians
* Inclusive multi-channel notifications (including Twilio voice) for wider accessibility

---

## Technical Architecture

```
[Patient Mobile App - Kotlin Android]  <--->  [Backend Node.js + MongoDB]  <--->  [Web Portal - HTML/CSS/JS]
                                             |
                                             +--> [AI Agent - Python (scheduling, ML models)]
                                             |
                                             +--> [Notifications: Firebase (push), Twilio (SMS/Voice), Email]
                                             |
                                             +--> [Visualization: Chart.js / D3.js in Web Portal]
```

Data flow summary:

1. Patient data, therapy responses, and feedback are collected from the mobile app and web portal.
2. Backend normalizes and stores data in MongoDB.
3. AI agent reads anonymized/authorized data, computes personalized schedules and recovery insights, writes recommendations back to the backend.
4. Notifications are triggered by backend or AI agent events.

---

## Technologies Used

* **Frontend (Web Portal):** HTML, CSS, JavaScript (vanilla or framework of choice)
* **Mobile App (Patient):** Android Jetpack (Kotlin)
* **Backend:** Node.js (Express or similar)
* **Database:** MongoDB
* **AI Agent:** Python (scheduling algorithms, simple ML models)
* **Notifications:** Firebase Cloud Messaging (push), Twilio (SMS & voice), Email (SMTP)
* **Visualization:** Chart.js or D3.js

---

## Getting Started (Developer Setup)

> The steps below outline a local/dev setup. For production, follow cloud hosting best practices and secure environment management.

### Backend (Node.js + MongoDB)

1. Install Node.js (LTS) and MongoDB (or use MongoDB Atlas).
2. Clone repo and install packages:

```bash
# from repository root
cd backend
npm install
```

3. Create `.env` with required variables (example):

```
PORT=4000
MONGODB_URI=mongodb://localhost:27017/ayursutra
JWT_SECRET=your_jwt_secret
TWILIO_ACCOUNT_SID=ACxxxxx
TWILIO_AUTH_TOKEN=xxxxx
TWILIO_PHONE_NUMBER=+1xxxx
FIREBASE_SERVER_KEY=xxxx
EMAIL_HOST=smtp.example.com
EMAIL_USER=example@example.com
EMAIL_PASS=secret
```

4. Start backend (dev):

```bash
npm run dev
```

### Web Portal (Doctors & Admins)

* Place web portal files in `/frontend` (vanilla JS or React/Vue).
* Set API base URL to backend endpoint.
* Use Chart.js/D3.js to render dashboards and progress bars.

### Mobile App (Kotlin - Android)

* Open `mobile/android` in Android Studio.
* Configure API base URL and Firebase credentials.
* Use Jetpack components, WorkManager for background sync and notifications.
* Implement offline mode with local persistence (Room or simple file/Hive-like storage) and auto-sync when online.

### AI Agent (Python)

* Organize AI agent as a separate service or scheduled job.
* Example dependencies in `requirements.txt`:

```
flask
pandas
numpy
scikit-learn
joblib
pymongo
python-dotenv
```

* Typical workflow:

  1. Fetch authorized patient records from backend (via secure API or DB access).
  2. Run scheduling/personalization logic.
  3. Post recommendations back to backend and log insights.

Run locally for dev:

```bash
cd ai-agent
python -m venv venv
source venv/bin/activate  # or venv\Scripts\activate on Windows
pip install -r requirements.txt
python agent_service.py
```

---

## Notifications & Integrations

* **Push Notifications:** Firebase Cloud Messaging for Android app
* **SMS & Voice Calls:** Twilio (for SMS and programmable voice) to reach basic mobile users
* **Email:** SMTP service for long-form communications
* **In-app Alerts:** WebSockets or server-sent events for real-time portal updates

---

## Feasibility, Risks & Mitigations

* **Data privacy & regulatory compliance:** Use encryption in transit (HTTPS) and at rest (database encryption). Role-based access control, audit logs, and consent records.
* **Slow/unstable internet:** Provide offline-first mobile design with local caching and auto-sync.
* **AI accuracy & fairness:** Regular testing, dataset auditing, human-in-the-loop validation, versioned models and monitoring.
* **Training & adoption:** Provide onboarding guides, short videos, and in-person/remote training sessions.

---

## Impact & Benefits

* **Social:** Greater patient engagement and access to Ayurvedic therapy.
* **Economic:** Lower administrative overhead and improved staff productivity.
* **Environmental:** Reduced paper use through digitization.

---

## Deployment & Scaling Recommendations

* Use containerization (Docker) for backend and AI agent.
* Use managed MongoDB (Atlas) and managed notification services for reliability.
* Horizontal-scale stateless backend instances behind a load balancer. Use separate worker queue (RabbitMQ/Kafka) for heavy jobs and notification delivery.
* Secure CI/CD pipeline and automated tests for model and API changes.

---

## Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch: `git checkout -b feat/your-feature`
3. Commit your changes and open a PR with a clear description
4. Ensure tests and linting pass

---

## License

This project is released under the **MIT License**. See `LICENSE` for details.

---

## Contact

Project Lead: AYURSUTRA Team
For questions, collaboration or demos — open an issue or reach out via the project contact details in this repo.

---
