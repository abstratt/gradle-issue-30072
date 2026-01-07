plugins {
    `java-gradle-plugin`
}

group = "com.acme"
version = "1.0"

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

gradlePlugin {
    plugins {
        create("plugin1") {
            id = "com.acme.plugin1"
            implementationClass = "com.acme.Plugin1"
            displayName = "ACME Plugin 1"
            description = "Provides com.acme.SomeClass1"
        }
    }
}
