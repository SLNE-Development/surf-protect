package dev.slne.surf.protect.paper.message

import dev.slne.surf.api.core.font.toSmallCaps
import dev.slne.surf.api.core.messages.Colors
import dev.slne.surf.api.core.messages.adventure.buildText
import dev.slne.surf.api.core.messages.builder.SurfComponentBuilder
import dev.slne.surf.api.paper.inventory.framework.view.util.shift
import dev.slne.surf.protect.paper.config
import dev.slne.surf.protect.paper.menu.util.appendBlob
import dev.slne.surf.protect.paper.region.info.RegionInfo
import dev.slne.surf.protect.paper.region.structure.StructureSurcharge
import dev.slne.surf.protect.paper.util.castCoinFormat
import dev.slne.surf.protect.paper.util.translate
import dev.slne.surf.protect.paper.util.translatePlain
import dev.slne.surf.protect.paper.util.translateProtectColored
import dev.slne.surf.protect.paper.util.translateWhite
import dev.slne.surf.core.api.transaction.currency.Currency
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.JoinConfiguration
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import kotlin.math.roundToInt

/**
 * The messages of surf-protect that are more than one text: they are put together from several
 * keys of the `protect` namespace in the language of their receiver.
 */
object Messages {

    object Command {
        object PWho {

            /**
             * Renders detailed information about a given region and its owners and members.
             *
             * @param language the language of the receiver
             * @param info the region and its metadata
             */
            fun renderInfo(language: String, info: RegionInfo): Component {
                val name = info.name.ifEmpty { translatePlain(language, "protect.who.unnamed") }
                val id = info.region.id
                val lines = mutableListOf(
                    translate(language, "protect.who.region", "region" to if (name != id) "$name ($id)" else id)
                )

                val owners = info.owners
                if (owners.isNotEmpty()) {
                    lines += translate(language, "protect.who.owners", "owners" to playerList(language, owners.map { it.name }))
                }

                val members = info.members
                if (members.isNotEmpty()) {
                    lines += translate(language, "protect.who.members", "members" to playerList(language, members.map { it.name }))
                }

                return Component.join(JoinConfiguration.newlines(), lines)
            }

            private fun playerList(language: String, names: List<String?>) = buildText {
                appendCollection(names) { name ->
                    name?.let { Component.text(it, Colors.VARIABLE_VALUE) }
                        ?: translate(language, "protect.common.unknown-player").color(Colors.VARIABLE_VALUE)
                }
            }
        }
    }

    object BorderCrossing {
        fun borderCrossing(language: String, regionName: String, entered: Boolean) =
            translate(language, if (entered) "protect.border.entered" else "protect.border.left", "region" to regionName)
    }

    object Protecting {
        /**
         * The error that at least `config.markers.minAmount` markers are needed.
         *
         * @param language the language of the receiver
         * @param placedMarkers The number of markers that have already been placed.
         */
        fun moreMarkers(language: String, placedMarkers: Int) =
            translate(language, "protect.create.more-markers", "count" to config.markers.minAmount - placedMarkers)

