plugins {
    id("java")
}

group = "com.karl"
version = "1.1.0"

repositories {
    mavenCentral()
}

dependencies {
    compileOnly(fileTree("/home/karl/SquidServers/Squid-Server-#00/libraries") { include("**/*.jar") })
    compileOnly(fileTree("/home/karl/SquidServers/Squid-Server-#00/versions") { include("**/*.jar") })
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}
