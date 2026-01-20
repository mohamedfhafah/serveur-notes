# Rapport d'Implémentation - Issues #15 & #16

Ce rapport détaille les actions effectuées pour l'implémentation de la couche Contrôleur dans le cadre de la refactorisation MVC du projet `serveur-notes-template`.

## ✅ Issue #15 : Création de l'interface AppController

**Objectif** : Définir un contrat clair pour les opérations métier, découplant la Vue de la Logique.

**Actions réalisées** :
1.  Création du fichier `src/main/java/fr/univ_amu/fr/formation/m1info/gla/controller/AppController.java`.
2.  Définition des méthodes pour :
    *   Gestion des Étudiants (`getAllStudents`, `findStudents`, `getStudentById`, `addStudent`, `deleteStudent`, `getStudentGrades`).
    *   Gestion des Cours (`getAllCourses`, `findCoursesByName`, `getCourseById`, `addCourse`, `deleteCourse`, `getStudentsByCourse`, `addMarkToStudent`).
    *   Gestion des Enseignants (`getAllTeachers`, `getTeacherById`, `addTeacher`, `deleteTeacher`).
3.  Commit sur la branche `15-creation-interface-appcontroller`.
    *   *Hash* : `5af78d0`
    *   *Message* : `feat(controller): Define AppController interface (Issue #15)`
4.  Validation sur GitLab (Label `status::done`, Checkboxes cochées, MR créée).

---

## ✅ Issue #16 : Implémentation ConcreteAppController

**Objectif** : Implémenter l'interface `AppController` en déléguant la logique aux Services existants.

**Actions réalisées** :
1.  Création du fichier `src/main/java/fr/univ_amu/fr/formation/m1info/gla/controller/ConcreteAppController.java`.
    *   Dépendances injectées : `StudentService`, `CourseService`.
    *   Implémentation des méthodes déléguant les appels.
    *   `UnsupportedOperationException` pour les méthodes non encore supportées par les services (ex: `addStudent`, `addTeacher`).
2.  Création des Tests Unitaires : `src/test/java/fr/univ_amu/fr/formation/m1info/gla/controller/ConcreteAppControllerTest.java`.
    *   Utilisation de Mockito pour vérifier la délégation correcte.
3.  **Résolution de Conflit / Pipeline Fix** :
    *   *Problème* : L'intégration continue échouait car les méthodes `addMarkToStudent` et `getStudentsByCourse` manquaient dans `CourseService` (suite à un revert sur `main`).
    *   *Solution* : Fusion (Merge) de la branche `origin/3-ajout-de-l-interface-web-pour-la-saisie-des-notes` dans la branche de travail.
    *   *Correctif* : Résolution manuelle des conflits dans `build.gradle.kts` et `CourseService.java`. Mise à jour de `Main.java` pour utiliser le constructeur correct de `CourseService`.
    *   *Test* : Mise à jour de `CourseServiceTest.java` pour refléter les changements de constructeur.
4.  Commit sur la branche `16-implementation-concrete-appcontroller`.
    *   *Hash (Implémentation)* : `ea7806e`
    *   *Hash (Fix)* : `b3ff2ab` (Merge fix)
5.  Validation sur GitLab (Label `status::done`, Checkboxes cochées, MR créée et pipeline verte).

---

## 🛠️ Opérations Git & Nettoyage

*   **Rebase** : Les branches ont été "rebasées" sur `main` pour garantir un historique propre et linéaire, supprimant les commits parasites d'autres branches.
*   **Merge Request** : Deux MRs propres sont ouvertes et prêtes à être fusionnées.

## 🏁 État Final
Les Issues #15 et #16 sont **TERMINÉES** et **VÉRIFIÉES**. Le code est stable, compile, et passe tous les tests (`./gradlew clean build` OK).

## ✅ Issue #17 : Interfaces WebView & RouteHandler

**Objectif** : Définir les abstractions pour la couche Vue.

**Actions réalisées** :
1.  Création de `src/main/java/fr/univ_amu/fr/formation/m1info/gla/view/WebView.java` : Interface principale du serveur web (start, stop, registerRouteHandler).
2.  Création de `src/main/java/fr/univ_amu/fr/formation/m1info/gla/view/RouteHandler.java` : Interface fonctionnelle pour l'enregistrement modulaire des routes.
3.  Validation sur GitLab (Issue #17 fermée, MR créée).

---

## ✅ Issue #18 : Implémentation ConcreteWebView

**Objectif** : Implémentation concrète du serveur web avec Javalin et JTE.

**Actions réalisées** :
1.  Création de `src/main/java/fr/univ_amu/fr/formation/m1info/gla/view/ConcreteWebView.java`.
    *   Configuration de Javalin.
    *   Configuration du moteur de template JTE (similaire à l'ancien `JavalinConfig`).
    *   Implémentation de le logique d'enregistrement des routes.
2.  Création de tests unitaires : `src/test/java/fr/univ_amu/fr/formation/m1info/gla/view/ConcreteWebViewTest.java`.
3.  **Refactoring** : Nettoyage du code (suppression des commentaires, Javadoc uniquement) suite demande utilisateur.
4.  Validation sur GitLab (Issue #18 fermée, MR créée).

---

## ✅ Issue #19 : Implémentation RouteHandlers

**Objectif** : Migration de la logique de routing des anciens contrôleurs vers la nouvelle architecture modulaire.

**Actions réalisées** :
1.  Création du package `fr.univ_amu.fr.formation.m1info.gla.view.handlers`.
2.  Implémentation de `StudentRouteHandler` : Migration de la logique de `StudentController`.
3.  Implémentation de `CourseRouteHandler` : Migration de la logique de `CourseController`.
4.  Implémentation de `HomeRouteHandler` : Page d'accueil basique.
5.  Création de tests unitaires : `src/test/java/fr/univ_amu/fr/formation/m1info/gla/view/handlers/StudentRouteHandlerTest.java`.
6.  Validation sur GitLab (Issue #19 fermée, MR créée).

---

## ✅ Issue #20 : Refactoring Main (Integration Finale)

**Objectif** : Brancher tous les nouveaux composants pour remplacer l'ancienne implémentation.

**Actions réalisées** :
1.  Modification de `src/main/java/fr/univ_amu/fr/formation/m1info/gla/Main.java`.
    *   Conservation de l'initialisation des DAOs et DataPopulator.
    *   Instanciation de `ConcreteAppController` avec les Services.
    *   Instanciation de `ConcreteWebView`.
    *   Enregistrement des RouteHandlers.
    *   Démarrage du serveur.
2.  Création de test d'intégration : `src/test/java/fr/univ_amu/fr/formation/m1info/gla/IntegrationTest.java`.
3.  Vérification complète : `./gradlew clean build` (SUCCÈS).
4.  Validation sur GitLab (Issue #20 fermée, MR créée).

# 🏁 Conclusion du Sprint

La refactorisation MVC est **complète**.
- L'architecture est découplée (Controller <-> View).
- Les tests unitaires et d'intégration passent.
- Le code e été nettoyé et documenté.
- Toutes les tâches GitLab (Issues 15 à 20) sont terminées et prêtes à être mergées via les MRs.
