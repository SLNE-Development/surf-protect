package dev.slne.surf.protect.paper.menu.view.sell

import com.github.shynixn.mccoroutine.folia.entityDispatcher
import com.github.shynixn.mccoroutine.folia.launch
import com.sk89q.worldguard.protection.flags.StateFlag
import dev.slne.surf.api.core.messages.adventure.appendNewline
import dev.slne.surf.api.paper.dialog.*
import dev.slne.surf.api.paper.nms.NmsUseWithCaution
import dev.slne.surf.protect.paper.config
import dev.slne.surf.protect.paper.menu.util.playYesSound
import dev.slne.surf.protect.paper.menu.util.renderRegionInformation
import dev.slne.surf.protect.paper.plugin
import dev.slne.surf.protect.paper.region.flags.ProtectionFlagsRegistry
import dev.slne.surf.protect.paper.region.info.RegionInfo
import dev.slne.surf.protect.paper.region.visual.visualizer.ProtectionVisualizerManager
import dev.slne.surf.protect.paper.user.protectionUser
import dev.slne.surf.protect.paper.util.translate
import dev.slne.surf.protect.paper.util.translateProtectColored
import dev.slne.surf.core.api.transaction.TransactionResult
import io.papermc.paper.registry.data.dialog.DialogBase
import kotlinx.coroutines.withContext
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.JoinConfiguration
import net.kyori.adventure.text.format.TextDecoration
import kotlin.math.roundToInt

@Suppress("UnstableApiUsage")
@OptIn(NmsUseWithCaution::class)
fun protectionSellConfirmationDialog(language: String, regionInfo: RegionInfo, afterSell: () -> Unit) = dialog {
    base {
        afterAction(DialogBase.DialogAfterAction.WAIT_FOR_RESPONSE)
        title {
            append(translateProtectColored(language, "protect.dialog.sell.title", TextDecoration.BOLD))
        }
        body {
            plainMessage {
                append(translate(language, "protect.dialog.sell.question", "region" to regionInfo.name))
                appendNewline(2)
                append(
                    Component.join(
                        JoinConfiguration.newlines(),
                        renderRegionInformation(language, regionInfo, false)
                    )
                )
            }
        }
    }

    type {
        confirmation {
            no {
                label { append(translate(language, "protect.common.cancel")) }
                action {
                    playerCallback {
                        it.clearDialogs(true)
                    }
                }
            }
            yes {
                label { append(translate(language, "protect.dialog.sell.sell")) }
                action {
                    playerCallback { player ->
                        val region = regionInfo.region
                        val canSellState = region.getFlag(ProtectionFlagsRegistry.SURF_CAN_SELL_FLAG)
                        val canSell = canSellState == StateFlag.State.ALLOW || canSellState == null

                        if (!canSell) {
                            player.showDialog(
                                noticeDialog(
                                    title = translate(language, "protect.dialog.sell.not-sellable-title"),
                                    notice = translate(language, "protect.dialog.sell.not-sellable")
                                )
                            )
                            return@playerCallback
                        }

                        val regionManager = regionInfo.regionManager

                        if (regionManager == null) {
                            player.showDialog(
                                noticeDialog(
                                    title = translate(language, "protect.dialog.sell.gone-title"),
                                    notice = translate(language, "protect.dialog.sell.gone")
                                )
                            )
                            return@playerCallback
                        }

                        plugin.launch {
                            val result = player.protectionUser()
                                .surfPlayer
                                .deposit(
                                    regionInfo.retailPrice.roundToInt().toBigDecimal(),
                                    config.currency.currency
                                )

                            if (!result.success) {
                                player.showDialog(
                                    noticeDialog(
                                        translate(language, "protect.dialog.sell.failed-title"),
                                        translate(language, "protect.dialog.sell.failed")
                                    )
                                )
                                return@launch
                            }

                            regionManager.removeRegion(region.id)
                            ProtectionVisualizerManager.onRegionDeletion(region)

                            if (result !is TransactionResult.Success) return@launch

                            withContext(plugin.entityDispatcher(player)) {
                                player.playYesSound()
                                player.showDialog(dialog {
                                    base {
                                        afterAction(DialogBase.DialogAfterAction.CLOSE)
                                        preventClosingWithEscape()
                                        title {
                                            append(translate(language, "protect.dialog.sell.sold-title"))
                                        }
                                        body {
                                            plainMessage {
                                                append(
                                                    translate(
                                                        language,
                                                        "protect.dialog.sell.sold",
                                                        "amount" to result.transaction.currency.format(result.transaction.amount)
                                                    )
                                                )
                                            }
                                        }
                                    }
                                    type {
                                        notice {
                                            label { translatable("gui.ok") }
                                            action {
                                                playerCallback {
                                                    afterSell()
                                                }
                                            }
                                        }
                                    }
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}