        /**
         * Builds a message displaying details about a property region offered for sale,
         * including area, pricing information, currency, and distance from spawn.
         *
         * @param language the language of the receiver
         * @param area the size of the property in square blocks
         * @param effectiveCost the total calculated cost of the property
         * @param currency the currency in which the property is priced
         * @param pricePerBlock the price per individual block of the property
         * @param distanceToSpawn the distance of the property from the spawn location
         * @param structureSurcharge the surcharge for structures inside the property
         * @param chargedArea the area that has to be paid for, which is smaller than [area] when expanding
         */
        fun offer(
            language: String,
            area: Long,
            effectiveCost: Double,
            currency: Currency,
            pricePerBlock: Double,
            distanceToSpawn: Double,
            discountFactor: Double = 1.0,
            structureSurcharge: StructureSurcharge = StructureSurcharge.NONE,
            chargedArea: Long = area
        ) = buildText {
            val isExpanding = chargedArea != area
            val areaCost = chargedArea * pricePerBlock

            appendInfoPrefix()
            appendNewInfoPrefixedLine()
            append(translate(language, "protect.offer.for-sale"))

            appendNewInfoPrefixedLine()
            appendNewInfoPrefixedLine()
            append(translate(language, "protect.offer.area", "area" to area))
            if (isExpanding) {
                append(translate(language, "protect.offer.area-added", "area" to chargedArea))
            }

            val hasDiscount = discountFactor < 1.0
            val showPremiumHint = !hasDiscount && config.pricing.discountPercent > 0

            appendNewInfoPrefixedLine()
            appendNewInfoPrefixedLine()
            append(translate(language, "protect.offer.total", "cost" to castCoinFormat.format(effectiveCost)))

            appendNewInfoPrefixedLine()
            append(buildText {
                appendTreeBranch(isLast = false)
                append(translate(language, "protect.offer.base-price", "cost" to castCoinFormat.format(areaCost)))
                appendHoverHint()

                hoverEvent(buildText {
                    appendHoverTitle(language, "protect.offer.base-price-title")
                    appendHoverRow(
                        language,
                        "protect.offer.distance-to-spawn",
                        translate(language, "protect.offer.blocks", "count" to distanceToSpawn.roundToInt())
                    )
                    appendHoverRow(language, "protect.offer.price-per-block", castCoinFormat.format(pricePerBlock))
                    appendHoverRow(
                        language,
                        if (isExpanding) "protect.offer.new-area-label" else "protect.offer.area-label",
                        translate(language, "protect.offer.square-blocks", "count" to chargedArea)
                    )
                    appendHoverRow(
                        language,
                        "protect.offer.calculation-label",
                        calculation(language, chargedArea, pricePerBlock, areaCost)
                    )

                    if (isExpanding) {
                        appendNewline()
                        appendNewline()
                        append(translate(language, "protect.offer.expanding-note"))
                    }
                })
            })

            appendNewInfoPrefixedLine()
            append(buildText {
                appendTreeBranch(isLast = !hasDiscount && !showPremiumHint)
                append(
                    translate(
                        language,
                        "protect.offer.structure-surcharge",
                        "cost" to castCoinFormat.format(structureSurcharge.totalCost)
                    )
                )
                appendHoverHint()

                hoverEvent(buildText {
                    appendHoverTitle(language, "protect.offer.structure-surcharge-title")

                    if (structureSurcharge.parts.isEmpty()) {
                        appendNewline()
                        append(translate(language, "protect.offer.no-structure"))
                        return@buildText
                    }

                    for (part in structureSurcharge.parts) {
                        appendHoverRow(
                            Component.text("${part.displayName}: ".toSmallCaps()),
                            calculation(language, part.blocks, part.pricePerBlock, part.cost)
                        )
                    }
                    appendNewline()
                    appendNewline()
                    append(translate(language, "protect.offer.surcharge-not-refunded"))
                })
            })

            if (hasDiscount) {
                val originalCost = areaCost + structureSurcharge.totalCost
                val discountPercent = ((1.0 - discountFactor) * 100).roundToInt()

                appendNewInfoPrefixedLine()
                appendTreeBranch(isLast = true)
                append(
                    translate(
                        language,
                        "protect.offer.premium-discount",
                        "percent" to discountPercent,
                        "amount" to castCoinFormat.format(originalCost - effectiveCost)
                    )
                )
            }

            if (showPremiumHint) {
                val originalCost = areaCost + structureSurcharge.totalCost
                val premiumCost = (originalCost * config.pricing.discountModifier).roundToInt()

                appendNewInfoPrefixedLine()
                append(buildText {
                    appendTreeBranch(isLast = true)
                    append(
                        translate(
                            language,
                            "protect.offer.premium-hint",
                            "premium" to config.pricing.premiumPrefixComponent,
                            "shift" to shift(HALF_SPACE_WIDTH),
                            "amount" to castCoinFormat.format(effectiveCost - premiumCost),
                            "percent" to config.pricing.discountPercent
                        )
                    )
                    appendHoverHint()
                    clickOpensUrl(config.pricing.premiumShopUrl)

                    hoverEvent(buildText {
                        appendHoverTitle(language, "protect.offer.premium-title")
                        appendNewline()
                        append(translate(language, "protect.offer.premium-shop-hint"))
                    })
                })
            }

            appendNewInfoPrefixedLine()
            appendNewInfoPrefixedLine()
            append(translate(language, "protect.offer.confirm"))
        }
    }

    /**
     * Appends a small icon to show players that the text has a hover.
     */
    private fun SurfComponentBuilder.appendHoverHint() = info(" ℹ")

    /** Half the width of a space in pixels, used after the premium prefix which already ends with some spacing. */
    private const val HALF_SPACE_WIDTH = 2

    /**
     * Appends a tree branch to show that the line is part of the line above.
     */
    private fun SurfComponentBuilder.appendTreeBranch(isLast: Boolean) =
        spacer(if (isLast) "└ " else "├ ")

    /**
     * Appends the title of a hover, styled like the region information lore.
     */
    private fun SurfComponentBuilder.appendHoverTitle(language: String, key: String) =
        append(translateProtectColored(language, key, TextDecoration.BOLD))

    /**
     * Appends a `▪ Key: Value` row to a hover, styled like the region information lore.
     */
    private fun SurfComponentBuilder.appendHoverRow(language: String, labelKey: String, value: Any) =
        appendHoverRow(translateWhite(language, labelKey), value)

    private fun SurfComponentBuilder.appendHoverRow(label: Component, value: Any) {
        appendNewline()
        appendBlob()
        appendSpace()
        append(label.colorIfAbsent(NamedTextColor.WHITE))
        when (value) {
            is Component -> append(value.colorIfAbsent(Colors.VARIABLE_VALUE))
            else -> variableValue(value.toString())
        }
    }

    /**
     * Formats a price calculation like `441 Blöcke² × 20 CC = 8.820 CC`.
     */
    private fun calculation(language: String, blocks: Long, pricePerBlock: Double, cost: Double) =
        translate(
            language,
            "protect.offer.calculation",
            "blocks" to blocks,
            "price" to castCoinFormat.format(pricePerBlock),
            "cost" to castCoinFormat.format(cost)
        )
}
