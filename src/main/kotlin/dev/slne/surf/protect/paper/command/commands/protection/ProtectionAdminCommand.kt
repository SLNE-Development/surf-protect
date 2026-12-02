package dev.slne.surf.protect.paper.command.commands.protection

import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldguard.protection.flags.Flags
import com.sk89q.worldguard.protection.regions.ProtectedRegion
import dev.jorel.commandapi.kotlindsl.*
import dev.slne.surf.protect.paper.command.commands.protection.argument.protectionArgument
import dev.slne.surf.protect.paper.configManager
import dev.slne.surf.protect.paper.permission.ProtectPermissionRegistry
import dev.slne.surf.protect.paper.structureSurchargeConfigManager
import dev.slne.surf.protect.paper.util.getRegionManagerOrNull
import dev.slne.surf.protect.paper.util.sendTranslated

fun protectionAdminCommand() = commandTree("protectionadmin") {
    withPermission(ProtectPermissionRegistry.PROTECTION_ADMIN_COMMAND)

    literalArgument("delete") {
        withPermission(ProtectPermissionRegistry.PROTECTION_ADMIN_DELETE)
        protectionArgument("protection") {
            anyExecutor { executor, args ->
                val protection: ProtectedRegion by args

                val regionManager = protection.getRegionManagerOrNull() ?: run {
                    executor.sendTranslated("protect.admin.not-exists")
                    return@anyExecutor
                }

                regionManager.removeRegion(protection.id)

                executor.sendTranslated("protect.admin.deleted")
            }
        }
    }

    literalArgument("teleport") {
        withPermission(ProtectPermissionRegistry.PROTECTION_ADMIN_TELEPORT)
        protectionArgument("protection") {
            playerExecutor { player, args ->
                val protection: ProtectedRegion by args

                val regionManager = protection.getRegionManagerOrNull() ?: run {
                    player.sendTranslated("protect.admin.not-exists")
                    return@playerExecutor
                }

                player.teleportAsync(BukkitAdapter.adapt(protection.getFlag(Flags.TELE_LOC)))
                    .thenRun {
                        player.sendTranslated("protect.admin.teleported")
                    }
            }
        }
    }

    literalArgument("reload") {
        withPermission(ProtectPermissionRegistry.PROTECTION_ADMIN_RELOAD)
        anyExecutor { executor, _ ->
            configManager.reload()
            structureSurchargeConfigManager.reload()

            executor.sendTranslated("protect.admin.reloaded")
        }
    }
}