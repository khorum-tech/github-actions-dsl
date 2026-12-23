package org.khorum.oss.githubactions.dsl

import org.khorum.oss.konstellation.metaDsl.annotation.GeneratedDsl
import org.khorum.oss.konstellation.metaDsl.annotation.RootDsl

/**
 * Placeholder model that proves the code generation works end to end: Konstellation generates
 * `WorkflowDslBuilder` and the top-level `workflow { }` function from it. Replace it with the
 * real workflow model.
 */
@RootDsl
@GeneratedDsl
data class Workflow(
    val name: String,
)
