package dev.slne.surf.protect.paper.region.flags

import com.sk89q.worldguard.protection.flags.Flags
import com.sk89q.worldguard.protection.flags.StateFlag
import dev.slne.surf.protect.paper.util.BRITTLE_ICE_KEY
import dev.slne.surf.protect.paper.util.translateProtectColored
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.inventory.ItemType

/**
 * The flags players can edit in the flags menu. Name and description are the texts
 * `protect.flag.<entry-name>.name` and `.description`, e.g. `protect.flag.chest-access.name`.
 *
 * New protections get [initialState]. [unsetState] is the state shown in the menu while the
 * flag is not set on a region, e.g. on a protection created before the flag existed.
 */
@Suppress("UnstableApiUsage")
enum class EditableProtectionFlags(
    val icon: ItemType,
    val flag: StateFlag,
    val initialState: StateFlag.State?,
    val isPlayerRelated: Boolean = false,
    val unsetState: StateFlag.State = initialState ?: StateFlag.State.ALLOW
) {
    CHEST_ACCESS(
        icon = ItemType.CHEST,
        flag = Flags.CHEST_ACCESS,
        initialState = StateFlag.State.DENY,
        isPlayerRelated = true
    ),
    USE(
        icon = ItemType.LEVER,
        flag = Flags.USE,
        initialState = StateFlag.State.DENY,
        isPlayerRelated = true
    ),
    DAMAGE_ANIMALS(
        icon = ItemType.COOKED_BEEF,
        flag = Flags.DAMAGE_ANIMALS,
        initialState = StateFlag.State.DENY,
        isPlayerRelated = true
    ),
    SLEEP(
        icon = ItemType.RED_BED,
        flag = Flags.SLEEP,
        initialState = StateFlag.State.DENY,
        isPlayerRelated = true
    ),
    VEHICLE_PLACE(
        icon = ItemType.MINECART,
        flag = Flags.PLACE_VEHICLE,
        initialState = StateFlag.State.DENY,
        isPlayerRelated = true
    ),
    VEHICLE_DESTROY(
        icon = ItemType.TNT_MINECART,
        flag = Flags.DESTROY_VEHICLE,
        initialState = StateFlag.State.DENY,
        isPlayerRelated = true
    ),
    RIDE(
        icon = ItemType.SADDLE,
        flag = Flags.RIDE,
        initialState = StateFlag.State.DENY,
        isPlayerRelated = true
    ),
    ITEM_FRAME_ROTATION(
        icon = ItemType.ITEM_FRAME,
        flag = Flags.ITEM_FRAME_ROTATE,
        initialState = StateFlag.State.DENY,
        isPlayerRelated = true
    ),
    USE_ANVIL(
        icon = ItemType.ANVIL,
        flag = Flags.USE_ANVIL,
        initialState = StateFlag.State.DENY,
        isPlayerRelated = true
    ),
    USE_DRIPLEAF(
        icon = ItemType.BIG_DRIPLEAF,
        flag = Flags.USE_DRIPLEAF,
        initialState = StateFlag.State.DENY,
        isPlayerRelated = true
    ),
    CANDLE_INTERACT(
        icon = ItemType.CANDLE,
        flag = ProtectionFlagsRegistry.SURF_CANDLE_INTERACT,
        initialState = StateFlag.State.DENY,
        isPlayerRelated = true
    ),

    OTHER_EXPLOSION(
        icon = ItemType.END_CRYSTAL,
        flag = Flags.OTHER_EXPLOSION,
        initialState = StateFlag.State.DENY
    ),
    ENDERMAN_GRIEF(
        icon = ItemType.ENDERMAN_SPAWN_EGG,
        flag = Flags.ENDER_BUILD,
        initialState = StateFlag.State.DENY
    ),
    FIRE_SPREAD(
        icon = ItemType.FLINT_AND_STEEL,
        flag = Flags.FIRE_SPREAD,
        initialState = StateFlag.State.DENY
    ),
    TNT(
        icon = ItemType.TNT,
        flag = Flags.TNT,
        initialState = StateFlag.State.DENY
    ),
    LEAF_DECAY(
        icon = ItemType.OAK_LEAVES,
        flag = Flags.LEAF_DECAY,
        initialState = null
    ),
    GRASS_GROWTH(
        icon = ItemType.GRASS_BLOCK,
        flag = Flags.GRASS_SPREAD,
        initialState = null
    ),
    MYCELIUM_SPREAD(
        icon = ItemType.MYCELIUM,
        flag = Flags.MYCELIUM_SPREAD,
        initialState = null
    ),
    MUSHROOM_GROWTH(
        icon = ItemType.RED_MUSHROOM,
        flag = Flags.MUSHROOMS,
        initialState = null
    ),
    VINE_GROWTH(
        icon = ItemType.VINE,
        flag = Flags.VINE_GROWTH,
        initialState = null
    ),
    ROCK_GROWTH(
        icon = ItemType.DRIPSTONE_BLOCK,
        flag = Flags.ROCK_GROWTH,
        initialState = null
    ),
    SCULK_GROWTH(
        icon = ItemType.SCULK_SENSOR,
        flag = Flags.SCULK_GROWTH,
        initialState = null
    ),
    CROP_GROWTH(
        icon = ItemType.WHEAT,
        flag = Flags.CROP_GROWTH,
        initialState = null
    ),
    CORAL_FADE(
        icon = ItemType.BRAIN_CORAL,
        flag = Flags.CORAL_FADE,
        initialState = null
    ),
    CONCRETE_FORM(
        icon = ItemType.WHITE_CONCRETE_POWDER,
        flag = ProtectionFlagsRegistry.CONCRETE_FORM,
        initialState = StateFlag.State.ALLOW
    ),
    SNOWMAN_TRAILS(
        icon = ItemType.CARVED_PUMPKIN,
        flag = Flags.SNOWMAN_TRAILS,
        initialState = null
    ),
    SNOW_FALL(
        icon = ItemType.SNOW,
        flag = Flags.SNOW_FALL,
        initialState = null
    ),
    SNOW_MELT(
        icon = ItemType.SNOW,
        flag = Flags.SNOW_MELT,
        initialState = null
    ),
    ICE_FORM(
        icon = ItemType.ICE,
        flag = Flags.ICE_FORM,
        initialState = null
    ),
    ICE_MELT(
        icon = ItemType.ICE,
        flag = Flags.ICE_MELT,
        initialState = null
    ),
    BLOCK_GRAVITY(
        icon = ItemType.GRAVEL,
        flag = ProtectionFlagsRegistry.SURF_BLOCK_GRAVITY,
        initialState = StateFlag.State.ALLOW
    ),
    BRITTLE_ICE_BREAK(
        // Looked up by key, because the build API predates brittle ice (added in 26.4)
        icon = RegistryAccess.registryAccess().getRegistry(RegistryKey.ITEM).get(BRITTLE_ICE_KEY)
            ?: ItemType.BLUE_ICE,
        flag = ProtectionFlagsRegistry.SURF_BRITTLE_ICE_BREAK,
        initialState = StateFlag.State.DENY,
        unsetState = StateFlag.State.ALLOW
    );

    private val keyPrefix = "protect.flag.${name.lowercase().replace('_', '-')}"

    /** The key of the flag's description, a lore line. */
    val descriptionKey = "$keyPrefix.description"

    /** The flag's name in [language], in the protection orange and bold. */
    fun displayName(language: String): Component =
        translateProtectColored(language, "$keyPrefix.name", TextDecoration.BOLD)
}
