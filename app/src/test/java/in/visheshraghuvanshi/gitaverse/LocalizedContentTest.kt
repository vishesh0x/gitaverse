package `in`.visheshraghuvanshi.gitaverse

import `in`.visheshraghuvanshi.gitaverse.domain.model.Chapter
import `in`.visheshraghuvanshi.gitaverse.domain.model.Topic
import `in`.visheshraghuvanshi.gitaverse.domain.model.Verse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import org.junit.Assert.assertEquals
import org.junit.Test

/** Content shown in the interface language: Hindi when the interface is Hindi and the content has it. */
class LocalizedContentTest {
    private val chapter = Chapter(3, "कर्मयोग", "Path of Action", 43, "Act selflessly.", "Arjuna asks.", "निःस्वार्थ कर्म करें।", "अर्जुन पूछते हैं।")

    @Test fun hindiInterfaceGetsHindiText() {
        assertEquals("निःस्वार्थ कर्म करें।", chapter.summary(hindi = true))
        assertEquals("अर्जुन पूछते हैं।", chapter.introText(hindi = true))
        assertEquals("कर्म", Topic("Karma", "Action", "karma", "कर्म", "कर्म और फल").title(hindi = true))
    }

    @Test fun englishInterfaceGetsEnglishText() {
        assertEquals("Act selflessly.", chapter.summary(hindi = false))
        assertEquals("Arjuna asks.", chapter.introText(hindi = false))
    }

    @Test fun missingHindiFallsBackToEnglish() {
        val plain = Chapter(1, "x", "Arjuna's Dilemma", 47, "Summary.")
        assertEquals("Summary.", plain.summary(hindi = true))
        assertEquals("Summary.", plain.introText(hindi = true))
        val verse = Verse(VerseId(2, 47), listOf("x"), emptyList(), "", "", takeaway = "Do the work.")
        assertEquals("Do the work.", verse.takeaway(hindi = true))
    }
}
