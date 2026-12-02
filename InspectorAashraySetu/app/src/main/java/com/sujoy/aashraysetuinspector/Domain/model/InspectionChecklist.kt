package com.sujoy.aashraysetuinspector.Domain.model

data class InspectionCategory(
    val code: String,
    val title: String,
    val hint: String
)

object InspectionChecklist {

    val CATEGORIES = listOf(
        InspectionCategory(
            "HYGIENE", "Hygiene",
            "Rooms, bathrooms, kitchen and drinking water"
        ),
        InspectionCategory(
            "FOOD", "Food",
            "Menu followed, quality and quantity"
        ),
        InspectionCategory(
            "MEDICAL", "Medical care",
            "Medicines, doctor visits and emergency kit"
        ),
        InspectionCategory(
            "SAFETY", "Safety",
            "Fire safety, CCTV and staff verification"
        ),
        InspectionCategory(
            "WELLBEING", "Resident wellbeing",
            "Talk to residents: mood and complaints"
        ),
        InspectionCategory(
            "STAFF", "Staff behaviour",
            "Attitude, attendance and respect"
        ),
        InspectionCategory(
            "RECORDS", "Records",
            "Resident register, visitor register and donations"
        )
    )

    val CODES: List<String> = CATEGORIES.map { it.code }

    /** A score at or below this needs a written comment. */
    const val LOW_SCORE = 2

    fun scoreLabel(score: Int): String = when (score) {
        1 -> "Very poor"
        2 -> "Poor"
        3 -> "Fair"
        4 -> "Good"
        5 -> "Excellent"
        else -> ""
    }
}