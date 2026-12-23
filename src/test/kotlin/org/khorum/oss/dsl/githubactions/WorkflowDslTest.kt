package org.khorum.oss.dsl.githubactions

import kotlin.test.Test
import kotlin.test.assertEquals

class WorkflowDslTest {

    @Test
    fun `generated workflow builder builds the model`() {
        val workflow = workflow {
            name = "CI"
        }

        assertEquals(Workflow(name = "CI"), workflow)
    }
}
