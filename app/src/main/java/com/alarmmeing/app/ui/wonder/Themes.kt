package com.alarmmeing.app.ui.wonder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.alarmmeing.app.R

data class Palette(
    val ink: Color, val night: Color, val plum: Color, val dusk: Color, val deepTeal: Color,
    val teal: Color, val mint: Color, val rose: Color, val magenta: Color, val violet: Color, val lavender: Color,
    val gold: Color, val goldDeep: Color, val goldDark: Color, val cream: Color, val text: Color, val textDim: Color,
)

/** How the clock faces are drawn in each theme. */
enum class Face { CLASSIC, COMPASS, GAUGE, HUD, PIXEL, FLORAL, SOFT, PEARL, GEAR, MINIMAL, DECO }

/** The little bits of wording that carry a theme's personality. */
data class Copy(
    val welcome: String,
    val delete: String,
    val banner: String,
    val flipHint: String,
    val dismiss: String,
    val empty: String,
)

typealias SceneDraw = DrawScope.(t: Float, vortex: Float, m: TextMeasurer) -> Unit

class WTheme(
    val id: String,
    val name: String,
    val blurb: String,
    val p: Palette,
    val display: FontFamily,
    val numbers: FontFamily,
    val body: FontFamily,
    val glyphs: List<String>,
    val quotes: List<String>,
    val ringQuote: String,
    val face: Face,
    val copy: Copy,
    /** Animated backdrop behind every screen. Null = the Wonderland composable. */
    val background: SceneDraw?,
    /** Centre-piece of the ringing screen. Null = Wonderland's characters. */
    val ring: SceneDraw?,
    /** Light paper-like backgrounds: dark status-bar icons. */
    val light: Boolean = false,
)

private const val VS = "\uFE0E" // text (not emoji) presentation

private fun ff(vararg fonts: Pair<Int, FontWeight>) = FontFamily(fonts.map { Font(it.first, it.second) })

object Themes {
    private val nunito = ff(R.font.nunito_regular to FontWeight.Normal, R.font.nunito_bold to FontWeight.Bold)

    val wonderland = WTheme(
        id = "wonderland", name = "Wonderland", blurb = "Pocket watches, playing cards and a rabbit hole",
        p = Palette(
            Color(0xFF0A0718), Color(0xFF140C2E), Color(0xFF2A1252), Color(0xFF3B1863), Color(0xFF0C2433),
            Color(0xFF2EE6C9), Color(0xFF8CFFE0), Color(0xFFFF5FA8), Color(0xFFD94BFF), Color(0xFF7B5CFF), Color(0xFFCBB8FF),
            Color(0xFFFFC76B), Color(0xFFC8892E), Color(0xFF8A5A12), Color(0xFFFFF4DE), Color(0xFFF5EFFF), Color(0xFFBDB2DE),
        ),
        display = WonderDisplay, numbers = WonderNumbers, body = WonderBody,
        glyphs = listOf("♥$VS", "♠$VS", "♦$VS", "♣$VS"),
        quotes = Quotes.all, ringQuote = Quotes.late, face = Face.CLASSIC,
        copy = Copy(
            welcome = "Down the rabbit hole", delete = "Off with its head!", banner = "Off with their heads!",
            flipHint = "tap to look through ↻", dismiss = "I’m up!  Dismiss", empty = "“Begin at the beginning…”",
        ),
        background = null, ring = null,
    )

    val campfire = WTheme(
        id = "campfire", name = "Campfire", blurb = "Pines, stars, fireflies and a crackling fire",
        p = Palette(
            Color(0xFF060A12), Color(0xFF0B1722), Color(0xFF13302C), Color(0xFF1F3A2E), Color(0xFF0E2A2A),
            Color(0xFF7FD1B9), Color(0xFFB8F2D8), Color(0xFFFF7A45), Color(0xFFFF5A36), Color(0xFF4C6B8A), Color(0xFFA9C1D9),
            Color(0xFFFFB547), Color(0xFFD9822B), Color(0xFF8A4B12), Color(0xFFFFF1DC), Color(0xFFF4EFE6), Color(0xFFB7C4BC),
        ),
        display = ff(R.font.camp_display to FontWeight.Normal),
        numbers = ff(R.font.camp_numbers to FontWeight.Normal),
        body = nunito,
        glyphs = listOf("▲$VS", "✦$VS", "☾$VS", "✧$VS"),
        quotes = listOf(
            "Early fire, early coffee, early trail.",
            "The best views come after the hardest climbs.",
            "Leave no trace. Take every sunrise.",
            "Pack light. Wake bright.",
        ),
        ringQuote = "Rise and shine, camper!", face = Face.COMPASS,
        copy = Copy(
            welcome = "Welcome to camp", delete = "Into the fire!", banner = "Heads up, camper!",
            flipHint = "tap to flip the map ↻", dismiss = "Rise & shine!  Dismiss", empty = "Pitch your first alarm.",
        ),
        background = { t, v, m -> campBackground(t, v, m) }, ring = { t, v, m -> campRing(t, v, m) },
    )

