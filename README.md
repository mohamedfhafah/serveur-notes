# Serveur Notes - Exécution Sans IDE

Projet Java/Gradle de gestion de notes (interface Web + API HTTP REST).

Ce document explique comment **compiler, lancer et valider** l'application depuis le terminal, sans IntelliJ/Eclipse.

## Prérequis

- OS: Linux/macOS/Windows
- Java 21 installé (`java -version`)
- Droits d'exécution sur le wrapper Gradle

Depuis la racine du projet:

```bash
chmod +x ./gradlew
```

## Build

```bash
./gradlew clean build
```

## Lancer l'application

Commande standard:

```bash
./gradlew run
```

L'application démarre ensuite sur `http://localhost:8080` (par défaut).

## Configuration runtime

Le fichier principal de config est:

`src/main/resources/configuration.properties`

Exemple actuel:

```properties
db_url=jdbc:hsqldb:mem:mymemdb
db_username=SA
db_password=
dao_type=memoryWithInit
server_port=8080
```

### Priorité de résolution du port

L'application prend le port dans cet ordre:

1. argument CLI `--port` ou `--port=XXXX`
2. variable d'environnement `PORT`
3. propriété `server_port` dans `configuration.properties`
4. fallback `8080`

Exemples:

```bash
./gradlew run --args="--port=9090"
PORT=9091 ./gradlew run
```

### Mode de persistance (`dao_type`)

- `memoryWithInit`: DAO en mémoire + peuplement initial auto si vide
- `jdbc`: DAO JDBC + migrations Flyway au démarrage

## Tests et qualité

Tests uniquement:

```bash
./gradlew test
```

Validation complète (tests + analyse statique + gate couverture):

```bash
./gradlew check
```

Outils activés:

- PMD
- SpotBugs
- SonarLint
- Jacoco

Le build impose un seuil Jacoco global:

- `LINE COVEREDRATIO >= 0.85`

## Rapports de couverture

Après `test`/`check`, rapports générés:

- HTML: `build/reports/jacoco/test/html/index.html`
- XML: `build/reports/jacoco/test/jacocoTestReport.xml`

## Technologies principales

- Javalin (serveur HTTP)
- JTE (templates HTML)
- Guice (injection de dépendances)
- HSQLDB + Flyway (persistance/migrations)
- ANTLR4 (parsing des formules)
- JUnit 5 + AssertJ + Mockito (tests)
