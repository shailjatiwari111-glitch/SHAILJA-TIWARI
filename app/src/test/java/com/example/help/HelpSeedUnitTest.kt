package com.example.help

import com.example.FeatureFlags
import com.example.data.datasource.HelpSeed
import com.example.data.datasource.KnowYourLawSeed
import com.example.data.local.UrlSecurityValidator
import com.example.ui.components.help.filterHelplines
import com.example.ui.components.help.formatVerifiedDate
import com.example.ui.components.help.isVerifiedStale
import com.example.ui.components.help.parseIsoEpochDays
import com.example.ui.components.help.spokenNumber
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HelpSeedUnitTest {

  private val isoDateRegex = Regex("""\d{4}-\d{2}-\d{2}""")

  @Test
  fun `golden helpline numbers and altNumbers remain locked`() {
    val byId = HelpSeed.helplines.associateBy { it.id }
    assertEquals(11, byId.size)

    assertEquals("112" to null, byId.getValue("h_112").let { it.number to it.altNumber })
    assertEquals("1930" to null, byId.getValue("h_1930").let { it.number to it.altNumber })
    assertEquals("181" to null, byId.getValue("h_181").let { it.number to it.altNumber })
    assertEquals("14490" to "7827170170", byId.getValue("h_14490").let { it.number to it.altNumber })
    assertEquals("1098" to null, byId.getValue("h_1098").let { it.number to it.altNumber })
    assertEquals("1933" to null, byId.getValue("h_1933").let { it.number to it.altNumber })
    assertEquals("14446" to null, byId.getValue("h_14446").let { it.number to it.altNumber })
    assertEquals("15100" to null, byId.getValue("h_15100").let { it.number to it.altNumber })
    assertEquals("1915" to "1800-11-4000", byId.getValue("h_1915").let { it.number to it.altNumber })
    assertEquals("14416" to "1800-891-4416", byId.getValue("h_14416").let { it.number to it.altNumber })
    assertEquals("14567" to null, byId.getValue("h_14567").let { it.number to it.altNumber })
  }

  @Test
  fun `help seed integrity checks ids, sortOrder, situations, URLs, and lesson links`() {
    val helplines = HelpSeed.helplines
    assertEquals(helplines.size, helplines.map { it.id }.toSet().size)
    assertEquals(helplines.size, helplines.map { it.sortOrder }.toSet().size)
    assertEquals("h_112", helplines.minByOrNull { it.sortOrder }?.id)

    helplines.forEach { helpline ->
      assertTrue("Hours blank for ${helpline.id}", helpline.hours.isNotBlank())
      assertTrue("whenToCall blank for ${helpline.id}", helpline.whenToCall.isNotBlank())
      assertTrue(
        "Invalid verifiedDate '${helpline.verifiedDate}' for ${helpline.id}",
        isoDateRegex.matches(helpline.verifiedDate)
      )
      assertNotNull(
        "officialUrl rejected for ${helpline.id}: ${helpline.officialUrl}",
        UrlSecurityValidator.validateHelplineSiteUrl(helpline.officialUrl)
      )
      assertNotNull(
        "sourceUrl rejected for ${helpline.id}: ${helpline.sourceUrl}",
        UrlSecurityValidator.validateHelplineSiteUrl(helpline.sourceUrl)
      )
    }

    val helplineIds = helplines.map { it.id }.toSet()
    val situations = HelpSeed.situations
    assertEquals(10, situations.size)
    assertEquals(situations.size, situations.map { it.id }.toSet().size)
    situations.forEach { sit ->
      assertTrue("Situation ${sit.id} missing helplines", sit.helplineIds.isNotEmpty())
      assertTrue("Situation ${sit.id} missing firstSteps", sit.firstSteps.isNotEmpty())
      sit.helplineIds.forEach { hid ->
        assertTrue("Situation ${sit.id} references unknown helpline $hid", hid in helplineIds)
      }
    }

    val kylLessonIds = KnowYourLawSeed.units.flatMap { it.lessons }.map { it.id }.toSet()
    val situationIds = situations.map { it.id }.toSet()
    HelpSeed.lessonHelp.forEach { (lessonId, situationId) ->
      assertTrue("lessonHelp key $lessonId missing in KnowYourLawSeed", lessonId in kylLessonIds)
      assertTrue("lessonHelp value $situationId missing in HelpSeed.situations", situationId in situationIds)
    }
  }

  @Test
  fun `validateHelplineSiteUrl enforces exact https allowlist and rejects spoofs`() {
    HelpSeed.helplines.forEach { helpline ->
      assertNotNull(UrlSecurityValidator.validateHelplineSiteUrl(helpline.officialUrl))
      assertNotNull(UrlSecurityValidator.validateHelplineSiteUrl(helpline.sourceUrl))
    }

    assertNotNull(UrlSecurityValidator.validateHelplineSiteUrl("https://sub.pib.gov.in/test"))

    assertNull(UrlSecurityValidator.validateHelplineSiteUrl("http://nalsa.gov.in"))
    assertNull(UrlSecurityValidator.validateHelplineSiteUrl("https://user:pass@nalsa.gov.in"))
    assertNull(UrlSecurityValidator.validateHelplineSiteUrl("https://nalsa.gov.in.evil.com"))
    assertNull(UrlSecurityValidator.validateHelplineSiteUrl("https://evil-nalsa.gov.in"))
    assertNull(UrlSecurityValidator.validateHelplineSiteUrl("javascript:alert(1)"))
    assertNull(UrlSecurityValidator.validateHelplineSiteUrl("intent://112.gov.in/#Intent;end"))
    assertNull(UrlSecurityValidator.validateHelplineSiteUrl("https://nalsa.gov.in/foo bar"))
    assertNull(UrlSecurityValidator.validateHelplineSiteUrl("https://nalsa.gov.in/" + "a".repeat(500)))
  }

  @Test
  fun `staleness check triggers strictly after 120 days`() {
    val verifiedDate = "2026-12-13"
    val verifiedEpochDays = parseIsoEpochDays(verifiedDate)!!

    assertFalse(isVerifiedStale(verifiedDate, nowEpochDays = verifiedEpochDays + 119L))
    assertFalse(isVerifiedStale(verifiedDate, nowEpochDays = verifiedEpochDays + 120L))
    assertTrue(isVerifiedStale(verifiedDate, nowEpochDays = verifiedEpochDays + 121L))
    assertEquals("13 Dec 2026", formatVerifiedDate(verifiedDate))
  }

  @Test
  fun `search filter matches fraud, women, drugs, 112 and returns empty for unmatched query`() {
    val fraud = filterHelplines(HelpSeed.helplines, "fraud", null, HelpSeed.situations)
    assertTrue(fraud.any { it.id == "h_1930" })

    val women = filterHelplines(HelpSeed.helplines, "women", null, HelpSeed.situations)
    assertTrue(women.any { it.id == "h_181" })
    assertTrue(women.any { it.id == "h_14490" })

    val drugs = filterHelplines(HelpSeed.helplines, "drugs", null, HelpSeed.situations)
    assertTrue(drugs.any { it.id == "h_1933" })

    val emergency = filterHelplines(HelpSeed.helplines, "112", null, HelpSeed.situations)
    assertTrue(emergency.any { it.id == "h_112" })

    val empty = filterHelplines(HelpSeed.helplines, "xyznonexistent999", null, HelpSeed.situations)
    assertTrue(empty.isEmpty())
  }

  @Test
  fun `spokenNumber separates digits for screen readers and enableHelpSafety is enabled`() {
    assertEquals("1 9 3 0", spokenNumber("1930"))
    assertEquals("1 8 0 0 8 9 1 4 4 1 6", spokenNumber("1800-891-4416"))
    assertTrue(FeatureFlags.enableHelpSafety)
  }
}
