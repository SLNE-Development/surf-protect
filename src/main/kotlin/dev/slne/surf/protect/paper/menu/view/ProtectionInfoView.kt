package dev.slne.surf.protect.paper.menu.view

import com.github.shynixn.mccoroutine.folia.entityDispatcher
import com.github.shynixn.mccoroutine.folia.launch
import dev.slne.surf.api.paper.inventory.framework.dsl.onItemClick
import dev.slne.surf.api.paper.inventory.framework.dsl.openForPlayer
import dev.slne.surf.api.paper.inventory.framework.dsl.slot
import dev.slne.surf.api.paper.inventory.framework.modifyConfig
import dev.slne.surf.api.paper.inventory.framework.view.*
import dev.slne.surf.api.paper.inventory.framework.view.container.dsl.blockRow
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIcon
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconColor
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconType
import dev.slne.surf.api.paper.inventory.framework.view.icon.viewIcon
import dev.slne.surf.api.paper.inventory.framework.view.state.get
import dev.slne.surf.api.paper.inventory.framework.view.state.initialState
import dev.slne.surf.protect.paper.menu.dialog.protectionRenameDialog
import dev.slne.surf.protect.paper.menu.util.applyBackText
import dev.slne.surf.protect.paper.menu.util.applyMenuText
import dev.slne.surf.protect.paper.menu.util.createRegionItem
import dev.slne.surf.protect.paper.menu.util.playGeneralClickSound
import dev.slne.surf.protect.paper.menu.util.playNoSound
import dev.slne.surf.protect.paper.menu.view.flags.protectionEditFlagsView
import dev.slne.surf.protect.paper.menu.view.list.protectionListView
import dev.slne.surf.protect.paper.menu.view.members.protectionMemberListView
import dev.slne.surf.protect.paper.menu.view.sell.protectionSellConfirmationDialog
import dev.slne.surf.protect.paper.plugin
import dev.slne.surf.protect.paper.region.ProtectionRegion
import dev.slne.surf.protect.paper.region.info.RegionInfo
import dev.slne.surf.protect.paper.user.protectionUser
import dev.slne.surf.protect.paper.util.language
import dev.slne.surf.protect.paper.util.sendTranslated
import dev.slne.surf.protect.paper.util.standsInProtectedRegion
import dev.slne.surf.protect.paper.util.translate
import kotlinx.coroutines.withContext
import net.kyori.adventure.text.Component
import org.bukkit.inventory.ItemType

val protectionInfoView: AbstractSurfView = surfView("protect.menu.info.title") {
    settings {
        rows(4)
    }

    containerDefaults {
        blockRow(1)
        blockRow(2)
        blockRow(3, exemptColumns = intArrayOf(1, 2, 4, 6, 7))
        blockRow(4)
    }

    val regionInfoState = initialState<RegionInfo>(ProtectionViewConstants.REGION_INFO_STATE)

    onOpen {
        val name = regionInfoState[this@onOpen].name
        val title = if (name.isEmpty()) translate(player.language(), "protect.menu.info.title") else Component.text(name)
        modifyConfig {
            title(title)
        }
    }

    onFirstRender {
        val regionInfo = regionInfoState[this]
        val language = player.language()

        slot(1, 5) {
            renderWith {
                createRegionItem(
                    language,
                    regionInfo,
                    baseItemStack = viewIcon(
                        ViewIconType.QUESTION_MARK,
                        ViewIconColor.BLUE
                    ),
                    showMoreInfo = false
                )
            }
        }

        slot(4, 5, ViewIcon(ViewIconType.CROSS, ViewIconColor.RED).build {
            applyBackText(language)
        }).onClick { click ->
            click.openForPlayer(
                protectionListView::class.java
            )
        }

        slot(3, 2) {
            withItem(renameItem(language))
            onItemClick {
                playGeneralClickSound()
                player.showDialog(protectionRenameDialog(player.language(), regionInfoState[this]) { update() })
            }
        }
        slot(3, 3) {
            withItem(membersItem(language))
            onItemClick {
                playGeneralClickSound()
                openForPlayer(
                    protectionMemberListView,
                    mapOf(ProtectionViewConstants.REGION_INFO_STATE to regionInfoState[this])
                )
            }
        }

        slot(3, 5) {
            withItem(editFlags(language))
            onItemClick {
                playGeneralClickSound()
                openForPlayer(
                    protectionEditFlagsView,
                    mapOf(ProtectionViewConstants.REGION_INFO_STATE to regionInfoState[this])
                )
            }
        }

        slot(3, 7) {
            withItem(sellItem(language))
            onItemClick {
                playGeneralClickSound()
                player.showDialog(protectionSellConfirmationDialog(player.language(), regionInfoState[this]) { closeForPlayer() })
            }
        }
        slot(3, 8) {
            withItem(expandItem(language))
            onItemClick {
                playGeneralClickSound()

                val protectionUser = player.protectionUser()
                val protection = regionInfoState[this]

                val protectionRegion = ProtectionRegion(
                    protectionUser,
                    player,
                    player.inventory.contents,
                    protection.region
                )

                plugin.launch {
                    if (player.standsInProtectedRegion(protection.region)) {
                        val started = player.protectionUser().startRegionCreation(protectionRegion)

                        if (started) {
                            withContext(plugin.entityDispatcher(player)) {
                                closeForPlayer()
                            }

                            protectionRegion.setCornerMarkers()
                            protectionUser.updateMarkerItems()
                        } else {
                            playNoSound()
                        }
                    } else {
                        playNoSound()
                        player.sendTranslated("protect.menu.info.expand-not-in-region")
                        withContext(plugin.entityDispatcher(player)) {
                            closeForPlayer()
                        }
                    }
                }
            }
        }
    }
}


private fun membersItem(language: String) = viewIcon(ViewIconType.USERS, ViewIconColor.WHITE)
    .applyMenuText(language, "protect.menu.info.members-name", "protect.menu.info.members-lore")

private fun sellItem(language: String) = ItemType.EMERALD.createItemStack()
    .applyMenuText(language, "protect.menu.info.sell-name", "protect.menu.info.sell-lore")

private fun renameItem(language: String) = ItemType.NAME_TAG.createItemStack()
    .applyMenuText(language, "protect.menu.info.rename-name", "protect.menu.info.rename-lore")

private fun expandItem(language: String) = ItemType.OAK_SIGN.createItemStack()
    .applyMenuText(language, "protect.menu.info.expand-name", "protect.menu.info.expand-lore")

private fun editFlags(language: String) = viewIcon(ViewIconType.COG, ViewIconColor.WHITE)
    .applyMenuText(language, "protect.menu.info.flags-name", "protect.menu.info.flags-lore")