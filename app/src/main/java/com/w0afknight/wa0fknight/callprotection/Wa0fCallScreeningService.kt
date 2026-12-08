package com.w0afknight.wa0fknight.callprotection

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Fail-open call screening using direct, read-only WhoCalls lookups.
 * No backend URL or API key is required for basic lookups.
 */
class Wa0fCallScreeningService : CallScreeningService() {
    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart.orEmpty()
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enabled", true) || number.isBlank()) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val localReported = isLocallyReported(number)
        val blockLocal = localReported && prefs.getBoolean("block_spam", false)
        if (localReported) {
            saveCallThreatLog(number, "Matches a number reported on this device", 90)
            if (prefs.getBoolean("warn_suspicious", true)) notifyRisk(number, "Matches a number reported on this device", 9001)
        }

        // Network lookups are bounded. Any error, timeout, or missing evidence fails open.
        val reputation = if (localReported) null else lookupWhoCallsWithTimeout(number)
        val suspicious = reputation?.suspicious == true
        val scam = reputation?.scam == true
        if (suspicious) {
            saveCallThreatLog(number, reputation?.label ?: "Suspicious reputation evidence", if (scam) 95 else 75)
            if (prefs.getBoolean("warn_suspicious", true)) notifyRisk(number, reputation?.label ?: "Suspicious reputation evidence", 9002)
        }

        // Online blocking is opt-in and only applies to a strong scam/fraud verdict.
        val blockOnline = suspicious && scam && prefs.getBoolean("block_online_scam", false)
        val shouldBlock = blockLocal || blockOnline
        val response = CallResponse.Builder()
            .setDisallowCall(shouldBlock)
            .setRejectCall(shouldBlock)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()
        respondToCall(callDetails, response)
    }


    private fun saveCallThreatLog(number: String, reason: String, score: Int) {
        val history = getSharedPreferences("wa0f_knight_threat_history", Context.MODE_PRIVATE)
        val existing = try { org.json.JSONArray(history.getString("events", "[]") ?: "[]") } catch (_: Exception) { org.json.JSONArray() }
        val array = org.json.JSONArray()
        array.put(JSONObject().put("title", number).put("subtitle", reason).put("level", "High")
            .put("timestamp", System.currentTimeMillis()).put("kind", 2).put("score", score))
        for (i in 0 until minOf(existing.length(), 199)) existing.optJSONObject(i)?.let { array.put(it) }
        history.edit().putString("events", array.toString()).apply()
    }

    private fun isLocallyReported(number: String): Boolean {
        val raw = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("reported_numbers", "[]") ?: "[]"
        val digits = number.filter(Char::isDigit).takeLast(10)
        if (digits.length < 7) return false
        return try {
            val array = org.json.JSONArray(raw)
            (0 until array.length()).any { i ->
                val item = array.optJSONObject(i) ?: return@any false
                item.optString("number").filter(Char::isDigit).takeLast(10) == digits
            }
        } catch (_: Exception) { false }
    }

    private data class Reputation(val suspicious: Boolean, val scam: Boolean, val label: String)

    private fun lookupWhoCallsWithTimeout(number: String): Reputation? {
        val future = NETWORK_EXECUTOR.submit(Callable { lookupWhoCalls(number) })
        return try {
            future.get(1800, TimeUnit.MILLISECONDS)
        } catch (_: Exception) {
            future.cancel(true)
            null
        }
    }

    private fun lookupWhoCalls(number: String): Reputation? {
        val digits = number.filter(Char::isDigit)
        if (digits.length !in 7..15) return null
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL("https://whocalls.app/api/v1/number/$digits").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 1200
                readTimeout = 1200
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "Wa0fKnight-Android")
            }
            if (conn.responseCode !in 200..299) return null
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val verdict = json.optJSONObject("verdict") ?: return null
            val evidence = json.optJSONObject("evidence") ?: return null
            val code = verdict.optString("code", "none").lowercase()
            val tone = verdict.optString("tone", "none").lowercase()
            val label = verdict.optString("label", "No clear reputation result").take(120)
            val strength = evidence.optInt("strength", 0)
            val sources = evidence.optJSONArray("sources")?.length() ?: 0
            val codeLooksRisky = code.contains("scam") || code.contains("fraud") ||
                code.contains("spam") || code.contains("robocall") || code.contains("telemarketing")
            val strongHarmEvidence = tone == "harm" && strength >= 3 && sources >= 1
            val suspicious = codeLooksRisky || strongHarmEvidence
            val scam = (code.contains("scam") || code.contains("fraud")) ||
                (tone == "harm" && strength >= 4 && sources >= 2)
            if (!suspicious) null else Reputation(suspicious = true, scam = scam, label = label)
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun notifyRisk(number: String, label: String, id: Int) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Call risk alerts", NotificationManager.IMPORTANCE_HIGH))
        }
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle("Wa0f Knight: suspicious caller")
            .setContentText("$number — $label")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$number\n$label\nOnline reports can be unverified."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        try { NotificationManagerCompat.from(this).notify(id, notification) } catch (_: SecurityException) { /* Notifications not granted. */ }
    }

    companion object {
        private const val PREFS = "wa0f_knight_call_protection"
        private const val CHANNEL_ID = "wa0f_call_risk_alerts"
        private val NETWORK_EXECUTOR = Executors.newCachedThreadPool()
    }
}
