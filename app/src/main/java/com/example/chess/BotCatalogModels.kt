package com.example.chess

import androidx.annotation.DrawableRes
import com.example.R

enum class BotCategory(val labelEn: String, val labelVi: String) {
    ALL("All", "Tất cả"),
    ENGINE("Ladder Bots", "Bot Xếp hạng"),
    COACH("Coaches", "Huấn luyện"),
    TIER("Tiers", "Bậc đấu"),
    THEMED("Themed", "Đặc biệt"),
    MASTER("Masters", "Kiện tướng"),
    FEATURED("Featured", "Nổi bật")
}

enum class BotStyle(val labelEn: String, val labelVi: String, val captureBonus: Int, val centerBonus: Int) {
    BALANCED("Balanced", "Cân bằng", 0, 0),
    AGGRESSIVE("Aggressive", "Tấn công", 38, 12),
    TACTICAL("Tactical", "Chiến thuật", 28, 16),
    SOLID("Solid", "Vững chắc", -8, 18),
    CREATIVE("Creative", "Sáng tạo", 10, 24)
}

data class BotProfile(
    val id: String,
    val displayName: String,
    val category: BotCategory,
    val elo: Int,
    val depth: Int,
    val jitterCp: Int,
    val style: BotStyle,
    val bioEn: String,
    val bioVi: String,
    @param:DrawableRes val avatarRes: Int
) {
    fun rankBadge(): RankBadgeInfo = EloRatingSystem.tierFor(elo, "", hasBeatenAdmin = false)

    fun toAiDifficulty(): AiDifficulty = when {
        elo < 850 -> AiDifficulty.BEGINNER
        elo < 1300 -> AiDifficulty.CASUAL
        elo < 1750 -> AiDifficulty.CLUB
        else -> AiDifficulty.MASTER
    }
}

enum class CoachMood(val badge: String, val labelEn: String, val labelVi: String) {
    NEUTRAL("•", "Ready", "Sẵn sàng"),
    ENCOURAGING("↗", "Keep pushing", "Cố lên"),
    BRILLIANT("!!", "Brilliant!", "Thiên tài!"),
    HAPPY("!", "Great move", "Rất hay"),
    THINKING("…", "Thinking", "Đang xem"),
    WARNING("?!", "Careful", "Cẩn thận"),
    SURPRISED("?", "Mistake", "Chưa tốt"),
    TRICKY("?", "Tricky?", "Khó lường?"),
    SAD("??", "Blunder!", "Sai sót lớn!"),
    VICTORY("★", "Victory!", "Chiến thắng!"),
    DEFEAT("♥", "Good try", "Cố gắng tốt")
}

data class CoachProfile(
    val id: String,
    val name: String,
    val titleEn: String,
    val titleVi: String,
    @param:DrawableRes val baseAvatarRes: Int,
    val moodOverrides: Map<CoachMood, Int> = emptyMap()
) {
    @DrawableRes
    fun avatarFor(mood: CoachMood): Int = moodOverrides[mood] ?: baseAvatarRes
}

object BotCatalog {
    val bots: List<BotProfile> get() = BotCatalogData.allBots

    val coaches: List<CoachProfile> = listOf(
        CoachProfile(
            id = "danny",
            name = "Danny",
            titleEn = "Energetic Tactician",
            titleVi = "Chiến thuật nhiệt huyết",
            baseAvatarRes = R.drawable.av_danny
        ),
        CoachProfile(
            id = "danya",
            name = "Danya",
            titleEn = "Deep Explainer",
            titleVi = "Phân tích sâu sắc",
            baseAvatarRes = R.drawable.av_danya
        ),
        CoachProfile(
            id = "david",
            name = "David",
            titleEn = "Calm Strategist",
            titleVi = "Chiến lược điềm tĩnh",
            baseAvatarRes = R.drawable.av_david
        ),
        CoachProfile(
            id = "aman",
            name = "Aman",
            titleEn = "Bold Attacker",
            titleVi = "Tấn công táo bạo",
            baseAvatarRes = R.drawable.av_aman
        ),
        CoachProfile(
            id = "witty_alien",
            name = "Witty Alien",
            titleEn = "Brilliant Cuz I Said So",
            titleVi = "Thiên tài vì tôi bảo thế",
            baseAvatarRes = R.drawable.pack_witty_alien
        ),
        CoachProfile(
            id = "bobby_fischer",
            name = "Bobby Fischer",
            titleEn = "Blunt Legend",
            titleVi = "Huyền thoại thẳng thắn",
            baseAvatarRes = R.drawable.pack_bobby_fischer
        ),
        CoachProfile(
            id = "levy_rozman",
            name = "Levy Rozman",
            titleEn = "Gotham Tactician",
            titleVi = "Phong cách Gotham",
            baseAvatarRes = R.drawable.pack_levy_rozman
        ),
        CoachProfile(
            id = "le_quang_liem",
            name = "Liêm Coach",
            titleEn = "Vietnam Spirit",
            titleVi = "Tinh thần Việt Nam",
            baseAvatarRes = R.drawable.lql_avatar
        )
    )

