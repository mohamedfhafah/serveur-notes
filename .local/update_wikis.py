import requests

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

# --- 1. ARCHITECTURE ---
CONTENT_ARCHITECTURE = """
# 🏛️ Architecture

L'application suit une architecture **MVC (Modèle-Vue-Contrôleur)** strinctement découplée, inspirée du pattern "Application Controller".

```mermaid
graph LR
    User((Utilisateur))
    
    subgraph View Layer
        Browser[Navigateur]
        WebView[<<Interface>> WebView]
        RouteHandler[<<Interface>> RouteHandler]
    end
    
    subgraph Controller Layer
        AppController((<<Interface>> AppController))
    end
    
    subgraph Model Layer
        Service[Service]
        Model[Modèle Domaine]
    end
    
    subgraph Persistence Layer
        DAO[DAO]
        DB[(Base de données)]
    end

    User --> Browser
    Browser -- HTPP Request --> WebView
    WebView --> RouteHandler : délègue route
    RouteHandler --> AppController : appelle métier
    AppController --> Service : délègue
    Service --> Model : manipule
    Service --> DAO : persiste
    DAO --> DB
    
    RouteHandler -- HTPP Response (HTML) --> Browser
```

## Description des couches

### View Layer (Présentation)
- **WebView** : Interface abstraite du serveur web. Implémentée par `ConcreteWebView` (Javalin + JTE).
- **RouteHandlers** : Composants modulaires (`StudentRouteHandler`, `CourseRouteHandler`) qui gèrent les requêtes HTTP et décident quelle vue afficher. Ils ne contiennent **aucune logique métier**.

### Controller Layer (Médiation)
- **AppController** : Interface unique définissant les cas d'utilisation de l'application.
- **ConcreteAppController** : Implémentation qui fait le lien entre la Vue et les Services.

### Service Layer (Logique métier)
- Contient la logique métier, les calculs de notes, etc.
- Utilise les Convertors (DTO ↔ Model).

### Persistence Layer (Données)
- **DAO** : Interface d'accès aux données.
- **InMemoryDAO** : Stockage volatile (pour l'instant).

## Packages

| Package | Responsabilité |
|---------|----------------|
| `view` | Interfaces WebView, RouteHandlers |
| `controller` | Interface AppController et son implémentation |
| `service` | Logique métier |
| `storage` | DAO, accès données |
| `model` | Entités domaine |
| `data` | DTOs, Convertors |
""".strip()

# --- 2. API ROUTES ---
CONTENT_API_ROUTES = """
# 🌐 API Routes

## Vue d'ensemble

| Méthode | Route | Description | RouteHandler |
|---------|-------|-------------|--------------|
| GET | `/` | Page d'accueil | HomeRouteHandler |
| POST | `/student/find` | Rechercher des étudiants | StudentRouteHandler |
| GET | `/student/show` | Afficher les notes d'un étudiant | StudentRouteHandler |
| POST | `/course/find` | Rechercher des cours | CourseRouteHandler |
| GET | `/course/show` | Afficher détails d'un cours | CourseRouteHandler |

---

## Détail des routes

### `GET /`

**Description** : Page d'accueil avec liens vers recherche

**Réponse** : HTML générique

---

### `POST /student/find`

**Description** : Recherche des étudiants par nom et prénom

**Paramètres (form-data)** :
| Param | Type | Description |
|-------|------|-------------|
| `name` | String | Nom de l'étudiant (partiel) |
| `surname` | String | Prénom de l'étudiant (partiel) |

**Réponse** : Page HTML `liststudents.jte`

---

### `GET /student/show`

**Description** : Affiche les notes calculées d'un étudiant

**Paramètres (query)** :
| Param | Type | Description |
|-------|------|-------------|
| `id` | Integer | ID de l'étudiant |

**Réponse** : Page HTML `grades.jte`

---

### `POST /course/find` & `GET /course/show`

*Similaire aux étudiants, géré par `CourseRouteHandler`.*
""".strip()

# --- 3. CLASS DIAGRAM ---
CONTENT_CLASS_DIAGRAM = """
# 📊 Diagramme de Classes

## Diagramme Principal (MVC Refactoré)

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }

    class WebView {
        <<interface>>
        +start(port)
        +registerRouteHandler(RouteHandler)
        +setController(AppController)
    }

    class ConcreteWebView {
        -Javalin app
        -AppController controller
    }

    class RouteHandler {
        <<interface>>
        +registerRoutes(Javalin, AppController)
    }

    class AppController {
        <<interface>>
        +getAllStudents()
        +getStudentGrades()
        +...()
    }

    class ConcreteAppController {
        -StudentService studentService
        -CourseService courseService
    }

    WebView <|.. ConcreteWebView
    WebView --> RouteHandler
    RouteHandler <|.. StudentRouteHandler
    RouteHandler <|.. CourseRouteHandler
    
    ConcreteWebView --> AppController
    RouteHandler ..> AppController : uses
    
    AppController <|.. ConcreteAppController
    ConcreteAppController --> StudentService
    ConcreteAppController --> CourseService

    Main --> ConcreteWebView
    Main --> ConcreteAppController
```
(Les diagrammes Modèle, DAO et DTO restent inchangés)
""".strip()

# --- 4. SEQUENCE DIAGRAMS ---
CONTENT_SEQUENCE = """
# 🔄 Diagrammes de Séquence (Refactorés)

## Recherche d'un étudiant

```mermaid
sequenceDiagram
    actor User
    participant Browser
    participant StudentRouteHandler
    participant AppController
    participant StudentService
    
    User->>Browser: Soumet formulaire
    Browser->>StudentRouteHandler: POST /student/find
    StudentRouteHandler->>AppController: findStudents(name, surname)
    AppController->>StudentService: findStudent(name, surname)
    StudentService-->>AppController: List<StudentDTO>
    AppController-->>StudentRouteHandler: List<StudentDTO>
    StudentRouteHandler-->>Browser: render("liststudents.jte")
```

## Flux de démarrage (Main)

```mermaid
sequenceDiagram
    participant Main
    participant ConcreteAppController
    participant ConcreteWebView
    
    Main->>Main: Init DAOs, Services
    Main->>ConcreteAppController: new(services)
    Main->>ConcreteWebView: new()
    Main->>ConcreteWebView: setController(appController)
    Main->>ConcreteWebView: registerRouteHandler(new StudentRouteHandler())
    Main->>ConcreteWebView: registerRouteHandler(...)
    Main->>ConcreteWebView: start(8080)
```
""".strip()


def update_wiki(slug, title, content):
    print(f"📝 Updating Wiki: {title} ({slug})...")
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/wikis/{slug}"
    data = {"title": title, "content": content}
    resp = requests.put(url, headers=HEADERS, json=data)
    if resp.status_code == 200:
        print(f"✅ {title} updated.")
    else:
        print(f"❌ Failed to update {title}: {resp.status_code} - {resp.text}")

if __name__ == "__main__":
    update_wiki("Architecture", "Architecture", CONTENT_ARCHITECTURE)
    update_wiki("API-Routes", "API Routes", CONTENT_API_ROUTES)
    update_wiki("Diagramme-de-Classes", "Diagramme de Classes", CONTENT_CLASS_DIAGRAM)
    update_wiki("Diagrammes-de-Sequence", "Diagrammes de Sequence", CONTENT_SEQUENCE)
