package com.example.util

import java.text.Normalizer

/**
 * Flexible multi-token, typo-tolerant, bilingual (EN/AR) search & discipline filter helpers.
 */
object VnSearchUtils {
    val DISCIPLINE_FILTERS = listOf(
        "All",
        "Motion Graphics",
        "UI/UX",
        "Direction",
        "Copywriting"
    )

    val PORTFOLIO_DISCIPLINE_FILTERS = listOf(
        "All",
        "Motion Graphics",
        "UI/UX",
        "Direction",
        "Copywriting",
        "Advertising",
        "Branding",
        "Photography"
    )

    private val synonymGroups = listOf(
        listOf("motion", "motion graphics", "animation", "3d", "after effects", "cinema 4d", "video", "موشن", "حركة", "انيميشن"),
        listOf("ui", "ux", "ui/ux", "uiux", "figma", "product design", "web design", "واجهة", "تجربة مستخدم"),
        listOf("direction", "director", "creative director", "art director", "film director", "اخراج", "مخرج"),
        listOf("copywriting", "copywriter", "scriptwriter", "writer", "content", "كتابة", "محتوى", "نصوص"),
        listOf("branding", "brand", "identity", "logo", "packaging", "هوية", "براند"),
        listOf("advertising", "ads", "campaign", "marketing", "اعلان", "حملة", "تسويق"),
        listOf("photography", "photographer", "photo", "retouch", "تصوير", "مصور")
    )

    fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("[\\u0300-\\u036f\\u0617-\\u061A\\u064B-\\u0652\\u0640]"), "")
            .replace(Regex("[أإآٱ]"), "ا")
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .replace(Regex("[^a-z0-9\\u0600-\\u06ff\\s/+]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun expandSynonyms(token: String): Set<String> {
        val out = mutableSetOf(token)
        for (group in synonymGroups) {
            if (group.any { term ->
                    val n = normalize(term)
                    n == token || n.contains(token) || (token.length >= 3 && token.contains(n))
                }
            ) {
                group.forEach { out.add(normalize(it)) }
            }
        }
        return out
    }

    private fun editDistanceAtMostOne(a: String, b: String): Boolean {
        if (kotlin.math.abs(a.length - b.length) > 1) return false
        var diffs = 0
        var i = 0
        var j = 0
        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) {
                i++
                j++
            } else {
                diffs++
                if (diffs > 1) return false
                if (a.length > b.length) i++
                else if (b.length > a.length) j++
                else {
                    i++
                    j++
                }
            }
        }
        if (i < a.length || j < b.length) diffs++
        return diffs <= 1
    }

    fun fuzzyMatches(query: String, vararg fields: String): Boolean {
        val qNorm = normalize(query)
        if (qNorm.isEmpty()) return true
        val hay = normalize(fields.filter { it.isNotBlank() }.joinToString(" "))
        if (hay.isEmpty()) return false
        if (hay.contains(qNorm)) return true

        val hayWords = hay.split(' ').filter { it.isNotBlank() }
        val tokens = qNorm.split(' ').filter { it.isNotBlank() }
        return tokens.all { token ->
            expandSynonyms(token).any { cand ->
                hay.contains(cand) ||
                    (cand.length >= 4 && hayWords.any { w -> w.length >= 3 && editDistanceAtMostOne(cand, w) })
            }
        }
    }

    fun matchesDiscipline(filter: String, vararg fields: String): Boolean {
        if (filter == "All" || filter.isBlank()) return true
        val hay = normalize(fields.filter { it.isNotBlank() }.joinToString(" "))
        return when (filter) {
            "Motion Graphics" -> Regex("(motion|animat|3d|after effects|cinema 4d|vfx|video|موشن|حركه|انيميشن)").containsMatchIn(hay)
            "UI/UX" -> Regex("(ui|ux|figma|product design|interface|web design|wireframe|prototype|واجهه|تجربه مستخدم)").containsMatchIn(hay)
            "Direction" -> Regex("(director|direction|art director|creative director|campaign lead|اخراج|مخرج)").containsMatchIn(hay)
            "Copywriting" -> Regex("(copywrit|scriptwrit|writer|content|storytell|caption|كتابه|محتوي|نصوص)").containsMatchIn(hay)
            "Advertising" -> Regex("(advert|campaign|marketing|media buy|growth|اعلان|حمله|تسويق)").containsMatchIn(hay)
            "Branding" -> Regex("(brand|identity|logo|packaging|typography|هويه|براند)").containsMatchIn(hay)
            "Photography" -> Regex("(photo|retouch|studio|editorial|shoot|تصوير|مصور)").containsMatchIn(hay)
            else -> hay.contains(normalize(filter))
        }
    }
}
