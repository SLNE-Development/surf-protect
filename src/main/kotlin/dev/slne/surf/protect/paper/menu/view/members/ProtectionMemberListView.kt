package dev.slne.surf.protect.paper.menu.view.members

import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.extensions.server
import dev.slne.surf.api.paper.inventory.framework.dsl.onItemClick
import dev.slne.surf.api.paper.inventory.framework.dsl.slot
import dev.slne.surf.api.paper.inventory.framework.dsl.withItem
import dev.slne.surf.api.paper.inventory.framework.modifyConfig
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIcon
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconColor
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconType
import dev.slne.surf.api.paper.inventory.framework.view.icon.viewIcon
import dev.slne.surf.api.paper.inventory.framework.view.layoutTarget
import dev.slne.surf.api.paper.inventory.framework.view.onFirstRender
import dev.slne.surf.api.paper.inventory.framework.view.onOpen
import dev.slne.surf.api.paper.inventory.framework.view.paginatedSurfView
import dev.slne.surf.api.paper.inventory.framework.view.pagination.pagination
import dev.slne.surf.api.paper.inventory.framework.view.settings
import dev.slne.surf.api.paper.inventory.framework.view.settings.PaginationViewRows
import dev.slne.surf.api.paper.inventory.framework.view.state.get
import dev.slne.surf.api.paper.inventory.framework.view.state.initialState
import dev.slne.surf.protect.paper.menu.dialog.protectionAddMemberDialog
import dev.slne.surf.protect.paper.menu.util.applyBackText
import dev.slne.surf.protect.paper.menu.util.playGeneralClickSound
import dev.slne.surf.protect.paper.menu.util.protectColored
import dev.slne.surf.protect.paper.menu.view.ProtectionViewConstants
import dev.slne.surf.protect.paper.menu.view.protectionInfoView
import dev.slne.surf.protect.paper.region.info.RegionInfo
import dev.slne.surf.protect.paper.util.language
import dev.slne.surf.protect.paper.util.translate
import dev.slne.surf.protect.paper.util.translateProtectColored
import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.ResolvableProfile
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.inventory.ItemType


@Suppress("UnstableApiUsage")
val protectionMemberListView = paginatedSurfView("protect.menu.members.title") {
    settings {
        paginationViewRows(PaginationViewRows.THREE)
    }

    layoutTarget('M')

    val regionInfoState = initialState<RegionInfo>(ProtectionViewConstants.REGION_INFO_STATE)
    pagination {
        computedSource { context ->
            regionInfoState[context]
                .members
                .map { member ->
                    server.createProfile(member.uniqueId, member.name)
                        .also { it.completeFromCache() }
                }
        }

        elementFactory { context, builder, _, profile ->
            val language = context.player.language()
            val uuid = profile.id ?: return@elementFactory run {
                builder.withItem(ItemType.BARRIER) {
                    displayName {
                        append(translateProtectColored(language, "protect.menu.members.unknown"))
                    }
                }
            }

            builder.withItem(ItemType.PLAYER_HEAD) {
                displayName {
                    protectColored(profile.name ?: uuid.toString())
                }
                buildLore {
                    line {
                        darkSpacer(uuid.toString())
                    }
                    emptyLine()
                    line {
                        append(translate(language, "protect.menu.members.remove-hint"))
                    }
                }
                setData(DataComponentTypes.PROFILE, ResolvableProfile.resolvableProfile(profile))
            }

            builder.onItemClick {
                playGeneralClickSound()
                player.showDialog(
                    protectionMemberRemoveConfirmationDialog(
                        player.language(),
                        regionInfoState[this],
                        profile
                    ) { update() }
                )
            }
        }
    }

    onOpen {
        val title = translate(player.language(), "protect.menu.members.title")
        modifyConfig {
            title(title)
        }
    }

    onFirstRender {
        val language = player.language()

        slot(4, 1, ViewIcon(ViewIconType.CROSS, ViewIconColor.RED).build {
            applyBackText(language)
        }).onClick { click ->
            click.openForPlayer(
                protectionInfoView::class.java,
                mapOf(ProtectionViewConstants.REGION_INFO_STATE to regionInfoState[click])
            )
        }

        slot(4, 9) {
            withItem(
                viewIcon(ViewIconType.PLUS, ViewIconColor.GREEN) {
                    displayName {
                        append(
                            translate(language, "protect.menu.members.add-name")
                                .color(TextColor.fromHexString("#91CE22"))
                                .decorate(TextDecoration.BOLD)
                        )
                    }

                    buildLore {
                        emptyLine()
                        line {
                            append(translate(language, "protect.menu.members.add-lore"))
                        }
                    }
                }
            )

            onItemClick {
                playGeneralClickSound()
                player.showDialog(protectionAddMemberDialog(player.language(), regionInfoState[this]) { update() })
            }
        }
    }
}
