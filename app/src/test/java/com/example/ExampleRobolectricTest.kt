package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.integrate.core.database.IntegrateDatabase
import com.example.integrate.core.database.NotebookEntryEntity
import com.example.integrate.core.database.TopicMasteryEntity
import com.example.integrate.domain.curriculum.CurriculumRepository
import com.example.integrate.domain.curriculum.MathStrand
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches INTEGRATE`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("INTEGRATE", appName)
    }

    @Test
    fun `curriculum covers all nine strands from foundations to complex analysis`() {
        val topics = CurriculumRepository.allTopics
        assertTrue(topics.size >= 18)
        MathStrand.entries.forEach { strand ->
            val count = CurriculumRepository.getTopicsByStrand(strand).size
            assertTrue("Strand ${strand.code} should have topics", count >= 1)
        }
    }

    @Test
    fun `room database persists mastery and notebook entries locally`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, IntegrateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            db.masteryDao().upsertMastery(
                TopicMasteryEntity(
                    topicId = "calc1_derivative_intuition",
                    strandId = "strand_c",
                    lessonCompleted = true,
                    highestLevelRead = 4,
                    exercisesAttempted = 3,
                    exercisesCorrect = 3,
                    masteryScore = 0.88f
                )
            )
            val savedMastery = db.masteryDao().getTopicMasteryOnce("calc1_derivative_intuition")
            assertEquals(true, savedMastery?.lessonCompleted)
            assertEquals(4, savedMastery?.highestLevelRead)

            db.notebookDao().upsertEntry(
                NotebookEntryEntity(
                    title = "Fundamental Theorem Note",
                    bodyText = "Integral of derivative equals net change.",
                    latexFormula = "\\int_a^b f'(x)\\,dx = f(b)-f(a)"
                )
            )
            val notes = db.notebookDao().observeAllEntries().first()
            assertEquals(1, notes.size)
            assertEquals("Fundamental Theorem Note", notes.first().title)
        } finally {
            db.close()
        }
    }
}
