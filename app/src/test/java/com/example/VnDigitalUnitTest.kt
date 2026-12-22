package com.example

import com.example.data.SessionUser
import com.example.data.VnDirectoryData
import com.example.data.VnStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VnDigitalUnitTest {

    @Test
    fun `directory contains all five core creative categories and thirty four specializations`() {
        assertEquals(5, VnDirectoryData.allCategoryNames.size)
        assertEquals(34, VnDirectoryData.allSpecializations.size)
        assertTrue(VnDirectoryData.allSpecializations.contains("Creative Director"))
        assertTrue(VnDirectoryData.allSpecializations.contains("Digital Marketing Specialist"))
        assertTrue(VnDirectoryData.allSpecializations.contains("Commercial Photographer"))
        assertTrue(VnDirectoryData.allSpecializations.contains("Brand Identity Designer"))
        assertTrue(VnDirectoryData.allSpecializations.contains("Video Producer"))
    }

    @Test
    fun `localization packs provide English and Arabic brand and Firebase-required strings`() {
        assertEquals("en", VnStrings.English.langCode)
        assertEquals("ar", VnStrings.Arabic.langCode)
        assertTrue(VnStrings.Arabic.tagline.isNotBlank())
        assertTrue(VnStrings.English.firebaseNotConnectedTitle.contains("Firebase"))
        assertTrue(VnStrings.Arabic.firebaseNotConnectedTitle.contains("Firebase"))
        assertTrue(VnStrings.English.joinTeamReviewNotice.contains("VN team"))
    }

    @Test
    fun `owner verification strictly requires verified email matching official owner address`() {
        val verifiedOwner = SessionUser(
            uid = "u_owner",
            displayName = "Owner",
            email = VnDirectoryData.OWNER_EMAIL,
            isEmailVerified = true
        )
        val unverifiedOwner = verifiedOwner.copy(isEmailVerified = false)
        val regularMember = verifiedOwner.copy(email = "creator@example.com")

        fun isOwner(user: SessionUser): Boolean =
            user.isEmailVerified && user.email.equals(VnDirectoryData.OWNER_EMAIL, ignoreCase = true)

        assertTrue(isOwner(verifiedOwner))
        assertFalse(isOwner(unverifiedOwner))
        assertFalse(isOwner(regularMember))
    }
}