    val garage = WTheme(
        id = "garage", name = "Midnight Garage", blurb = "Neon highway, light trails and a revving tach",
        p = Palette(
            Color(0xFF040508), Color(0xFF0A0D14), Color(0xFF121826), Color(0xFF1B2436), Color(0xFF081820),
            Color(0xFF22D3EE), Color(0xFF7CF5FF), Color(0xFFFF2E4D), Color(0xFFFF3B8E), Color(0xFF3B5BFF), Color(0xFF9FB4D9),
            Color(0xFFFFB020), Color(0xFFE07A10), Color(0xFF7A3B00), Color(0xFFE8F1FF), Color(0xFFEEF3FF), Color(0xFF8E9BB3),
        ),
        display = ff(R.font.garage_display to FontWeight.Normal),
        numbers = ff(R.font.garage_numbers to FontWeight.Normal),
        body = ff(R.font.garage_body to FontWeight.Normal),
        glyphs = listOf("◆$VS", "▲$VS", "●$VS", "■$VS"),
        quotes = listOf("Green light. Go.", "Fuel up. Gear up. Go.", "Redline the day.", "Keys in. Engine on."),
        ringQuote = "Start your engine.", face = Face.GAUGE,
        copy = Copy(
            welcome = "Start your engine", delete = "Scrap it!", banner = "Check engine:",
            flipHint = "tap to flip ↻", dismiss = "Launch!  Dismiss", empty = "The garage is empty.",
        ),
        background = { t, v, m -> garageBackground(t, v, m) }, ring = { t, v, m -> garageRing(t, v, m) },
    )

    val space = WTheme(
        id = "space", name = "Mission Control", blurb = "Ringed planets, satellites and a launch",
        p = Palette(
            Color(0xFF02040A), Color(0xFF050B18), Color(0xFF0B1530), Color(0xFF13224A), Color(0xFF04202A),
            Color(0xFF39FFC8), Color(0xFFA6FFE8), Color(0xFFFF6B4A), Color(0xFFC86BFF), Color(0xFF4D7CFF), Color(0xFF9DB2FF),
            Color(0xFFFFC857), Color(0xFFE59A2F), Color(0xFF7C4A10), Color(0xFFE9F2FF), Color(0xFFEAF2FF), Color(0xFF8796B8),
        ),
        display = ff(R.font.space_display to FontWeight.Normal),
        numbers = ff(R.font.space_numbers to FontWeight.Normal),
        body = ff(R.font.space_body to FontWeight.Normal),
        glyphs = listOf("✦$VS", "◉$VS", "✧$VS", "⊕$VS"),
        quotes = listOf("All systems go.", "Ignition sequence start.", "Next stop: the stars.", "Orbit achieved. Coffee next."),
        ringQuote = "T-minus zero. Liftoff!", face = Face.HUD,
        copy = Copy(
            welcome = "Mission control online", delete = "Abort!", banner = "Houston, we have a problem:",
            flipHint = "tap for next orbit ↻", dismiss = "Liftoff!  Dismiss", empty = "No missions scheduled.",
        ),
        background = { t, v, m -> spaceBackground(t, v, m) }, ring = { t, v, m -> spaceRing(t, v, m) },
    )

    val arcade = WTheme(
        id = "arcade", name = "Pixel Arcade", blurb = "Synthwave sun, pixel aliens and coins",
        p = Palette(
            Color(0xFF07000F), Color(0xFF0D0221), Color(0xFF1A0538), Color(0xFF261447), Color(0xFF001A1F),
            Color(0xFF00F5D4), Color(0xFF9BFFEA), Color(0xFFFF206E), Color(0xFFF72585), Color(0xFF7209B7), Color(0xFFB8A9FF),
            Color(0xFFFFE600), Color(0xFFFFB000), Color(0xFF7A5A00), Color(0xFFF0F0FF), Color(0xFFF3F0FF), Color(0xFF9A8FC2),
        ),
        display = ff(R.font.arcade_display to FontWeight.Normal),
        numbers = ff(R.font.arcade_numbers to FontWeight.Normal),
        body = ff(R.font.arcade_body to FontWeight.Normal),
        glyphs = listOf("▲$VS", "■$VS", "●$VS", "✚$VS"),
        quotes = listOf("Insert coin to continue.", "Level up today.", "New high score incoming.", "Player 1 has entered the game."),
        ringQuote = "PRESS START", face = Face.PIXEL,
        copy = Copy(
            welcome = "Player 1, ready?", delete = "Game over!", banner = "Warning!",
            flipHint = "tap: next level ↻", dismiss = "Continue?  YES", empty = "Insert your first alarm.",
        ),
        background = { t, v, m -> arcadeBackground(t, v, m) }, ring = { t, v, m -> arcadeRing(t, v, m) },
    )

