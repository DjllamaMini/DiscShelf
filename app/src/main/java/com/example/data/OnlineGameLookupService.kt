package com.example.data

import com.example.model.AchievementTier
import com.example.model.CatalogGame
import com.example.model.GameAchievement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Live unauthenticated game lookup combining Steam Storefront API (release date, official description,
 * Metacritic score, Steam positive review %, high-res capsule cover art) and Wikipedia REST API
 * (console-agnostic official game descriptions & cover thumbnails).
 */
class OnlineGameLookupService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()
) {
    suspend fun searchOnlineGames(query: String, preferredConsoleId: String): List<CatalogGame> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.length < 2) return@withContext emptyList()

            val results = mutableListOf<CatalogGame>()
            val console = ConsoleCatalog.getById(preferredConsoleId)

            // 1. Steam Storesearch (gives real Steam AppIDs, cover art, Metacritic, official descriptions)
            val steamItems = fetchSteamSearch(trimmed)
            for (item in steamItems.take(5)) {
                val appId = item.optInt("id", -1)
                val name = item.optString("name", "").trim()
                if (appId <= 0 || name.isBlank()) continue

                val details = fetchSteamAppDetails(appId)
                val steamPercent = fetchSteamReviewPercent(appId)
                val coverUrl = details?.headerImage?.takeIf { it.isNotBlank() }
                    ?: item.optString("tiny_image", "")

                results.add(
                    CatalogGame(
                        catalogId = "steam_$appId",
                        title = details?.name ?: name,
                        consoleId = console.id,
                        consoleName = console.name,
                        mediaType = console.defaultMediaType,
                        releaseDate = details?.releaseDate?.ifBlank { "TBA" } ?: "TBA",
                        description = details?.shortDescription?.ifBlank {
                            "Official storefront entry discovered via Steam catalog."
                        } ?: "Official storefront entry discovered via Steam catalog.",
                        coverArtUrl = coverUrl,
                        spineColorHex = console.brandColorHex,
                        coverPrimaryHex = console.brandColorHex,
                        coverAccentHex = console.accentColorHex,
                        steamRatingPercent = steamPercent,
                        metacriticScore = details?.metacriticScore ?: -1,
                        openCriticScore = -1,
                        achievements = details?.sampleAchievements ?: emptyList(),
                        steamAppId = appId
                    )
                )
            }

            // 2. Wikipedia fallback/enrichment for console exclusives not on Steam
            if (results.size < 4) {
                val wikiGames = fetchWikipediaGames(trimmed, console.id)
                for (wiki in wikiGames) {
                    if (results.none { it.title.equals(wiki.title, ignoreCase = true) }) {
                        results.add(wiki)
                    }
                }
            }

            results
        }

    suspend fun enrichSteamMetadata(appId: Int): SteamEnrichment? = withContext(Dispatchers.IO) {
        val details = fetchSteamAppDetails(appId) ?: return@withContext null
        val steamPercent = fetchSteamReviewPercent(appId)
        SteamEnrichment(
            coverArtUrl = details.headerImage,
            steamRatingPercent = steamPercent,
            metacriticScore = details.metacriticScore,
            description = details.shortDescription,
            releaseDate = details.releaseDate
        )
    }

    private fun fetchSteamSearch(query: String): List<JSONObject> {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://store.steampowered.com/api/storesearch/?term=$encoded&l=english&cc=US"
            val req = Request.Builder().url(url).header("User-Agent", "DiscShelfAndroid/1.0").build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string() ?: return emptyList()
                val root = JSONObject(body)
                val items = root.optJSONArray("items") ?: return emptyList()
                buildList {
                    for (i in 0 until items.length()) {
                        items.optJSONObject(i)?.let(::add)
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchSteamAppDetails(appId: Int): SteamDetails? {
        return try {
            val url = "https://store.steampowered.com/api/appdetails?appids=$appId&l=english&cc=US"
            val req = Request.Builder().url(url).header("User-Agent", "DiscShelfAndroid/1.0").build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val root = JSONObject(body)
                val appObj = root.optJSONObject(appId.toString()) ?: return null
                if (!appObj.optBoolean("success", false)) return null
                val data = appObj.optJSONObject("data") ?: return null

                val name = data.optString("name", "")
                val shortDesc = data.optString("short_description", "")
                    .replace(Regex("<[^>]*>"), "")
                    .trim()
                val headerImage = data.optString("header_image", "")
                val releaseDate = data.optJSONObject("release_date")?.optString("date", "") ?: ""
                val metacritic = data.optJSONObject("metacritic")?.optInt("score", -1) ?: -1

                val achievementsObj = data.optJSONObject("achievements")
                val highlighted = achievementsObj?.optJSONArray("highlighted")
                val achList = buildList {
                    if (highlighted != null) {
                        for (i in 0 until highlighted.length()) {
                            val ach = highlighted.optJSONObject(i) ?: continue
                            val achName = ach.optString("name", "").trim()
                            if (achName.isNotBlank()) {
                                add(
                                    GameAchievement(
                                        id = "steam_${appId}_$i",
                                        title = achName,
                                        description = "Official Steam highlighted achievement.",
                                        points = 25,
                                        tier = AchievementTier.ACHIEVEMENT
                                    )
                                )
                            }
                        }
                    }
                }

                SteamDetails(
                    name = name,
                    shortDescription = shortDesc,
                    headerImage = headerImage,
                    releaseDate = releaseDate,
                    metacriticScore = metacritic,
                    sampleAchievements = achList
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchSteamReviewPercent(appId: Int): Int {
        return try {
            val url = "https://store.steampowered.com/appreviews/$appId?json=1&language=all&purchase_type=all&num_per_page=0"
            val req = Request.Builder().url(url).header("User-Agent", "DiscShelfAndroid/1.0").build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return -1
                val body = resp.body?.string() ?: return -1
                val root = JSONObject(body)
                val summary = root.optJSONObject("query_summary") ?: return -1
                val total = summary.optInt("total_reviews", 0)
                val positive = summary.optInt("total_positive", 0)
                if (total <= 0) -1 else ((positive.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100)
            }
        } catch (_: Exception) {
            -1
        }
    }

    private fun fetchWikipediaGames(query: String, consoleId: String): List<CatalogGame> {
        return try {
            val console = ConsoleCatalog.getById(consoleId)
            val encoded = URLEncoder.encode("$query video game", "UTF-8")
            val searchUrl = "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch=$encoded&srlimit=4&format=json"
            val req = Request.Builder().url(searchUrl).header("User-Agent", "DiscShelfAndroid/1.0").build()
            val titles = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string() ?: return emptyList()
                val results = JSONObject(body).optJSONObject("query")?.optJSONArray("search") ?: return emptyList()
                buildList {
                    for (i in 0 until results.length()) {
                        results.optJSONObject(i)?.optString("title")?.let(::add)
                    }
                }
            }

            titles.mapNotNull { pageTitle ->
                val slug = URLEncoder.encode(pageTitle.replace(' ', '_'), "UTF-8")
                val summaryUrl = "https://en.wikipedia.org/api/rest_v1/page/summary/$slug"
                val sumReq = Request.Builder().url(summaryUrl).header("User-Agent", "DiscShelfAndroid/1.0").build()
                client.newCall(sumReq).execute().use { sumResp ->
                    if (!sumResp.isSuccessful) return@use null
                    val sumBody = sumResp.body?.string() ?: return@use null
                    val sumJson = JSONObject(sumBody)
                    val extract = sumJson.optString("extract", "").trim()
                    if (extract.isBlank()) return@use null
                    val thumb = sumJson.optJSONObject("thumbnail")?.optString("source", "") ?: ""
                    val cleanTitle = sumJson.optString("title", pageTitle)
                        .replace(Regex("\\s*\\(video game\\)$", RegexOption.IGNORE_CASE), "")
                    val slugId = cleanTitle.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                    CatalogGame(
                        catalogId = "wiki_${console.id}_$slugId".take(80),
                        title = cleanTitle,
                        consoleId = console.id,
                        consoleName = console.name,
                        mediaType = console.defaultMediaType,
                        releaseDate = "See Official Entry",
                        description = extract.take(1200),
                        coverArtUrl = thumb,
                        spineColorHex = console.brandColorHex,
                        coverPrimaryHex = console.brandColorHex,
                        coverAccentHex = console.accentColorHex
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private data class SteamDetails(
        val name: String,
        val shortDescription: String,
        val headerImage: String,
        val releaseDate: String,
        val metacriticScore: Int,
        val sampleAchievements: List<GameAchievement>
    )

    data class SteamEnrichment(
        val coverArtUrl: String,
        val steamRatingPercent: Int,
        val metacriticScore: Int,
        val description: String,
        val releaseDate: String
    )
}
