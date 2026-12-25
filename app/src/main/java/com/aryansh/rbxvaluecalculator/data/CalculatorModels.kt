package com.aryansh.rbxvaluecalculator.data


import kotlin.math.roundToInt

/** Official Roblox Robux purchase tiers (verified mid-2026 pricing). */
data class RobuxPack(val robux: Int, val priceUsd: Double)

val OFFICIAL_PACKS = listOf(
    RobuxPack(400, 4.99),
    RobuxPack(800, 9.99),
    RobuxPack(1700, 19.99),
    RobuxPack(4500, 49.99),
    RobuxPack(10000, 99.99)
).sortedByDescending { it.robux }

/** Static approximate FX rates relative to USD. Refresh periodically or
 *  swap in a live FX API call later — these are intentionally simple
 *  for an offline-first calculator. */
enum class CurrencyCode(val symbol: String, val rateFromUsd: Double, val label: String) {
    USD("$", 1.0, "US Dollar"),
    INR("₹", 83.0, "Indian Rupee"),
    EUR("€", 0.92, "Euro"),
    GBP("£", 0.79, "British Pound")
}

/** Roblox pays creators a different (lower) rate when they cash out
 *  Earned Robux via Developer Exchange than what players pay to buy it. */
enum class DevExRate(val ratePerRobux: Double, val label: String) {
    STANDARD(0.0035, "Standard DevEx ($0.0035 / R$)"),
    US18_NEW(0.0054, "US 18+ New Rate ($0.0054 / R$)")
}

enum class SavingsPeriod(val label: String, val periodsPerMonth: Double) {
    WEEKLY("Weekly", 4.345),
    MONTHLY("Monthly", 1.0)
}

object RobuxCalculator {

    /** Baseline player purchase rate, derived from the $9.99 / 800 R$ tier. */
    const val BASE_PURCHASE_RATE_USD = 9.99 / 800.0 // ≈ $0.012488 per Robux

    fun robuxToUsd(robux: Double): Double = robux * BASE_PURCHASE_RATE_USD

    fun usdToRobux(usd: Double): Int = (usd / BASE_PURCHASE_RATE_USD).roundToInt()

    fun usdToCurrency(usd: Double, currency: CurrencyCode): Double = usd * currency.rateFromUsd

    fun currencyToUsd(amount: Double, currency: CurrencyCode): Double = amount / currency.rateFromUsd

    fun robuxToDevExUsd(robux: Double, rate: DevExRate): Double = robux * rate.ratePerRobux

    /** Greedy best-value pack combo to reach at least [targetRobux]. */
    fun findBestPackCombo(targetRobux: Int): List<Pair<RobuxPack, Int>> {
        if (targetRobux <= 0) return emptyList()
        var remaining = targetRobux
        val result = mutableListOf<Pair<RobuxPack, Int>>()

        for (pack in OFFICIAL_PACKS) {
            val count = remaining / pack.robux
            if (count > 0) {
                result.add(pack to count)
                remaining -= count * pack.robux
            }
        }
        if (remaining > 0) {
            val smallest = OFFICIAL_PACKS.last()
            val idx = result.indexOfFirst { it.first == smallest }
            if (idx >= 0) {
                val (pack, count) = result[idx]
                result[idx] = pack to (count + 1)
            } else {
                result.add(smallest to 1)
            }
        }
        return result.sortedByDescending { it.first.robux }
    }

    fun comboTotalCostUsd(combo: List<Pair<RobuxPack, Int>>): Double =
        combo.sumOf { (pack, count) -> pack.priceUsd * count }

    fun comboTotalRobux(combo: List<Pair<RobuxPack, Int>>): Int =
        combo.sumOf { (pack, count) -> pack.robux * count }
}

fun formatCurrency(amount: Double, currency: CurrencyCode): String =
    "${currency.symbol}${"%,.2f".format(amount)}"

fun formatRobux(amount: Int): String = "${"%,d".format(amount)} R$"

fun formatRobuxDouble(amount: Double): String = "${"%,.0f".format(amount)} R$"

