package com.alarmmeing.app.ui.wonder

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.alarmmeing.app.R

// Generated layout, hand-tuned values: twenty more worlds for AlarmMEing.

private const val VS = "\uFE0E"
private fun ff(vararg fonts: Pair<Int, FontWeight>) = FontFamily(fonts.map { Font(it.first, it.second) })
private fun c(hex: String) = Color(("FF" + hex).toLong(16))
private fun pal(vararg h: String) = Palette(
    c(h[0]), c(h[1]), c(h[2]), c(h[3]), c(h[4]), c(h[5]), c(h[6]), c(h[7]), c(h[8]),
    c(h[9]), c(h[10]), c(h[11]), c(h[12]), c(h[13]), c(h[14]), c(h[15]), c(h[16]),
)

object MoreThemes {
    private val nunito = ff(R.font.nunito_regular to FontWeight.Normal, R.font.nunito_bold to FontWeight.Bold)
    private val outfit = ff(R.font.outfit_regular to FontWeight.Normal, R.font.outfit_medium to FontWeight.Medium, R.font.outfit_semibold to FontWeight.SemiBold, R.font.outfit_bold to FontWeight.Bold)

    val paper = WTheme(
        id = "paper", name = "Paper Cut", blurb = "Layered paper hills, folded planes and a zig-zag sun",
        p = pal("F3EBDD", "FBF6EC", "EADFCB", "E2D3BA", "D8E6DE", "3F8F86", "6FB5A8", "D9604A", "C2456B", "6A5ACD", "8A7FB0", "D9822B", "C06A1A", "E0A050", "2A2420", "2E2823", "6E6458"),
        display = ff(R.font.paper_display to FontWeight.Normal),
        numbers = ff(R.font.paper_display to FontWeight.Normal),
        body = ff(R.font.paper_body to FontWeight.Normal),
        glyphs = listOf("✎$VS", "✂$VS", "✈$VS", "☁$VS"),
        quotes = listOf("Fold the morning into something good.", "Every day is a blank page.", "Cut out the snooze.", "Sketch it, then make it real."),
        ringQuote = "Up, up and away!", face = Face.MINIMAL,
        copy = Copy("Good morning, doodler", "Crumpled!", "Margin note:", "tap to unfold ↻", "Take off!  Dismiss", "A blank page. Add an alarm."),
        background = { t, v, m -> paperBackground(t, v, m) }, ring = { t, v, m -> paperRing(t, v, m) },
        light = true,
    )

    val noir = WTheme(
        id = "noir", name = "Film Noir", blurb = "Venetian blinds, rain on the city and a 35mm countdown",
        p = pal("050505", "0C0C0C", "1A1A1A", "262626", "141414", "BDBDBD", "E6E6E6", "D0D0D0", "9A9A9A", "707070", "A8A8A8", "E8E8E8", "BDBDBD", "5A5A5A", "F2F2F2", "EDEDED", "8C8C8C"),
        display = ff(R.font.noir_display to FontWeight.Normal),
        numbers = ff(R.font.noir_display to FontWeight.Normal),
        body = ff(R.font.noir_body to FontWeight.Normal),
        glyphs = listOf("◐$VS", "◑$VS", "●$VS", "○$VS"),
        quotes = listOf("The city never sleeps. Neither should you, for long.", "Every case starts with getting out of bed.", "Coffee, black. Like the night.", "Somewhere, a clock is ticking. It's this one."),
        ringQuote = "Roll film.", face = Face.MINIMAL,
        copy = Copy("The night is young", "Case closed.", "A tip came in:", "tap to flip the photo ↻", "Cut!  Dismiss", "No leads yet. Add an alarm."),
        background = { t, v, m -> noirBackground(t, v, m) }, ring = { t, v, m -> noirRing(t, v, m) },
        light = false,
    )

    val coffee = WTheme(
        id = "coffee", name = "Coffee Break", blurb = "Sunbeams, a trailing plant and a fresh warm mug",
        p = pal("F5ECE0", "FCF6EE", "EEDFCC", "E5D1BA", "DCE7DA", "6B8F5E", "8FB07F", "D9775B", "C25A4A", "8A5AA8", "A88FB8", "D9775B", "B85C44", "6B3A1C", "3A2418", "3A2A20", "7A6656"),
        display = ff(R.font.coffee_display to FontWeight.Normal),
        numbers = ff(R.font.coffee_display to FontWeight.Normal),
        body = nunito,
        glyphs = listOf("♡$VS", "☼$VS", "✿$VS", "♨$VS"),
        quotes = listOf("But first, coffee.", "Slow mornings are still mornings.", "Take it one sip at a time.", "Today is brewing."),
        ringQuote = "Fresh pot's ready.", face = Face.SOFT,
        copy = Copy("Good morning, sunshine", "Spilled it!", "Gentle reminder:", "tap to flip the cup ↻", "I'm up!  Dismiss", "Nothing brewing yet."),
        background = { t, v, m -> coffeeBackground(t, v, m) }, ring = { t, v, m -> coffeeRing(t, v, m) },
        light = true,
    )

