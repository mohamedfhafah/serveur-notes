#!/usr/bin/env python3
"""Script to create GitLab Wiki pages for TP1 documentation"""

import requests
import urllib.parse

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

def create_wiki_page(title, content):
    """Create a wiki page"""
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/wikis"
    data = {
        "title": title,
        "content": content,
        "format": "markdown"
    }
    
    response = requests.post(url, headers=HEADERS, json=data)
    if response.status_code in [200, 201]:
        print(f"✅ Wiki page créée: {title}")
        return True
    else:
        print(f"❌ Erreur {title}: {response.status_code} - {response.text}")
        return False

def main():
    print("="*60)
    print("📚 Création des pages Wiki pour TP1")
    print("="*60)
    
    # =========================================================================
    # PAGE: Home
    # =========================================================================
    home_content = """# 📚 Serveur de Gestion des Notes

Bienvenue sur le Wiki du projet **Serveur Notes** - Application web de gestion des notes étudiantes.

## 🎯 Objectif du Projet

Développer un serveur web permettant de :
- Gérer les étudiants, cours et enseignants
- Saisir et calculer les notes
- Appliquer des formules de calcul personnalisées

## 👥 Équipe

| Membre | Rôle |
|--------|------|
| KANDJI Mouhamadou Falilou | Owner/Lead |
| BICHARA Moctar Cherif Ambadi | Développeur |
| BELATRECHE Samy | Développeur |
| DEME Ndiogou | Développeur |
| FHAFAH Mohamed | Développeur |

**Encadrants** : Arnaud LABOUREL, François Xavier DUPE

## 📖 Navigation

| Page | Description |
|------|-------------|
| [Installation](Installation) | Comment installer et lancer le projet |
| [Architecture](Architecture) | Structure du code et diagrammes |
| [Diagramme de Classes](Diagramme-de-Classes) | UML des classes principales |
| [Diagrammes de Séquence](Diagrammes-de-Sequence) | Flux des requêtes |
| [API Routes](API-Routes) | Liste des endpoints HTTP |
| [Guide de Contribution](Guide-de-Contribution) | Workflow Git et conventions |
| [Changelog TP1](Changelog-TP1) | Historique des modifications |

## 🛠️ Technologies

- **Backend** : Java 21, Javalin 6.7
- **Templates** : JTE 3.2
- **Build** : Gradle
- **Tests** : JUnit 5, Mockito, Jacoco
- **Parsing** : ANTLR 4
"""
    create_wiki_page("home", home_content)
    
    # =========================================================================
    # PAGE: Installation
    # =========================================================================
    installation_content = """# 🛠️ Installation

## Prérequis

- **Java 21** ou supérieur
- **Gradle** (wrapper inclus)
- **Git**

## Clonage du projet

```bash
git clone https://etulab.univ-amu.fr/equipe_11/serveur-notes-template.git
cd serveur-notes-template
```

## Build du projet

```bash
./gradlew build
```

## Lancement du serveur

```bash
./gradlew run
```

Le serveur démarre sur **http://localhost:7000**

## Exécuter les tests

```bash
./gradlew test
```

Les rapports de tests sont générés dans `build/reports/tests/test/index.html`

## Rapport de couverture (Jacoco)

```bash
./gradlew test jacocoTestReport
```

Rapport disponible dans `build/jacocoHtml/index.html`

## Structure du projet

```
serveur-notes-template/
├── src/
│   ├── main/
│   │   ├── java/fr/univ_amu/.../gla/
│   │   │   ├── Main.java
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── storage/
│   │   │   ├── model/
│   │   │   ├── data/
│   │   │   └── technical/
│   │   └── resources/templates/
│   └── test/
├── build.gradle.kts
└── README.md
```
"""
    create_wiki_page("Installation", installation_content)
    
    # =========================================================================
    # PAGE: Architecture
    # =========================================================================
    architecture_content = """# 🏗️ Architecture

## Vue d'ensemble

Le projet suit une architecture **MVC (Model-View-Controller)** avec une couche **Service** et **DAO** pour la persistance.

```
┌─────────────────────────────────────────────────────────────┐
│                        PRESENTATION                          │
│  ┌─────────────────┐  ┌─────────────────┐                   │
│  │ StudentController│  │ CourseController │    (Javalin)    │
│  └────────┬────────┘  └────────┬────────┘                   │
└───────────┼─────────────────────┼───────────────────────────┘
            │                     │
            ▼                     ▼
┌─────────────────────────────────────────────────────────────┐
│                          SERVICE                             │
│  ┌─────────────────┐  ┌─────────────────┐                   │
│  │ StudentService  │  │  CourseService  │                   │
│  └────────┬────────┘  └────────┬────────┘                   │
└───────────┼─────────────────────┼───────────────────────────┘
            │                     │
            ▼                     ▼
┌─────────────────────────────────────────────────────────────┐
│                        PERSISTENCE                           │
│  ┌─────────────────────────────────────────┐                │
│  │           InMemoryDAO<K, F, T>          │   (DAO Layer)  │
│  └────────────────────┬────────────────────┘                │
└───────────────────────┼─────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│                          MODEL                               │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐                   │
│  │ Student  │  │  Course  │  │ Teacher  │                   │
│  └──────────┘  └──────────┘  └──────────┘                   │
└─────────────────────────────────────────────────────────────┘
```

## Description des couches

### Controller (Présentation)
- Gère les routes HTTP (Javalin)
- Reçoit les requêtes, appelle les Services
- Rend les templates JTE

### Service (Logique métier)
- Contient la logique métier
- Coordonne les opérations sur le modèle
- Utilise les Convertors (DTO ↔ Model)

### DAO (Persistance)
- Interface `DAO<K, T>` : CRUD générique
- `InMemoryDAO` : Implémentation en mémoire
- *TP2* : `JDBCxxxDAO` pour HSQLDB

### Model (Domaine)
- Entités métier : `Student`, `Course`, `Teacher`
- Logique de calcul des notes
- Gestion des formules (ANTLR)

### Data (DTOs & Convertors)
- DTOs : Records Java pour le transfert de données
- Convertors : Mapping DTO ↔ Entity

## Packages

| Package | Responsabilité |
|---------|----------------|
| `controller` | Routes HTTP, Controllers |
| `service` | Logique métier |
| `storage` | DAO, accès données |
| `model` | Entités domaine |
| `data` | DTOs, Convertors |
| `config` | Configuration Javalin |
| `technical` | Parsing ANTLR |
"""
    create_wiki_page("Architecture", architecture_content)
    
    # =========================================================================
    # PAGE: Diagramme de Classes
    # =========================================================================
    class_diagram_content = """# 📊 Diagramme de Classes

## Diagramme Principal (MVC)

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    
    class StudentController {
        -Javalin app
        -StudentService service
        +StudentController(Javalin, StudentService)
        -routes()
    }
    
    class CourseController {
        -Javalin app
        -CourseService service
        +CourseController(Javalin, CourseService)
        -routes()
    }
    
    class StudentService {
        -InMemoryDAO studentDAO
        -List~Course~ courses
        -List~Teacher~ teachers
        -StudentConvertor convertor
        +findStudent(String, String) List~StudentDTO~
        +getStudentById(int) Optional~StudentDTO~
        +getStudentGradeDTO(StudentDTO) GradeDTO
    }
    
    class CourseService {
        -InMemoryDAO courseDAO
        -List~Teacher~ teachers
        -CourseConvertor convertor
        +findAllCourses() List~CourseDTO~
        +getCourseById(int) Optional~CourseDTO~
        +findCourseByName(String) List~CourseDTO~
    }
    
    StudentController --> StudentService
    CourseController --> CourseService
    Main --> StudentController
    Main --> CourseController
```

## Diagramme du Modèle

```mermaid
classDiagram
    class Student {
        -int id
        -String name
        -String surname
        -List~Course~ courses
        -Map~Course, Map~ marks
        +computeGrades() Map~Course, Double~
        +addMark(Course, String, Double)
        +getId() int
        +getName() String
        +getSurname() String
    }
    
    class Course {
        -int id
        -String name
        -String description
        -int credits
        -String formula
        -Teacher supervisor
        +getId() int
        +getName() String
        +getFormula() String
        +getSupervisor() Teacher
    }
    
    class Teacher {
        -int id
        -String name
        -String surname
        +getId() int
        +getName() String
        +getSurname() String
    }
    
    Student "1" --> "*" Course : suit
    Course "1" --> "1" Teacher : superviseur
    Student "1" --> "*" Course : notes
```

## Diagramme DAO (Persistance)

```mermaid
classDiagram
    class DAO~K, T~ {
        <<interface>>
        +get(K key) Optional~T~
        +getAll() List~T~
        +create(T element) K
        +update(T element)
        +delete(T element)
    }
    
    class InMemoryDAO~K, F, T~ {
        -Map~K, T~ store
        -IdentifierFactory~K~ factory
        +get(K key) Optional~T~
        +getAll() List~T~
        +create(T element) K
        +update(T element)
        +delete(T element)
    }
    
    class IdentifierFactory~K~ {
        <<interface>>
        +generateNewIdentifier() K
    }
    
    class IntegerFactory {
        -int lastId
        +generateNewIdentifier() Integer
    }
    
    DAO <|.. InMemoryDAO
    InMemoryDAO --> IdentifierFactory
    IdentifierFactory <|.. IntegerFactory
```

## Diagramme DTOs et Convertors

```mermaid
classDiagram
    class StudentDTO {
        <<record>>
        +int id
        +String name
        +String surname
        +Map marks
    }
    
    class CourseDTO {
        <<record>>
        +int id
        +String name
        +String description
        +int credits
        +int supervisorId
    }
    
    class TeacherDTO {
        <<record>>
        +int id
        +String name
        +String surname
    }
    
    class Convertor~D, E~ {
        <<interface>>
        +toDTO(E entity) D
        +fromDTO(D dto) E
    }
    
    class StudentConvertor {
        +toDTO(Student) StudentDTO
        +fromDTO(StudentDTO) Student
    }
    
    class CourseConvertor {
        +toDTO(Course) CourseDTO
        +fromDTO(CourseDTO) Course
    }
    
    Convertor <|.. StudentConvertor
    Convertor <|.. CourseConvertor
    StudentConvertor --> StudentDTO
    CourseConvertor --> CourseDTO
```
"""
    create_wiki_page("Diagramme-de-Classes", class_diagram_content)
    
    # =========================================================================
    # PAGE: Diagrammes de Séquence
    # =========================================================================
    sequence_diagram_content = """# 🔄 Diagrammes de Séquence

## Recherche d'un étudiant

```mermaid
sequenceDiagram
    actor User
    participant Browser
    participant StudentController
    participant StudentService
    participant InMemoryDAO
    participant JTE as Template Engine
    
    User->>Browser: Soumet formulaire recherche
    Browser->>StudentController: POST /student/find (name, surname)
    StudentController->>StudentService: findStudent(name, surname)
    StudentService->>InMemoryDAO: getAll()
    InMemoryDAO-->>StudentService: List<StudentDTO>
    StudentService->>StudentService: filter by name/surname
    StudentService-->>StudentController: List<StudentDTO> filtrée
    StudentController->>JTE: render("liststudents.jte", params)
    JTE-->>StudentController: HTML
    StudentController-->>Browser: Response HTML
    Browser-->>User: Affiche liste étudiants
```

## Affichage des notes d'un étudiant

```mermaid
sequenceDiagram
    actor User
    participant Browser
    participant StudentController
    participant StudentService
    participant StudentConvertor
    participant GradeConvertor
    participant Student as Student Model
    
    User->>Browser: Clique sur étudiant
    Browser->>StudentController: GET /student/show?id=X
    StudentController->>StudentService: getStudentById(id)
    StudentService-->>StudentController: Optional<StudentDTO>
    StudentController->>StudentService: getStudentGradeDTO(studentDTO)
    StudentService->>StudentConvertor: fromDTO(studentDTO)
    StudentConvertor-->>StudentService: Student
    StudentService->>Student: computeGrades()
    Student-->>StudentService: Map<Course, Double>
    StudentService->>GradeConvertor: toDTO(grades)
    GradeConvertor-->>StudentService: GradeDTO
    StudentService-->>StudentController: GradeDTO
    StudentController->>Browser: render("grades.jte")
    Browser-->>User: Affiche notes
```

## Recherche d'un cours

```mermaid
sequenceDiagram
    actor User
    participant Browser
    participant CourseController
    participant CourseService
    participant InMemoryDAO
    
    User->>Browser: Soumet formulaire recherche cours
    Browser->>CourseController: POST /course/find (name)
    CourseController->>CourseService: findCourseByName(name)
    CourseService->>InMemoryDAO: getAll()
    InMemoryDAO-->>CourseService: List<CourseDTO>
    CourseService->>CourseService: filter by name
    CourseService-->>CourseController: List<CourseDTO>
    CourseController->>Browser: render("listcourses.jte")
    Browser-->>User: Affiche liste cours
```

## Saisie des notes (fillmarks)

```mermaid
sequenceDiagram
    actor User
    participant Browser
    participant CourseController
    participant CourseService
    participant InMemoryDAO
    
    User->>Browser: Sélectionne un cours
    Browser->>CourseController: GET /course/show?id=X
    CourseController->>CourseService: getCourseById(id)
    CourseService->>InMemoryDAO: get(id)
    InMemoryDAO-->>CourseService: Optional<CourseDTO>
    CourseService-->>CourseController: CourseDTO
    CourseController->>Browser: render("fillmarks.jte", course)
    Browser-->>User: Formulaire de saisie notes
```

## Flux de démarrage de l'application

```mermaid
sequenceDiagram
    participant Main
    participant DataPopulator
    participant InMemoryDAO
    participant JavalinConfig
    participant Controllers
    participant Javalin
    
    Main->>InMemoryDAO: Créer teacherDAO, courseDAO, studentDAO
    Main->>DataPopulator: new DataPopulator(daos)
    DataPopulator->>InMemoryDAO: populate() - données initiales
    Main->>Main: Convertir DTOs vers Models
    Main->>Main: Créer Services avec DAOs
    Main->>JavalinConfig: getApp()
    JavalinConfig-->>Main: Javalin app configuré
    Main->>Controllers: new StudentController(app, service)
    Main->>Controllers: new CourseController(app, service)
    Controllers->>Javalin: Enregistrer routes
    Main->>Javalin: app.start()
    Javalin-->>Main: Serveur démarré sur port 7000
```
"""
    create_wiki_page("Diagrammes-de-Sequence", sequence_diagram_content)
    
    # =========================================================================
    # PAGE: API Routes
    # =========================================================================
    api_routes_content = """# 🌐 API Routes

## Vue d'ensemble

| Méthode | Route | Description | Controller |
|---------|-------|-------------|------------|
| POST | `/student/find` | Rechercher des étudiants | StudentController |
| GET | `/student/show` | Afficher les notes d'un étudiant | StudentController |
| POST | `/course/find` | Rechercher des cours | CourseController |
| GET | `/course/show` | Afficher détails d'un cours | CourseController |

---

## Détail des routes

### `POST /student/find`

**Description** : Recherche des étudiants par nom et prénom

**Paramètres (form-data)** :
| Param | Type | Description |
|-------|------|-------------|
| `name` | String | Nom de l'étudiant (partiel) |
| `surname` | String | Prénom de l'étudiant (partiel) |

**Réponse** : Page HTML `liststudents.jte` avec la liste des étudiants correspondants

---

### `GET /student/show`

**Description** : Affiche les notes calculées d'un étudiant

**Paramètres (query)** :
| Param | Type | Description |
|-------|------|-------------|
| `id` | Integer | ID de l'étudiant |

**Réponse** : Page HTML `grades.jte` avec les notes par cours

**Erreur** : `404 Not Found` si l'étudiant n'existe pas

---

### `POST /course/find`

**Description** : Recherche des cours par nom

**Paramètres (form-data)** :
| Param | Type | Description |
|-------|------|-------------|
| `name` | String | Nom du cours (partiel) |

**Réponse** : Page HTML `listcourses.jte` avec la liste des cours

---

### `GET /course/show`

**Description** : Affiche le formulaire de saisie des notes pour un cours

**Paramètres (query)** :
| Param | Type | Description |
|-------|------|-------------|
| `id` | Integer | ID du cours |

**Réponse** : Page HTML `fillmarks.jte` avec le formulaire

**Erreur** : `404 Not Found` si le cours n'existe pas

---

## Templates JTE

| Template | Description |
|----------|-------------|
| `liststudents.jte` | Liste des étudiants trouvés |
| `grades.jte` | Notes d'un étudiant |
| `listcourses.jte` | Liste des cours trouvés |
| `fillmarks.jte` | Formulaire saisie notes |
"""
    create_wiki_page("API-Routes", api_routes_content)
    
    # =========================================================================
    # PAGE: Guide de Contribution
    # =========================================================================
    contribution_content = """# 🤝 Guide de Contribution

## Workflow Git

### Branches

| Branche | Usage |
|---------|-------|
| `main` | Branche protégée, code stable |
| `feature/X-description` | Nouvelle fonctionnalité liée à l'issue #X |
| `fix/X-description` | Correction de bug liée à l'issue #X |

### Processus

1. **Créer une branche** depuis `main`
   ```bash
   git checkout main
   git pull origin main
   git checkout -b feature/X-description
   ```

2. **Développer** et commiter régulièrement

3. **Pousser** la branche
   ```bash
   git push origin feature/X-description
   ```

4. **Créer une Merge Request** sur GitLab
   - Assigner un reviewer
   - Lier à l'issue correspondante

5. **Code Review** et corrections

6. **Merge** après approbation

---

## Conventions de Commit

Format : `type(scope): description`

### Types

| Type | Description |
|------|-------------|
| `feat` | Nouvelle fonctionnalité |
| `fix` | Correction de bug |
| `refactor` | Refactorisation sans changement fonctionnel |
| `test` | Ajout/modification de tests |
| `docs` | Documentation |
| `chore` | Maintenance, configuration |

### Exemples

```
feat(controller): Add student search endpoint
fix(service): Handle null pointer in grade calculation
refactor(dao): Extract common CRUD operations
test(service): Add unit tests for StudentService
docs(readme): Update installation instructions
```

---

## Standards de Code

### Java

- **Java 21** avec les nouvelles fonctionnalités (records, pattern matching)
- **Nommage** : camelCase pour variables/méthodes, PascalCase pour classes
- **Javadoc** : Documenter les classes et méthodes publiques
- **Tests** : Couverture minimale de 70%

### Structure des packages

```
fr.univ_amu.fr.formation.m1info.gla/
├── controller/   ← Routes HTTP
├── service/      ← Logique métier
├── storage/      ← DAO, accès données
├── model/        ← Entités domaine
├── data/         ← DTOs
├── config/       ← Configuration
└── technical/    ← Utils techniques
```

---

## Revue de Code

### Checklist Reviewer

- [ ] Le code compile sans erreur
- [ ] Les tests passent (`./gradlew test`)
- [ ] Le code est lisible et bien documenté
- [ ] Pas de code mort ou commenté
- [ ] Les conventions de nommage sont respectées
- [ ] Pas de duplication de code
"""
    create_wiki_page("Guide-de-Contribution", contribution_content)
    
    # =========================================================================
    # PAGE: Changelog TP1
    # =========================================================================
    changelog_content = """# 📜 Changelog TP1

## Semaine 1 (7-14 janvier 2026)

### 🎯 Issues Complétées

#### Issue #2 : Refactorisation de la classe Controller
**Assigné** : Mouhamadou Falilou KANDJI  
**MR** : !2

- Création de `StudentController` et `CourseController`
- Création de `StudentService` et `CourseService`  
- Extraction de la configuration Javalin dans `JavalinConfig`
- Séparation des responsabilités Controller/Service/DAO

---

#### Issue #3 : Ajout de l'interface web pour la saisie des notes
**Assigné** : Bichara Moctar  
**MR** : !3

- Création du template `fillmarks.jte` pour la saisie des notes
- Intégration du formulaire de récupération des étudiants
- Finalisation de l'interface web

---

#### Issue #4 : Tests unitaires pour les Services et Controllers
**Assigné** : Mohamed FHAFAH  
**MR** : !4

- Tests unitaires pour `StudentService`
- Tests unitaires pour `CourseService`
- Tests unitaires pour `StudentController`
- Tests unitaires pour `CourseController`
- Utilisation de Mockito pour les mocks

---

#### Issue #5 : Ajout de Jacoco pour couverture de test
**Assigné** : Mouhamadou Falilou KANDJI  
**MR** : !5

- Configuration du plugin Jacoco dans `build.gradle.kts`
- Génération des rapports de couverture HTML

---

### 📊 Statistiques

| Métrique | Valeur |
|----------|--------|
| Commits | 26 |
| Merge Requests | 4 |
| Issues fermées | 4 |
| Contributeurs actifs | 3 |

### 🏗️ Architecture finale TP1

```
src/main/java/.../gla/
├── Main.java
├── config/
│   └── JavalinConfig.java
├── controller/
│   ├── StudentController.java
│   └── CourseController.java
├── service/
│   ├── StudentService.java
│   └── CourseService.java
├── storage/
│   ├── DAO.java
│   ├── InMemoryDAO.java
│   └── ...
├── model/
│   ├── Student.java
│   ├── Course.java
│   ├── Teacher.java
│   └── formulas/
└── data/
    ├── StudentDTO.java
    ├── CourseDTO.java
    ├── Convertors...
    └── ...
```

---

### 📌 Issue en cours

#### Issue #1 : Prise en compte de la formule pour le calcul des notes
**Status** : En cours  
Intégration du parser ANTLR pour les formules de calcul personnalisées.
"""
    create_wiki_page("Changelog-TP1", changelog_content)
    
    print("\n" + "="*60)
    print("✅ Toutes les pages Wiki ont été créées !")
    print("="*60)
    print("\n🔗 Accès au Wiki: https://etulab.univ-amu.fr/equipe_11/serveur-notes-template/-/wikis/home")

if __name__ == "__main__":
    main()
