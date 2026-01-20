#!/usr/bin/env python3
"""Script to create GitLab Epics and Issues for TP2"""

import requests
import json
from datetime import datetime, timedelta

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
GROUP_ID = 25500
PROJECT_ID = 20139

# Dates
START_DATE = "2026-01-14"
END_DATE = "2026-01-21"

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

def create_epic(title, description, labels=None):
    """Create an epic at group level"""
    url = f"{GITLAB_URL}/groups/{GROUP_ID}/epics"
    data = {
        "title": title,
        "description": description,
        "start_date_fixed": START_DATE,
        "due_date_fixed": END_DATE,
    }
    if labels:
        data["labels"] = labels
    
    response = requests.post(url, headers=HEADERS, json=data)
    if response.status_code in [200, 201]:
        epic = response.json()
        print(f"✅ Epic créé: {title} (ID: {epic['id']})")
        return epic
    else:
        print(f"❌ Erreur Epic {title}: {response.status_code} - {response.text}")
        return None

def create_issue(title, description, labels, weight, due_date, epic_id=None):
    """Create an issue at project level"""
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/issues"
    data = {
        "title": title,
        "description": description,
        "labels": labels,
        "weight": weight,
        "due_date": due_date,
    }
    if epic_id:
        data["epic_id"] = epic_id
    
    response = requests.post(url, headers=HEADERS, json=data)
    if response.status_code in [200, 201]:
        issue = response.json()
        print(f"  ✅ Issue créée: {title} (IID: {issue['iid']}, Weight: {weight})")
        return issue
    else:
        print(f"  ❌ Erreur Issue {title}: {response.status_code} - {response.text}")
        return None