    val bloom = WTheme(
        id = "bloom", name = "Sakura Bloom", blurb = "Blossoms, butterflies and drifting petals",
        p = Palette(
            Color(0xFF1A0B16), Color(0xFF2A1024), Color(0xFF4A1D3E), Color(0xFF6B2D57), Color(0xFF2B1E3F),
            Color(0xFF8FE3CF), Color(0xFFC8FFF0), Color(0xFFFF8FB8), Color(0xFFFF5FA2), Color(0xFFB58CFF), Color(0xFFF3C6E3),
            Color(0xFFFFD7A8), Color(0xFFF0A878), Color(0xFF8A4E3A), Color(0xFFFFF0F5), Color(0xFFFFF3F8), Color(0xFFD9B3C8),
        ),
        display = ff(R.font.bloom_display to FontWeight.Normal),
        numbers = ff(R.font.bloom_numbers to FontWeight.Normal),
        body = ff(R.font.bloom_body to FontWeight.Normal),
        glyphs = listOf("✿$VS", "❀$VS", "❁$VS", "✾$VS"),
        quotes = listOf("Bloom where you are planted.", "Every petal opens in its own time.", "Soft mornings, bright days.", "Grow a little every day."),
        ringQuote = "Good morning, blossom.", face = Face.FLORAL,
        copy = Copy(
            welcome = "Good morning, blossom", delete = "Let it fall", banner = "Just so you know:",
            flipHint = "tap to turn the page ↻", dismiss = "I’m up!  Dismiss", empty = "Plant your first alarm.",
        ),
        background = { t, v, m -> bloomBackground(t, v, m) }, ring = { t, v, m -> bloomRing(t, v, m) },
    )

    val dream = WTheme(
        id = "dream", name = "Cotton Candy Sky", blurb = "Pastel clouds, balloons and a sleepy moon",
        p = Palette(
            Color(0xFF120B2A), Color(0xFF1C1240), Color(0xFF2E1F5E), Color(0xFF46307A), Color(0xFF1B2A55),
            Color(0xFF8EE8FF), Color(0xFFC9F6FF), Color(0xFFFFB3D9), Color(0xFFFF8AD8), Color(0xFFA98BFF), Color(0xFFDCCBFF),
            Color(0xFFFFE48A), Color(0xFFFFC85C), Color(0xFF8A6A1E), Color(0xFFFFF8FE), Color(0xFFFFF7FF), Color(0xFFCBB9EE),
        ),
        display = ff(R.font.dream_display to FontWeight.Normal),
        numbers = ff(R.font.dream_numbers to FontWeight.Normal),
        body = nunito,
        glyphs = listOf("♡$VS", "★$VS", "☾$VS", "☁$VS"),
        quotes = listOf("Dream big, wake bright.", "Today is a blank sky.", "Float through the day.", "Sprinkle a little sunshine."),
        ringQuote = "Up, up and away!", face = Face.SOFT,
        copy = Copy(
            welcome = "Hello, dreamer", delete = "Poof!", banner = "Psst!",
            flipHint = "tap to float over ↻", dismiss = "I’m awake!  Dismiss", empty = "Make a wish with +.",
        ),
        background = { t, v, m -> dreamBackground(t, v, m) }, ring = { t, v, m -> dreamRing(t, v, m) },
    )

    val lagoon = WTheme(
        id = "lagoon", name = "Mermaid Lagoon", blurb = "Sun rays, jellyfish, bubbles and pearls",
        p = Palette(
            Color(0xFF021018), Color(0xFF04202E), Color(0xFF0A3346), Color(0xFF11506A), Color(0xFF062A36),
            Color(0xFF4FF0E0), Color(0xFFB6FFF6), Color(0xFFFF9EC7), Color(0xFFE36BD6), Color(0xFF8C7BFF), Color(0xFFCFC2FF),
            Color(0xFFF7E3B0), Color(0xFFD8B67A), Color(0xFF7A5E2E), Color(0xFFF4FFFD), Color(0xFFEFFFFD), Color(0xFF9CC8CF),
        ),
        display = ff(R.font.lagoon_display to FontWeight.Normal),
        numbers = ff(R.font.bloom_numbers to FontWeight.Normal),
        body = ff(R.font.lagoon_body to FontWeight.Normal),
        glyphs = listOf("❂$VS", "≋$VS", "✺$VS", "◌$VS"),
        quotes = listOf("Go with the flow, wake with the tide.", "Shine like a pearl today.", "Deep breath. Dive in.", "Make waves."),
        ringQuote = "Rise with the tide!", face = Face.PEARL,
        copy = Copy(
            welcome = "Dive in", delete = "Wash it away", banner = "Ahoy!",
            flipHint = "tap to turn the tide ↻", dismiss = "Surface!  Dismiss", empty = "Make a splash with +.",
        ),
        background = { t, v, m -> lagoonBackground(t, v, m) }, ring = { t, v, m -> lagoonRing(t, v, m) },
    )

