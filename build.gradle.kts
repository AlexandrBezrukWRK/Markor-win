plugins {
kotlin("jvm") version "1.5.10"
}

repositories {
mavenCentral()
}

dependencies {
testImplementation(kotlin("test"))
}

tasks.test {
useJUnitPlatform()
}

tasks.withType<Test> {
    jvmArgs("-Dfile.encoding=UTF-8")
}
