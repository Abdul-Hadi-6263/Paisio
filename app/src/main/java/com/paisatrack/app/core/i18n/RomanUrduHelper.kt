package com.paisatrack.app.core.i18n

/**
 * Roman Urdu labels and search aliases for Pakistani users.
 * Search matching works regardless of whether Roman Urdu display mode is enabled.
 */
object RomanUrduHelper {
    private val displayLabels: Map<String, String> = mapOf(
        "Salary" to "Tankhwah",
        "Business" to "Karobar",
        "Freelance" to "Freelance Kaam",
        "Bonus" to "Bonus",
        "Side Income" to "Izafi Amdani",
        "Gift" to "Tohfa / Eidi",
        "Other Income" to "Doosri Amdani",
        "Rent" to "Kiraya",
        "Electricity & Gas" to "Bijli aur Gas",
        "Internet & Mobile" to "Internet aur Load",
        "Subscriptions" to "Subscriptions",
        "Loan / EMI" to "Qarz / Qist",
        "School / Tuition" to "School / Fees",
        "Food" to "Khana",
        "Groceries" to "Ration / Soda",
        "Fuel / Transport" to "Petrol / Safar",
        "Dining Out" to "Bahar Khana / Chai",
        "Health" to "Dawai / Sehat",
        "Shopping" to "Kharidari",
        "Entertainment" to "Tafreeh",
        "Utilities" to "Bills",
        "Education" to "Taleem",
        "Family" to "Ghar Walay",
        "Misc" to "Mutafarriq",
        "Savings Goal" to "Bachat"
    )

    private val searchAliases: Map<String, List<String>> = mapOf(
        "Salary" to listOf("tankhwah", "salary", "pay", "vetan"),
        "Rent" to listOf("kiraya", "rent", "makaan", "hostel"),
        "Electricity & Gas" to listOf("bijli", "gas", "sui gas", "wapda", "k-electric", "bill"),
        "Internet & Mobile" to listOf("net", "wifi", "load", "balance", "bundle", "sim", "jazz", "zong", "telenor"),
        "Food" to listOf("khana", "roti", "lunch", "dinner", "nashta", "biryani"),
        "Groceries" to listOf("ration", "soda", "sabzi", "doodh", "atta", "grocery", "mart"),
        "Fuel / Transport" to listOf("petrol", "fuel", "rickshaw", "bykea", "indrive", "yango", "careem", "safar", "kiraya"),
        "Dining Out" to listOf("chai", "coffee", "hotel", "dhaba", "cafe", "nashta"),
        "Health" to listOf("dawai", "medicine", "doctor", "sehat", "hospital", "clinic"),
        "Shopping" to listOf("kapray", "shopping", "kharidari", "jootay", "bazaar"),
        "School / Tuition" to listOf("fees", "tuition", "school", "uni", "college", "parhai"),
        "Loan / EMI" to listOf("qarz", "qist", "udhar", "emi", "loan"),
        "Savings Goal" to listOf("bachat", "saving", "committee", "bc"),
        "Gift" to listOf("eidi", "tohfa", "gift", "salami")
    )

    fun displayName(englishName: String, romanUrduEnabled: Boolean): String {
        if (!romanUrduEnabled) return englishName
        return displayLabels[englishName] ?: englishName
    }

    fun matchesQuery(categoryName: String, query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        if (categoryName.lowercase().contains(q)) return true
        val roman = displayLabels[categoryName]?.lowercase()
        if (roman != null && roman.contains(q)) return true
        val aliases = searchAliases[categoryName].orEmpty()
        return aliases.any { it.contains(q) }
    }
}
