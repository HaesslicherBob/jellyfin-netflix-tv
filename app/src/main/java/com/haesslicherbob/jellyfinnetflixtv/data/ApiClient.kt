package com.haesslicherbob.jellyfinnetflixtv.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Minimaler HTTP-Client gegen den Recommender-Service (stdlib + org.json).
 */
class ApiClient(private val baseUrl: String) {

    private fun fetch(path: String): String {
        val conn = URL(baseUrl + path).openConnection() as HttpURLConnection
        return try {
            conn.connectTimeout = 10_000
            conn.readTimeout = 20_000
            conn.requestMethod = "GET"
            val code = conn.responseCode
            if (code != 200) {
                throw RuntimeException("HTTP $code für $path")
            }
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    suspend fun users(): List<User> = withContext(Dispatchers.IO) {
        val arr = JSONArray(fetch("/api/users"))
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            User(id = o.getString("id"), name = o.getString("name"))
        }
    }

    suspend fun rows(userId: String): List<Row> = withContext(Dispatchers.IO) {
        val arr = JSONArray(fetch("/api/rows?userId=$userId"))
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.getJSONObject(i)
            val itemsArr = o.optJSONArray("items") ?: return@mapNotNull null
            val items = (0 until itemsArr.length()).map { j ->
                val it = itemsArr.getJSONObject(j)
                val g = it.optJSONArray("genres")
                val genres = if (g == null) emptyList()
                else (0 until g.length()).map { k -> g.getString(k) }
                val y = it.optInt("year", 0)
                Item(
                    id = it.getString("id"),
                    name = it.getString("name"),
                    type = it.optString("type", ""),
                    seriesName = it.optString("series_name").ifBlank { null },
                    year = if (y > 0) y else null,
                    genres = genres,
                    imageUrl = it.optString("image_url").ifBlank { null },
                    backdropUrl = it.optString("backdrop_url").ifBlank { null },
                )
            }
            Row(id = o.getString("id"), title = o.getString("title"), items = items)
        }
    }

    suspend fun play(itemId: String, userId: String): PlayInfo =
        withContext(Dispatchers.IO) {
            val o = JSONObject(fetch("/api/play?id=$itemId&userId=$userId"))
            PlayInfo(
                itemId = o.getString("item_id"),
                name = o.getString("name"),
                streamUrl = o.getString("stream_url"),
            )
        }
}