    val steam = WTheme(
        id = "steam", name = "Brass & Steam", blurb = "Turning gears, pistons and an airship",
        p = Palette(
            Color(0xFF0E0905), Color(0xFF1A120B), Color(0xFF2B1D12), Color(0xFF3D2A18), Color(0xFF1B2220),
            Color(0xFF7FB8A4), Color(0xFFBFE3D3), Color(0xFFE0613B), Color(0xFFC2452D), Color(0xFF6B5A8E), Color(0xFFC9B9A6),
            Color(0xFFE8B04B), Color(0xFFB87D2A), Color(0xFF6B4513), Color(0xFFF6E7C8), Color(0xFFF5E9D2), Color(0xFFB8A386),
        ),
        display = ff(R.font.steam_display to FontWeight.Normal),
        numbers = ff(R.font.steam_numbers to FontWeight.Normal),
        body = ff(R.font.steam_body to FontWeight.Normal),
        glyphs = listOf("⚙$VS", "✠$VS", "❖$VS", "⚜$VS"),
        quotes = listOf("Wind the gears, light the boilers.", "Brass, steam and a brand-new day.", "Every cog turns in its own time.", "Full pressure, full speed."),
        ringQuote = "Full steam ahead!", face = Face.GEAR,
        copy = Copy(
            welcome = "Full steam ahead", delete = "Scrap it for parts", banner = "Pressure warning:",
            flipHint = "tap to turn the dial ↻", dismiss = "Full steam!  Dismiss", empty = "Wind up your first alarm.",
        ),
        background = { t, v, m -> steamBackground(t, v, m) }, ring = { t, v, m -> steamRing(t, v, m) },
    )

    val lantern = WTheme(
        id = "lantern", name = "Lantern Night", blurb = "Sky lanterns, a still lake and fireworks",
        p = Palette(
            Color(0xFF050414), Color(0xFF0B0A26), Color(0xFF1A1240), Color(0xFF2A1A55), Color(0xFF0A1C36),
            Color(0xFF5FD6FF), Color(0xFFBDEFFF), Color(0xFFFF5E5B), Color(0xFFFF7AA2), Color(0xFF8E6BFF), Color(0xFFC8BFF2),
            Color(0xFFFFC24D), Color(0xFFFF9A3D), Color(0xFF8A4A10), Color(0xFFFFF2D9), Color(0xFFFFF4E6), Color(0xFFB9AFD9),
        ),
        display = ff(R.font.lantern_display to FontWeight.Normal),
        numbers = ff(R.font.lantern_numbers to FontWeight.Normal),
        body = nunito,
        glyphs = listOf("✺$VS", "❂$VS", "✹$VS", "✷$VS"),
        quotes = listOf("Every light rises in its time.", "Make a wish. Then make it happen.", "Brighten someone’s day today.", "Let the small worries float away."),
        ringQuote = "Light up the day!", face = Face.SOFT,
        copy = Copy(
            welcome = "Light the night", delete = "Let it drift away", banner = "A small note:",
            flipHint = "tap to see the far shore ↻", dismiss = "Let’s go!  Dismiss", empty = "Light your first alarm.",
        ),
        background = { t, v, m -> lanternBackground(t, v, m) }, ring = { t, v, m -> lanternRing(t, v, m) },
    )

    val all: List<WTheme> by lazy { listOf(wonderland, campfire, garage, space, arcade, bloom, dream, lagoon, steam, lantern) + MoreThemes.list }

    fun byId(id: String?): WTheme = all.firstOrNull { it.id == id } ?: wonderland

    /** Set from the saved settings (Store); everything that draws reads it. */
    var currentId by mutableStateOf("wonderland")

    /** Set only while a preview of another theme is being drawn (always on the UI thread). */
    @Volatile var override: WTheme? = null
    val current: WTheme get() = override ?: byId(currentId)

    inline fun <T> drawWith(theme: WTheme, block: () -> T): T {
        val prev = override
        override = theme
        try {
            return block()
        } finally {
            override = prev
        }
    }
}
