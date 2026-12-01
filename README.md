# Consentra
### Digital Consent & Agreement Management Platform

<p align="center">
  <b>Making digital agreements more transparent, secure and verifiable.</b>
</p>



## Overview

Consentra is a digital consent and agreement management platform designed to simplify how individuals create, exchange, manage and verify digital agreements.

The platform focuses on bringing agreement workflows into a unified digital environment, with an emphasis on consent, document integrity and transparent agreement lifecycles.

## Key Features

- **Firebase Authentication** — Secure user authentication.
- **Agreement Management** — Create and manage agreements between users.
- **Document Integrity** — SHA-256 hashing for agreement fingerprinting.
- **Agreement Timeline** — Track agreement lifecycle events.
- **Push Notifications** — Receive agreement-related updates.
- **PDF Export** — Export agreement documents.
- **Document Upload** — Upload and manage agreement documents.
- **Biometric Authentication** — Additional authentication through device biometrics.

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java |
| Platform | Android |
| UI | XML, Android UI Components |
| Authentication | Firebase Authentication |
| Database | Firebase Firestore |
| Storage | Firebase Storage |
| Notifications | Firebase Cloud Messaging |
| Document Processing | PDF, SHA-256 |
| Development | Android Studio, Gradle |

## Architecture

Consentra follows an Android application architecture integrated with Firebase services.

```text
Android Application
       |
       v
 Java + XML Interface
       |
       v
 Application Logic
       |
       +------ Firebase Authentication
       |
       +------ Cloud Firestore
       |
       +------ Firebase Storage
       |
       +------ Firebase Cloud Messaging
       |
       v
 Agreement Management
       |
       v
 SHA-256 Document Fingerprinting
```

## Security & Document Integrity

Document integrity is an important aspect of Consentra.

The application uses SHA-256 hashing to generate document fingerprints, allowing document integrity checks through hash comparison.

Authentication and document storage are integrated with Firebase services.

## Getting Started

### Prerequisites

- Android Studio
- Java Development Kit
- Android SDK
- Firebase project

### Installation

1. Clone the repository.

```bash
git clone https://github.com/neilkshitij-r/Consentra.git
```

2. Open the project in Android Studio.

3. Configure your Firebase project and add the required `google-services.json` file.

4. Sync Gradle dependencies.

5. Build and run the application on an Android device or emulator.

## Future Development

Planned areas of development include:

- Blockchain-based document verification.
- Digital signature integration.
- QR-based agreement verification.
- Enhanced agreement lifecycle management.
- Improved security and auditability.

## Project Status

Android implementation.

Further development and enhancements are ongoing.

## Author

**Neilkshitij Ray**

- GitHub: [@neilkshitij-r](https://github.com/neilkshitij-r)
- LinkedIn: [Neilkshitij Ray](https://www.linkedin.com/in/neilkshitij-r)



<p align="center">
  <i>Building trust through technology.</i>
</p>
