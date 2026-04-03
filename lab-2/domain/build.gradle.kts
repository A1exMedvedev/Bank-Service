import org.gradle.api.tasks.compile.JavaCompile

plugins {
    id("java-library")
}

group = "ru.medvedev"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.36")
    annotationProcessor("org.projectlombok:lombok:1.18.36")
    api("jakarta.persistence:jakarta.persistence-api:3.2.0")
    compileOnly("org.hibernate.orm:hibernate-core:6.6.45.Final")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
