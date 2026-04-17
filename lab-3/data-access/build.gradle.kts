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
    api(project(":lab-3:domain"))
    implementation(project(":lab-3:services"))
    implementation("org.springframework.boot:spring-boot-starter-data-jpa:3.3.5")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
