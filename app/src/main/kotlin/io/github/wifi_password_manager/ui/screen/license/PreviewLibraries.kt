package io.github.wifi_password_manager.ui.screen.license

import com.mikepenz.aboutlibraries.entity.Developer
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.entity.License

val apache2 =
    License(
        name = "Apache License 2.0",
        url = "https://www.apache.org/licenses/LICENSE-2.0",
        licenseContent =
            """
            Apache License
            Version 2.0, January 2004
            http://www.apache.org/licenses/

            TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
            """
                .trimIndent(),
        hash = "apache2",
    )

val mit =
    License(
        name = "MIT License",
        url = "https://opensource.org/licenses/MIT",
        licenseContent =
            """
            Copyright <YEAR> <COPYRIGHT HOLDER>

            Permission is hereby granted, free of charge, to any person obtaining a copy.
            """
                .trimIndent(),
        hash = "mit",
    )

private val jetbrainsTeam =
    Developer(name = "Kotlin Team", organisationUrl = "https://www.jetbrains.com")

private fun mockLibrary(
    name: String,
    version: String,
    developers: List<Developer>,
    licenses: Set<License>,
    website: String? = null,
) =
    Library(
        uniqueId = name,
        artifactVersion = version,
        name = name,
        description = null,
        website = website,
        developers = developers,
        organization = null,
        scm = null,
        licenses = licenses,
    )

val mockLibraries =
    listOf(
        mockLibrary(
            name = "Activity",
            version = "1.13.0",
            developers =
                listOf(Developer(name = "The Android Open Source Project", organisationUrl = null)),
            licenses = setOf(apache2),
            website = "https://developer.android.com/jetpack/androidx/releases/activity",
        ),
        mockLibrary(
            name = "Shizuku API",
            version = "13.1.5",
            developers = listOf(Developer(name = "Rikka", organisationUrl = null)),
            licenses = setOf(mit),
            website = "https://github.com/RikkaApps/Shizuku-API",
        ),
        mockLibrary(
            name = "HiddenApiRefine",
            version = "4.4.0",
            developers = listOf(Developer(name = "Kr328 & RikkaW", organisationUrl = null)),
            licenses = setOf(mit),
            website = "https://github.com/RikkaApps/HiddenApiRefinePlugin",
        ),
        mockLibrary(
            name = "Fake Library",
            version = "0.0.1",
            developers = listOf(Developer(name = "Unknown", organisationUrl = null)),
            licenses = emptySet(),
            website = "https://example.com",
        ),
        mockLibrary(
            name = "Kotlin Standard Library",
            version = "2.5.0",
            developers = listOf(jetbrainsTeam),
            licenses = setOf(apache2),
            website = "https://kotlinlang.org",
        ),
        mockLibrary(
            name = "kotlinx.serialization",
            version = "1.13.0",
            developers = listOf(jetbrainsTeam),
            licenses = setOf(apache2),
            website = "https://github.com/Kotlin/kotlinx.serialization",
        ),
    )
