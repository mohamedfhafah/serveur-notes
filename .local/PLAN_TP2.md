# 📋 Plan d'Implémentation TP2 - Gestion de Notes

> **Durée estimée** : 1 semaine  
> **Équipe** : 5 personnes  
> **Date de création** : 14 janvier 2026

---

## 🎯 Vue d'Ensemble

Le TP2 comporte **2 Epics majeurs** :

1. **Stockage Persistant avec JDBC** - Utilisation de HyperSQL pour la persistance des données
2. **Refactorisation MVC** - Séparation claire Vue/Contrôleur

---

# 📦 EPIC 1 : Stockage Persistant avec JDBC

> **Objectif** : Mettre en place l'accès aux données via JDBC avec HyperSQL

---

## 📌 Issue 1.1 : Configuration et Infrastructure Base de Données

**Description** :  
Mettre en place l'infrastructure nécessaire pour la connexion à la base de données HyperSQL, incluant la configuration via fichier properties et la gestion des connexions.

**Labels** : `backend`, `database`, `infrastructure`, `priority::critical`

**Critères d'acceptation** :
- [ ] Le fichier `configuration.properties` existe et contient les paramètres de connexion
- [ ] La connexion à la base de données fonctionne
- [ ] Les tables sont créées automatiquement au démarrage

### Tâches

#### Tâche 1.1.1 : Créer le fichier configuration.properties
**Fichier** : `src/main/resources/configuration.properties`

**Contenu à créer** :
```properties
# Database Configuration
db_url=jdbc:hsqldb:mem:mymemdb
db_username=SA
db_password=

# DAO Type: memory, memoryWithInit, jdbc
dao_type=memoryWithInit
```

**Estimation** : 15 min

---

#### Tâche 1.1.2 : Ajouter la dépendance HyperSQL
**Fichier** : `build.gradle.kts`

**Modification** :
```kotlin
dependencies {
    // Ajouter dans le bloc dependencies
    implementation("org.hsqldb:hsqldb:2.7.2")
}
```

**Estimation** : 10 min

---

#### Tâche 1.1.3 : Créer la classe ConfigurationManager
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/storage/ConfigurationManager.java`

**Responsabilités** :
- Charger le fichier `configuration.properties`
- Fournir les getters pour `db_url`, `db_username`, `db_password`, `dao_type`
- Pattern Singleton recommandé

**Méthodes à implémenter** :
```java
public class ConfigurationManager {
    private static ConfigurationManager instance;
    private Properties properties;
    
    private ConfigurationManager() { /* charger properties */ }
    
    public static ConfigurationManager getInstance() { }
    public String getDbUrl() { }
    public String getDbUsername() { }
    public String getDbPassword() { }
    public String getDaoType() { }
}
```

**Estimation** : 45 min

---

#### Tâche 1.1.4 : Créer la classe ConnectionManager
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/storage/ConnectionManager.java`

**Responsabilités** :
- Gérer la création et fermeture des connexions JDBC
- Utiliser `ConfigurationManager` pour les paramètres
- Implémenter `try-with-resources` pour la gestion des ressources

**Méthodes à implémenter** :
```java
public class ConnectionManager {
    public static Connection getConnection() throws SQLException { }
    public static void closeConnection(Connection conn) { }
    public static void initializeDatabase() { }
}
```

**Estimation** : 1h

---

#### Tâche 1.1.5 : Créer les scripts SQL d'initialisation
**Fichier** : `src/main/resources/sql/init_tables.sql` (ou dans une classe Java)

**Tables à créer** :
```sql
CREATE TABLE IF NOT EXISTS students (
    id INTEGER PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS courses (
    id INTEGER PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    code VARCHAR(50),
    credits INTEGER
);

CREATE TABLE IF NOT EXISTS teachers (
    id INTEGER PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    department VARCHAR(100)
);
```

**Estimation** : 30 min

---

#### Tâche 1.1.6 : Tests unitaires ConfigurationManager
**Fichier** : `src/test/java/fr/univ_amu/fr/formation/m1info/gla/storage/ConfigurationManagerTest.java`

**Tests à écrire** :
- Test chargement properties
- Test getters retournent les bonnes valeurs

**Estimation** : 30 min

---

## 📌 Issue 1.2 : Implémentation JDBCStudentDAO

**Description** :  
Créer la classe `JDBCStudentDAO` qui implémente l'interface `DAO<Integer, StudentDTO>` pour gérer la persistance des étudiants via JDBC.

**Labels** : `backend`, `database`, `dao`

