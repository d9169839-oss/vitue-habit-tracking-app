package com.kryphralabs.virtue.habittracker.domain.model.program

import com.kryphralabs.virtue.habittracker.domain.model.program.catalog.ProgramSessions
import com.kryphralabs.virtue.habittracker.domain.service.ProgramPersonalizationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgramSessionsTest {

    @Test
    fun `every day of every plan has short steps`() {
        ProgramCatalog.all.forEach { template ->
            assertNotNull("No summary for ${template.id}", ProgramSessions.summary(template.id))
            ProgramPersonalizationEngine()
                .buildSchedule(template, "e", 20_000L, ProgramPreferences(equipment = template.equipment))
                .filter { it.estimatedMinutes > 0 }
                .forEach { activity ->
                    val session = ProgramSessions.find(template.id, activity.title)
                    assertNotNull("No steps for ${template.id}: ${activity.title}", session)
                    requireNotNull(session)
                    assertTrue(session.steps.size in 2..4)
                    assertTrue(session.steps.all { step -> step.split(" ").size <= 8 })
                }
        }
    }

    @Test
    fun `rest days have no steps`() {
        assertEquals(emptyList<String>(), ProgramSessions.find("skincare-30", "Rest and reset", isRestDay = true)?.steps)
    }
}