    val defaultBotId = "level_6"
    val defaultCoachId = "danny"

    fun findBot(id: String?): BotProfile =
        if (id.isNullOrBlank()) bots.firstOrNull { it.id == defaultBotId } ?: bots.first()
        else bots.firstOrNull { it.id == id } ?: bots.firstOrNull { it.id == defaultBotId } ?: bots.first()

    fun findCoach(id: String?): CoachProfile =
        if (id.isNullOrBlank()) coaches.first()
        else coaches.firstOrNull { it.id == id } ?: coaches.first()

    @DrawableRes
    fun findAvatarRes(id: String?): Int? {
        if (id.isNullOrBlank()) return null
        com.example.data.Shop.avatarById(id)?.let { return it.art }
        return bots.firstOrNull { it.id == id }?.avatarRes
    }

    fun byCategory(category: BotCategory): List<BotProfile> =
        if (category == BotCategory.ALL) bots else bots.filter { it.category == category }

    fun coachLineFor(
        coach: CoachProfile,
        mood: CoachMood,
        isVi: Boolean,
        bestSan: String? = null
    ): String {
        if (coach.id.startsWith("pack_")) return CoachPack.line(mood, isVi)
        when (coach.id) {
            "le_quang_liem" -> return when (mood) {
                CoachMood.VICTORY -> if (isVi) "Chiến thắng! Tự hào quá!" else "Victory! Make Vietnam proud!"
                CoachMood.DEFEAT -> if (isVi) "Không sao, bình tĩnh làm lại nhé." else "No worries. Stay calm and try again."
                CoachMood.BRILLIANT -> if (isVi) "Xuất sắc! Tính toán rất sâu." else "Excellent! Deep calculation."
                CoachMood.SAD, CoachMood.WARNING, CoachMood.SURPRISED ->
                    if (bestSan != null) { if (isVi) "Bình tĩnh nhé, $bestSan tốt hơn." else "Stay calm, $bestSan was better." }
                    else if (isVi) "Kiểm tra kỹ đe dọa của đối thủ." else "Check your opponent's threats."
                else -> if (isVi) "Vững vàng! Cứ thế tiếp tục." else "Solid! Keep it up."
            }
            "witty_alien" -> return when (mood) {
                CoachMood.VICTORY -> if (isVi) "ET là người ngoài hành tinh!! Chiến thắng quá đỉnh!!" else "ET is an alien!! Out-of-this-world victory!!"
                CoachMood.DEFEAT -> if (isVi) "Vẫn là thiên tài vì tôi bảo thế!" else "Still brilliant cuz I said so!"
                else -> if (isVi) "THIÊN TÀI!! Vì tôi bảo thế!!" else "BRILLIANT!! Cuz I said so!!"
            }
            "bobby_fischer" -> return when (mood) {
                CoachMood.VICTORY -> if (isVi) "Bạn thắng, nhưng tôi vẫn nghĩ bạn nên đầu hàng sớm hơn." else "You won, somehow. You should resign."
                else -> if (isVi) "Sai sót lớn (??). Bạn nên đầu hàng." else "Blunder (??). You should resign."
            }
            "levy_rozman" -> return when (mood) {
                CoachMood.VICTORY -> if (isVi) "Khó lường thật đấy — ván thắng đỉnh!" else "So tricky! What a win!"
                CoachMood.DEFEAT -> if (isVi) "Hơi khó lường đấy — xem lại ngay!" else "Tricky position! Let's review that!"
                else -> if (isVi) "Khó lường? (Tricky?)" else "Tricky?"
            }
        }
        return when (mood) {
            CoachMood.NEUTRAL -> if (isVi) "${coach.name}: Sẵn sàng! Kiểm soát trung tâm nhé." else "${coach.name}: Ready! Control the center early."
            CoachMood.ENCOURAGING -> if (isVi) "Ý tưởng tốt! Tiếp tục phát triển quân nhé." else "Nice plan! Keep developing smoothly."
            CoachMood.BRILLIANT -> when (coach.id) {
                "danny" -> if (isVi) "ĐỈNH CAO!! Một nước thí quân tuyệt đẹp!" else "OH!! What a brilliant tactical shot!!"
                "danya" -> if (isVi) "Thiên tài! Tính toán rất sắc bén." else "Brilliant! Razor-sharp calculation."
                "david" -> if (isVi) "Nước đi xuất sắc! Thế trận nghiêng hẳn." else "Masterful sacrifice! Huge momentum."
                else -> if (isVi) "CHÁY QUÁ!! Nước đi thiên tài!" else "BOOM!! Absolute brilliance!"
            }
            CoachMood.HAPPY -> when (coach.id) {
                "danya" -> if (isVi) "Rất chuẩn! Đúng nguyên lý cờ vua." else "Very clean! Strong positional move."
                "aman" -> if (isVi) "Hay lắm! Tạo sức ép mạnh mẽ!" else "Sweet move! Keeping the pressure on!"
                else -> if (isVi) "Nước đi tuyệt vời! Tiếp tục duy trì." else "Strong move! Keep up the great play."
            }
            CoachMood.THINKING -> if (isVi) "Để xem đối thủ phản ứng ra sao..." else "Let's see how they respond..."
            CoachMood.WARNING -> if (bestSan != null) {
                if (isVi) "Hơi vội chút. $bestSan sẽ chặt chẽ hơn." else "Slightly imprecise. $bestSan was sharper."
            } else {
                if (isVi) "Cẩn thận ô yếu xung quanh vua nhé." else "Watch out for loose squares around your king."
            }
            CoachMood.TRICKY -> if (isVi) "Khó lường? (Tricky?)" else "Tricky?"
            CoachMood.SURPRISED -> if (bestSan != null) {
                if (isVi) "Ồ! Đã có nước $bestSan tốt hơn nhiều." else "Whoa! $bestSan was much stronger here."
            } else {
                if (isVi) "Sai lầm rồi — kiểm tra đe dọa của đối thủ." else "That slips a bit — scan their threats."
            }
            CoachMood.SAD -> if (bestSan != null) {
                if (isVi) "Ôi không! $bestSan mới là nước cứu thế." else "Ouch! $bestSan was the right idea."
            } else {
                if (isVi) "Sai sót lớn! Hãy xem kỹ quân đang bị tấn công." else "Big blunder! Always check hanging pieces."
            }
            CoachMood.VICTORY -> if (isVi) "Xuất sắc! Một chiến thắng rất xứng đáng!" else "Bravo! A well-earned victory!"
            CoachMood.DEFEAT -> if (isVi) "Trận đấu hay! Phân tích lại để tiến bộ nhanh." else "Tough game! Review it to bounce back stronger."
        }
    }

    fun moodForClassification(c: MoveClassification): CoachMood = when (c) {
        MoveClassification.BRILLIANT -> CoachMood.BRILLIANT
        MoveClassification.BEST -> CoachMood.HAPPY
        MoveClassification.GOOD -> CoachMood.ENCOURAGING
        MoveClassification.INACCURACY -> CoachMood.WARNING
        MoveClassification.MISTAKE -> CoachMood.SURPRISED
        MoveClassification.BLUNDER -> CoachMood.SAD
    }
}