    val luxury = WTheme(
        id = "luxury", name = "Black Gold", blurb = "Marble, gilded deco lines and a turning diamond",
        p = pal("060504", "0E0B08", "1A150F", "241C14", "14110C", "C9A96E", "E8D5A8", "E8C987", "D4AF37", "8A7350", "B8A27A", "D4AF37", "B08D2A", "6B5418", "F5E9D0", "F2EADB", "A89A84"),
        display = ff(R.font.lux_display to FontWeight.Normal),
        numbers = ff(R.font.lux_numbers to FontWeight.Normal),
        body = outfit,
        glyphs = listOf("◆$VS", "◇$VS", "✦$VS", "❖$VS"),
        quotes = listOf("Excellence is a habit, formed at dawn.", "Rise like you own the place.", "Quiet luxury: waking on time.", "Polish the day."),
        ringQuote = "Your morning awaits.", face = Face.DECO,
        copy = Copy("Good evening", "Discarded.", "A word, if you please:", "tap to turn ↻", "Indeed.  Dismiss", "An empty vault. Add an alarm."),
        background = { t, v, m -> luxBackground(t, v, m) }, ring = { t, v, m -> luxRing(t, v, m) },
        light = false,
    )

    val usa = WTheme(
        id = "usa", name = "Stars & Stripes", blurb = "A waving flag, fireworks and fifty bright stars",
        p = pal("050A1E", "0B1430", "15204A", "1E2C5E", "0F1838", "6E8CFF", "B8C8FF", "E0404E", "B22234", "3C3B6E", "9AA8D8", "F2F2F2", "C8C8D8", "6A6A7A", "FFFFFF", "F4F6FF", "A6B0CC"),
        display = ff(R.font.usa_display to FontWeight.Normal),
        numbers = ff(R.font.oswald to FontWeight.Normal),
        body = outfit,
        glyphs = listOf("★$VS", "☆$VS", "✦$VS", "✪$VS"),
        quotes = listOf("Land of the free, home of the early riser.", "Stand tall. Start strong.", "Freedom starts with getting up.", "Proud, loud and on time."),
        ringQuote = "Rise and salute the day!", face = Face.SOFT,
        copy = Copy("Good morning, patriot", "Retired!", "Attention:", "tap to flip ↻", "Ready!  Dismiss", "No orders yet. Add an alarm."),
        background = { t, v, m -> usaBackground(t, v, m) }, ring = { t, v, m -> usaRing(t, v, m) },
        light = false,
    )

    val route66 = WTheme(
        id = "route66", name = "Route 66", blurb = "Desert sunset, mesas, cacti and the open road",
        p = pal("120810", "1C0E18", "2E1424", "3E1C2C", "1A1418", "5AD1C8", "A8F0E0", "F08A3C", "D9475C", "7A3A8A", "C09AB0", "FFC46B", "E08A3A", "7A3A1A", "FFE8C8", "FFF0DC", "C8A898"),
        display = ff(R.font.route_display to FontWeight.Normal),
        numbers = ff(R.font.oswald to FontWeight.Normal),
        body = outfit,
        glyphs = listOf("◈$VS", "✶$VS", "➤$VS", "☀$VS"),
        quotes = listOf("Get your kicks.", "Miles to go. Start rolling.", "The road won't drive itself.", "Sun's up, top's down."),
        ringQuote = "Hit the road!", face = Face.GAUGE,
        copy = Copy("Welcome, traveler", "Left in the dust!", "Roadside sign:", "tap to flip the map ↻", "Let's ride!  Dismiss", "An open road. Add an alarm."),
        background = { t, v, m -> routeBackground(t, v, m) }, ring = { t, v, m -> routeRing(t, v, m) },
        light = false,
    )

