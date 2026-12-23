package org.khorum.oss.dsl.githubactions

import org.khorum.oss.konstellation.metaDsl.CoreDslBuilder

/** Scopes the generated builders, so an outer block's properties can't be set from an inner one. */
@DslMarker
annotation class GithubActionsDsl

/**
 * Every builder Konstellation generates implements this interface. It lives in the
 * `dslBuilderClasspath` package set in build.gradle.kts.
 */
@GithubActionsDsl
interface DslBuilder<T> : CoreDslBuilder<T> {
    override fun build(): T
}
