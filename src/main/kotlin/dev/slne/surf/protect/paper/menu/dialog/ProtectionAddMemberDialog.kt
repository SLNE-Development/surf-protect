package dev.slne.surf.protect.paper.menu.dialog

import dev.slne.surf.api.paper.dialog.base
import dev.slne.surf.api.paper.dialog.dialog
import dev.slne.surf.api.paper.dialog.type
import dev.slne.surf.protect.paper.region.info.RegionInfo
import dev.slne.surf.protect.paper.region.visual.visualizer.ProtectionVisualizerManager
import dev.slne.surf.protect.paper.util.sendTranslated
import dev.slne.surf.protect.paper.util.translate
import dev.slne.surf.protect.paper.util.translateProtectColored
import io.papermc.paper.registry.data.dialog.DialogBase
import org.bukkit.Bukkit


@Suppress("UnstableApiUsage")
fun protectionAddMemberDialog(language: String, protection: RegionInfo, afterAdd: () -> Unit) = dialog {
    base {
        afterAction(DialogBase.DialogAfterAction.CLOSE)
        title {
            append(translateProtectColored(language, "protect.dialog.add-member.title"))
        }

        body {
            plainMessage {
                append(translateProtectColored(language, "protect.dialog.add-member.prompt"))
                appendNewline()
                append(translate(language, "protect.dialog.add-member.played-before"))
            }
        }

        input {
            text("player_name") {
                label { append(translate(language, "protect.dialog.add-member.name-label")) }
                maxLength(16)
            }
        }
    }

    type {
        confirmation {
            no {
                label { append(translate(language, "protect.common.cancel")) }
            }
            yes {
                label { append(translate(language, "protect.dialog.add-member.add")) }
                action {
                    customClick { context, audience ->
                        val playerName = context.getText("player_name") ?: ""

                        if (playerName.isEmpty() || playerName.isBlank() || playerName.length > 16) {
                            audience.sendTranslated("protect.dialog.add-member.invalid-name")
                            return@customClick
                        }

                        val offlinePlayer = Bukkit.getOfflinePlayer(playerName)
                        if (!offlinePlayer.hasPlayedBefore()) {
                            audience.sendTranslated("protect.dialog.add-member.not-found")
                            return@customClick
                        }

                        if (protection.region.members.contains(offlinePlayer.uniqueId)) {
                            audience.sendTranslated("protect.dialog.add-member.already-member")
                            return@customClick
                        }

                        protection.region.members.addPlayer(offlinePlayer.uniqueId)
                        ProtectionVisualizerManager.onRegionMemberChange(protection.region)

                        audience.sendTranslated("protect.dialog.add-member.added")
                        afterAdd()
                    }
                }
            }
        }
    }
}
