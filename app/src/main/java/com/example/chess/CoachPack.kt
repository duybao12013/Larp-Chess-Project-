package com.example.chess

import com.example.R

/** The 20 Ladder coaches: the Bot Coach mascot plus the 19 portraits of the coaches pack. */
object CoachPack {
    const val DEFAULT_ID = "pack_botcoach"

    private fun coach(key: String, name: String, avatar: Int) =
        CoachProfile("pack_$key", name, "Ladder Coach", "HLV Ladder", avatar)

    val coaches: List<CoachProfile> = listOf(
        coach("botcoach", "Bot Coach", R.drawable.coach_botcoach),
        coach("magnus", "Magnus", R.drawable.coach_magnus),
        coach("hikaru", "Hikaru", R.drawable.coach_hikaru),
        coach("gotham", "Gotham", R.drawable.coach_gotham),
        coach("levy", "Levy", R.drawable.coach_levy),
        coach("danya", "Danya", R.drawable.coach_danya),
        coach("naroditsky", "Naroditsky", R.drawable.coach_naroditsky),
        coach("anna", "Anna", R.drawable.coach_anna),
        coach("eric", "Eric Hansen", R.drawable.coach_eric),
        coach("chessbrah", "Chessbrah", R.drawable.coach_chessbrah),
        coach("rensch", "Daniel Rensch", R.drawable.coach_rensch),
        coach("polgar", "Polgar", R.drawable.coach_polgar),
        coach("kasparov", "Kasparov", R.drawable.coach_kasparov),
        coach("carlsen", "Carlsen", R.drawable.coach_carlsen),
        coach("so", "So", R.drawable.coach_so),
        coach("giri", "Anish Giri", R.drawable.coach_giri),
        coach("razvan", "Razvan", R.drawable.coach_razvan),
        coach("fabi", "Fabi", R.drawable.coach_fabi),
        coach("tania", "Tania", R.drawable.coach_tania),
        coach("judit", "Judit", R.drawable.coach_judit)
    )

    fun find(id: String): CoachProfile = coaches.firstOrNull { it.id == id } ?: coaches.first()

    /** Resolves "/coach name" or a plain name. */
    fun fromCommand(input: String): CoachProfile? {
        val query = input.trim().removePrefix("/coach").trim()
        if (query.isEmpty()) return null
        return coaches.firstOrNull { it.name.equals(query, ignoreCase = true) }
            ?: coaches.firstOrNull { it.name.startsWith(query, ignoreCase = true) }
    }

    fun line(mood: CoachMood, isVi: Boolean): String {
        fun t(en: String, vi: String) = if (isVi) vi else en
        return when (mood) {
            CoachMood.NEUTRAL -> listOf(
                t("Welcome back, Challenger!", "Chào mừng trở lại, đấu thủ!"),
                t("Ready to sharpen your skills?", "Sẵn sàng mài giũa kỹ năng chưa?"),
                t("Let's turn your mistakes into victories.", "Cùng biến sai lầm thành chiến thắng nào.")
            ).random()
            CoachMood.ENCOURAGING, CoachMood.TRICKY -> t("Interesting move!", "Nước đi thú vị đấy!")
            CoachMood.THINKING, CoachMood.WARNING -> t("Think carefully. Every move matters.", "Suy nghĩ kỹ nhé. Nước nào cũng quan trọng.")
            CoachMood.SURPRISED, CoachMood.SAD -> t("You missed a stronger continuation!", "Bạn đã bỏ lỡ một phương án mạnh hơn!")
            CoachMood.HAPPY, CoachMood.BRILLIANT -> t("Excellent calculation!", "Tính toán xuất sắc!")
            CoachMood.VICTORY -> t("Victory! Brilliant performance!", "Chiến thắng! Thể hiện quá đỉnh!")
            CoachMood.DEFEAT -> listOf(
                t("Don't worry. Learn and come back stronger.", "Đừng lo. Rút kinh nghiệm rồi trở lại mạnh hơn."),
                t("Your next opponent won't be so lucky!", "Đối thủ tiếp theo sẽ không may mắn thế đâu!")
            ).random()
        }
    }
}
