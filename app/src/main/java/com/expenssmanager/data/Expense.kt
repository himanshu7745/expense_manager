package com.expenssmanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: String,
    val subCategory: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = "",
    val paymentDate: Long? = null,
    val frequency: String = "",
    val place: String = ""
)

object Categories {
    const val MESS = "Mess"
    const val RECHARGE_INVESTMENT = "Recharge & Monthly Investments"
    const val MARKET_OUTING = "Market Outing"
    const val MISCELLANEOUS = "Miscellaneous"
    const val OUTSIDE_JUNK_FOOD = "Outside Junk Food"

    val ALL = listOf(MESS, RECHARGE_INVESTMENT, MARKET_OUTING, MISCELLANEOUS, OUTSIDE_JUNK_FOOD)

    fun subcategoriesFor(category: String): List<String> {
        return when (category) {
            MESS -> Mess.ALL
            RECHARGE_INVESTMENT -> Recharge.ALL
            MARKET_OUTING -> MarketOuting.ALL
            MISCELLANEOUS -> Miscellaneous.ALL
            OUTSIDE_JUNK_FOOD -> JunkFood.ALL
            else -> Miscellaneous.ALL
        }
    }

    fun monthlyBudgetFor(category: String): Double {
        return when (category) {
            MESS -> 4500.0
            RECHARGE_INVESTMENT -> 3500.0
            MARKET_OUTING -> 2500.0
            MISCELLANEOUS -> 1500.0
            OUTSIDE_JUNK_FOOD -> 1200.0
            else -> 0.0
        }
    }

    object Mess {
        const val DIET = "Diet"
        const val NON_DIET = "Non-Diet"
        val ALL = listOf(DIET, NON_DIET)
    }

    object Recharge {
        const val MOBILE_RECHARGE = "Mobile/Data Recharge"
        const val SIP_INVESTMENT = "SIP/Monthly Investment"
        const val SUBSCRIPTION = "Subscription"
        val ALL = listOf(MOBILE_RECHARGE, SIP_INVESTMENT, SUBSCRIPTION)
    }

    object MarketOuting {
        const val TRANSPORT = "Transport (Tempo/Auto)"
        const val FOOD = "Food"
        const val SHOPPING = "Purchases/Shopping"
        const val MOVIES = "Movies/Entertainment"
        const val OTHERS = "Others"
        val ALL = listOf(TRANSPORT, FOOD, SHOPPING, MOVIES, OTHERS)
    }

    object Miscellaneous {
        const val GENERAL = "General"
        val ALL = listOf(GENERAL)
    }

    object JunkFood {
        const val BOYS_WINDOW = "Boys' Window"
        const val OTHER_STALLS = "Other Food Stalls/Restaurants"
        val ALL = listOf(BOYS_WINDOW, OTHER_STALLS)
    }
}