    val aurora = WTheme(
        id = "aurora", name = "Northern Lights", blurb = "Aurora curtains over snowy peaks and a lit cabin",
        p = pal("020812", "061424", "0C2236", "123048", "082A2A", "3CFFB0", "A8FFE0", "B06CFF", "8A5AFF", "5AD1FF", "B8D8F0", "3CFFB0", "20C890", "0A6A4A", "EAF6FF", "EEF6FF", "98B4C8"),
        display = ff(R.font.aurora_display to FontWeight.Normal),
        numbers = ff(R.font.aurora_display to FontWeight.Normal),
        body = outfit,
        glyphs = listOf("❄$VS", "✧$VS", "✦$VS", "❅$VS"),
        quotes = listOf("The sky is dancing. Go see it.", "Cold air, clear head.", "Let the light lead you.", "Quiet, bright and wide awake."),
        ringQuote = "The lights are out. Are you?", face = Face.MINIMAL,
        copy = Copy("Under the aurora", "Melted away.", "Northern notice:", "tap to flip ↻", "Awake!  Dismiss", "Clear skies. Add an alarm."),
        background = { t, v, m -> auroraBackground(t, v, m) }, ring = { t, v, m -> auroraRing(t, v, m) },
        light = false,
    )

    val glitch = WTheme(
        id = "glitch", name = "Glitch Grid", blurb = "Hex rain, wireframe terrain and an RGB-split cube",
        p = pal("02030A", "060812", "0E0A20", "160E30", "001A1A", "00E5FF", "8AFFF6", "FF2BD6", "FF1A9A", "6E5AFF", "B8A8FF", "00FFC8", "00C8A0", "006A5A", "EAFFFF", "E8F8FF", "7AA0B0"),
        display = ff(R.font.garage_numbers to FontWeight.Normal),
        numbers = ff(R.font.space_numbers to FontWeight.Normal),
        body = outfit,
        glyphs = listOf("▓$VS", "▒$VS", "░$VS", "█$VS"),
        quotes = listOf("Wake.exe has started.", "Reboot complete.", "Signal acquired.", "Hello, world. Hello, you."),
        ringQuote = "SYSTEM WAKE // NOW", face = Face.HUD,
        copy = Copy("> user online", "Deleted.", "! warning", "tap to decode ↻", "EXECUTE  Dismiss", "null. Add an alarm."),
        background = { t, v, m -> glitchBackground(t, v, m) }, ring = { t, v, m -> glitchRing(t, v, m) },
        light = false,
    )

    val lava = WTheme(
        id = "lava", name = "Lava Lamp", blurb = "Gooey molten blobs rising and falling, forever",
        p = pal("1A0418", "2A0828", "3A0C34", "4A1040", "2A0A1A", "FFA23A", "FFD36B", "FF5A3C", "FF3A6A", "B04AC8", "E0A0D8", "FFA23A", "E07A1A", "7A3A0A", "FFF0E0", "FFF4EA", "E0B0C0"),
        display = ff(R.font.lava_display to FontWeight.Normal),
        numbers = ff(R.font.lava_display to FontWeight.Normal),
        body = nunito,
        glyphs = listOf("●$VS", "◉$VS", "○$VS", "◎$VS"),
        quotes = listOf("Go with the flow.", "Groovy days start early.", "Rise slowly. Then rise more.", "Melt into the morning."),
        ringQuote = "Bubbling up!", face = Face.SOFT,
        copy = Copy("Far out", "Melted!", "Groovy heads-up:", "tap to flip ↻", "Groovy!  Dismiss", "Nothing bubbling yet."),
        background = { t, v, m -> lavaBackground(t, v, m) }, ring = { t, v, m -> lavaRing(t, v, m) },
        light = false,
    )

    val hole = WTheme(
        id = "hole", name = "Event Horizon", blurb = "A black hole, a blazing accretion disk and bent starlight",
        p = pal("000000", "05030A", "0E0A16", "181020", "0A0A12", "FFB25A", "FFE6B0", "FF6A2A", "FF4A3A", "6A5AFF", "B0A8D8", "FFC07A", "E08A3A", "6A3A12", "FFF2E0", "FFF4EA", "A89888"),
        display = ff(R.font.aurora_display to FontWeight.Normal),
        numbers = ff(R.font.aurora_display to FontWeight.Normal),
        body = outfit,
        glyphs = listOf("◉$VS", "◎$VS", "✺$VS", "⊙$VS"),
        quotes = listOf("Time bends. Alarms don't.", "Escape velocity: get up.", "Past the point of snoozing.", "Gravity is strong. You are stronger."),
        ringQuote = "Crossing the horizon.", face = Face.HUD,
        copy = Copy("Welcome to the edge", "Spaghettified!", "Gravity alert:", "tap to flip ↻", "Escape!  Dismiss", "An empty void. Add an alarm."),
        background = { t, v, m -> holeBackground(t, v, m) }, ring = { t, v, m -> holeRing(t, v, m) },
        light = false,
    )

