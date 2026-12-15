package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MediaType(val label: String) {
    DISC("Optical Disc"),
    CARTRIDGE("Cartridge"),
    UMD("UMD Disc"),
    DIGITAL("Digital / PC");

    companion object {
        fun fromRaw(raw: String?): MediaType =
            entries.firstOrNull { it.name == raw } ?: DISC
    }
}

enum class CaseStyle {
    JEWEL_CD,
    SATURN_LONGBOX,
    N64_BOX,
    GBC_BOX,
    GBA_BOX,
    DVD_CASE,
    GAMECUBE_CASE,
    XBOX_GREEN_CASE,
    DS_CASE,
    PSP_CASE,
    XBOX360_CASE,
    PS3_BLURAY,
    WII_WHITE_CASE,
    THREE_DS_CASE,
    VITA_BLUE_CASE,
    WIIU_CYAN_CASE,
    PS4_BLUE_CASE,
    XBOX_ONE_CASE,
    SWITCH_SLIM_CASE,
    PS5_WHITE_HEADER,
    XBOX_SERIES_CASE,
    STEAM_STEELBOOK
}

enum class OwnershipStatus(val label: String) {
    OWNED("Owned"),
    WISHLIST("Wishlist"),
    DIGITAL("Digital");

    companion object {
        fun fromRaw(raw: String?): OwnershipStatus =
            entries.firstOrNull { it.name == raw } ?: OWNED
    }
}

enum class CopyCondition(val label: String) {
    SEALED("Sealed"),
    MINT("Mint"),
    CIB("Complete in Box"),
    LOOSE("Loose Media");

    companion object {
        fun fromRaw(raw: String?): CopyCondition =
            entries.firstOrNull { it.name == raw } ?: CIB
    }
}

enum class AchievementTier(val label: String) {
    BRONZE("Bronze"),
    SILVER("Silver"),
    GOLD("Gold"),
    PLATINUM("Platinum"),
    ACHIEVEMENT("Achievement");

    companion object {
        fun fromRaw(raw: String?): AchievementTier =
            entries.firstOrNull { it.name == raw } ?: ACHIEVEMENT
    }
}

data class ConsolePlatform(
    val id: String,
    val name: String,
    val shortName: String,
    val manufacturer: String,
    val releaseYear: Int,
    val generation: String,
    val isHandheld: Boolean,
    val defaultMediaType: MediaType,
    val caseStyle: CaseStyle,
    val brandColorHex: String,
    val casePlasticHex: String,
    val accentColorHex: String,
    val bannerLabel: String
)

data class GameAchievement(
    val id: String,
    val title: String,
    val description: String,
    val points: Int,
    val tier: AchievementTier
)

data class CatalogGame(
    val catalogId: String,
    val title: String,
    val consoleId: String,
    val consoleName: String,
    val mediaType: MediaType,
    val releaseDate: String,
    val description: String,
    val coverArtUrl: String = "",
    val spineColorHex: String,
    val coverPrimaryHex: String,
    val coverAccentHex: String,
    val steamRatingPercent: Int = -1,
    val metacriticScore: Int = -1,
    val openCriticScore: Int = -1,
    val achievements: List<GameAchievement> = emptyList(),
    val steamAppId: Int? = null
)

@Keep
@IgnoreExtraProperties
data class UserGameEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val catalogId: String = "",
    val title: String = "",
    val consoleId: String = "",
    val consoleName: String = "",
    val mediaType: String = MediaType.DISC.name,
    val releaseDate: String = "",
    val description: String = "",
    val coverArtUrl: String = "",
    val spineColorHex: String = "#1D4ED8",
    val steamRatingPercent: Long = -1L,
    val metacriticScore: Long = -1L,
    val openCriticScore: Long = -1L,
    val ownershipStatus: String = OwnershipStatus.OWNED.name,
    val condition: String = CopyCondition.CIB.name,
    val personalNotes: String = "",
    val unlockedAchievementIds: List<String> = emptyList(),
    val totalAchievementsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun mediaTypeEnum(): MediaType = MediaType.fromRaw(mediaType)
    fun ownershipEnum(): OwnershipStatus = OwnershipStatus.fromRaw(ownershipStatus)
    fun conditionEnum(): CopyCondition = CopyCondition.fromRaw(condition)

    fun toCreateMap(ownerUid: String): Map<String, Any> = mapOf(
        "userId" to ownerUid,
        "catalogId" to catalogId.take(128),
        "title" to title.take(140),
        "consoleId" to consoleId.take(40),
        "consoleName" to consoleName.take(60),
        "mediaType" to mediaTypeEnum().name,
        "releaseDate" to releaseDate.take(30),
        "description" to description.take(2500),
        "coverArtUrl" to coverArtUrl.take(600),
        "spineColorHex" to spineColorHex.take(12),
        "steamRatingPercent" to steamRatingPercent.coerceIn(-1L, 100L),
        "metacriticScore" to metacriticScore.coerceIn(-1L, 100L),
        "openCriticScore" to openCriticScore.coerceIn(-1L, 100L),
        "ownershipStatus" to ownershipEnum().name,
        "condition" to conditionEnum().name,
        "personalNotes" to personalNotes.take(500),
        "unlockedAchievementIds" to unlockedAchievementIds.take(250),
        "totalAchievementsCount" to totalAchievementsCount.coerceIn(0L, 500L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CustomAchievement(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gameId: String = "",
    val title: String = "",
    val description: String = "",
    val points: Long = 10L,
    val tier: String = AchievementTier.ACHIEVEMENT.name,
    val unlocked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun tierEnum(): AchievementTier = AchievementTier.fromRaw(tier)

    fun toCreateMap(ownerUid: String, parentGameId: String): Map<String, Any> = mapOf(
        "userId" to ownerUid,
        "gameId" to parentGameId,
        "title" to title.take(100),
        "description" to description.take(300),
        "points" to points.coerceIn(0L, 1000L),
        "tier" to tierEnum().name,
        "unlocked" to unlocked,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
