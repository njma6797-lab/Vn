package com.example.data

object VnDirectoryData {
    const val OFFICIAL_DOMAIN = "https://vndigital.duckdns.org"
    const val OWNER_EMAIL = "njma6797@gmail.com"

    val categories: Map<String, List<String>> = linkedMapOf(
        "Digital Marketing" to listOf(
            "Digital Marketing Specialist",
            "Social Media Manager",
            "Media Buyer",
            "Performance Marketer",
            "SEO Specialist",
            "Marketing Strategist",
            "Growth Marketer",
            "Marketing Analyst"
        ),
        "Creative Advertising" to listOf(
            "Creative Director",
            "Advertising Specialist",
            "Creative Strategist",
            "Campaign Manager",
            "Art Director",
            "Copywriter",
            "Brand Strategist"
        ),
        "Design" to listOf(
            "Graphic Designer",
            "UI/UX Designer",
            "Web Designer",
            "Motion Designer",
            "Brand Identity Designer",
            "Illustrator",
            "3D Designer"
        ),
        "Photography" to listOf(
            "Photographer",
            "Product Photographer",
            "Fashion Photographer",
            "Commercial Photographer",
            "Photo Editor",
            "Retoucher"
        ),
        "Video & Content" to listOf(
            "Video Editor",
            "Videographer",
            "Content Creator",
            "Video Producer",
            "Creative Producer",
            "Scriptwriter"
        )
    )

    val allCategoryNames: List<String> = categories.keys.toList()
    val allSpecializations: List<String> = categories.values.flatten()

    val countries: List<String> = listOf(
        "United Kingdom",
        "United Arab Emirates",
        "United States",
        "Saudi Arabia",
        "Germany",
        "France",
        "Netherlands",
        "Canada",
        "Japan",
        "Singapore",
        "Spain",
        "Italy",
        "Egypt",
        "Jordan",
        "Qatar",
        "Kuwait",
        "Australia",
        "Switzerland",
        "Sweden"
    )
}
