
package com.w0afknight.wa0fknight

data class EmailScanResult(
    val score: Int,
    val level: String,
    val reasons: List<String>,
    val extractedUrls: List<String>
)

object EmailPhishingAnalyzer {

    private val suspiciousPhrases = listOf(
        "verify your account",
        "account suspended",
        "account will be closed",
        "urgent action required",
        "password expires",
        "reset your password",
        "confirm your identity",
        "unusual activity",
        "claim your prize",
        "you have won",
        "click here immediately",
        "payment failed",
        "update your payment",
        "bank account",
        "limited time",
        "login immediately"
    )

    private val urlRegex =
        Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)

    fun scan(
        from: String,
        subject: String,
        content: String
    ): EmailScanResult {
        val text = "$from $subject $content"
            .lowercase()

        var score = 0
        val reasons = mutableListOf<String>()

        fun addRisk(points: Int, reason: String) {
            score += points
            reasons.add(reason)
        }

        if (suspiciousPhrases.any { it in text }) {
            addRisk(
                20,
                "Contains language commonly used in phishing emails"
            )
        }

        if (Regex(
                """\b(password|otp|one[- ]time password|pin)\b"""
            ).containsMatchIn(text)
        ) {
            addRisk(
                20,
                "Mentions sensitive credentials or authentication codes"
            )
        }

        if (Regex(
                """\b(urgent|immediately|act now|final warning)\b"""
            ).containsMatchIn(text)
        ) {
            addRisk(
                15,
                "Uses urgency or pressure tactics"
            )
        }

        val urls = urlRegex.findAll("$subject $content")
            .map { it.value.trimEnd('.', ',', ')', ']', '!', '?') }
            .distinct()
            .toList()

        if (urls.isNotEmpty()) {
            addRisk(
                10,
                "Contains one or more links; inspect them carefully"
            )
        }

        if (urls.any {
                Regex(
                    """https?://\d{1,3}(\.\d{1,3}){3}"""
                ).containsMatchIn(it)
            }
        ) {
            addRisk(
                25,
                "A link uses an IP address instead of a normal domain"
            )
        }

        if (Regex(
                """\.(zip|top|xyz|click|work)(/|$)""",
                RegexOption.IGNORE_CASE
            ).containsMatchIn(text)
        ) {
            addRisk(
                15,
                "Contains a link with a domain ending that deserves extra scrutiny"
            )
        }

        score = score.coerceIn(0, 100)

        val level = when {
            score >= 50 -> "High Risk"
            score >= 25 -> "Medium Risk"
            else -> "Low Risk"
        }

        if (reasons.isEmpty()) {
            reasons.add(
                "No obvious phishing indicators detected by these basic checks"
            )
        }

        return EmailScanResult(
            score = score,
            level = level,
            reasons = reasons,
            extractedUrls = urls
        )
    }
}
