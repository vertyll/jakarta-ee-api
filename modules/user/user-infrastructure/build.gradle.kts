// The adapters of the user module: MongoDB, the `/users` resource, and the port `auth` calls at every sign-in.
// Of `auth` it sees only its contracts.
plugins {
    `java-library`
}

dependencies {
    api(project(":modules:user:user-application"))
    implementation(project(":modules:auth:auth-contracts"))

    implementation(libs.mongodb.driver.sync)
    compileOnly(libs.jakartaee.web.api)
    compileOnly(libs.microprofile.config.api)
    compileOnly(libs.microprofile.openapi.api)

    testImplementation(libs.bundles.testing)
    testImplementation(libs.jakartaee.web.api)
    testCompileOnly(libs.microprofile.openapi.api)
    testImplementation(libs.testcontainers)
    testImplementation(libs.testcontainers.junit.jupiter)
}
