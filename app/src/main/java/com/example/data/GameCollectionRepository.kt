package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AchievementTier
import com.example.model.CatalogGame
import com.example.model.CopyCondition
import com.example.model.CustomAchievement
import com.example.model.OwnershipStatus
import com.example.model.UserGameEntry
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GameCollectionRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeUserGames(userId: String): Flow<List<UserGameEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/games"
        emitAll(
            db.collection("users").document(uid).collection("games")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserGameEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCustomAchievements(userId: String, gameId: String): Flow<List<CustomAchievement>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        require(gameId.isNotBlank()) { "Game ID must not be blank" }
        val path = "users/$uid/games/$gameId/achievements"
        emitAll(
            db.collection("users").document(uid)
                .collection("games").document(gameId)
                .collection("achievements")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomAchievement::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addGameFromCatalog(
        userId: String,
        game: CatalogGame,
        ownershipStatus: OwnershipStatus = OwnershipStatus.OWNED,
        condition: CopyCondition = CopyCondition.CIB,
        personalNotes: String = ""
    ): Result<String> {
        var docPath = "users/$userId/games"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(game.title.isNotBlank()) { "Game title must not be blank." }
            require(game.catalogId.isNotBlank()) { "Catalog ID must not be blank." }

            val docRef = db.collection("users").document(uid).collection("games").document()
            docPath = docRef.path

            val entry = UserGameEntry(
                userId = uid,
                catalogId = game.catalogId.take(128),
                title = game.title.trim().take(140),
                consoleId = game.consoleId.take(40),
                consoleName = game.consoleName.take(60),
                mediaType = game.mediaType.name,
                releaseDate = game.releaseDate.take(30),
                description = game.description.take(2500),
                coverArtUrl = game.coverArtUrl.take(600),
                spineColorHex = game.spineColorHex.take(12),
                steamRatingPercent = game.steamRatingPercent.toLong(),
                metacriticScore = game.metacriticScore.toLong(),
                openCriticScore = game.openCriticScore.toLong(),
                ownershipStatus = ownershipStatus.name,
                condition = condition.name,
                personalNotes = personalNotes.trim().take(500),
                unlockedAchievementIds = emptyList(),
                totalAchievementsCount = game.achievements.size.toLong()
            )
            docRef.set(entry.toCreateMap(uid)).await()

            // If game came from live online search with discovered achievements, seed them into subcollection
            if (GameEncyclopedia.findByCatalogId(game.catalogId) == null && game.achievements.isNotEmpty()) {
                for (ach in game.achievements.take(20)) {
                    val achRef = docRef.collection("achievements").document()
                    val achDoc = CustomAchievement(
                        userId = uid,
                        gameId = docRef.id,
                        title = ach.title.take(100),
                        description = ach.description.take(300),
                        points = ach.points.toLong().coerceIn(0L, 1000L),
                        tier = ach.tier.name,
                        unlocked = false
                    )
                    achRef.set(achDoc.toCreateMap(uid, docRef.id)).await()
                }
            }

            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleCatalogAchievement(
        userId: String,
        gameId: String,
        achievementId: String,
        currentUnlockedIds: List<String>,
        totalAchievementsCount: Long
    ): Result<Unit> {
        var docPath = "users/$userId/games/$gameId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(gameId.isNotBlank()) { "Game ID cannot be blank" }

            val updatedList = if (achievementId in currentUnlockedIds) {
                currentUnlockedIds - achievementId
            } else {
                (currentUnlockedIds + achievementId).distinct().take(250)
            }

            val docRef = db.collection("users").document(uid).collection("games").document(gameId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "unlockedAchievementIds" to updatedList,
                    "totalAchievementsCount" to totalAchievementsCount.coerceIn(0L, 500L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateGameCopyDetails(
        userId: String,
        gameId: String,
        ownershipStatus: OwnershipStatus,
        condition: CopyCondition,
        personalNotes: String
    ): Result<Unit> {
        var docPath = "users/$userId/games/$gameId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(gameId.isNotBlank()) { "Game ID cannot be blank" }

            val docRef = db.collection("users").document(uid).collection("games").document(gameId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "ownershipStatus" to ownershipStatus.name,
                    "condition" to condition.name,
                    "personalNotes" to personalNotes.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addCustomAchievement(
        userId: String,
        gameId: String,
        title: String,
        description: String,
        points: Int,
        tier: AchievementTier
    ): Result<Unit> {
        var docPath = "users/$userId/games/$gameId/achievements"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(gameId.isNotBlank() && title.isNotBlank()) { "Invalid achievement input" }

            val achRef = db.collection("users").document(uid)
                .collection("games").document(gameId)
                .collection("achievements").document()
            docPath = achRef.path

            val model = CustomAchievement(
                userId = uid,
                gameId = gameId,
                title = title.trim().take(100),
                description = description.trim().take(300),
                points = points.toLong().coerceIn(0L, 1000L),
                tier = tier.name,
                unlocked = false
            )
            achRef.set(model.toCreateMap(uid, gameId)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleCustomAchievement(
        userId: String,
        gameId: String,
        achievementId: String,
        unlocked: Boolean
    ): Result<Unit> {
        var docPath = "users/$userId/games/$gameId/achievements/$achievementId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val achRef = db.collection("users").document(uid)
                .collection("games").document(gameId)
                .collection("achievements").document(achievementId)
            docPath = achRef.path
            achRef.update(
                mapOf(
                    "unlocked" to unlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGameFromCollection(userId: String, gameId: String): Result<Unit> {
        var docPath = "users/$userId/games/$gameId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            val gameRef = db.collection("users").document(uid).collection("games").document(gameId)
            docPath = gameRef.path

            val customSnap = gameRef.collection("achievements").get().await()
            for (doc in customSnap.documents) {
                doc.reference.delete().await()
            }
            gameRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
