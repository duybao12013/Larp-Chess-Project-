package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

/** Season 1 economy: coins and diamonds are only earned by playing, never bought with real money. */

enum class Currency { COINS, DIAMONDS }

enum class Rarity(val labelEn: String, val labelVi: String) {
    FREE("Free", "Miễn phí"),
    RARE("Rare", "Hiếm"),
    EPIC("Epic", "Sử thi"),
    LEGENDARY("Legendary", "Huyền thoại")
}

data class Season(val number: Int, val endsAtMillis: Long) {
    fun isActive(now: Long = System.currentTimeMillis()): Boolean = now < endsAtMillis

    fun remaining(isVi: Boolean, now: Long = System.currentTimeMillis()): String {
        val left = endsAtMillis - now
        if (left <= 0) return if (isVi) "Đã kết thúc" else "Ended"
        val days = left / 86_400_000L
        val hours = (left / 3_600_000L) % 24
        return if (isVi) "Còn ${days} ngày ${hours} giờ" else "Ends in ${days}d ${hours}h"
    }
}

/** 19 Feb 2027, 00:00 Vietnam time. */
val SEASON_ONE = Season(number = 1, endsAtMillis = 1_802_970_000_000L)

data class ShopItem(
    val id: String,
    val nameEn: String,
    val nameVi: String,
    val currency: Currency,
    val price: Int,
    /** Price once the season discount is over. */
    val regularPrice: Int = price
) {
    fun priceNow(now: Long = System.currentTimeMillis()): Int = if (SEASON_ONE.isActive(now)) price else regularPrice

    fun discountPercent(now: Long = System.currentTimeMillis()): Int =
        if (regularPrice <= 0) 0 else Math.round((regularPrice - priceNow(now)) * 100f / regularPrice)
}

data class ShopAvatar(
    val item: ShopItem,
    val rarity: Rarity,
    @param:DrawableRes val art: Int,
    /** Id of the style pack that grants this avatar; such avatars are not sold on their own. */
    val packOnly: LarpStylePack? = null
) {
    val id: String get() = item.id
    val isFree: Boolean get() = rarity == Rarity.FREE
}

data class ShopPack(val item: ShopItem, val pack: LarpStylePack, @param:DrawableRes val art: Int)

object Shop {
    const val CUSTOM_SOUND_ID = "custom_sound"

    private fun pack(pack: LarpStylePack, name: String, price: Int, regular: Int, art: Int) =
        ShopPack(ShopItem("pack_${pack.key}", "$name Pack", "Gói $name", Currency.COINS, price, regular), pack, art)

    val packs: List<ShopPack> = listOf(
        pack(LarpStylePack.WITTY_ALIEN, "Witty", 399, 570, R.drawable.shop_pack_witty),
        pack(LarpStylePack.LEVY_ROZMAN, "Levy", 399, 570, R.drawable.shop_pack_levy),
        pack(LarpStylePack.HIKARU_NAKAMURA, "Hikaru", 449, 600, R.drawable.shop_pack_hikaru),
        pack(LarpStylePack.BOBBY_FISCHER, "Bobby", 449, 600, R.drawable.shop_pack_fischer),
        pack(LarpStylePack.MAGNUS_CARLSEN, "Magnus", 399, 570, R.drawable.shop_pack_magnus),
        pack(LarpStylePack.LE_QUANG_LIEM, "Lê Quang Liêm", 449, 600, R.drawable.shop_pack_liem)
    )

    fun packOf(pack: LarpStylePack): ShopPack? = packs.firstOrNull { it.pack == pack }

    private fun avatar(key: String, nameEn: String, nameVi: String, rarity: Rarity, art: Int, price: Int, packOnly: LarpStylePack? = null) =
        ShopAvatar(ShopItem("ava_$key", nameEn, nameVi, Currency.DIAMONDS, price), rarity, art, packOnly)

    private fun legend(n: Int, art: Int) = avatar("legend$n", "Legend #$n", "Huyền thoại #$n", Rarity.RARE, art, 800)

