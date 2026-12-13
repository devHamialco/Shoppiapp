package com.example.shoppiapp.domain.formatting

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CurrencyFormatter {
    fun formatMxn(cents: Long): String {
        val isNegative = cents < 0
        val absCents = kotlin.math.abs(cents)
        val pesos = absCents / 100
        val remainder = absCents % 100
        val pesosFormatted = String.format(Locale.US, "%,d", pesos)
        val prefix = if (isNegative) "-$" else "$"
        return "$prefix$pesosFormatted.${remainder.toString().padStart(2, '0')} MXN"
    }
}

object OrderDateFormatter {
    fun formatDateTime(epochMillis: Long): String {
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return formatter.format(Date(epochMillis))
    }

    fun formatDateKey(epochMillis: Long): String {
        val formatter = SimpleDateFormat("yyyyMMdd", Locale.US)
        return formatter.format(Date(epochMillis))
    }

    fun buildOrderNumber(dateKey: String, sequence: Int): String {
        return "PED-$dateKey-${sequence.toString().padStart(4, '0')}"
    }
}
