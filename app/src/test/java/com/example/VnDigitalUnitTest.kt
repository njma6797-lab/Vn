package com.example

import com.example.data.SessionUser
import com.example.data.VnDirectoryData
import com.example.data.VnStrings
import com.example.data.firebase.VnLocalRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VnDigitalUnitTest {

    @Test
    fun `directory contains all five core creative categories`() {
        assertEquals(5, VnDirectoryData.allCategoryNames.size)
        assertTrue(VnDirectoryData.allSpecializations.contains("Creative Director"))
        assertTrue(VnDirectoryData.allSpecializations.contains("Digital Marketing Specialist"))
        assertTrue(VnDirectoryData.allSpecializations.contains("Commercial Photographer"))
        assertTrue(VnDirectoryData.allSpecializations.contains("Brand Identity Designer"))
        assertTrue(VnDirectoryData.allSpecializations.contains("Video Producer"))
    }

    @Test
    fun `localization packs provide English and Arabic brand strings`() {
        assertEquals("en", VnStrings.English.langCode)
        assertEquals("ar", VnStrings.Arabic.langCode)
        assertTrue(VnStrings.Arabic.tagline.isNotBlank())
        assertTrue(VnStrings.English.joinTeamReviewNotice.contains("VN team"))
    }

    @Test
    fun `local repository supports offline GitHub workflow without Firebase`() = runTest {
        val repo = VnLocalRepository()
        assertFalse(repo.isRemoteBacked)
        val guest = SessionUser(
            uid = "guest_1",
            displayName = "Test Creative",
            email = "",
            isEmailVerified = false,
            isLocalMode = true
        )
        repo.ensureUserBootstrapped(guest, "en")
        val profile = repo.observeProfiles().first().first { it.userId == "guest_1" }

        val postResult = repo.createPost(profile, "project", "New Identity", "Minimal obsidian visual system.", "branding")
        assertTrue(postResult.isSuccess)
        val posts = repo.observePosts().first()
        assertTrue(posts.any { it.title == "New Identity" })

        val teamResult = repo.submitTeamApplication(
            applicant = profile,
            specialization = "Art Director",
            experienceYears = 5,
            skills = listOf("Art Direction"),
            portfolioUrl = "https://vndigital.duckdns.org",
            message = "Ready to collaborate on global creative campaigns."
        )
        assertTrue(teamResult.isSuccess)
        assertEquals(1, repo.observeTeamApplications("guest_1", false).first().size)
    }
}
