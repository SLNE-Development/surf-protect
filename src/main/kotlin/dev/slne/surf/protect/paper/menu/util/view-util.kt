package dev.slne.surf.protect.paper.menu.util

import dev.slne.surf.api.core.font.toSmallCaps
import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.api.core.messages.builder.SurfComponentBuilder
import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.protect.paper.config
import dev.slne.surf.protect.paper.region.info.RegionInfo
import dev.slne.surf.protect.paper.util.castCoinFormat
import dev.slne.surf.protect.paper.util.formatString
import dev.slne.surf.protect.paper.util.translate
import dev.slne.surf.protect.paper.util.translateProtectColored
import dev.slne.surf.protect.paper.util.translateWhite
import me.devnatan.inventoryframework.View
import me.devnatan.inventoryframework.context.Context
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.ItemType

val View.outlineItem: ItemStack
    get() = buildItem(Material.GRAY_STAINED_GLASS_PANE) {
        displayName {
            spacer("")
        }
    }

fun Context.playGeneralClickSound() {
    player.playSound(true) {
        type(Sound.UI_BUTTON_CLICK)
    }
}

fun Context.playNewPageSound() {
    player.playSound(true) {
        type(Sound.ENTITY_CHICKEN_EGG)
    }
}

fun Context.playNoSound() {
    player.playSound(true) {
        type(Sound.ENTITY_VILLAGER_NO)
    }
}

fun Context.playYesSound() {
    player.playYesSound()
}

fun Player.playYesSound() {
    playSound(true) {
        type(Sound.ENTITY_VILLAGER_YES)
    }
}

/**
 * A menu item named [nameKey] in the protection orange, bold, with the lore lines [loreKeys], all in [language].
 */
fun ItemStack.applyMenuText(language: String, nameKey: String, vararg loreKeys: String, emptyLinesAround: Boolean = false) =
    apply {
        displayName {
            append(translateProtectColored(language, nameKey, TextDecoration.BOLD))
        }

        buildLore {
            if (emptyLinesAround) emptyLine()
            for (loreKey in loreKeys) {
                line { append(translate(language, loreKey)) }
            }
            if (emptyLinesAround) emptyLine()
        }
    }

/** The red "back" button of the menus in [language]. */
fun ItemStack.applyBackText(language: String) = apply {
    displayName {
        append(translate(language, "protect.common.back"))
    }
}

@Suppress("UnstableApiUsage")
fun createRegionItem(
    language: String,
    protection: RegionInfo,
    baseItemStack: ItemStack? = null,
    showMoreInfo: Boolean = true
): ItemStack {
    val item = baseItemStack ?: (protection.world?.environment?.let { config.protection.iconByEnvironment[it] }
        ?: ItemType.GRASS_BLOCK).createItemStack()

    return item.apply {
        displayName {
            variableValue(protection.name)
        }

        lore(renderRegionInformation(language, protection, showMoreInfo))
    }
}

fun renderRegionInformation(
    language: String,
    protection: RegionInfo,
    showMoreInfo: Boolean
): List<Component> = LoreBuilder().apply {
    fun row(key: String, vararg placeholders: Pair<String, Any?>) = line {
        appendBlob()
        appendSpace()
        append(translateWhite(language, key, *placeholders))
    }

    emptyLine()
    line {
        append(translateProtectColored(language, "protect.region-info.title", TextDecoration.BOLD))
    }
    row("protect.region-info.owners", "owners" to protection.owners.joinToString(", ") { it.name })
    row("protect.region-info.id", "id" to protection.region.id.toSmallCaps())

    val world = protection.world?.key()?.asMinimalString()
    if (world != null) {
        row("protect.region-info.world", "world" to world.toSmallCaps())
    } else {
        row("protect.region-info.world-unknown")
    }

    row("protect.region-info.area", "area" to protection.volume)
    row("protect.region-info.center", "center" to protection.centerLocation.formatString())
    row("protect.region-info.members", "count" to protection.members.size)
    row("protect.region-info.value", "price" to castCoinFormat.format(protection.price))
    row("protect.region-info.retail-price", "price" to castCoinFormat.format(protection.retailPrice))

    if (showMoreInfo) {
        emptyLine()
        line {
            append(translate(language, "protect.region-info.more-info"))
        }
    }
}.build()

fun SurfComponentBuilder.appendBlob() = darkSpacer("▪")

fun SurfComponentBuilder.protectColored(text: Any, vararg decoration: TextDecoration) =
    coloredComponent(text.toString(), TextColor.color(224, 89, 11), *decoration)