    val lighthouse = WTheme(
        id = "lighthouse", name = "Lighthouse Storm", blurb = "Crashing waves, a sweeping beam, lightning and gulls",
        p = pal("060A12", "0C1420", "142030", "1C2C40", "0C2030", "5AB8D8", "B0E0F0", "E05A4A", "C0392B", "4A6A9A", "A8C0D8", "FFE08A", "E0B04A", "7A5A1A", "F2F6FA", "EEF4F8", "98ACBC"),
        display = ff(R.font.light_display to FontWeight.Normal),
        numbers = ff(R.font.light_display to FontWeight.Normal),
        body = outfit,
        glyphs = listOf("⚓$VS", "✦$VS", "≈$VS", "☼$VS"),
        quotes = listOf("Steady through the storm.", "Keep the light on.", "Every storm ends in a morning.", "Hold fast."),
        ringQuote = "All hands on deck!", face = Face.COMPASS,
        copy = Copy("Safe harbor", "Lost at sea!", "Signal from shore:", "tap to flip the chart ↻", "Aye!  Dismiss", "Calm waters. Add an alarm."),
        background = { t, v, m -> lighthouseBackground(t, v, m) }, ring = { t, v, m -> lighthouseRing(t, v, m) },
        light = false,
    )

    val zen = WTheme(
        id = "zen", name = "Zen Garden", blurb = "Raked sand around still stones, bamboo and falling maple",
        p = pal("121110", "1A1816", "26221E", "302A24", "1A201A", "9AB87A", "C8DCAE", "E0703A", "C0392B", "8A7A9A", "B8ACC0", "E8D8B8", "C8B48A", "6A5A3A", "F4EDE0", "F2ECE2", "A8A090"),
        display = ff(R.font.aurora_display to FontWeight.Normal),
        numbers = ff(R.font.aurora_display to FontWeight.Normal),
        body = outfit,
        glyphs = listOf("☯$VS", "✿$VS", "❀$VS", "◯$VS"),
        quotes = listOf("Breathe in. Begin.", "One step, then the next.", "Still mind, clear morning.", "Be where your feet are."),
        ringQuote = "Breathe. Rise.", face = Face.MINIMAL,
        copy = Copy("Be here now", "Let it go.", "A gentle bell:", "tap to turn the stone ↻", "Begin.  Dismiss", "An empty garden. Add an alarm."),
        background = { t, v, m -> zenBackground(t, v, m) }, ring = { t, v, m -> zenRing(t, v, m) },
        light = false,
    )

    val dino = WTheme(
        id = "dino", name = "Lost World", blurb = "A smoking volcano, ferns, pterosaurs and a gentle giant",
        p = pal("0A0E08", "121A0E", "1E2A16", "2A3A1E", "142014", "8AC85A", "C8F0A0", "FF7A2A", "E04A2A", "8A5A3A", "C0A888", "FFB84A", "E08A2A", "7A4A12", "FFF2DC", "F6F0E4", "B0B89C"),
        display = ff(R.font.dino_display to FontWeight.Normal),
        numbers = ff(R.font.dino_display to FontWeight.Normal),
        body = nunito,
        glyphs = listOf("▲$VS", "❦$VS", "✺$VS", "❧$VS"),
        quotes = listOf("Roar into the day.", "Don't go extinct in bed.", "Big steps, early start.", "Hatch a plan."),
        ringQuote = "Something's hatching!", face = Face.COMPASS,
        copy = Copy("Welcome to the jungle", "Extinct!", "Rumble ahead:", "tap to dig ↻", "ROAR!  Dismiss", "No fossils yet. Add an alarm."),
        background = { t, v, m -> dinoBackground(t, v, m) }, ring = { t, v, m -> dinoRing(t, v, m) },
        light = false,
    )