**Dépendances** : Issue 1.1

**Critères d'acceptation** :
- [ ] Toutes les méthodes CRUD sont implémentées
- [ ] Les `PreparedStatement` sont utilisés (prévention injection SQL)
- [ ] Les ressources sont fermées correctement (try-with-resources)
- [ ] Tests unitaires passent

### Tâches

#### Tâche 1.2.1 : Créer la classe JDBCStudentDAO
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/storage/JDBCStudentDAO.java`

**Signature** :
```java
public class JDBCStudentDAO implements DAO<Integer, StudentDTO> {
    
    @Override
    public Optional<StudentDTO> findById(Integer id) { }
    
    @Override
    public List<StudentDTO> findAll() { }
    
    @Override
    public StudentDTO create(StudentDTO entity) { }
    
    @Override
    public StudentDTO update(StudentDTO entity) { }
    
    @Override
    public void delete(Integer id) { }
}
```

**Estimation** : 2h

---

#### Tâche 1.2.2 : Implémenter findById
**Requête SQL** : `SELECT * FROM students WHERE id = ?`

**Points d'attention** :
- Utiliser `PreparedStatement`
- Retourner `Optional.empty()` si non trouvé
- Mapper le `ResultSet` vers `StudentDTO`

**Estimation** : 30 min

---

#### Tâche 1.2.3 : Implémenter findAll
**Requête SQL** : `SELECT * FROM students`

**Points d'attention** :
- Itérer sur le `ResultSet`
- Créer une `List<StudentDTO>`

**Estimation** : 30 min

---

#### Tâche 1.2.4 : Implémenter create
**Requête SQL** : `INSERT INTO students (id, first_name, last_name, email) VALUES (?, ?, ?, ?)`

**Points d'attention** :
- Gérer l'auto-génération d'ID si applicable
- Retourner l'entité créée avec son ID

**Estimation** : 30 min

---

#### Tâche 1.2.5 : Implémenter update
**Requête SQL** : `UPDATE students SET first_name = ?, last_name = ?, email = ? WHERE id = ?`

**Points d'attention** :
- Vérifier que l'entité existe avant update
- Retourner l'entité mise à jour

**Estimation** : 30 min

---

#### Tâche 1.2.6 : Implémenter delete
**Requête SQL** : `DELETE FROM students WHERE id = ?`

**Points d'attention** :
- Gérer le cas où l'ID n'existe pas
- Gérer les contraintes de clé étrangère (SQLSTATE)

**Estimation** : 20 min

---

#### Tâche 1.2.7 : Tests unitaires JDBCStudentDAO
**Fichier** : `src/test/java/fr/univ_amu/fr/formation/m1info/gla/storage/JDBCStudentDAOTest.java`

**Tests à écrire** :
- `testCreateStudent()`
- `testFindById_Exists()`
- `testFindById_NotExists()`
- `testFindAll()`
- `testUpdateStudent()`
- `testDeleteStudent()`

**Configuration** : Utiliser HSQLDB en mode mémoire pour les tests

**Estimation** : 1h

---

## 📌 Issue 1.3 : Implémentation JDBCCourseDAO

**Description** :  
Créer la classe `JDBCCourseDAO` qui implémente l'interface `DAO<Integer, CourseDTO>` pour gérer la persistance des cours via JDBC.

**Labels** : `backend`, `database`, `dao`

**Dépendances** : Issue 1.1

**Critères d'acceptation** :
- [ ] Toutes les méthodes CRUD sont implémentées
- [ ] Tests unitaires passent

### Tâches

#### Tâche 1.3.1 : Créer la classe JDBCCourseDAO
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/storage/JDBCCourseDAO.java`

**Signature** :
```java
public class JDBCCourseDAO implements DAO<Integer, CourseDTO> {
    @Override
    public Optional<CourseDTO> findById(Integer id) { }
    
    @Override
    public List<CourseDTO> findAll() { }
    
    @Override
    public CourseDTO create(CourseDTO entity) { }
    
    @Override
    public CourseDTO update(CourseDTO entity) { }
    
    @Override
    public void delete(Integer id) { }
}
```

**Estimation** : 1h30

---

#### Tâche 1.3.2 : Implémenter toutes les méthodes CRUD
**Requêtes SQL** :
- `SELECT * FROM courses WHERE id = ?`
- `SELECT * FROM courses`
- `INSERT INTO courses (id, name, code, credits) VALUES (?, ?, ?, ?)`
- `UPDATE courses SET name = ?, code = ?, credits = ? WHERE id = ?`
- `DELETE FROM courses WHERE id = ?`

