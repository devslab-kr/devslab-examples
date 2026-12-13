plugins {
    java
    id("org.springframework.boot") version "3.5.6"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "kr.devslab.examples"
version = "0.0.1-SNAPSHOT"

java {
    toolchain { languageVersion = JavaLanguageVersion.of(21) }
}

repositories {
    mavenCentral()
}

// Keep Boot 3.5.6 and use the Testcontainers patch compatible with Docker Engine 29.
extra["testcontainers.version"] = "1.21.4"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")

    // The library this demo showcases — JPA backend.
    implementation("kr.devslab:api-log-core:3.0.1")
    implementation("kr.devslab:api-log-jpa:3.0.1")

    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Awaitility — api-log writes happen on a separate event-listener thread,
    // so the test polls /api-log/recent until the expected rows show up rather
    // than sleeping with a fixed timeout.
    testImplementation("org.awaitility:awaitility:4.2.2")

    // Testcontainers — tests spin up a real PostgreSQL container instead of
    // relying on a developer/CI-side install. @ServiceConnection (added in
    // Spring Boot 3.1) auto-rewires the datasource to the container, so no
    // application-test.yml shenanigans needed.
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:junit-jupiter")
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}
