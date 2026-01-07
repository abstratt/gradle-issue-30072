plugins {
    `java-gradle-plugin`
}

group = "com.example"
version = "1.0"

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

gradlePlugin {
    plugins {
        create("includedPlugin") {
            id = "com.example.included"
            implementationClass = "com.example.IncludedPlugin"
            displayName = "Included Build Plugin"
            description = "Registers a ClassLoadingService and a showClass task"
        }
    }
}
