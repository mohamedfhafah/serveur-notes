# Repository Guidelines

## Project Structure & Module Organization
- `src/main/java/fr/univ_amu/fr/formation/m1info/gla` holds the application code, organized by feature areas such as `controller`, `model`, `data`, `storage`, and `technical`.
- `src/main/resources/templates` contains JTE templates and `src/main/resources/public` holds static assets.
- `src/main/antlr` contains ANTLR grammars; generated sources live under `build/generated-src` and should not be edited.
- `src/test/java` contains JUnit tests and helpers, and `src/test/resources` stores test fixtures.
- Build configuration lives in `build.gradle.kts` with the Gradle wrapper scripts `gradlew` and `gradlew.bat`.

## Build, Test, and Development Commands
- `./gradlew build` compiles the project, runs tests, and produces build artifacts under `build/`.
- `./gradlew run` starts the Javalin server using the `Main` entrypoint.
- `./gradlew test` runs the JUnit 5 test suite.
- `./gradlew generateGrammarSource` regenerates ANTLR parser sources if grammar files change.
- `./gradlew clean` removes build outputs before a fresh build.

## Coding Style & Naming Conventions
- Java 21 is the configured toolchain; keep code compatible with that version.
- Follow the existing style: 4-space indentation, braces on the same line, and blank lines between logical sections.
- Keep package names aligned with the current base package: `fr.univ_amu.fr.formation.m1info.gla`.
- Use `PascalCase` for classes, `camelCase` for methods/fields, and `UPPER_SNAKE_CASE` for constants.

## Testing Guidelines
- Tests use JUnit 5 with AssertJ assertions.
- Name test classes with the `*Test` suffix (for example, `CourseTest`).
- Keep fixtures under `src/test/resources` and avoid committing temporary files.
- There is no explicit coverage gate; focus on core model, parser, and storage behavior.

## Commit & Pull Request Guidelines
- Git history shows short, descriptive commit subjects (for example, "Typo nom package"). Keep messages concise and focused.
- Pull requests should include a short summary, test results (`./gradlew test`), and links to related issues.
- For template or UI changes, include a brief note or screenshot describing the rendered output.

## Configuration & Runtime Notes
- Application entrypoint is `fr.univ_amu.fr.formation.m1info.gla.Main`.
- Static assets and templates are loaded from `src/main/resources`, so verify changes by running the server locally.