def main():
    print("="*60)
    print("📦 Création des Epics et Issues pour TP2")
    print("="*60)
    
    # =========================================================================
    # EPIC 1: Stockage Persistant avec JDBC
    # =========================================================================
    print("\n📦 EPIC 1: Stockage Persistant avec JDBC")
    epic1_desc = """## Objectif
Mettre en place le stockage et l'accès aux données via JDBC avec HyperSQL.

## Livrables
- Configuration via `configuration.properties`
- Classes DAO JDBC pour Student, Course, Teacher
- Factory pour basculer entre mémoire et JDBC

## Estimation totale: ~15h
"""
    epic1 = create_epic("Epic 1: Stockage Persistant avec JDBC", epic1_desc, "status::to do")
    epic1_id = epic1["id"] if epic1 else None
    
    # Issue 1.1
    issue_1_1_desc = """## Description
Mettre en place l'infrastructure nécessaire pour la connexion à la base de données HyperSQL.

## Tâches
- [ ] Créer `src/main/resources/configuration.properties` avec `db_url`, `db_username`, `db_password`, `dao_type`
- [ ] Ajouter dépendance HSQLDB dans `build.gradle.kts`
- [ ] Créer classe `ConfigurationManager` (pattern Singleton)
- [ ] Créer classe `ConnectionManager` pour gérer les connexions JDBC
- [ ] Créer scripts SQL d'initialisation des tables
- [ ] Écrire tests unitaires pour ConfigurationManager

## Fichiers à créer/modifier
- `src/main/resources/configuration.properties`
- `build.gradle.kts`
- `src/main/java/.../storage/ConfigurationManager.java`
- `src/main/java/.../storage/ConnectionManager.java`

## Critères d'acceptation
- [ ] Le fichier properties est chargé correctement
- [ ] La connexion à HSQLDB fonctionne
- [ ] Les tables sont créées au démarrage
"""
    create_issue("Configuration et Infrastructure Base de Données", issue_1_1_desc, "status::to do", 3, "2026-01-16", epic1_id)
    
    # Issue 1.2
    issue_1_2_desc = """## Description
Créer la classe `JDBCStudentDAO` implémentant `DAO<Integer, StudentDTO>`.

## Tâches
- [ ] Créer la classe `JDBCStudentDAO`
- [ ] Implémenter `findById(Integer id)` avec PreparedStatement
- [ ] Implémenter `findAll()`
- [ ] Implémenter `create(StudentDTO entity)`
- [ ] Implémenter `update(StudentDTO entity)`
- [ ] Implémenter `delete(Integer id)`
- [ ] Écrire tests unitaires complets

## Requêtes SQL
```sql
SELECT * FROM students WHERE id = ?
SELECT * FROM students
INSERT INTO students (id, first_name, last_name, email) VALUES (?, ?, ?, ?)
UPDATE students SET first_name = ?, last_name = ?, email = ? WHERE id = ?
DELETE FROM students WHERE id = ?
```

## Dépendances
- Issue #1 (Configuration BD)

## Critères d'acceptation
- [ ] Toutes les méthodes CRUD fonctionnent
- [ ] PreparedStatement utilisés (sécurité SQL injection)
- [ ] try-with-resources pour la gestion des ressources
- [ ] Tests unitaires passent
"""
    create_issue("Implémentation JDBCStudentDAO", issue_1_2_desc, "status::to do", 4, "2026-01-17", epic1_id)
    
    # Issue 1.3
    issue_1_3_desc = """## Description
Créer la classe `JDBCCourseDAO` implémentant `DAO<Integer, CourseDTO>`.

## Tâches
- [ ] Créer la classe `JDBCCourseDAO`
- [ ] Implémenter toutes les méthodes CRUD
- [ ] Écrire tests unitaires

## Requêtes SQL
```sql
SELECT * FROM courses WHERE id = ?
SELECT * FROM courses
INSERT INTO courses (id, name, code, credits) VALUES (?, ?, ?, ?)
UPDATE courses SET name = ?, code = ?, credits = ? WHERE id = ?
DELETE FROM courses WHERE id = ?
```

## Dépendances
- Issue #1 (Configuration BD)

## Critères d'acceptation
- [ ] Toutes les méthodes CRUD fonctionnent
- [ ] Tests unitaires passent
"""
    create_issue("Implémentation JDBCCourseDAO", issue_1_3_desc, "status::to do", 3, "2026-01-17", epic1_id)
    
    # Issue 1.4
    issue_1_4_desc = """## Description
Créer la classe `JDBCTeacherDAO` implémentant `DAO<Integer, TeacherDTO>`.

## Tâches
- [ ] Créer la classe `JDBCTeacherDAO`
- [ ] Implémenter toutes les méthodes CRUD
- [ ] Écrire tests unitaires

## Requêtes SQL
```sql
SELECT * FROM teachers WHERE id = ?
SELECT * FROM teachers
INSERT INTO teachers (id, first_name, last_name, department) VALUES (?, ?, ?, ?)
UPDATE teachers SET first_name = ?, last_name = ?, department = ? WHERE id = ?
DELETE FROM teachers WHERE id = ?
```

## Dépendances
- Issue #1 (Configuration BD)

## Critères d'acceptation
- [ ] Toutes les méthodes CRUD fonctionnent
- [ ] Tests unitaires passent
"""
    create_issue("Implémentation JDBCTeacherDAO", issue_1_4_desc, "status::to do", 3, "2026-01-17", epic1_id)
    
    # Issue 1.5
    issue_1_5_desc = """## Description
Créer une factory pour instancier les DAOs selon la configuration, et intégrer dans l'application.

## Tâches
- [ ] Créer `DAOFactory` avec méthodes `getStudentDAO()`, `getCourseDAO()`, `getTeacherDAO()`
- [ ] Modifier les Services pour utiliser DAOFactory

## Code de référence
```java
public class DAOFactory {
    public static DAO<Integer, StudentDTO> getStudentDAO() {
        String daoType = ConfigurationManager.getInstance().getDaoType();
        if ("jdbc".equals(daoType)) {
            return new JDBCStudentDAO();
        }
        return new InMemoryStudentDAO();
    }
    // ...
}
```

## Dépendances
- Issues #2, #3, #4 (DAOs JDBC)

## Critères d'acceptation
- [ ] L'application peut basculer entre mode mémoire et JDBC via config
- [ ] Tests d'intégration passent
"""
    create_issue("Factory DAO et Intégration", issue_1_5_desc, "status::to do", 2, "2026-01-18", epic1_id)
    
    # =========================================================================
    # EPIC 2: Refactorisation MVC
    # =========================================================================
    print("\n📦 EPIC 2: Refactorisation MVC (Vue/Contrôleur)")
    epic2_desc = """## Objectif
Séparer clairement les responsabilités entre la vue (Javalin/JTE) et le contrôleur (logique métier).

## Livrables
- Interface `AppController` + `ConcreteAppController`
- Interface `WebView` + `ConcreteWebView`
- Route Handlers séparés par entité
- Refactorisation du Main

## Estimation totale: ~12h
"""
    epic2 = create_epic("Epic 2: Refactorisation MVC (Vue/Contrôleur)", epic2_desc, "status::to do")
    epic2_id = epic2["id"] if epic2 else None
    
    # Issue 2.1
    issue_2_1_desc = """## Description
Définir l'interface `AppController` qui spécifie toutes les méthodes métier.

## Tâches
- [ ] Créer l'interface `AppController` avec toutes les signatures

## Code de référence
```java
public interface AppController {
    // STUDENTS
    List<StudentDTO> getAllStudents();
    Optional<StudentDTO> getStudentById(int id);
    StudentDTO addStudent(StudentDTO student);
    StudentDTO updateStudent(StudentDTO student);
    void deleteStudent(int id);
    
    // COURSES
    List<CourseDTO> getAllCourses();
    Optional<CourseDTO> getCourseById(int id);
    CourseDTO addCourse(CourseDTO course);
    CourseDTO updateCourse(CourseDTO course);
    void deleteCourse(int id);
    
    // TEACHERS
    List<TeacherDTO> getAllTeachers();
    Optional<TeacherDTO> getTeacherById(int id);
    TeacherDTO addTeacher(TeacherDTO teacher);
    TeacherDTO updateTeacher(TeacherDTO teacher);
    void deleteTeacher(int id);
}
```

## Critères d'acceptation
- [ ] Interface compile sans dépendances Javalin/JTE
"""
    create_issue("Création Interface AppController", issue_2_1_desc, "status::to do", 1, "2026-01-16", epic2_id)
    
    # Issue 2.2
    issue_2_2_desc = """## Description
Créer `ConcreteAppController` implémentant `AppController` en déléguant aux Services.

## Tâches
- [ ] Créer la classe `ConcreteAppController`
- [ ] Implémenter les méthodes Students (délégation à StudentService)
- [ ] Implémenter les méthodes Courses (délégation à CourseService)
- [ ] Implémenter les méthodes Teachers
- [ ] Créer classe `EntityNotFoundException` pour exceptions métier
- [ ] Écrire tests unitaires avec Mockito

## Code de référence
```java
public class ConcreteAppController implements AppController {
    private final StudentService studentService;
    private final CourseService courseService;
    
    public ConcreteAppController(StudentService studentService, CourseService courseService) {
        this.studentService = studentService;
        this.courseService = courseService;
    }
    
    @Override
    public List<StudentDTO> getAllStudents() {
        return studentService.getAllStudents();
    }
    // ...
}
```

## Dépendances
- Issue #6 (Interface AppController)

## Critères d'acceptation
- [ ] Aucune dépendance vers Javalin/JTE
- [ ] Tests unitaires passent
"""
    create_issue("Implémentation ConcreteAppController", issue_2_2_desc, "status::to do", 3, "2026-01-18", epic2_id)
    
    # Issue 2.3
    issue_2_3_desc = """## Description
Définir les interfaces `WebView` et `RouteHandler` pour découpler la vue.

## Tâches
- [ ] Créer l'interface `WebView` avec `registerController()`, `start()`, `stop()`, `registerRouteHandler()`
- [ ] Créer l'interface `RouteHandler` avec `registerRoutes()`

## Code de référence
```java
public interface WebView {
    void registerController(AppController controller);
    void start();
    void stop();
    void registerRouteHandler(RouteHandler handler);
}

public interface RouteHandler {
    void registerRoutes(Javalin app, AppController controller);
}
```

## Critères d'acceptation
- [ ] Interfaces compilent correctement
"""
    create_issue("Création Interfaces WebView et RouteHandler", issue_2_3_desc, "status::to do", 1, "2026-01-16", epic2_id)
    
    # Issue 2.4
    issue_2_4_desc = """## Description
Créer `ConcreteWebView` qui gère Javalin et coordonne les handlers.

## Tâches
- [ ] Créer la classe `ConcreteWebView` implémentant `WebView`
- [ ] Configurer le moteur de templates JTE
- [ ] Implémenter le mécanisme d'enregistrement des handlers

## Code de référence
```java
public class ConcreteWebView implements WebView {
    private Javalin app;
    private AppController controller;
    private List<RouteHandler> routeHandlers = new ArrayList<>();
    private final int port;
    
    @Override
    public void start() {
        app = Javalin.create(config -> {
            config.fileRenderer(new JavalinJte());
        });
        for (RouteHandler handler : routeHandlers) {
            handler.registerRoutes(app, controller);
        }
        app.start(port);
    }
}
```

## Dépendances
- Issue #7 (ConcreteAppController)
- Issue #8 (Interfaces WebView)

## Critères d'acceptation
- [ ] Le serveur Javalin démarre correctement
- [ ] Les routes sont fonctionnelles
"""
    create_issue("Implémentation ConcreteWebView", issue_2_4_desc, "status::to do", 3, "2026-01-19", epic2_id)
    
    # Issue 2.5
    issue_2_5_desc = """## Description
Créer les handlers de routes pour chaque entité.

## Tâches
- [ ] Créer `StudentRouteHandler` (GET/POST /students, /students/{id})
- [ ] Créer `CourseRouteHandler` (GET/POST /courses, /courses/{id})
- [ ] Créer `TeacherRouteHandler` (GET/POST /teachers, /teachers/{id})
- [ ] Créer `HomeRouteHandler` (GET /)

## Routes à implémenter par handler
- `GET /entity` - Liste
- `GET /entity/{id}` - Détail
- `POST /entity` - Création
- `POST /entity/{id}/delete` - Suppression

## Dépendances
- Issue #9 (ConcreteWebView)

## Critères d'acceptation
- [ ] Chaque entité a son propre handler
- [ ] Les handlers utilisent AppController pour les opérations
"""
    create_issue("Implémentation des Route Handlers", issue_2_5_desc, "status::to do", 4, "2026-01-20", epic2_id)
    
    # Issue 2.6
    issue_2_6_desc = """## Description
Modifier la classe principale pour assembler tous les composants.

## Tâches
- [ ] Modifier `Main.java` pour instancier et connecter DAOs, Services, Controller, View
- [ ] Écrire tests d'intégration

## Code de référence
```java
public class Main {
    public static void main(String[] args) {
        ConnectionManager.initializeDatabase();
        
        StudentService studentService = new StudentService(DAOFactory.getStudentDAO());
        CourseService courseService = new CourseService(DAOFactory.getCourseDAO());
        
        AppController controller = new ConcreteAppController(studentService, courseService);
        
        WebView view = new ConcreteWebView(7000);
        view.registerController(controller);
        view.registerRouteHandler(new HomeRouteHandler());
        view.registerRouteHandler(new StudentRouteHandler());
        view.registerRouteHandler(new CourseRouteHandler());
        view.registerRouteHandler(new TeacherRouteHandler());
        
        view.start();
    }
}
```

## Dépendances
- Issue #10 (Route Handlers)

## Critères d'acceptation
- [ ] L'application démarre correctement
- [ ] Toutes les fonctionnalités existantes fonctionnent
"""
    create_issue("Refactorisation du Point d'Entrée (Main)", issue_2_6_desc, "status::to do", 2, "2026-01-21", epic2_id)
    
    print("\n" + "="*60)
    print("✅ Création terminée !")
    print("="*60)

if __name__ == "__main__":
    main()
