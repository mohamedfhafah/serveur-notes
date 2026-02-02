import java.util.Properties

plugins {
    id("java")
    id("antlr")
    id("application")
    id("org.flywaydb.flyway") version "11.20.2"
    jacoco
}

group = "fr.univ_amu.fr.formation.m1info.gla"
version = "0.1.0"

repositories {
    mavenCentral()
}

application {
    mainClass = "fr.univ_amu.fr.formation.m1info.gla.Main"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

jacoco {
    toolVersion = "0.8.13"
    reportsDirectory = layout.buildDirectory.dir("customJacocoReportDir")
}

dependencies {
    implementation("io.javalin:javalin:6.7.0")
    implementation("org.hsqldb:hsqldb:2.7.2")
    implementation("org.slf4j:slf4j-simple:2.0.16")
    implementation("io.javalin:javalin-rendering:6.7.0")
    implementation("gg.jte:jte:3.2.1")
    implementation("org.apache.commons:commons-collections4:4.5.0")
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-xml:2.20.1")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("commons-io:commons-io:2.21.0")
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    antlr("org.antlr:antlr4:4.13.2")
    testImplementation("org.assertj:assertj-core:3.27.2")
    testImplementation("org.mockito:mockito-core:5.14.2")
    testImplementation("org.mockito:mockito-junit-jupiter:5.14.2")
    testImplementation("io.javalin:javalin-testtools:6.7.0")
    testImplementation("com.h2database:h2:2.3.232")

    implementation("org.flywaydb:flyway-core:11.20.2")
    implementation("org.flywaydb:flyway-database-hsqldb:11.20.2")
}


tasks.generateGrammarSource {
    arguments = arguments + listOf("-visitor")
}

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required = false
        csv.required = false
        html.outputLocation = layout.buildDirectory.dir("jacocoHtml")
    }

}

val dbProps = Properties().apply {
    val propFile = file("src/main/resources/configuration.properties")
    if (propFile.exists()) {
        propFile.inputStream().use { load(it) }
    }
}

flyway {
    url = dbProps.getProperty("db_url")
    user = dbProps.getProperty("db_username")
    password = dbProps.getProperty("db_password") ?: ""
    locations = arrayOf("classpath:db/migration")
}