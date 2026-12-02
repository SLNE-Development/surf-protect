package dev.slne.surf.protect.paper.menu.view

import com.github.benmanes.caffeine.cache.Caffeine
import com.github.shynixn.mccoroutine.folia.entityDispatcher
import com.github.shynixn.mccoroutine.folia.launch
import com.sksamuel.aedile.core.expireAfterWrite
import dev.slne.surf.api.paper.inventory.framework.dsl.onItemClick
import dev.slne.surf.api.paper.inventory.framework.dsl.openForPlayer
import dev.slne.surf.api.paper.inventory.framework.dsl.slot
import dev.slne.surf.api.paper.inventory.framework.modifyConfig
import dev.slne.surf.api.paper.inventory.framework.view.container.dsl.blockRow
import dev.slne.surf.api.paper.inventory.framework.view.containerDefaults
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconColor
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconType
import dev.slne.surf.api.paper.inventory.framework.view.icon.viewIcon
import dev.slne.surf.api.paper.inventory.framework.view.onFirstRender
import dev.slne.surf.api.paper.inventory.framework.view.onOpen
import dev.slne.surf.api.paper.inventory.framework.view.settings
import dev.slne.surf.api.paper.inventory.framework.view.surfView
import dev.slne.surf.protect.paper.menu.util.applyMenuText
import dev.slne.surf.protect.paper.menu.util.playGeneralClickSound
import dev.slne.surf.protect.paper.menu.util.playNoSound
import dev.slne.surf.protect.paper.menu.view.list.protectionListView
import dev.slne.surf.protect.paper.plugin
import dev.slne.surf.protect.paper.region.ProtectionRegion
import dev.slne.surf.protect.paper.region.visual.visualizer.ProtectionVisualizerManager
import dev.slne.surf.protect.paper.user.protectionUser
import dev.slne.surf.protect.paper.util.hasBorderCrossingMessagesEnabled
import dev.slne.surf.protect.paper.util.language
import dev.slne.surf.protect.paper.util.sendTranslated
import dev.slne.surf.protect.paper.util.setBorderCrossingMessagesEnabled
import dev.slne.surf.protect.paper.util.translate
import net.kyori.adventure.text.event.HoverEvent
import org.bukkit.inventory.ItemType
import java.util.*
import kotlin.time.Duration.Companion.seconds

private val visualizerCooldown = Caffeine.newBuilder()
    .expireAfterWrite(1.seconds)
    .build<UUID, Unit>()

val protectionMainView = surfView("protect.menu.main.title") {
    settings {
        rows(3)
        navigateBackOnOutsideClick(false)
    }
    containerDefaults {
        blockRow(1)
        blockRow(2, exemptColumns = intArrayOf(2, 3, 5, 6))
        blockRow(3)
    }
    onOpen {
        val title = translate(player.language(), "protect.menu.main.title")
        modifyConfig {
            title(title)
        }
    }
    onFirstRender {
        val language = player.language()

        slot(2, 3) {
            withItem(protectListItem(language))
            onItemClick {
                playGeneralClickSound()
                openForPlayer(protectionListView)
            }
        }
        slot(2, 4) {
            withItem(createItem(language))
            onItemClick {
                closeForPlayer()

                plugin.launch(plugin.entityDispatcher(player)) {
                    val user = player.protectionUser()
                    val regionCreation = ProtectionRegion(user, player, player.inventory.contents)
                    val success = user.startRegionCreation(regionCreation)

                    if (success) {
                        val language = player.language()
                        player.sendTranslated(
                            "protect.mode.entered",
                            "fly" to translate(language, "protect.mode.fly")
                                .hoverEvent(HoverEvent.showText(translate(language, "protect.mode.fly-hover")))
                        )
                    } else {
                        playNoSound()
                    }
                }
            }
        }
        slot(2, 6) {
            withItem(visualizeItem(language))
            onItemClick {
                playGeneralClickSound()

                val onCooldown =
                    visualizerCooldown.asMap().putIfAbsent(player.uniqueId, Unit) != null
                if (onCooldown) {
                    player.sendTranslated("protect.menu.main.visualizer-cooldown")
                    return@onItemClick
                }

                val isVisualizing = ProtectionVisualizerManager.switchVisualizing(player)
                player.sendTranslated(
                    if (isVisualizing) "protect.menu.main.visualizer-enabled" else "protect.menu.main.visualizer-disabled"
                )

                closeForPlayer()
            }
        }
        slot(2, 7) {
            withItem(plotMessagesItem(language))
            onItemClick {
                playGeneralClickSound()

                val oldState = player.hasBorderCrossingMessagesEnabled()
                val newState = !oldState

                player.setBorderCrossingMessagesEnabled(newState)
                player.sendTranslated(
                    if (newState) "protect.menu.main.messages-enabled" else "protect.menu.main.messages-disabled"
                )
            }
        }
    }
}

private fun protectListItem(language: String) = ItemType.GRASS_BLOCK.createItemStack().applyMenuText(
    language,
    "protect.menu.main.list-name",
    "protect.menu.main.list-lore",
    emptyLinesAround = true
)

private fun visualizeItem(language: String) = ItemType.ENDER_EYE.createItemStack().applyMenuText(
    language,
    "protect.menu.main.visualizer-name",
    "protect.menu.main.visualizer-lore",
    emptyLinesAround = true
)

private fun createItem(language: String) = viewIcon(ViewIconType.PLUS, ViewIconColor.GREEN).applyMenuText(
    language,
    "protect.menu.main.create-name",
    "protect.menu.main.create-lore",
    emptyLinesAround = true
)

private fun plotMessagesItem(language: String) = ItemType.LEATHER_BOOTS.createItemStack().applyMenuText(
    language,
    "protect.menu.main.messages-name",
    "protect.menu.main.messages-lore-1",
    "protect.menu.main.messages-lore-2",
    emptyLinesAround = true
)
