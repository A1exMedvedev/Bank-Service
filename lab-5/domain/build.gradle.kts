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
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