    val snow = WTheme(
        id = "snow", name = "Snow Globe", blurb = "A snowy village, twinkling string lights and a shaken globe",
        p = pal("0A1228", "101A38", "1A2848", "243458", "102838", "8AD0F0", "D8F0FF", "FF4A4A", "D83A3A", "4AA8FF", "B8C8E8", "FFD24A", "E0A82A", "7A5A12", "F4F8FF", "F2F6FF", "A8B8D0"),
        display = ff(R.font.snow_display to FontWeight.Normal),
        numbers = ff(R.font.coffee_display to FontWeight.Normal),
        body = nunito,
        glyphs = listOf("❄$VS", "❅$VS", "❆$VS", "✦$VS"),
        quotes = listOf("Bundle up. Shine on.", "A fresh blanket of morning.", "Cozy is a choice. So is getting up.", "Let it snow, let's go."),
        ringQuote = "Shake it up!", face = Face.PEARL,
        copy = Copy("Cozy evening", "Snowed under!", "Frosty note:", "tap to shake ↻", "Brrr!  Dismiss", "Fresh snow. Add an alarm."),
        background = { t, v, m -> snowBackground(t, v, m) }, ring = { t, v, m -> snowRing(t, v, m) },
        light = false,
    )

    val candy = WTheme(
        id = "candy", name = "Sugar Rush", blurb = "Lollipops, gumdrops, donuts and a sprinkle storm",
        p = pal("2A0A3A", "3A0E4A", "4A1A5A", "5A2A6A", "2A1A4A", "6FD3FF", "B8F0FF", "FF6FAE", "FF4A9A", "9B7BFF", "D8C0FF", "FFE15A", "FFB82A", "8A5A0A", "FFF4FA", "FFF6FC", "E0B8D8"),
        display = ff(R.font.candy_display to FontWeight.Normal),
        numbers = ff(R.font.candy_display to FontWeight.Normal),
        body = nunito,
        glyphs = listOf("♡$VS", "✿$VS", "★$VS", "❀$VS"),
        quotes = listOf("Sweet dreams are over. Sweet day begins.", "Sprinkle some joy.", "Life is sweet. Get up and taste it.", "Sugar-coat nothing. Just rise."),
        ringQuote = "Sugar rush!", face = Face.SOFT,
        copy = Copy("Hey, sweetie", "Gobbled up!", "Sweet reminder:", "tap to unwrap ↻", "Yum!  Dismiss", "The jar is empty. Add an alarm."),
        background = { t, v, m -> candyBackground(t, v, m) }, ring = { t, v, m -> candyRing(t, v, m) },
        light = false,
    )

    val spooky = WTheme(
        id = "spooky", name = "Haunted Hollow", blurb = "A haunted house, bats across the moon, ghosts and jack-o'-lanterns",
        p = pal("06040C", "0E0818", "1A1028", "241434", "0E1A12", "8AE07A", "C8FFB8", "FF8A1A", "E05A1A", "8A4AC8", "C0A0E0", "FF8A1A", "D8631A", "6A2A0A", "F4EEE0", "F0EAE0", "A898B0"),
        display = ff(R.font.spooky_display to FontWeight.Normal),
        numbers = ff(R.font.oswald to FontWeight.Normal),
        body = outfit,
        glyphs = listOf("☾$VS", "☠$VS", "✦$VS", "✧$VS"),
        quotes = listOf("Rise from your crypt.", "The night is over. You survived.", "Boo! You're awake.", "Something wakes at dawn. It's you."),
        ringQuote = "It's alive!", face = Face.CLASSIC,
        copy = Copy("Welcome, mortal", "Buried!", "A chill runs down:", "tap to unearth ↻", "I'm alive!  Dismiss", "An empty crypt. Add an alarm."),
        background = { t, v, m -> spookyBackground(t, v, m) }, ring = { t, v, m -> spookyRing(t, v, m) },
        light = false,
    )

    val vinyl = WTheme(
        id = "vinyl", name = "Vinyl Club", blurb = "Mirror ball, lasers, EQ bars and a spinning record",
        p = pal("06020E", "0E0418", "1A0830", "24103E", "0A1A1E", "00FFC8", "A8FFF0", "FF2BD6", "E01AB0", "6E5AFF", "B8A8FF", "FFE15A", "E0B82A", "7A5A0A", "F8F0FF", "F6F0FF", "B0A0C8"),
        display = ff(R.font.vinyl_display to FontWeight.Normal),
        numbers = ff(R.font.lava_display to FontWeight.Normal),
        body = outfit,
        glyphs = listOf("♪$VS", "♫$VS", "♬$VS", "♩$VS"),
        quotes = listOf("Drop the beat. Drop the covers.", "Turn it up, get up.", "Side B: today.", "The night's over. The groove isn't."),
        ringQuote = "Drop the needle!", face = Face.GAUGE,
        copy = Copy("Welcome to the club", "Scratched!", "Now playing:", "tap to flip the record ↻", "Let's dance!  Dismiss", "Silence. Add an alarm."),
        background = { t, v, m -> vinylBackground(t, v, m) }, ring = { t, v, m -> vinylRing(t, v, m) },
        light = false,
    )

