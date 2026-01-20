import requests

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

# Corrected Architecture Content using unicode guillemets instead of < >
CONTENT_ARCHITECTURE = """
# 🏛️ Architecture

L'application suit une architecture **MVC (Modèle-Vue-Contrôleur)** strictement découplée, inspirée du pattern "Application Controller".

```mermaid
graph LR
    User((Utilisateur))
    
    subgraph "View Layer"
        Browser[Navigateur]
        WebView["«Interface» WebView"]
        RouteHandler["«Interface» RouteHandler"]
    end
    
    subgraph "Controller Layer"
        AppController(("«Interface» AppController"))
    end
    
    subgraph "Model Layer"
        Service[Service]
        Model[Modèle Domaine]
    end
    
    subgraph "Persistence Layer"
        DAO[DAO]
        DB[(Base de données)]
    end

    User --> Browser
    Browser -- "HTTP Request" --> WebView
    WebView --> RouteHandler : délègue route
    RouteHandler --> AppController : appelle métier
    AppController --> Service : délègue
    Service --> Model : manipule
    Service --> DAO : persiste
    DAO --> DB
    
    RouteHandler -- "HTTP Response (HTML)" --> Browser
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

def fix_wiki():
    print(f"📝 Retrying Fix for Wiki Syntax: Architecture...")
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/wikis/Architecture"
    data = {"title": "Architecture", "content": CONTENT_ARCHITECTURE}
    resp = requests.put(url, headers=HEADERS, json=data)
    if resp.status_code == 200:
        print(f"✅ Architecture updated successfully (Attempt 2).")
    else:
        print(f"❌ Failed to update Architecture: {resp.status_code} - {resp.text}")

if __name__ == "__main__":
    fix_wiki()
