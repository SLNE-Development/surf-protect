package dev.slne.surf.protect.paper.command.commands

import dev.jorel.commandapi.kotlindsl.commandAPICommand
import dev.jorel.commandapi.kotlindsl.playerExecutor
import dev.slne.surf.protect.paper.message.Messages
import dev.slne.surf.protect.paper.permission.ProtectPermissionRegistry
import dev.slne.surf.protect.paper.region.info.RegionInfo
import dev.slne.surf.protect.paper.util.getProtectedRegions
import dev.slne.surf.protect.paper.util.language
import dev.slne.surf.protect.paper.util.sendTranslated

fun protectionWhoCommand() = commandAPICommand("pwho") {
    withPermission(ProtectPermissionRegistry.PROTECTION_WHO_COMMAND)
    playerExecutor { player, _ ->
        val loc = player.location
        val regions = loc.getProtectedRegions()

        if (regions.isEmpty()) {
            player.sendTranslated("protect.who.not-in-region")
        }

        val language = player.language()
        regions.forEach { region ->
            player.sendMessage(Messages.Command.PWho.renderInfo(language, RegionInfo(region)))
        }
    }
}