    val game = WTheme(
        id = "game", name = "Game Day", blurb = "Stadium lights, a roaring crowd and a perfect spiral",
        p = pal("020509", "0A1018", "121C28", "1A2838", "0A1A10", "4AD07A", "A8F0C0", "FF4A2A", "E02A1A", "3A6AC8", "A0B8D8", "FFB02A", "E0861A", "7A4A0A", "F4F8F2", "F2F6F0", "A0B0A8"),
        display = ff(R.font.game_display to FontWeight.Normal),
        numbers = ff(R.font.game_display to FontWeight.Normal),
        body = ff(R.font.oswald to FontWeight.Normal),
        glyphs = listOf("★$VS", "●$VS", "▲$VS", "■$VS"),
        quotes = listOf("Game face on.", "Champions get up early.", "Leave it all on the field.", "First down: getting up."),
        ringQuote = "Kickoff!", face = Face.PIXEL,
        copy = Copy("Welcome to the game", "Benched!", "Coach says:", "tap to flip the play ↻", "Let's go!  Dismiss", "Empty roster. Add an alarm."),
        background = { t, v, m -> gameBackground(t, v, m) }, ring = { t, v, m -> gameRing(t, v, m) },
        light = false,
    )

    val kaleido = WTheme(
        id = "kaleido", name = "Kaleidoscope", blurb = "A twelve-fold mandala of colour, always turning",
        p = pal("06020E", "0C0418", "160828", "200E36", "0A1A20", "2EE6D6", "A8FFF6", "FF3D7F", "FF2A6A", "7A5CFF", "C0B0FF", "FFB82E", "E08A1A", "7A4A0A", "FFF6FA", "FAF4FF", "C0A8D0"),
        display = ff(R.font.kaleido_display to FontWeight.Normal),
        numbers = ff(R.font.kaleido_display to FontWeight.Normal),
        body = nunito,
        glyphs = listOf("✺$VS", "❋$VS", "✼$VS", "❉$VS"),
        quotes = listOf("Look again. It's all new.", "Turn the day a little.", "Every angle is beautiful.", "Same pieces, new picture."),
        ringQuote = "Twist and shine!", face = Face.FLORAL,
        copy = Copy("Look closer", "Shattered!", "Shimmer alert:", "tap to twist ↻", "Wow!  Dismiss", "No patterns yet. Add an alarm."),
        background = { t, v, m -> kaleidoBackground(t, v, m) }, ring = { t, v, m -> kaleidoRing(t, v, m) },
        light = false,
    )

    val rain = WTheme(
        id = "rain", name = "Rainy Window", blurb = "Rain on the glass, city bokeh and a little candle",
        p = pal("0A0E18", "0E1424", "182032", "202A40", "0E1E2A", "6BC8FF", "B8E4FF", "FFB86B", "FF6B8A", "8A7AC8", "B8B0D8", "FFB86B", "E08A3A", "7A4A1A", "EEF2FA", "EEF2F8", "98A4B8"),
        display = ff(R.font.rain_display to FontWeight.Normal),
        numbers = ff(R.font.rain_display to FontWeight.Normal),
        body = nunito,
        glyphs = listOf("☂$VS", "☁$VS", "✦$VS", "◦$VS"),
        quotes = listOf("Rainy days are for starting slow.", "Listen to the rain, then rise.", "Every drop finds its way. So will you.", "Cozy, but awake."),
        ringQuote = "The rain says good morning.", face = Face.SOFT,
        copy = Copy("Rainy evening", "Washed away.", "Drip, drip:", "tap to wipe the glass ↻", "I'm up!  Dismiss", "A quiet window. Add an alarm."),
        background = { t, v, m -> rainBackground(t, v, m) }, ring = { t, v, m -> rainRing(t, v, m) },
        light = false,
    )

    val list: List<WTheme> by lazy { listOf(paper, noir, coffee, luxury, usa, route66, aurora, glitch, lava, hole, lighthouse, zen, dino, snow, candy, spooky, vinyl, game, kaleido, rain) }
}
