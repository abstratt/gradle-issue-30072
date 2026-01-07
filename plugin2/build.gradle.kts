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
        create("plugin2") {
            id = "com.acme.plugin2"
            implementationClass = "com.acme.Plugin2"
            displayName = "ACME Plugin 2"
            description = "Provides com.acme.SomeClass2"
        }
    }
}
