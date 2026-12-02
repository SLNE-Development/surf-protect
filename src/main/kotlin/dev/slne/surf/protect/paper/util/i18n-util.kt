package dev.slne.surf.protect.paper.util

import dev.slne.surf.api.core.messages.Colors
import dev.slne.surf.api.core.messages.adventure.buildText
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.core.api.i18n.TranslationRegistration
import dev.slne.surf.protect.paper.plugin
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import java.util.logging.Level
import kotlin.time.Duration

/** The namespace of this plugin's texts, `src/main/resources/i18n/protect`. */
const val TRANSLATION_NAMESPACE = "protect"

/** The orange of the protection menus. */
val PROTECT_COLOR: TextColor = TextColor.color(224, 89, 11)

/**
 * Registers this plugin's texts with surf-core. Called once when the plugin loads.
 */
fun registerTranslations() {
    when (val result = SurfTranslationsApi.registerTranslations(TRANSLATION_NAMESPACE, plugin.javaClass.classLoader)) {
        is TranslationRegistration.Registered ->
            result.warnings.forEach { plugin.logger.warning("Translation problem: $it") }

        else -> plugin.logger.log(Level.SEVERE, "Translations of $TRANSLATION_NAMESPACE not registered: $result")
    }
}

/** The language (`de`, `en`) this audience reads texts in; German for the console. */
fun Audience.language(): String = SurfTranslationsApi.language(this)

/** The text [key] in [language], with [placeholders]. */
fun translate(language: String, key: String, vararg placeholders: Pair<String, Any?>): Component =
    SurfTranslationsApi.translate(language, key, *placeholders)

/** Sends the text [key] in this audience's language. */
fun Audience.sendTranslated(key: String, vararg placeholders: Pair<String, Any?>) =
    SurfTranslationsApi.sendTranslated(this, key, *placeholders)

/** The text [key] in [language] as plain text, for places that only take a string. */
fun translatePlain(language: String, key: String, vararg placeholders: Pair<String, Any?>): String =
    PlainTextComponentSerializer.plainText().serialize(translate(language, key, *placeholders))

/** The text [key] in [language] in the protection orange, e.g. a menu item name. */
fun translateProtectColored(language: String, key: String, vararg decorations: TextDecoration): Component =
    translate(language, key).color(PROTECT_COLOR).decorate(*decorations)

/** A lore row label and value: the parts of [key] without a colour tag are white. */
fun translateWhite(language: String, key: String, vararg placeholders: Pair<String, Any?>): Component =
    translate(language, key, *placeholders).color(NamedTextColor.WHITE)

/** `#Unknown` in [language], in the variable value colour. */
fun unknownPlayer(language: String): Component =
    translate(language, "protect.common.unknown-player").color(Colors.VARIABLE_VALUE)

/**
 * This duration in hours, minutes and seconds in [language], e.g. "1 Minute, 5 Sekunden", in the
 * variable value colour. Parts that are zero are left out; below one second it reads "0 seconds".
 */
fun Duration.formatProtectDuration(language: String): Component = buildText {
    val seconds = ((inWholeMilliseconds + 999) / 1000).coerceAtLeast(0) // round up, "0 seconds" is never true
    val parts = listOf(
        "protect.time.hours" to seconds / 3600,
        "protect.time.minutes" to seconds % 3600 / 60,
        "protect.time.seconds" to seconds % 60,
    ).filter { (_, value) -> value > 0 }
        .ifEmpty { listOf("protect.time.seconds" to 0L) }

    parts.forEachIndexed { index, (key, value) ->
        if (index > 0) append(translate(language, "protect.time.separator").color(Colors.VARIABLE_VALUE))
        append(translate(language, key, "count" to value).color(Colors.VARIABLE_VALUE))
    }
}
