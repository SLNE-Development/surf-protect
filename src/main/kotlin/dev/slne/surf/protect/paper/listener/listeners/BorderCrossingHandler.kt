package dev.slne.surf.protect.paper.listener.listeners

import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.util.Location
import com.sk89q.worldguard.LocalPlayer
import com.sk89q.worldguard.protection.ApplicableRegionSet
import com.sk89q.worldguard.protection.flags.StateFlag
import com.sk89q.worldguard.protection.regions.ProtectedRegion
import com.sk89q.worldguard.session.MoveType
import com.sk89q.worldguard.session.Session
import com.sk89q.worldguard.session.handler.Handler
import dev.slne.surf.protect.paper.hud.HudManager
import dev.slne.surf.protect.paper.message.Messages
import dev.slne.surf.protect.paper.plugin
import dev.slne.surf.protect.paper.region.flags.ProtectionFlagsRegistry
import dev.slne.surf.protect.paper.util.hasBorderCrossingMessagesEnabled
import dev.slne.surf.protect.paper.util.language
import org.bukkit.Bukkit

class BorderCrossingHandler(session: Session) : Handler(session) {
    override fun onCrossBoundary(
        player: LocalPlayer,
        from: Location?,
        to: Location?,
        toSet: ApplicableRegionSet?,
        entered: MutableSet<ProtectedRegion>,
        exited: MutableSet<ProtectedRegion>,
        moveType: MoveType?
    ): Boolean {
        for (region in entered) {
            handleMessage(player, region, entered = true)
        }

        for (region in exited) {
            handleMessage(player, region, entered = false)
        }

        if (plugin.hudAvailable) {
            Bukkit.getPlayer(player.uniqueId)?.let {
                HudManager.show(it, toSet?.regions?.firstOrNull())
            }
        }

        return true
    }

    private fun handleMessage(
        localPlayer: LocalPlayer,
        region: ProtectedRegion,
        entered: Boolean
    ) {
        val infoFlag = region.getFlag(ProtectionFlagsRegistry.SURF_PROTECT_FLAG) ?: return
        val protectionFlag = region.getFlag(ProtectionFlagsRegistry.SURF_PROTECTION) ?: return
        if (protectionFlag == StateFlag.State.DENY) return

        val player = BukkitAdapter.adapt(localPlayer)

        if (!player.hasBorderCrossingMessagesEnabled()) {
            return
        }

        player.sendMessage(Messages.BorderCrossing.borderCrossing(player.language(), infoFlag.name, entered))
    }

    object Factory : Handler.Factory<BorderCrossingHandler>() {
        override fun create(session: Session): BorderCrossingHandler {
            return BorderCrossingHandler(session)
        }
    }
}