**Estimation** : 1h30

---

#### Tâche 1.3.3 : Tests unitaires JDBCCourseDAO
**Fichier** : `src/test/java/fr/univ_amu/fr/formation/m1info/gla/storage/JDBCCourseDAOTest.java`

**Tests à écrire** :
- Tests CRUD complets similaires à StudentDAO

**Estimation** : 1h

---

## 📌 Issue 1.4 : Implémentation JDBCTeacherDAO

**Description** :  
Créer la classe `JDBCTeacherDAO` qui implémente l'interface `DAO<Integer, TeacherDTO>` pour gérer la persistance des enseignants via JDBC.

**Labels** : `backend`, `database`, `dao`

**Dépendances** : Issue 1.1

**Critères d'acceptation** :
- [ ] Toutes les méthodes CRUD sont implémentées
- [ ] Tests unitaires passent

### Tâches

#### Tâche 1.4.1 : Créer la classe JDBCTeacherDAO
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/storage/JDBCTeacherDAO.java`

**Signature** :
```java
public class JDBCTeacherDAO implements DAO<Integer, TeacherDTO> {
    @Override
    public Optional<TeacherDTO> findById(Integer id) { }
    
    @Override
    public List<TeacherDTO> findAll() { }
    
    @Override
    public TeacherDTO create(TeacherDTO entity) { }
    
    @Override
    public TeacherDTO update(TeacherDTO entity) { }
    
    @Override
    public void delete(Integer id) { }
}
```

**Estimation** : 1h30

---

#### Tâche 1.4.2 : Implémenter toutes les méthodes CRUD
**Requêtes SQL** :
- `SELECT * FROM teachers WHERE id = ?`
- `SELECT * FROM teachers`
- `INSERT INTO teachers (id, first_name, last_name, department) VALUES (?, ?, ?, ?)`
- `UPDATE teachers SET first_name = ?, last_name = ?, department = ? WHERE id = ?`
- `DELETE FROM teachers WHERE id = ?`

**Estimation** : 1h30

---

#### Tâche 1.4.3 : Tests unitaires JDBCTeacherDAO
**Fichier** : `src/test/java/fr/univ_amu/fr/formation/m1info/gla/storage/JDBCTeacherDAOTest.java`

**Tests à écrire** :
- Tests CRUD complets

**Estimation** : 1h

---

## 📌 Issue 1.5 : Factory DAO et Intégration

**Description** :  
Créer une factory pour instancier les DAOs selon la configuration (mémoire ou JDBC), permettant de basculer facilement entre les deux modes.

**Labels** : `backend`, `database`, `pattern`

**Dépendances** : Issues 1.2, 1.3, 1.4

**Critères d'acceptation** :
- [ ] La factory retourne le bon type de DAO selon `dao_type`
- [ ] L'application fonctionne avec les deux modes

### Tâches

#### Tâche 1.5.1 : Créer DAOFactory
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/storage/DAOFactory.java`

**Implémentation** :
```java
public class DAOFactory {
    public static DAO<Integer, StudentDTO> getStudentDAO() {
        String daoType = ConfigurationManager.getInstance().getDaoType();
        if ("jdbc".equals(daoType)) {
            return new JDBCStudentDAO();
        }
        return new InMemoryStudentDAO(); // existant
    }
    
    public static DAO<Integer, CourseDTO> getCourseDAO() { /* ... */ }
    public static DAO<Integer, TeacherDTO> getTeacherDAO() { /* ... */ }
}
```

**Estimation** : 45 min

---

#### Tâche 1.5.2 : Modifier les Services pour utiliser DAOFactory
**Fichiers** : 
- `src/main/java/fr/univ_amu/fr/formation/m1info/gla/service/StudentService.java`
- `src/main/java/fr/univ_amu/fr/formation/m1info/gla/service/CourseService.java`

**Modification** : Utiliser `DAOFactory.getXxxDAO()` au lieu d'instancier directement

**Estimation** : 30 min

---

# 📦 EPIC 2 : Refactorisation MVC (Vue/Contrôleur)

> **Objectif** : Séparer clairement les responsabilités entre la vue (Javalin/JTE) et le contrôleur (logique métier)

---

## 📌 Issue 2.1 : Création Interface AppController

**Description** :  
Définir l'interface `AppController` qui spécifie toutes les méthodes nécessaires pour gérer les actions de l'application. Cette interface permet de découpler la vue du contrôleur.

