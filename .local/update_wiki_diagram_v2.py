import requests

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

# Detailed Content with API and Persistence Namespaces
CONTENT_CLASS_DIAGRAM = """
# 📊 Diagramme de Classes

## Diagramme d'Architecture (Détaillé)

```mermaid
classDiagram
    namespace View {
        class WebView {
            <<interface>>
            +start(int port)
            +stop()
            +registerRouteHandler(RouteHandler handler)
            +setController(AppController controller)
        }

        class ConcreteWebView {
            -Javalin app
            -AppController controller
            -List~RouteHandler~ routeHandlers
            +start(int port)
            +registerRouteHandler(RouteHandler handler)
            +setController(AppController controller)
        }
    }
    
    namespace API {
        class RouteHandler {
            <<interface>>
            +registerRoutes(Javalin app, AppController controller)
        }

        class StudentRouteHandler {
            +registerRoutes(Javalin app, AppController controller)
        }
        
        class CourseRouteHandler {
            +registerRoutes(Javalin app, AppController controller)
        }
        
        class HomeRouteHandler {
            +registerRoutes(Javalin app, AppController controller)
        }
    }

    namespace Controller {
        class AppController {
            <<interface>>
            +getAllStudents() List~StudentDTO~
            +findStudents(String name, String surname) List~StudentDTO~
            +getStudentById(int id) Optional~StudentDTO~
            +addStudent(StudentDTO student) StudentDTO
            +deleteStudent(int id)
            +getStudentGrades(StudentDTO student) GradeDTO
            +getAllCourses() List~CourseDTO~
            +findCoursesByName(String name) List~CourseDTO~
            +getCourseById(int id) Optional~CourseDTO~
            +addCourse(CourseDTO course) CourseDTO
            +deleteCourse(int id)
            +getStudentsByCourse(int courseId) List~StudentDTO~
            +addMarkToStudent(int studentId, int courseId, String examName, double mark)
            +getAllTeachers() List~TeacherDTO~
        }

        class ConcreteAppController {
            -StudentService studentService
            -CourseService courseService
            +ConcreteAppController(StudentService s, CourseService c)
            +getAllStudents() List~StudentDTO~
            +...()
        }
    }

    namespace Service {
        class StudentService {
            -DAO~Integer, StudentDTO~ studentDAO
            -List~Course~ courses
            -List~Teacher~ teachers
            +StudentService(...)
            +findStudent(String, String) List~StudentDTO~
            +getStudentById(int) Optional~StudentDTO~
            +getStudentGradeDTO(StudentDTO) GradeDTO
        }

        class CourseService {
            -DAO~Integer, CourseDTO~ courseDAO
            -DAO~Integer, StudentDTO~ studentDAO
            -List~Teacher~ teachers
            +CourseService(...)
            +findAllCourses() List~CourseDTO~
            +findCourseByName(String) List~CourseDTO~
            +getStudentsByCourse(int) List~StudentDTO~
            +addMarkToStudent(int, int, String, double)
        }
    }
    
    namespace Persistence {
        class DAO~K, T~ {
            <<interface>>
            +get(K key) Optional~T~
            +getAll() List~T~
            +create(T element) K
        }
        
        class InMemoryDAO~K, F, T~ {
            -Map~K, T~ store
            -IdentifierFactory~K~ factory
        }
        
        class IdentifierFactory~K~ {
            <<interface>>
            +generateNewIdentifier() K
        }
    }
    
    namespace Model {
        class Student { ... }
        class Course { ... }
        class Teacher { ... }
    }

    %% Relationships
    View.WebView <|.. View.ConcreteWebView : implements
    View.WebView ..> API.RouteHandler : manages
    
    View.ConcreteWebView *-- API.RouteHandler : list
    View.ConcreteWebView --> Controller.AppController : uses
    
    API.RouteHandler <|.. API.StudentRouteHandler
    API.RouteHandler <|.. API.CourseRouteHandler
    API.RouteHandler <|.. API.HomeRouteHandler
    
    API.RouteHandler ..> Controller.AppController : calls

    Controller.AppController <|.. Controller.ConcreteAppController : implements
    Controller.ConcreteAppController --> Service.StudentService : delegates
    Controller.ConcreteAppController --> Service.CourseService : delegates
    
    Service.StudentService --> Persistence.DAO : uses
    Service.CourseService --> Persistence.DAO : uses
    
    Persistence.DAO <|.. Persistence.InMemoryDAO
    Persistence.InMemoryDAO --> Persistence.IdentifierFactory
```
""".strip()

def update_class_diagram():
    print(f"📝 Retrying Update Class Diagram (Namespaces: View, API, Persistence)...")
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/wikis/Diagramme-de-Classes"
    data = {"title": "Diagramme de Classes", "content": CONTENT_CLASS_DIAGRAM}
    resp = requests.put(url, headers=HEADERS, json=data)
    if resp.status_code == 200:
        print(f"✅ Class Diagram updated successfully (API & Persistence added).")
    else:
        print(f"❌ Failed to update Class Diagram: {resp.status_code} - {resp.text}")

if __name__ == "__main__":
    update_class_diagram()
