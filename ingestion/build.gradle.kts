plugins {
    alias(libs.plugins.micronaut.library)
}

micronaut {
    processing {
        incremental(true)
        annotations("io.loglense.*")
    }
}

dependencies {
    annotationProcessor(libs.micronaut.inject)

    implementation(libs.micronaut.http.client)
    implementation(libs.micronaut.jackson.databind)
    implementation(libs.elasticsearch.java)
    implementation(libs.jackson.databind)
    implementation(libs.jackson.jakarta.rs)

    runtimeOnly(libs.logback.classic)
}
