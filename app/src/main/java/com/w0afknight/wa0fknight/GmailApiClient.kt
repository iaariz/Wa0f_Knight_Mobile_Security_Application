
package com.w0afknight.wa0fknight

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GmailMessage(
    val id: String,
    val sender: String,
    val subject: String,
    val snippet: String
)

class GmailApiClient {

    companion object {
        private const val BASE_URL =
            "https://gmail.googleapis.com/gmail/v1/users/me"
    }

    suspend fun getRecentMessages(
        accessToken: String,
        maxResults: Int = 10
    ): Result<List<GmailMessage>> = withContext(Dispatchers.IO) {
        runCatching {
            require(accessToken.isNotBlank()) {
                "Google authorization is required."
            }

            require(maxResults in 1..50) {
                "Choose between 1 and 50 messages."
            }

            val listJson = request(
                "$BASE_URL/messages?maxResults=$maxResults",
                accessToken
            )

            val messages = listJson.optJSONArray("messages")
                ?: return@runCatching emptyList<GmailMessage>()

            buildList {
                for (i in 0 until messages.length()) {
                    val id = messages.getJSONObject(i).optString("id")
                    if (id.isBlank()) continue

                    val detail = request(
                        "$BASE_URL/messages/$id?format=metadata" +
                                "&metadataHeaders=From" +
                                "&metadataHeaders=Subject",
                        accessToken
                    )

                    val headers = detail
                        .optJSONObject("payload")
                        ?.optJSONArray("headers")

                    var sender = "Unknown sender"
                    var subject = "(No subject)"

                    if (headers != null) {
                        for (j in 0 until headers.length()) {
                            val header = headers.getJSONObject(j)
                            when (header.optString("name")
                                .lowercase()) {
                                "from" ->
                                    sender = header.optString("value")
                                "subject" ->
                                    subject = header.optString("value")
                            }
                        }
                    }

                    add(
                        GmailMessage(
                            id = id,
                            sender = sender,
                            subject = subject,
                            snippet = detail.optString("snippet")
                        )
                    )
                }
            }
        }
    }

    private fun request(
        url: String,
        accessToken: String
    ): JSONObject {
        val connection =
            (URL(url).openConnection() as HttpURLConnection)

        try {
            connection.requestMethod = "GET"
            connection.setRequestProperty(
                "Authorization",
                "Bearer $accessToken"
            )
            connection.setRequestProperty(
                "Accept",
                "application/json"
            )
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val status = connection.responseCode
            val stream = if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = stream?.bufferedReader()?.use {
                it.readText()
            }.orEmpty()

            if (status !in 200..299) {
                throw IllegalStateException(
                    "Gmail API returned HTTP $status. " +
                            "Check authorization and Gmail API setup."
                )
            }

            return JSONObject(response)
        } finally {
            connection.disconnect()
        }
    }
}
