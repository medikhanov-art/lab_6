package kg.iuca.lab_6.ui.components

import java.util.Locale

private val ruLocale: Locale = Locale.forLanguageTag("ru-RU")

fun formatSomAmount(amount: Double): String {
    val formatted = if (amount % 1.0 == 0.0) {
        String.format(ruLocale, "%,.0f", amount)
    } else {
        String.format(ruLocale, "%,.2f", amount)
    }
    return "$formatted сом"
}
