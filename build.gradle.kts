import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinJvm
import com.vanniktech.maven.publish.SourcesJar
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

buildscript {
    dependencies {
        constraints {
            // Kover's coverage reporter still pulls freemarker 2.3.32, which has a known
            // vulnerability; this lifts it to the fixed version from the version catalog.
            classpath(libs.freemarker)
        }
    }
}

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
    alias(libs.plugins.dokka)
    alias(libs.plugins.dokka.javadoc)
    alias(libs.plugins.detekt)
    alias(libs.plugins.kover)
    alias(libs.plugins.maven.publish)
}

group = "org.khorum.oss.githubactions"
// -Psnapshot=true publishes VERSION-SNAPSHOT to the Central Portal snapshot repository.
val isSnapshot = providers.gradleProperty("snapshot").orNull == "true"
version = file("VERSION").readText().trim() + if (isSnapshot) "-SNAPSHOT" else ""

// Maven Local is for local development only (for example, trying an unreleased Konstellation
// build). Turn it on with -PuseMavenLocal=true or useMavenLocal=true in
// ~/.gradle/gradle.properties. It only serves org.khorum artifacts, so nothing else can be
// swapped in from ~/.m2.
val useMavenLocal = providers.gradleProperty("useMavenLocal").map { it.toBoolean() }.getOrElse(false)

repositories {
    if (useMavenLocal) {
        mavenLocal {
            content { includeGroupByRegex("org\\.khorum(\\..*)?") }
        }
    }
    // Google's Maven Central mirror first, as in settings.gradle.kts; Central stays as the fallback.
    maven("https://maven-central.storage-download.googleapis.com/maven2/")
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    // Konstellation generates a builder for every @GeneratedDsl class at compile time.
    ksp(libs.konstellation.dsl)
    api(libs.konstellation.meta.dsl)

    testImplementation(kotlin("test"))
    testImplementation(libs.junit.jupiter.api)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// Where Konstellation puts the generated code. dslBuilderClasspath must hold the DslBuilder
// interface, and dslMarkerClass is the @DslMarker annotation that scopes the generated builders.
ksp {
    arg("projectRootClasspath", "org.khorum.oss.githubactions.dsl")
    arg("dslBuilderClasspath", "org.khorum.oss.githubactions.dsl")
    arg("dslMarkerClass", "org.khorum.oss.githubactions.dsl.GithubActionsDsl")
}

kotlin {
    // Consumers on an older Kotlin can only read classes compiled for their version or the one
    // after it, so the published classes and the kotlin-stdlib they pull in stay on
    // kotlin-consumer from the version catalog, whatever Kotlin version builds this project.
    val consumerKotlin = libs.versions.kotlin.consumer.get()
    coreLibrariesVersion = consumerKotlin
    compilerOptions {
        apiVersion = KotlinVersion.fromVersion(consumerKotlin.substringBeforeLast('.'))
        languageVersion = KotlinVersion.fromVersion(consumerKotlin.substringBeforeLast('.'))
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

detekt {
    buildUponDefaultConfig = true
    // Only hand-written sources: the KSP output under build/ is generated.
    source.setFrom("src/main/kotlin")
}

dokka {
    dokkaSourceSets.named("main") {
        sourceLink {
            remoteUrl("https://github.com/khorum-tech/github-actions-dsl")
            remoteLineSuffix.set("#L")
            localDirectory.set(project.projectDir)
        }
    }
}

mavenPublishing {
    // Builds the -sources.jar and the Dokka -javadoc.jar that Maven Central requires.
    configure(
        KotlinJvm(
            javadocJar = JavadocJar.Dokka("dokkaGeneratePublicationJavadoc"),
            sourcesJar = SourcesJar.Sources(),
        )
    )

    coordinates("org.khorum.oss.githubactions", "github-actions-dsl", version.toString())

    // Central Portal upload. Needs the mavenCentralUsername / mavenCentralPassword Gradle
    // properties (a Portal user token). `publishToMavenCentral` uploads and leaves the
    // deployment in the Portal for review; `publishAndReleaseToMavenCentral` also releases it.
    publishToMavenCentral()

    // Central requires signatures. Sign only when a key is supplied (CI passes it as
    // ORG_GRADLE_PROJECT_signingInMemoryKey), so publishToMavenLocal works without one.
    if (!providers.gradleProperty("signingInMemoryKey").orNull.isNullOrBlank()) {
        signAllPublications()
    }

    pom {
        name.set("GitHub Actions DSL")
        description.set("A type-safe Kotlin DSL for writing GitHub Actions workflows, generated with Konstellation.")
        url.set("https://github.com/khorum-tech/github-actions-dsl")

        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/license/mit")
            }
        }

        developers {
            developer {
                id.set("khorum-oss")
                name.set("Khorum OSS Team")
                email.set("khorum.oss@gmail.com")
                organization.set("Khorum OSS")
                organizationUrl.set("https://github.com/khorum-tech")
            }
        }

        scm {
            url.set("https://github.com/khorum-tech/github-actions-dsl")
            connection.set("scm:git:https://github.com/khorum-tech/github-actions-dsl.git")
            developerConnection.set("scm:git:ssh://git@github.com/khorum-tech/github-actions-dsl.git")
        }
    }
}
