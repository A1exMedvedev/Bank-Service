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
    api(project(":lab-4:domain"))
    implementation("org.springframework:spring-tx:6.1.13")
    implementation("org.springframework:spring-context:6.1.13")
    implementation("org.springframework.security:spring-security-crypto:6.3.4")
    api("io.swagger.core.v3:swagger-annotations:2.2.22")
    api("jakarta.validation:jakarta.validation-api:3.0.2")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
