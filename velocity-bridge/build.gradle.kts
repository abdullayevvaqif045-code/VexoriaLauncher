plugins {
    java
}

group = "com.vexoria"
version = "1.0.0"

repositories {\n    mavenCentral()\n    maven("https://repo.papermc.io/repository/maven-public/")\n}

dependencies {
    compileOnly("com.velocitypowered:velocity-api:3.4.0-SNAPSHOT")
    annotationProcessor("com.velocitypowered:velocity-api:3.4.0-SNAPSHOT")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
}
