plugins {
    java
    war
}

group = "com.github.aabushmeleva"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

val springVersion = "6.2.19"
val jakartaServletVersion = "6.0.0"
val jacksonVersion = "2.18.1"
val hibernateValidatorVersion = "8.0.6.Final"
val slf4jVersion = "2.0.16"
val lombokVersion = "1.18.48"
val h2Version = "2.3.232"
val junitVersion = "5.11.3"
val mockitoVersion = "5.14.2"
val jsonPathVersion = "2.9.0"
val hamcrestVersion = "3.0"
val expresslyVersion = "5.0.0"

val mockitoAgent: Configuration by configurations.creating

dependencies {
    implementation("org.springframework:spring-webmvc:$springVersion")
    implementation("org.springframework:spring-jdbc:$springVersion")
    implementation("com.fasterxml.jackson.core:jackson-databind:$jacksonVersion")
    implementation("org.hibernate.validator:hibernate-validator:$hibernateValidatorVersion")
    implementation("org.slf4j:slf4j-api:$slf4jVersion")

    // Provided by external Tomcat, not packaged into WAR
    compileOnly("jakarta.servlet:jakarta.servlet-api:$jakartaServletVersion")

    compileOnly("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.projectlombok:lombok:$lombokVersion")

    runtimeOnly("com.h2database:h2:$h2Version")
    runtimeOnly("org.slf4j:slf4j-simple:$slf4jVersion")

    testImplementation("org.springframework:spring-test:$springVersion")
    testImplementation("org.junit.jupiter:junit-jupiter:$junitVersion")
    testImplementation("org.mockito:mockito-junit-jupiter:$mockitoVersion")
    testImplementation("com.jayway.jsonpath:json-path:$jsonPathVersion")
    testImplementation("org.hamcrest:hamcrest:$hamcrestVersion")
    testImplementation("org.glassfish.expressly:expressly:$expresslyVersion")
    // compileOnly is not visible to tests, MockMvc needs Servlet API
    testImplementation("jakarta.servlet:jakarta.servlet-api:$jakartaServletVersion")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testCompileOnly("org.projectlombok:lombok:$lombokVersion")
    testAnnotationProcessor("org.projectlombok:lombok:$lombokVersion")

    mockitoAgent("org.mockito:mockito-core:$mockitoVersion") { isTransitive = false }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}

tasks.war {
    archiveFileName = "ROOT.war"
}

tasks.test {
    useJUnitPlatform()
    jvmArgs("-javaagent:${mockitoAgent.asPath}")
}
