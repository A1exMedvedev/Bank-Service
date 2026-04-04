import org.gradle.api.tasks.compile.JavaCompile

plugins {
    id("java")
}

group = "ru.medvedev"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.36")
    annotationProcessor("org.projectlombok:lombok:1.18.36")
    implementation(project(":lab-2:domain"))
    implementation(project(":lab-2:services"))
    implementation("jakarta.persistence:jakarta.persistence-api:3.2.0")
    implementation("org.hibernate.orm:hibernate-core:6.6.45.Final")
    implementation("org.postgresql:postgresql:42.7.10")
    implementation("com.zaxxer:HikariCP:5.1.0")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
