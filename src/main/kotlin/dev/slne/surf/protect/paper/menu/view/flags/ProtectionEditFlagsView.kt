package dev.slne.surf.protect.paper.menu.view.flags

import com.sk89q.worldguard.protection.flags.RegionGroup
import com.sk89q.worldguard.protection.flags.StateFlag
import com.sk89q.worldguard.protection.regions.ProtectedRegion
import dev.slne.surf.api.core.font.toSmallCaps
import dev.slne.surf.api.core.messages.Colors
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.dsl.onItemClick
import dev.slne.surf.api.paper.inventory.framework.dsl.renderWith
import dev.slne.surf.api.paper.inventory.framework.modifyConfig
import dev.slne.surf.api.paper.inventory.framework.view.onOpen
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIcon
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconColor
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconType
import dev.slne.surf.api.paper.inventory.framework.view.layoutTarget
import dev.slne.surf.api.paper.inventory.framework.view.onFirstRender
import dev.slne.surf.api.paper.inventory.framework.view.paginatedSurfView
import dev.slne.surf.api.paper.inventory.framework.view.pagination.AbstractPaginatedSurfView
import dev.slne.surf.api.paper.inventory.framework.view.pagination.pagination
import dev.slne.surf.api.paper.inventory.framework.view.settings
import dev.slne.surf.api.paper.inventory.framework.view.settings.PaginationViewRows
import dev.slne.surf.api.paper.inventory.framework.view.state.get
import dev.slne.surf.api.paper.inventory.framework.view.state.initialState
import dev.slne.surf.protect.paper.menu.util.appendBlob
import dev.slne.surf.protect.paper.menu.util.applyBackText
import dev.slne.surf.protect.paper.menu.util.playGeneralClickSound
import dev.slne.surf.protect.paper.menu.view.ProtectionViewConstants
import dev.slne.surf.protect.paper.menu.view.protectionInfoView
import dev.slne.surf.protect.paper.region.flags.EditableProtectionFlags
import dev.slne.surf.protect.paper.region.info.RegionInfo
import dev.slne.surf.protect.paper.util.language
import dev.slne.surf.protect.paper.util.sendTranslated
import dev.slne.surf.protect.paper.util.translate
import dev.slne.surf.protect.paper.util.translateWhite
import me.devnatan.inventoryframework.context.SlotClickContext
import org.bukkit.inventory.ItemStack

val protectionEditFlagsView: AbstractPaginatedSurfView = paginatedSurfView("protect.menu.flags.title") {
    settings {
        paginationViewRows(PaginationViewRows.THREE)
        navigateBackOnOutsideClick()
    }

    layoutTarget('F')

    val regionInfoState = initialState<RegionInfo>(ProtectionViewConstants.REGION_INFO_STATE)

    pagination {
        source(EditableProtectionFlags.entries)
        elementFactory { context, builder, _, flag ->
            builder.onItemClick {
                val regionInfo = regionInfoState[this]
                handleOnItemClick(regionInfo, flag)
            }

            builder.renderWith(flag.icon) {
                val regionInfo = regionInfoState[context]
                renderFlagItem(context.player.language(), regionInfo, flag)
            }
        }
    }

    onOpen {
        val title = translate(player.language(), "protect.menu.flags.title")
        modifyConfig {
            title(title)
        }
    }

    onFirstRender {
        slot(4, 1, ViewIcon(ViewIconType.CROSS, ViewIconColor.RED).build {
            applyBackText(player.language())
        }).onClick { click ->
            click.openForPlayer(
                protectionInfoView::class.java,
                mapOf(ProtectionViewConstants.REGION_INFO_STATE to regionInfoState[click])
            )
        }
    }
}

private fun ItemStack.renderFlagItem(
    language: String,
    regionInfo: RegionInfo,
    flag: EditableProtectionFlags
) {
    val currentState = getCurrentState(regionInfo.region, flag)

    displayName {
        append(flag.displayName(language))
    }

    buildLore {
        line { append(translate(language, "protect.menu.flags.flag-id", "flag" to flag.flag.name.toSmallCaps())) }
        emptyLine()
        line {
            appendBlob()
            appendSpace()
            append(translate(language, flag.descriptionKey))
        }
        emptyLine()
        line {
            appendBlob()
            appendSpace()

            val statusKey = if (flag.isPlayerRelated) {
                if (currentState == StateFlag.State.ALLOW) "protect.menu.flags.status-all" else "protect.menu.flags.status-members"
            } else {
                if (currentState == StateFlag.State.ALLOW) "protect.menu.flags.status-allowed" else "protect.menu.flags.status-denied"
            }
            append(translateWhite(language, statusKey))
        }
        emptyLine()
        line {
            appendSpace()
            append(translate(language, "protect.menu.flags.toggle-hint"))
        }
    }
}

private fun SlotClickContext.handleOnItemClick(
    regionInfo: RegionInfo,
    flag: EditableProtectionFlags
) {
    val region = regionInfo.region

    val newState = toggleState(region, flag)
    applyState(region, flag, newState)
    update()

    playGeneralClickSound()
    val language = player.language()
    player.sendTranslated(
        "protect.menu.flags.changed",
        "flag" to flag.displayName(language),
        "state" to translate(language, stateKey(flag, newState)).color(Colors.VARIABLE_VALUE)
    )
}

private fun getCurrentState(
    region: ProtectedRegion,
    flag: EditableProtectionFlags
): StateFlag.State {
    return if (flag.isPlayerRelated) {
        if (region.getFlag(flag.flag) == null) {
            return flag.initialState ?: StateFlag.State.ALLOW
        }

        val group = region.getFlag(flag.flag.regionGroupFlag)
        if (group == RegionGroup.MEMBERS) StateFlag.State.DENY else StateFlag.State.ALLOW
    } else {
        region.getFlag(flag.flag) ?: flag.initialState ?: StateFlag.State.ALLOW
    }
}

private fun toggleState(
    region: ProtectedRegion,
    flag: EditableProtectionFlags
): StateFlag.State {
    val current = getCurrentState(region, flag)
    return if (current == StateFlag.State.ALLOW) StateFlag.State.DENY else StateFlag.State.ALLOW
}

private fun applyState(
    region: ProtectedRegion,
    flag: EditableProtectionFlags,
    state: StateFlag.State
) {
    if (flag.isPlayerRelated) {
        region.setFlag(flag.flag, StateFlag.State.ALLOW)
        if (state == StateFlag.State.ALLOW) {
            region.setFlag(flag.flag.regionGroupFlag, null)
        } else {
            region.setFlag(flag.flag.regionGroupFlag, RegionGroup.MEMBERS)
        }
    } else {
        region.setFlag(flag.flag, state)
    }
}

private fun stateKey(flag: EditableProtectionFlags, state: StateFlag.State): String {
    return if (flag.isPlayerRelated) {
        if (state == StateFlag.State.ALLOW) "protect.menu.flags.state-everyone" else "protect.menu.flags.state-members-only"
    } else {
        if (state == StateFlag.State.ALLOW) "protect.menu.flags.state-allowed" else "protect.menu.flags.state-denied"
    }
}