package com.paisatrack.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

object IconMapper {
    fun get(key: String): ImageVector = when (key.lowercase()) {
        "work" -> Icons.Rounded.Work
        "store" -> Icons.Rounded.Storefront
        "laptop" -> Icons.Rounded.Laptop
        "star" -> Icons.Rounded.Star
        "trending" -> Icons.AutoMirrored.Rounded.TrendingUp
        "gift" -> Icons.Rounded.CardGiftcard
        "wallet" -> Icons.Rounded.AccountBalanceWallet
        "home" -> Icons.Rounded.Home
        "bolt" -> Icons.Rounded.Bolt
        "wifi" -> Icons.Rounded.Wifi
        "repeat" -> Icons.Rounded.Repeat
        "bank" -> Icons.Rounded.AccountBalance
        "school" -> Icons.Rounded.School
        "restaurant" -> Icons.Rounded.Restaurant
        "cart" -> Icons.Rounded.ShoppingCart
        "fuel" -> Icons.Rounded.LocalGasStation
        "coffee" -> Icons.Rounded.LocalCafe
        "health" -> Icons.Rounded.MedicalServices
        "bag" -> Icons.Rounded.ShoppingBag
        "movie" -> Icons.Rounded.Movie
        "water" -> Icons.Rounded.WaterDrop
        "family" -> Icons.Rounded.FamilyRestroom
        "savings" -> Icons.Rounded.Savings
        "cash" -> Icons.Rounded.Payments
        "phone" -> Icons.Rounded.Smartphone
        "card" -> Icons.Rounded.CreditCard
        "flash" -> Icons.Rounded.FlashOn
        else -> Icons.Rounded.Category
    }
}
