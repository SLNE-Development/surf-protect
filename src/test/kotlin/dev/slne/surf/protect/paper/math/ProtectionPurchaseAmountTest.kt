package dev.slne.surf.protect.paper.math

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals

class ProtectionPurchaseAmountTest {
    @Test
    fun `purchase amount uses a positive withdrawal amount`() {
        val cost = Mth.EffectiveCostResult(3323.0, 3.0, 1000.0, 0.8)

        assertEquals(BigDecimal("3323"), cost.purchaseAmount)
    }

    @Test
    fun `purchase amount retains whole coin rounding`() {
        val cost = Mth.EffectiveCostResult(3322.6, 3.0, 1000.0)

        assertEquals(BigDecimal("3323"), cost.purchaseAmount)
    }
}
