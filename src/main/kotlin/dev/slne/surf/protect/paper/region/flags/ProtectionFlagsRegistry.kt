package dev.slne.surf.protect.paper.region.flags

import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.protection.flags.StateFlag

object ProtectionFlagsRegistry {
    /**
     * This flag is used to determine if a region is able to be protected or not
     */
    @JvmField
    val SURF_PROTECT = StateFlag("can-surf-protect", false)

    /**
     * This flag is used to determine if a region is able to be sold or not
     */
    @JvmField
    val SURF_CAN_SELL_FLAG = StateFlag("can-surf-protect-sell", true)

    /**
     * This flag is used to determine if a region is a Großgrundstück or not
     */
    @JvmField
    val SURF_BIG_PROTECTION_FLAG = StateFlag("surf-protect-big", false)

    /**
     * This flag contains the protection flag info
     */
    @JvmField
    val SURF_PROTECT_FLAG = ProtectionFlag("surf-protect-info")

    /**
     * This flag contains the protection flag info
     */
    @JvmField
    val SURF_PROTECT_VISUALIZE = StateFlag("surf-protect-visualize", true)

    /**
     * This flag is used to determine if a region was protected using the protection system
     */
    @JvmField
    val SURF_PROTECTION = StateFlag("surf-protection", false)

    /**
     * Determines whether concrete powder solidifies into concrete when in contact with water
     */
    @JvmField
    val CONCRETE_FORM = StateFlag("concrete-form", false)

    /**
     * Controls whether gravity-affected blocks may fall in this region.
     */
    @JvmField
    val SURF_BLOCK_GRAVITY = StateFlag("apply-gravity", true)

    /**
     * Controls who may place, break and use candles inside this region.
     */
    @JvmField
    val SURF_CANDLE_INTERACT = StateFlag("surf-candle-interact", false)

    /**
     * Controls whether brittle ice may crack and break in this region, e.g. when an entity
     * stands on it. If the flag is not set, it may.
     */
    @JvmField
    val SURF_BRITTLE_ICE_BREAK = StateFlag("brittle-ice-break", true)

    fun registerFlags() = with(WorldGuard.getInstance().flagRegistry) {
        register(SURF_PROTECT)
        register(SURF_PROTECT_FLAG)
        register(SURF_CAN_SELL_FLAG)
        register(SURF_BIG_PROTECTION_FLAG)
        register(SURF_PROTECT_VISUALIZE)
        register(SURF_PROTECTION)
        register(CONCRETE_FORM)
        register(SURF_BLOCK_GRAVITY)
        register(SURF_CANDLE_INTERACT)
        register(SURF_BRITTLE_ICE_BREAK)
    }
}
