plugins {
    id("java")
    id("application")
}

group = "com.example"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    // PostgreSQL JDBC driver
    implementation("org.postgresql:postgresql:42.7.3")

    // MongoDB Java driver
    implementation("org.mongodb:mongodb-driver-sync:5.1.0")

    // (необязательно, но полезно)
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

application {
    // Точка входа программы
    mainClass.set("com.example.moneytransfer.Main")
}

