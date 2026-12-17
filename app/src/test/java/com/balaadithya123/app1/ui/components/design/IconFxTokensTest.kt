package com.balaadithya123.app1.ui.components.design

import java.io.File
import androidx.compose.ui.graphics.toArgb
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Guards the liquid-glass tile against drift: the Kotlin token table must be
 * the same colours/timings as the handoff in `docs/icon-fx`.
 */
class IconFxTokensTest {

    private val tokenFile: File by lazy {
        val candidates = listOf(
            File("../docs/icon-fx/tokens/icon-fx-tokens.json"),
            File("docs/icon-fx/tokens/icon-fx-tokens.json"),
            File("../../docs/icon-fx/tokens/icon-fx-tokens.json")
        )
        candidates.firstOrNull { it.exists() }
            ?: error("icon-fx-tokens.json not found in: ${candidates.joinToString { it.path }}")
    }

    private val trades: Map<String, Map<String, kotlinx.serialization.json.JsonElement>> by lazy {
        val root = Json.parseToJsonElement(tokenFile.readText()).jsonObject
        root["trades"]!!.jsonObject.mapValues { (_, value) ->
            value.jsonObject
        }
    }

    private fun trade(key: String, name: String) = trades.getValue(key)

    private fun Map<String, kotlinx.serialization.json.JsonElement>.text(key: String): String =
        getValue(key).jsonPrimitive.content

    @Test
    fun `electrician tokens match the handoff`() {
        assertTrade("elec", IconFxTrade.ELECTRICIAN, "Electrician")
    }

    @Test
    fun `plumber tokens match the handoff`() {
        assertTrade("plum", IconFxTrade.PLUMBER, "Plumber")
    }

    @Test
    fun `cleaning tokens match the handoff`() {
        assertTrade("clean", IconFxTrade.CLEANING, "Cleaning")
    }

    @Test
    fun `painting tokens match the handoff`() {
        assertTrade("paint", IconFxTrade.PAINTING, "Painting")
    }

    @Test
    fun `carpenter tokens match the handoff`() {
        assertTrade("carp", IconFxTrade.CARPENTER, "Carpenter")
    }

    @Test
    fun `mason tokens match the handoff`() {
        assertTrade("mason", IconFxTrade.MASON, "Mason")
    }

    @Test
    fun `ac repair tokens match the handoff`() {
        assertTrade("ac", IconFxTrade.AC, "AC repair")
    }

    @Test
    fun `all services tokens match the handoff`() {
        assertTrade("all", IconFxTrade.ALL, "All services")
    }

    @Test
    fun `every trade in the handoff has a Kotlin tile`() {
        val known = IconFxTrade.entries.map { it.tokenKey }.toSet()
        assertEquals(known, trades.keys)
    }

    @Test
    fun `animation timings match the handoff`() {
        val root = Json.parseToJsonElement(tokenFile.readText()).jsonObject
        val animations = root["animations"]!!.jsonObject
        fun cycle(name: String): Int {
            val value = animations.getValue(name).jsonObject["cycle"]!!.jsonPrimitive.content
            return value.removeSuffix("s").toFloat().let { (it * 1000).toInt() }
        }
        fun delay(name: String): Long {
            val value = animations.getValue(name).jsonObject["delay"]!!.jsonPrimitive.content
            return value.removeSuffix("s").toFloat().let { (it * 1000).toLong() }
        }

        assertEquals(cycle("bolt"), IconFxTrade.ELECTRICIAN.cycleMillis)
        assertEquals(delay("bolt"), IconFxTrade.ELECTRICIAN.delayMillis)
        assertEquals(cycle("wrench"), IconFxTrade.PLUMBER.cycleMillis)
        assertEquals(delay("wrench"), IconFxTrade.PLUMBER.delayMillis)
        assertEquals(cycle("twinkle"), IconFxTrade.CLEANING.cycleMillis)
        assertEquals(delay("twinkle"), IconFxTrade.CLEANING.delayMillis)
        assertEquals(cycle("roll"), IconFxTrade.PAINTING.cycleMillis)
        assertEquals(delay("roll"), IconFxTrade.PAINTING.delayMillis)
        assertEquals(cycle("hammer"), IconFxTrade.CARPENTER.cycleMillis)
        assertEquals(delay("hammer"), IconFxTrade.CARPENTER.delayMillis)
        assertEquals(cycle("bricks"), IconFxTrade.MASON.cycleMillis)
        assertEquals(delay("bricks"), IconFxTrade.MASON.delayMillis)
        assertEquals(cycle("wind"), IconFxTrade.AC.cycleMillis)
        assertEquals(delay("wind"), IconFxTrade.AC.delayMillis)
    }

    @Test
    fun `tile geometry matches the handoff`() {
        val root = Json.parseToJsonElement(tokenFile.readText()).jsonObject
        val tile = root["tile"]!!.jsonObject
        assertEquals(64, tile["size"]!!.jsonPrimitive.content.toInt())
        assertEquals(22, tile["radius"]!!.jsonPrimitive.content.toInt())
        assertEquals(28, tile["glyph"]!!.jsonPrimitive.content.toInt())
    }

    @Test
    fun `css colours parse to the expected values`() {
        assertEquals(0xFFFFF7DC.toInt(), parseCssColor("#FFF7DC").toArgb())
        assertEquals(0.6f, parseCssColor("rgba(245,183,0,0.6)").alpha, 0.001f)
        assertEquals(0.55f, parseCssColor("rgba(207,69,16,.55)").alpha, 0.001f)
        assertEquals(1f, parseCssColor("#FFFFFF").alpha, 0.001f)
    }

    private fun assertTrade(key: String, trade: IconFxTrade, label: String) {
        val expected = trade(key, label)
        val actual = iconFxTokens(trade)

        assertEquals(expected.text("tint"), actual.tint)
        assertEquals(expected.text("deep"), actual.deep)
        assertEquals(expected.text("vivid"), actual.vivid)
        assertEquals(expected.text("vivid2"), actual.vivid2)
        assertEquals(expected.text("hi"), actual.hi)
        assertEquals(expected.text("lo"), actual.lo)
        assertEquals(expected.text("orb"), actual.orb)
        assertEquals(expected.text("orb2"), actual.orb2)
        assertEquals(expected.text("caustic"), actual.caustic)
        assertEquals(expected.text("shadow"), actual.shadow)
        assertEquals(expected.text("soft"), actual.soft)
        assertEquals(expected.text("loA"), actual.loA)

        val gradient = expected["glyphGradient"]
        if (gradient != null) {
            val stops = gradient.jsonArray.map { it.jsonPrimitive.content }
            assertEquals(stops.first(), actual.glyphTop)
            assertEquals(stops.last(), actual.glyphBottom)
        } else {
            // The dark "All services" tile has no jewel gradient: the glyph is white.
            assertEquals("#FFFFFF", actual.glyphTop)
            assertEquals("#FFFFFF", actual.glyphBottom)
        }
        val dark = expected["dark"]?.jsonPrimitive?.content?.toBoolean() ?: false
        assertEquals(dark, actual.dark)
    }
}