**Labels** : `refactoring`, `architecture`, `priority::high`

**Critères d'acceptation** :
- [ ] L'interface contient toutes les méthodes métier
- [ ] Aucune dépendance vers Javalin ou JTE

### Tâches

#### Tâche 2.1.1 : Créer l'interface AppController
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/controller/AppController.java`

**Signature** :
```java
public interface AppController {
    
    // ========== STUDENTS ==========
    List<StudentDTO> getAllStudents();
    Optional<StudentDTO> getStudentById(int id);
    StudentDTO addStudent(StudentDTO student);
    StudentDTO updateStudent(StudentDTO student);
    void deleteStudent(int id);
    
    // ========== COURSES ==========
    List<CourseDTO> getAllCourses();
    Optional<CourseDTO> getCourseById(int id);
    CourseDTO addCourse(CourseDTO course);
    CourseDTO updateCourse(CourseDTO course);
    void deleteCourse(int id);
    
    // ========== TEACHERS ==========
    List<TeacherDTO> getAllTeachers();
    Optional<TeacherDTO> getTeacherById(int id);
    TeacherDTO addTeacher(TeacherDTO teacher);
    TeacherDTO updateTeacher(TeacherDTO teacher);
    void deleteTeacher(int id);
    
    // ========== RELATIONS (si applicable) ==========
    void enrollStudentInCourse(int studentId, int courseId);
    void assignTeacherToCourse(int teacherId, int courseId);
}
```

**Estimation** : 30 min

---

## 📌 Issue 2.2 : Implémentation ConcreteAppController

**Description** :  
Créer la classe `ConcreteAppController` qui implémente `AppController` en interagissant avec les DAOs via les Services.

**Labels** : `refactoring`, `architecture`

**Dépendances** : Issue 2.1

**Critères d'acceptation** :
- [ ] Implémente toutes les méthodes de `AppController`
- [ ] N'a aucune dépendance vers Javalin/JTE
- [ ] Utilise les Services existants
- [ ] Tests unitaires passent

### Tâches

#### Tâche 2.2.1 : Créer la classe ConcreteAppController
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/controller/ConcreteAppController.java`

**Structure** :
```java
public class ConcreteAppController implements AppController {
    
    private final StudentService studentService;
    private final CourseService courseService;
    // private final TeacherService teacherService;
    
    public ConcreteAppController(StudentService studentService, 
                                  CourseService courseService) {
        this.studentService = studentService;
        this.courseService = courseService;
    }
    
    @Override
    public List<StudentDTO> getAllStudents() {
        return studentService.getAllStudents();
    }
    
    // ... autres méthodes
}
```

**Estimation** : 1h30

---

#### Tâche 2.2.2 : Implémenter les méthodes Students
**Méthodes** :
- `getAllStudents()` → délègue à `studentService.getAllStudents()`
- `getStudentById(int id)` → délègue à `studentService.getStudentById(id)`
- `addStudent(StudentDTO)` → délègue à `studentService.addStudent(...)`
- `updateStudent(StudentDTO)` → délègue à `studentService.updateStudent(...)`
- `deleteStudent(int id)` → délègue à `studentService.deleteStudent(id)`

**Estimation** : 45 min

---

#### Tâche 2.2.3 : Implémenter les méthodes Courses
**Méthodes** : Similaire aux Students, délégation vers `courseService`

**Estimation** : 45 min

---

#### Tâche 2.2.4 : Implémenter les méthodes Teachers
**Méthodes** : Similaire aux Students

**Note** : Peut nécessiter la création d'un `TeacherService` si inexistant

**Estimation** : 45 min

---

#### Tâche 2.2.5 : Gestion des exceptions métier
**Créer** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/exception/EntityNotFoundException.java`

**Utilisation** : Dans le controller, convertir les exceptions SQL en exceptions métier

```java
public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
```

**Estimation** : 30 min

---

#### Tâche 2.2.6 : Tests unitaires ConcreteAppController
**Fichier** : `src/test/java/fr/univ_amu/fr/formation/m1info/gla/controller/ConcreteAppControllerTest.java`

**Approche** : Mock des Services avec Mockito

**Tests** :
- `testGetAllStudents()`
- `testAddStudent()`
- `testDeleteStudent_NotFound()`
- etc.

**Estimation** : 1h

---

## 📌 Issue 2.3 : Création Interface WebView

**Description** :  
Définir l'interface `WebView` qui spécifie le contrat pour la gestion des routes et de l'affichage. Permet de découpler le mécanisme de vue du reste de l'application.

**Labels** : `refactoring`, `architecture`, `view`

**Critères d'acceptation** :
- [ ] L'interface définit les méthodes d'enregistrement et démarrage
- [ ] Mécanisme d'enregistrement du contrôleur

### Tâches

#### Tâche 2.3.1 : Créer l'interface WebView
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/view/WebView.java`

