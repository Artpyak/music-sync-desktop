plugins {
    java
    application
}

group = "com.musicsync"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // HTTP сервер (легковесный)
    implementation("io.javalin:javalin:5.6.1")

    // JSON сериализация
    implementation("com.google.code.gson:gson:2.10.1")

    // Логирование (Slf4j + Simple implementation для старта)
    implementation("org.slf4j:slf4j-simple:2.0.9")

    // Тесты (на будущее)
    testImplementation("org.junit.jupiter:junit-jupiter:5.9.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.test {
    useJUnitPlatform()
}

// Настройка запуска приложения
application {
    mainClass.set("com.musicsync.agent.Main")
}