    val avatars: List<ShopAvatar> = listOf(
        avatar("knight", "Black Knight", "Hắc Mã", Rarity.FREE, R.drawable.ava_knight, 0),
        avatar("board", "Battlefield", "Chiến trường", Rarity.FREE, R.drawable.ava_board, 0),
        avatar("king", "Golden King", "Hoàng Vương", Rarity.RARE, R.drawable.ava_king, 300),
        avatar("mascot", "Cool King", "Vua Ngầu", Rarity.EPIC, R.drawable.ava_mascot, 500),
        avatar("shadow", "Shadow Master", "Bóng Tối", Rarity.EPIC, R.drawable.ava_shadow, 500),
        avatar("magnus", "Magnus Carlsen", "Magnus Carlsen", Rarity.LEGENDARY, R.drawable.ava_magnus, 1500),
        avatar("liem", "Lê Quang Liêm", "Lê Quang Liêm", Rarity.LEGENDARY, R.drawable.ava_liem, 1500),
        avatar("hikaru", "Hikaru Nakamura", "Hikaru Nakamura", Rarity.EPIC, R.drawable.ava_hikaru, 1200),
        avatar("levy", "Levy Rozman", "Levy Rozman", Rarity.EPIC, R.drawable.ava_levy, 1200),
        avatar("kasparov", "Garry Kasparov", "Garry Kasparov", Rarity.EPIC, R.drawable.ava_kasparov, 1200),
        avatar("ding", "Ding Liren", "Ding Liren", Rarity.EPIC, R.drawable.ava_ding, 1200),
        avatar("fischer", "Bobby Fischer", "Bobby Fischer", Rarity.RARE, R.drawable.ava_fischer, 800),
        avatar("anand", "Viswanathan Anand", "Viswanathan Anand", Rarity.RARE, R.drawable.ava_anand, 800),
        legend(1, R.drawable.ava_legend1),
        legend(2, R.drawable.ava_legend2),
        legend(3, R.drawable.ava_legend3),
        legend(4, R.drawable.ava_legend4),
        legend(5, R.drawable.ava_legend5),
        legend(6, R.drawable.ava_legend6),
        legend(7, R.drawable.ava_legend7),
        legend(8, R.drawable.ava_legend8),
        avatar("liem_pack", "Liêm Fan Edition", "Liêm bản Fan", Rarity.LEGENDARY, R.drawable.lql_avatar, 0, LarpStylePack.LE_QUANG_LIEM)
    )

    fun avatarById(id: String?): ShopAvatar? = avatars.firstOrNull { it.id == id }

    private fun extra(id: String, nameEn: String, nameVi: String, price: Int) =
        ShopItem(id, nameEn, nameVi, Currency.COINS, price)

    fun boardId(theme: BoardTheme) = "board_${theme.key}"
    fun pieceId(style: PieceStyle) = "piece_${style.key}"
    fun wallpaperId(theme: WallpaperTheme) = "wall_${theme.key}"

    val boards: List<Pair<BoardTheme, ShopItem>> = BoardTheme.entries.filter { it.proOnly }
        .map { it to extra(boardId(it), it.labelEn, it.labelVi, 150) }
    val pieces: List<Pair<PieceStyle, ShopItem>> = PieceStyle.entries.filter { it.proOnly }
        .map { it to extra(pieceId(it), it.labelEn, it.labelVi, 200) }
    val wallpapers: List<Pair<WallpaperTheme, ShopItem>> = WallpaperTheme.entries.filter { it.proOnly }
        .map { it to extra(wallpaperId(it), it.labelEn, it.labelVi, 120) }
    val customSound = extra(CUSTOM_SOUND_ID, "Custom Sounds (MP3)", "Âm thanh riêng (MP3)", 300)
}

data class Level(val level: Int, val xpIntoLevel: Int, val xpForNext: Int) {
    val progress: Float get() = xpIntoLevel.toFloat() / xpForNext

    companion object {
        fun xpNeeded(level: Int): Int = 100 + (level - 1) * 25

        fun of(xp: Int): Level {
            var level = 1
            var rest = xp.coerceAtLeast(0)
            while (rest >= xpNeeded(level)) {
                rest -= xpNeeded(level)
                level++
            }
            return Level(level, rest, xpNeeded(level))
        }
    }
}

