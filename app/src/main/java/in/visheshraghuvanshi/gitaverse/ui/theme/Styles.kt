package `in`.visheshraghuvanshi.gitaverse.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppStyle

/** Phones: a floating pill over the page, or a full-width bar docked to the bottom edge with every label shown. */
enum class NavBarStyle { Floating, Docked }

val LocalNavBarStyle = staticCompositionLocalOf { NavBarStyle.Floating }

/** What a style changes besides its starting colours and font. */
val AppStyle.cornerScale: Float
    get() = when (this) {
        AppStyle.GitaVerse -> 1f
        AppStyle.Manuscript -> 0.15f // nearly square, like a printed page
        AppStyle.Minimal -> 0.45f
        AppStyle.Soft -> 1.25f
    }

val AppStyle.navBar: NavBarStyle
    get() = when (this) {
        AppStyle.GitaVerse, AppStyle.Soft -> NavBarStyle.Floating
        AppStyle.Manuscript, AppStyle.Minimal -> NavBarStyle.Docked
    }
