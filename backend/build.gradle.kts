plugins {
    alias(libs.plugins.micronaut.application)
}

micronaut {
    runtime("netty")
    testRuntime("junit5")
    processing {
        incremental(true)
        annotations("io.loglense.*")
    }
}

dependencies {
    annotationProcessor(libs.micronaut.inject)
    annotationProcessor(libs.micronaut.validation.processor)

    implementation(libs.micronaut.http.server.netty)
    implementation(libs.micronaut.jackson.databind)
    implementation(libs.micronaut.management)
    implementation(libs.micronaut.validation)
    implementation(libs.micronaut.reactor)
    implementation(libs.elasticsearch.java)
    implementation(libs.jackson.databind)
    implementation(libs.jackson.jakarta.rs)

    runtimeOnly(libs.logback.classic)

    testAnnotationProcessor(libs.micronaut.inject)
    testImplementation(libs.micronaut.test.junit5)
    testImplementation(libs.testcontainers.junit5)
    testImplementation(libs.testcontainers.elasticsearch)
    testImplementation(libs.wiremock)
    testImplementation(libs.junit.api)
    testImplementation(libs.assertj)
    testRuntimeOnly(libs.junit.engine)
}

application {
    mainClass = "io.loglense.Application"
}

tasks.named<Jar>("jar") {
    manifest {
        attributes["Main-Class"] = "io.loglense.Application"
    }
}
