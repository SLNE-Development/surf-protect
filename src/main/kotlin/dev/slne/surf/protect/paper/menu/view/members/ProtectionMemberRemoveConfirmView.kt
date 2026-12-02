package dev.slne.surf.protect.paper.menu.view.members

import com.destroystokyo.paper.profile.PlayerProfile
import dev.slne.surf.api.paper.dialog.base
import dev.slne.surf.api.paper.dialog.dialog
import dev.slne.surf.api.paper.dialog.type
import dev.slne.surf.protect.paper.region.info.RegionInfo
import dev.slne.surf.protect.paper.region.visual.visualizer.ProtectionVisualizerManager
import dev.slne.surf.protect.paper.util.sendTranslated
import dev.slne.surf.protect.paper.util.translate
import dev.slne.surf.protect.paper.util.translateProtectColored
import dev.slne.surf.protect.paper.util.unknownPlayer
import io.papermc.paper.registry.data.dialog.DialogBase
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.`object`.ObjectContents

@Suppress("UnstableApiUsage")
fun protectionMemberRemoveConfirmationDialog(
    language: String,
    regionInfo: RegionInfo,
    member: PlayerProfile,
    onRemoved: () -> Unit
) = dialog {
    base {
        afterAction(DialogBase.DialogAfterAction.CLOSE)
        title {
            append(translateProtectColored(language, "protect.dialog.remove-member.title", TextDecoration.BOLD))
        }
        body {
            plainMessage {
                append(
                    translate(
                        language,
                        "protect.dialog.remove-member.question",
                        "member" to (member.name ?: member.id?.toString() ?: unknownPlayer(language)),
                        "head" to Component.`object`(ObjectContents.playerHead(member))
                    )
                )
            }
        }
    }

    type {
        confirmation {
            yes {
                label {
                    append(translate(language, "protect.dialog.remove-member.confirm"))
                }
                action {
                    callback {
                        val uuid = member.id
                        if (uuid != null) {
                            regionInfo.region.members.removePlayer(member.id)
                            ProtectionVisualizerManager.onRegionMemberChange(regionInfo.region)
                        }

                        it.sendTranslated(
                            "protect.dialog.remove-member.removed",
                            "member" to (member.name ?: uuid?.toString() ?: unknownPlayer(language))
                        )
                        onRemoved()
                    }
                }
            }
            no {
                label {
                    append(translate(language, "protect.common.cancel"))
                }
            }
        }
    }
}
