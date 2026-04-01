# CareerBoost — Plateforme Intelligente de Préparation à l'Emploi

## Stack Technique
- **UI** : JavaFX 21 + FXML + CSS
- **Langage** : Java 17+
- **Build** : Gradle
- **BDD** : MySQL 8+
- **IA** : Google Gemini API
- **PDF** : iText 7

---

## Structure du Projet

```
src/main/java/com/emploi/
├── Main.java
├── controllers/
│   ├── LoginController.java
│   ├── RegisterController.java
│   ├── DashboardController.java
│   ├── CVController.java
│   ├── OffresController.java
│   ├── IAController.java
│   └── ProfilController.java
├── models/
│   ├── User.java
│   ├── CV.java
│   ├── Competence.java
│   └── Offre.java
├── services/
│   ├── UserService.java
│   ├── CVService.java
│   ├── OffreService.java
│   └── AIService.java
├── dao/
│   ├── UserDAO.java
│   ├── CVDAO.java
│   └── OffreDAO.java
└── utils/
    ├── DBConnection.java
    ├── SessionManager.java
    └── PDFExporter.java

src/main/resources/
├── fxml/
│   ├── login.fxml
│   ├── register.fxml
│   ├── dashboard.fxml
│   ├── cv.fxml
│   ├── offres.fxml
│   ├── ia.fxml
│   └── profil.fxml
└── css/
    └── style.css
```

---

## Installation

### 1. Base de données MySQL
```sql
-- Dans MySQL Workbench ou terminal :
source database.sql
```

### 2. Configuration BDD
Modifiez `src/main/java/com/emploi/utils/DBConnection.java` :
```java
private static final String URL      = "jdbc:mysql://localhost:3306/emploi_platform";
private static final String USER     = "root";
private static final String PASSWORD = "VOTRE_MOT_DE_PASSE";
```

### 3. Clé API Gemini
Obtenez votre clé sur https://aistudio.google.com/
Modifiez `src/main/java/com/emploi/services/AIService.java` :
```java
private static final String API_KEY = "VOTRE_CLE_API_GEMINI";
```

### 4. Lancer le projet
```bash
# Dans IntelliJ : clic droit sur Main.java → Run
# Ou via Gradle :
./gradlew run
```

---

## Fonctionnalités

| Module | Fonctionnalités |
|--------|----------------|
| **Authentification** | Inscription, connexion sécurisée (BCrypt) |
| **CV** | Création, modification, suppression, export PDF |
| **Offres** | Ajout, recherche, candidature CV↔Offre |
| **IA Gemini** | Amélioration CV, compétences manquantes, simulation entretien |
| **Profil** | Modification des informations personnelles |

---

## Ce qu'il faut modifier selon votre environnement

| Fichier | Ce qu'il faut changer |
|---------|----------------------|
| `DBConnection.java` | URL, USER, PASSWORD MySQL |
| `AIService.java` | API_KEY Gemini |
| `build.gradle` | Version Java si ≠ 17 |