data class Wallet(
    val coins: Int = 0,
    val diamonds: Int = 0,
    val xp: Int = 0,
    val owned: Set<String> = emptySet(),
    val lastDailyDay: Long = 0L,
    /** Highest rank level already rewarded; 0 until first seen. */
    val bestRank: Int = 0
) {
    val level: Level get() = Level.of(xp)

    fun owns(id: String): Boolean = id in owned

    fun ownsPack(pack: LarpStylePack): Boolean = pack == LarpStylePack.NONE || owns("pack_${pack.key}")

    fun ownsAvatar(avatar: ShopAvatar): Boolean = avatar.isFree ||
        (avatar.packOnly?.let { ownsPack(it) } ?: owns(avatar.id))

    fun canAfford(item: ShopItem, now: Long = System.currentTimeMillis()): Boolean =
        item.priceNow(now) <= if (item.currency == Currency.COINS) coins else diamonds

    fun buy(item: ShopItem, now: Long = System.currentTimeMillis()): Wallet? {
        if (owns(item.id) || !canAfford(item, now)) return null
        val price = item.priceNow(now)
        return copy(
            coins = if (item.currency == Currency.COINS) coins - price else coins,
            diamonds = if (item.currency == Currency.DIAMONDS) diamonds - price else diamonds,
            owned = owned + item.id
        )
    }

    fun canClaimDaily(today: Long): Boolean = today > lastDailyDay

    fun claimDaily(today: Long): Wallet? = if (!canClaimDaily(today)) null else
        copy(coins = coins + Rewards.DAILY_COINS, diamonds = diamonds + Rewards.DAILY_DIAMONDS, lastDailyDay = today)

    /** Applies a game reward, paying the level-up bonus for every level gained. */
    fun apply(reward: Reward): Wallet {
        val gained = Level.of(xp + reward.xp).level - level.level
        return copy(
            coins = coins + reward.coins + gained * Rewards.LEVEL_COINS,
            diamonds = diamonds + reward.diamonds + gained * Rewards.LEVEL_DIAMONDS,
            xp = xp + reward.xp
        )
    }

    /** Pays once for each rank level never reached before; the first sighting only records it. */
    fun reachRank(rankLevel: Int): Wallet = when {
        bestRank == 0 -> copy(bestRank = rankLevel)
        rankLevel > bestRank -> copy(bestRank = rankLevel, diamonds = diamonds + (rankLevel - bestRank) * Rewards.RANK_DIAMONDS)
        else -> this
    }
}

data class Reward(val coins: Int = 0, val diamonds: Int = 0, val xp: Int = 0) {
    val isEmpty: Boolean get() = coins == 0 && diamonds == 0 && xp == 0
}

object Rewards {
    const val DAILY_COINS = 40
    const val DAILY_DIAMONDS = 20
    const val LEVEL_COINS = 100
    const val LEVEL_DIAMONDS = 60
    const val RANK_DIAMONDS = 100
    const val FIRST_BOT_DIAMONDS = 30
    /** Shorter games pay nothing for losing or drawing, so instant resigns cannot be farmed. */
    const val MIN_PLIES = 10

    /** outcome: 1 win, 0 draw, -1 loss. [streak] counts consecutive wins including this one. */
    fun ladder(outcome: Int, botElo: Int, streak: Int, firstWin: Boolean, plies: Int): Reward = when {
        outcome == 1 -> Reward(
            coins = ladderWinCoins(botElo) + streakBonus(streak),
            diamonds = if (firstWin) FIRST_BOT_DIAMONDS else 0,
            xp = 40
        )
        plies < MIN_PLIES -> Reward()
        outcome == 0 -> Reward(coins = 15, xp = 20)
        else -> Reward(xp = 10)
    }

    fun online(outcome: Int, streak: Int, plies: Int): Reward = when {
        plies < MIN_PLIES -> Reward()
        outcome == 1 -> Reward(coins = 80 + streakBonus(streak), xp = 40)
        outcome == 0 -> Reward(coins = 30, xp = 20)
        else -> Reward(coins = 10, xp = 10)
    }

    fun practice(outcome: Int, plies: Int): Reward =
        if (plies < 2 * MIN_PLIES) Reward() else Reward(xp = if (outcome == 1) 15 else 5)

    fun ladderWinCoins(botElo: Int): Int = (50 + (botElo - 500) * 150 / 2300).coerceIn(50, 200)

    fun streakBonus(streak: Int): Int = (streak - 1).coerceIn(0, 5) * 10
}
