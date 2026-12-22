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

    // Curated reference directory used strictly in local GitHub mode (when google-services.json is absent)
    val starterProfiles: List<PublicProfile> = listOf(
        PublicProfile(
            id = "vn_dir_1",
            userId = "vn_dir_1",
            fullName = "Elena Vance",
            username = "elenavance",
            headline = "Global Creative Director • Luxury & Technology Campaigns",
            bio = "Leading international launch systems across London, Milan, and Tokyo for design-driven brands.",
            category = "Creative Advertising",
            specialization = "Creative Director",
            skills = listOf("Art Direction", "Brand Strategy", "Campaigns", "Film Direction"),
            country = "United Kingdom",
            availability = "available",
            verificationLevel = "vn_team",
            portfolioCount = 14,
            followersCount = 0
        ),
        PublicProfile(
            id = "vn_dir_2",
            userId = "vn_dir_2",
            fullName = "Tariq Al-Mansoor",
            username = "tariqmedia",
            headline = "Performance Marketer & Growth Lead",
            bio = "Scaling full-funnel paid acquisition and creative testing frameworks across EMEA and North America.",
            category = "Digital Marketing",
            specialization = "Performance Marketer",
            skills = listOf("Media Buying", "Creative Testing", "Analytics", "SEO"),
            country = "United Arab Emirates",
            availability = "open_to_offers",
            verificationLevel = "professional",
            portfolioCount = 9,
            followersCount = 0
        ),
        PublicProfile(
            id = "vn_dir_3",
            userId = "vn_dir_3",
            fullName = "Hana Takahashi",
            username = "hanamotion",
            headline = "3D & Motion Designer • Spatial Brand Systems",
            bio = "Crafting tactile kinetic typography, glass shader systems, and launch films for global software studios.",
            category = "Design",
            specialization = "3D Designer",
            skills = listOf("Cinema 4D", "Octane", "Motion Design", "Figma"),
            country = "Japan",
            availability = "available",
            verificationLevel = "identity",
            portfolioCount = 11,
            followersCount = 0
        ),
        PublicProfile(
            id = "vn_dir_4",
            userId = "vn_dir_4",
            fullName = "Lucas Meyer",
            username = "lucasmeyer",
            headline = "Commercial & Product Photographer",
            bio = "High-contrast studio lighting, architectural shadows, and editorial luxury product campaigns.",
            category = "Photography",
            specialization = "Commercial Photographer",
            skills = listOf("Studio Lighting", "Product Photography", "Retouching", "Color Grading"),
            country = "Germany",
            availability = "booked",
            verificationLevel = "professional",
            portfolioCount = 18,
            followersCount = 0
        )
    )

    val starterPosts: List<FeedPost> = listOf(
        FeedPost(
            id = "post_spot_1",
            authorId = "vn_dir_1",
            authorName = "Elena Vance",
            authorUsername = "elenavance",
            authorHeadline = "Global Creative Director",
            authorVerification = "vn_team",
            category = "Creative Advertising",
            postType = "case_study",
            title = "Architectural Restraint in Luxury Digital Launch Films",
            body = "Minimal obsidian framing, single-source crimson rim lighting, and disciplined negative space cut viewer drop-off and lifted brand recall across three markets.",
            imageKey = "cover",
            likesCount = 0,
            commentsCount = 0
        ),
        FeedPost(
            id = "post_spot_2",
            authorId = "vn_dir_3",
            authorName = "Hana Takahashi",
            authorUsername = "hanamotion",
            authorHeadline = "3D & Motion Designer",
            authorVerification = "identity",
            category = "Design",
            postType = "project",
            title = "Glass Plane Typography — Modular System V2",
            body = "Exploring translucent smoked-glass UI layers paired with crisp hairline vectors for our upcoming product showcase.",
            imageKey = "digital",
            likesCount = 0,
            commentsCount = 0
        )
    )

    val starterProjects: List<PortfolioProject> = listOf(
        PortfolioProject(
            id = "proj_1",
            ownerId = "vn_dir_1",
            ownerName = "Elena Vance",
            slug = "obsidian-identity-system",
            title = "Obsidian Identity System",
            category = "Design",
            description = "End-to-end packaging, crimson-edged stationery, and global visual language built for an architectural fragrance house.",
            clientType = "Luxury Retail",
            tools = listOf("Illustrator", "InDesign", "Blender"),
            skills = listOf("Brand Identity", "Packaging", "Art Direction"),
            imageKey = "branding",
            visibility = "public",
            featured = true
        ),
        PortfolioProject(
            id = "proj_2",
            ownerId = "vn_dir_4",
            ownerName = "Lucas Meyer",
            slug = "noir-crimson-campaign",
            title = "Noir & Crimson Studio Series",
            category = "Photography",
            description = "Editorial product campaign captured on 35mm aesthetics with single-tube red architectural lighting.",
            clientType = "Beauty & Fragrance",
            tools = listOf("Capture One", "Photoshop"),
            skills = listOf("Commercial Photography", "Lighting", "Retouching"),
            imageKey = "campaign",
            visibility = "public",
            featured = true
        ),
        PortfolioProject(
            id = "proj_3",
            ownerId = "vn_dir_3",
            ownerName = "Hana Takahashi",
            slug = "spatial-grid-motion",
            title = "Spatial Grid Motion Language",
            category = "Video & Content",
            description = "3D kinetic system developed for keynote reveals and interactive product trailers.",
            clientType = "Consumer Technology",
            tools = listOf("Cinema 4D", "After Effects", "Figma"),
            skills = listOf("Motion Design", "3D Rendering", "UI Systems"),
            imageKey = "digital",
            visibility = "public",
            featured = false
        )
    )

    val starterJobs: List<JobListing> = listOf(
        JobListing(
            id = "job_1",
            posterId = "vn_dir_1",
            companyName = "VN Digital Studio",
            title = "Senior Brand Identity Designer",
            specialization = "Brand Identity Designer",
            description = "Lead international visual identity systems, typography direction, and pitch decks for luxury and tech partners.",
            requiredSkills = listOf("Brand Identity", "Typography", "Figma", "Art Direction"),
            country = "Remote",
            workMode = "remote",
            compensationRange = "Contract • Competitive",
            status = "open"
        ),
        JobListing(
            id = "job_2",
            posterId = "vn_dir_2",
            companyName = "Northstar Media Group",
            title = "Performance Creative Strategist",
            specialization = "Creative Strategist",
            description = "Bridge paid acquisition insights with high-converting short-form ad concepts across European and MENA launches.",
            requiredSkills = listOf("Creative Strategy", "Media Buying", "Copywriting"),
            country = "United Arab Emirates",
            workMode = "hybrid",
            compensationRange = "Full-time",
            status = "open"
        )
    )
}
