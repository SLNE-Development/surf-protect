package dev.slne.surf.protect.paper.menu.dialog

import com.github.shynixn.mccoroutine.folia.entityDispatcher
import com.github.shynixn.mccoroutine.folia.launch
import dev.slne.surf.api.core.util.toCharSet
import dev.slne.surf.api.paper.dialog.*
import dev.slne.surf.api.paper.nms.NmsUseWithCaution
import dev.slne.surf.protect.paper.config
import dev.slne.surf.protect.paper.plugin
import dev.slne.surf.protect.paper.region.info.ProtectionFlagInfo
import dev.slne.surf.protect.paper.region.info.RegionInfo
import dev.slne.surf.protect.paper.util.translate
import dev.slne.surf.protect.paper.util.translateProtectColored
import dev.slne.surf.core.api.transaction.TransactionResult
import dev.slne.surf.core.api.player.SurfPlayer
import io.papermc.paper.registry.data.dialog.DialogBase
import kotlinx.coroutines.withContext
import org.bukkit.entity.Player

@OptIn(NmsUseWithCaution::class)
@Suppress("UnstableApiUsage")
fun protectionRenameDialog(language: String, protection: RegionInfo, afterRename: () -> Unit) = dialog {
    base {
        afterAction(DialogBase.DialogAfterAction.WAIT_FOR_RESPONSE)
        title {
            append(translateProtectColored(language, "protect.dialog.rename.title"))
        }
        body {
            plainMessage {
                append(translateProtectColored(language, "protect.dialog.rename.prompt"))
                appendNewline()
                appendNewline {
                    append(
                        translate(
                            language,
                            "protect.dialog.rename.cost",
                            "price" to config.currency.currency.format(config.protection.renamePrice.toDouble())
                        )
                    )
                }
                appendNewline {
                    append(
                        translate(
                            language,
                            "protect.dialog.rename.length",
                            "min" to config.protection.minNameLength,
                            "max" to config.protection.maxNameLength
                        )
                    )
                }
            }
            input {
                text("new_name") {
                    label { append(translate(language, "protect.dialog.rename.name-label")) }
                    maxLength(config.protection.maxNameLength)
                    initial(protection.name)
                }
            }
        }
    }

    type {
        confirmation {
            no {
                label { append(translate(language, "protect.common.cancel")) }
                action {
                    playerCallback { it.clearDialogs(true) }
                }
            }
            yes {
                label { append(translate(language, "protect.dialog.rename.rename")) }
                action {
                    customPlayerClick { context, player ->
                        val newName = context.getText("new_name") ?: ""
                        handleRename(language, player, newName, protection, afterRename)
                    }
                }
            }
        }
    }
}

private val chars = (('a'..'z') + ('A'..'Z') + ('0'..'9') + listOf(' ', '_', '-')).toCharSet()

@Suppress("UnstableApiUsage")
@OptIn(NmsUseWithCaution::class)
private fun handleRename(
    language: String,
    player: Player,
    newName: String,
    protection: RegionInfo,
    afterRename: () -> Unit
) {
    fun showNotice(titleKey: String, noticeKey: String, vararg placeholders: Pair<String, Any?>) {
        player.showDialog(
            noticeDialog(
                title = translate(language, titleKey),
                notice = translate(language, noticeKey, *placeholders)
            )
        )
    }

    if (newName.length < config.protection.minNameLength) {
        showNotice(
            "protect.dialog.rename.invalid-title",
            "protect.dialog.rename.too-short",
            "min" to config.protection.minNameLength
        )
        return
    }

    if (newName.length > config.protection.maxNameLength) {
        showNotice(
            "protect.dialog.rename.invalid-title",
            "protect.dialog.rename.too-long",
            "max" to config.protection.maxNameLength
        )
        return
    }

    if (protection.name == newName) {
        showNotice("protect.dialog.rename.invalid-title", "protect.dialog.rename.same-name")
        return
    }

    if (newName.any { !chars.contains(it) }) {
        showNotice("protect.dialog.rename.invalid-title", "protect.dialog.rename.invalid-characters")
        return
    }

    plugin.launch {
        val result = SurfPlayer(player.uniqueId).withdraw(
            config.protection.renamePrice.toBigDecimal(),
            config.currency.currency
        )

        when (result) {
            is TransactionResult.DatabaseError ->
                showNotice("protect.dialog.rename.unknown-error-title", "protect.dialog.rename.unknown-error")

            is TransactionResult.ReceiverInsufficientFunds, TransactionResult.SenderInsufficientFunds ->
                showNotice("protect.dialog.rename.insufficient-funds-title", "protect.dialog.rename.insufficient-funds")

            is TransactionResult.Success -> {
                protection.setProtectionInfoToRegion(ProtectionFlagInfo(newName))

                showNotice("protect.dialog.rename.success-title", "protect.dialog.rename.success")

                withContext(plugin.entityDispatcher(player)) {
                    afterRename()
                }
            }

            is TransactionResult.TransferSuccess ->
                showNotice("protect.dialog.rename.unexpected-title", "protect.dialog.rename.unexpected")

            is TransactionResult.CurrencyDisabled ->
                showNotice("protect.dialog.rename.currency-disabled-title", "protect.dialog.rename.currency-disabled")

            is TransactionResult.TransfersLocked ->
                showNotice("protect.dialog.rename.transfers-locked-title", "protect.dialog.rename.transfers-locked")
        }
    }
}
