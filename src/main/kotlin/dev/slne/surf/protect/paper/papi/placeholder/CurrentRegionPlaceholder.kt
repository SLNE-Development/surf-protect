package dev.slne.surf.protect.paper.papi.placeholder

import dev.slne.surf.api.paper.hook.papi.expansion.PapiPlaceholder
import dev.slne.surf.protect.paper.region.info.RegionInfo
import dev.slne.surf.protect.paper.util.getProtectedRegions
import dev.slne.surf.protect.paper.util.language
import dev.slne.surf.protect.paper.util.translatePlain
import org.bukkit.OfflinePlayer

object CurrentRegionPlaceholder : PapiPlaceholder("current-region") {
    override fun parse(
        player: OfflinePlayer,
        args: List<String>
    ): String? {
        val player = player.player ?: return null
        val region = player.location.getProtectedRegions(false).firstOrNull()

        return if (region == null) {
            translatePlain(player.language(), "protect.common.wilderness")
        } else {
            RegionInfo(region).name
        }
    }
}