**Signature** :
```java
public interface WebView {
    
    /**
     * Enregistre le contrôleur à utiliser pour les opérations métier
     */
    void registerController(AppController controller);
    
    /**
     * Démarre le serveur web
     */
    void start();
    
    /**
     * Arrête le serveur web
     */
    void stop();
    
    /**
     * Enregistre un handler de routes
     */
    void registerRouteHandler(RouteHandler handler);
}
```

**Estimation** : 20 min

---

#### Tâche 2.3.2 : Créer l'interface RouteHandler
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/view/RouteHandler.java`

**Signature** :
```java
public interface RouteHandler {
    
    /**
     * Configure les routes gérées par ce handler
     */
    void registerRoutes(Javalin app, AppController controller);
}
```

**Estimation** : 15 min

---

## 📌 Issue 2.4 : Implémentation ConcreteWebView

**Description** :  
Créer la classe `ConcreteWebView` qui implémente `WebView`, gère le serveur Javalin et coordonne les handlers de routes.

**Labels** : `refactoring`, `view`, `javalin`

**Dépendances** : Issues 2.2, 2.3

**Critères d'acceptation** :
- [ ] Le serveur Javalin démarre correctement
- [ ] Les routes sont fonctionnelles
- [ ] Utilise le contrôleur pour les opérations

### Tâches

#### Tâche 2.4.1 : Créer la classe ConcreteWebView
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/view/ConcreteWebView.java`

**Structure** :
```java
public class ConcreteWebView implements WebView {
    
    private Javalin app;
    private AppController controller;
    private List<RouteHandler> routeHandlers = new ArrayList<>();
    private final int port;
    
    public ConcreteWebView(int port) {
        this.port = port;
    }
    
    @Override
    public void registerController(AppController controller) {
        this.controller = controller;
    }
    
    @Override
    public void registerRouteHandler(RouteHandler handler) {
        this.routeHandlers.add(handler);
    }
    
    @Override
    public void start() {
        app = Javalin.create(config -> {
            // Configuration JTE, static files, etc.
        });
        
        // Enregistrer toutes les routes
        for (RouteHandler handler : routeHandlers) {
            handler.registerRoutes(app, controller);
        }
        
        app.start(port);
    }
    
    @Override
    public void stop() {
        if (app != null) {
            app.stop();
        }
    }
}
```

**Estimation** : 1h30

---

#### Tâche 2.4.2 : Configurer le moteur de templates JTE
**Dans** `ConcreteWebView.start()`

**Configuration** :
```java
app = Javalin.create(config -> {
    config.fileRenderer(new JavalinJte());
    config.staticFiles.add("/static");
});
```

**Estimation** : 30 min

---

## 📌 Issue 2.5 : Implémentation des Route Handlers

**Description** :  
Créer les handlers de routes spécifiques pour chaque entité (Student, Course, Teacher), permettant une meilleure organisation du code de routage.

**Labels** : `refactoring`, `view`, `routes`

**Dépendances** : Issue 2.4

**Critères d'acceptation** :
- [ ] Chaque entité a son propre handler
- [ ] Les routes existantes fonctionnent toujours
- [ ] Les handlers utilisent le contrôleur

### Tâches

#### Tâche 2.5.1 : Créer StudentRouteHandler
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/view/handlers/StudentRouteHandler.java`

**Implémentation** :
```java
public class StudentRouteHandler implements RouteHandler {
    
    @Override
    public void registerRoutes(Javalin app, AppController controller) {
        
        // GET /students - Liste tous les étudiants
        app.get("/students", ctx -> {
            List<StudentDTO> students = controller.getAllStudents();
            ctx.render("students/list.jte", Map.of("students", students));
        });
        
        // GET /students/{id} - Affiche un étudiant
        app.get("/students/{id}", ctx -> {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Optional<StudentDTO> student = controller.getStudentById(id);
            if (student.isPresent()) {
                ctx.render("students/detail.jte", Map.of("student", student.get()));
            } else {
                ctx.status(404);
            }
        });
        
        // POST /students - Crée un étudiant
        app.post("/students", ctx -> {
            // Extraire les données du formulaire
            StudentDTO student = new StudentDTO(...);
            controller.addStudent(student);
            ctx.redirect("/students");
        });
        
        // POST /students/{id}/delete - Supprime un étudiant
        app.post("/students/{id}/delete", ctx -> {
            int id = Integer.parseInt(ctx.pathParam("id"));
            controller.deleteStudent(id);
            ctx.redirect("/students");
        });
    }
}
```

**Estimation** : 1h

---

#### Tâche 2.5.2 : Créer CourseRouteHandler
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/view/handlers/CourseRouteHandler.java`

