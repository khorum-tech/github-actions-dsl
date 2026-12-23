# github-actions-dsl

A type-safe Kotlin DSL for writing GitHub Actions workflows, built with
[Konstellation](https://github.com/khorum-tech/konstellation-dsl).

> **This project is in early development. The workflow model is still being written.**

## How it works

The workflow model is a set of Kotlin data classes in `src/main/kotlin`. Konstellation's KSP
processor reads the ones marked `@GeneratedDsl` and generates a builder for each at compile time;
`@RootDsl` also generates a top-level function such as `workflow { }`. The generated code ships in
the published jar, so users of the library only need the library itself.

```kotlin
@RootDsl
@GeneratedDsl
data class Workflow(
    val name: String,
)

val ci = workflow {
    name = "CI"
}
```

`Workflow` is a placeholder for now. It proves that generation, the build and the tests work end to
end.

### Project layout

| Path | What it holds |
|---|---|
| `src/main/kotlin/org/khorum/oss/githubactions/dsl/DslBuilder.kt` | The `@GithubActionsDsl` marker and the `DslBuilder` interface every generated builder implements |
| `src/main/kotlin/org/khorum/oss/githubactions/dsl/` | The workflow model (`@GeneratedDsl` classes) |
| `src/test/kotlin/` | Tests that use the generated DSL |
| `build/generated/ksp/main/kotlin/` | The generated builders (after a build) |
| `gradle/libs.versions.toml` | Every dependency and plugin version |

Konstellation's settings are in `build.gradle.kts` under `ksp { }`. See the
[annotation reference](https://github.com/khorum-tech/konstellation-dsl/blob/main/docs/ANNOTATION_REFERENCE.md)
for what each annotation generates.

## Building

Needs JDK 21.

```bash
./gradlew build          # compile, generate the DSL, run the tests
./gradlew detekt         # static analysis
./gradlew koverXmlReport # coverage report
```

Dependency verification is on (`gradle/verification-metadata.xml`). After changing a version, record
the new files with:

```bash
./gradlew --write-verification-metadata pgp,sha256 --export-keys build detekt koverXmlReport publishToMavenLocal
```

then delete `gradle/verification-keyring.gpg`; the armored `verification-keyring.keys` is the one kept.

To try an unreleased Konstellation build from Maven Local, add `-PuseMavenLocal=true`.

## Releasing

The library publishes to Maven Central as `org.khorum.oss.githubactions:github-actions-dsl`. The
version lives in `VERSION`, and CI bumps it after each release.

1. Run **Create Release** from the Actions tab. It starts **Release** for the version in `VERSION`
   on `main`.
2. **Release** builds and tests that commit, publishes to Maven Central, waits until Central serves
   it, and only then creates the `vX.Y.Z` tag and GitHub release and bumps `VERSION`.

**Publish** (Actions tab) tests the setup by hand: `dry-run`, `snapshot` or `upload`.

The shared workflows come from [khorum-tech/public-cicd](https://github.com/khorum-tech/public-cicd),
pinned to a reviewed commit.

## License

[MIT](LICENSE)