**Routes** :
- `GET /courses` - Liste des cours
- `GET /courses/{id}` - Détail d'un cours
- `POST /courses` - Création
- `POST /courses/{id}/delete` - Suppression

**Estimation** : 1h

---

#### Tâche 2.5.3 : Créer TeacherRouteHandler
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/view/handlers/TeacherRouteHandler.java`

**Routes** :
- `GET /teachers` - Liste des enseignants
- `GET /teachers/{id}` - Détail d'un enseignant
- `POST /teachers` - Création
- `POST /teachers/{id}/delete` - Suppression

**Estimation** : 1h

---

#### Tâche 2.5.4 : Créer HomeRouteHandler
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/view/handlers/HomeRouteHandler.java`

**Routes** :
- `GET /` - Page d'accueil

**Estimation** : 30 min

---

## 📌 Issue 2.6 : Refactorisation du Point d'Entrée (Main)

**Description** :  
Modifier la classe principale pour instancier et connecter tous les composants (DAOs, Services, Controller, View).

**Labels** : `refactoring`, `integration`

**Dépendances** : Issues 2.4, 2.5

**Critères d'acceptation** :
- [ ] L'application démarre correctement
- [ ] Toutes les fonctionnalités existantes fonctionnent

### Tâches

#### Tâche 2.6.1 : Modifier la classe Main
**Fichier** : `src/main/java/fr/univ_amu/fr/formation/m1info/gla/Main.java` (ou App.java)

**Nouveau code** :
```java
public class Main {
    public static void main(String[] args) {
        // 1. Initialiser les DAOs via Factory
        ConnectionManager.initializeDatabase();
        
        // 2. Créer les Services
        StudentService studentService = new StudentService(DAOFactory.getStudentDAO());
        CourseService courseService = new CourseService(DAOFactory.getCourseDAO());
        
        // 3. Créer le Controller
        AppController controller = new ConcreteAppController(studentService, courseService);
        
        // 4. Créer la View
        WebView view = new ConcreteWebView(7000);
        view.registerController(controller);
        
        // 5. Enregistrer les handlers
        view.registerRouteHandler(new HomeRouteHandler());
        view.registerRouteHandler(new StudentRouteHandler());
        view.registerRouteHandler(new CourseRouteHandler());
        view.registerRouteHandler(new TeacherRouteHandler());
        
        // 6. Démarrer
        view.start();
    }
}
```

**Estimation** : 45 min

---

#### Tâche 2.6.2 : Tests d'intégration
**Fichier** : `src/test/java/fr/univ_amu/fr/formation/m1info/gla/IntegrationTest.java`

**Tests** :
- Test démarrage application
- Test routes principales

**Estimation** : 1h

---

# 📊 Récapitulatif

## Estimation Totale par Epic

| Epic | Issues | Estimation |
|------|--------|------------|
| **Epic 1 : JDBC** | 5 issues | ~15h |
| **Epic 2 : MVC** | 6 issues | ~12h |
| **Total** | 11 issues | ~27h |

## Dépendances Critiques

```
Issue 1.1 ─┬─► Issue 1.2 ─┐
           ├─► Issue 1.3 ─┼─► Issue 1.5 ─► Issue 2.6
           └─► Issue 1.4 ─┘

Issue 2.1 ─► Issue 2.2 ─┐
Issue 2.3 ─► Issue 2.4 ─┼─► Issue 2.5 ─► Issue 2.6
                        └─────────────────┘
```

## Parallélisation Possible

| Jour | En parallèle |
|------|--------------|
| J1 | Issue 1.1 + Issue 2.1 + Issue 2.3 |
| J2-3 | Issue 1.2 + Issue 1.3 + Issue 1.4 + Issue 2.2 |
| J4-5 | Issue 1.5 + Issue 2.4 + Issue 2.5 |
| J6-7 | Issue 2.6 + Tests + Intégration |

---

*Document généré le 14 janvier 2026*
