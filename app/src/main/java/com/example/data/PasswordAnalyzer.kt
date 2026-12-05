package com.example.data

import com.example.model.FictionalTestProfile
import com.example.model.PasswordAssessment
import com.example.model.PasswordSuggestionKey
import com.example.model.SimulationResult
import com.example.model.StrengthTier
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log2
import kotlin.math.pow

object PasswordAnalyzer {

    private val commonWeakTokens = listOf(
        "password", "123456", "12345", "1234", "qwerty", "admin",
        "welcome", "letmein", "wifi", "internet", "iloveyou", "abc123",
        "111111", "000000", "pass123", "router", "default", "guest"
    )

    private val secureRandom = SecureRandom()

    fun evaluate(input: String): PasswordAssessment {
        if (input.isEmpty()) {
            return PasswordAssessment()
        }

        val length = input.length
        val hasLower = input.any { it.isLowerCase() }
        val hasUpper = input.any { it.isUpperCase() }
        val hasDigits = input.any { it.isDigit() }
        val hasSymbols = input.any { !it.isLetterOrDigit() }

        val lowerInput = input.lowercase(Locale.ROOT)
        val hasCommonToken = commonWeakTokens.any { lowerInput.contains(it) }
        val hasSequential = hasSequentialCharacters(lowerInput)
        val hasRepeated = hasExcessiveRepeats(input)
        val hasNoCommonPattern = !hasCommonToken && !hasSequential && !hasRepeated

        var poolSize = 0
        if (hasLower) poolSize += 26
        if (hasUpper) poolSize += 26
        if (hasDigits) poolSize += 10
        if (hasSymbols) poolSize += 33
        if (poolSize == 0) poolSize = 26

        val uniqueChars = input.toSet().size
        val diversityRatio = (uniqueChars.toDouble() / length.toDouble()).coerceIn(0.35, 1.0)
        var rawEntropy = length * log2(poolSize.toDouble()) * diversityRatio

        if (hasCommonToken) rawEntropy *= 0.45
        if (hasSequential) rawEntropy *= 0.70
        if (hasRepeated) rawEntropy *= 0.75

        val entropyBits = rawEntropy.toInt().coerceIn(0, 160)

        var score = 0
        score += when {
            length >= 16 -> 36
            length >= 12 -> 28
            length >= 8 -> 16
            else -> length * 2
        }
        if (hasLower) score += 10
        if (hasUpper) score += 14
        if (hasDigits) score += 12
        if (hasSymbols) score += 16
        if (hasNoCommonPattern) score += 12
        if (hasCommonToken) score -= 28
        if (hasRepeated) score -= 12
        if (hasSequential) score -= 10
        score = score.coerceIn(5, 100)

        val tier = when {
            score < 40 || length < 8 -> StrengthTier.WEAK
            score < 65 -> StrengthTier.FAIR
            score < 85 -> StrengthTier.STRONG
            else -> StrengthTier.FORTRESS
        }

        val suggestions = buildList {
            if (length < 12) add(PasswordSuggestionKey.LENGTH)
            if (!hasUpper) add(PasswordSuggestionKey.UPPERCASE)
            if (!hasLower) add(PasswordSuggestionKey.LOWERCASE)
            if (!hasDigits) add(PasswordSuggestionKey.DIGITS)
            if (!hasSymbols) add(PasswordSuggestionKey.SYMBOLS)
            if (hasCommonToken || hasSequential) add(PasswordSuggestionKey.COMMON_PATTERN)
            if (hasRepeated) add(PasswordSuggestionKey.REPEATED)
            if (isEmpty()) add(PasswordSuggestionKey.EXCELLENT)
        }

        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())

        return PasswordAssessment(
            length = length,
            hasLowercase = hasLower,
            hasUppercase = hasUpper,
            hasDigits = hasDigits,
            hasSymbols = hasSymbols,
            hasNoCommonPattern = hasNoCommonPattern,
            entropyBits = entropyBits,
            score = score,
            tier = tier,
            suggestions = suggestions,
            evaluatedTimestamp = timestamp
        )
    }

    fun generateStrongSample(): String {
        val lowers = "abcdefghjkmnpqrstuvwxyz"
        val uppers = "ABCDEFGHJKMNPQRSTUVWXYZ"
        val digits = "23456789"
        val symbols = "!@#\$%^&*-_=+"
        val all = lowers + uppers + digits + symbols

        val chars = mutableListOf(
            lowers[secureRandom.nextInt(lowers.length)],
            uppers[secureRandom.nextInt(uppers.length)],
            digits[secureRandom.nextInt(digits.length)],
            symbols[secureRandom.nextInt(symbols.length)]
        )
        repeat(12) {
            chars.add(all[secureRandom.nextInt(all.length)])
        }
        chars.shuffle(secureRandom)
        return chars.joinToString("")
    }

    fun fictionalLabProfiles(): List<FictionalTestProfile> = listOf(
        FictionalTestProfile(
            id = "weak_dict",
            labelEn = "Fictional Profile A (Common Word)",
            labelBn = "কাল্পনিক প্রোফাইল A (সাধারণ শব্দ)",
            samplePassword = "summer2024",
            categoryEn = "Dictionary + Year",
            categoryBn = "অভিধান + সাল"
        ),
        FictionalTestProfile(
            id = "pin_only",
            labelEn = "Fictional Profile B (8-Digit Numeric)",
            labelBn = "কাল্পনিক প্রোফাইল B (৮-সংখ্যার পিন)",
            samplePassword = "84729103",
            categoryEn = "Numeric Only",
            categoryBn = "শুধুমাত্র সংখ্যা"
        ),
        FictionalTestProfile(
            id = "medium_mixed",
            labelEn = "Fictional Profile C (Moderate Mixed)",
            labelBn = "কাল্পনিক প্রোফাইল C (মাঝারি মিশ্র)",
            samplePassword = "NetGuard#42",
            categoryEn = "11-Char Mixed",
            categoryBn = "১১-অক্ষরের মিশ্র"
        ),
        FictionalTestProfile(
            id = "strong_high_entropy",
            labelEn = "Fictional Profile D (High-Entropy Key)",
            labelBn = "কাল্পনিক প্রোফাইল D (উচ্চ-এন্ট্রপি কী)",
            samplePassword = "K9#mP2!vX8\$qL5@zR",
            categoryEn = "17-Char Random",
            categoryBn = "১৭-অক্ষরের র‍্যান্ডম"
        )
    )

    fun simulateResilience(profile: FictionalTestProfile): SimulationResult {
        val assessment = evaluate(profile.samplePassword)
        val effectiveBits = assessment.entropyBits.coerceAtLeast(18)

        // Mathematical search space: 2^effectiveBits combinations, median = 2^(bits - 1)
        // Online WPA3 SAE rate-limited ~5 guesses/sec; theoretical offline WPA2 GPU benchmark ~500,000 guesses/sec
        val medianSpace = 2.0.pow((effectiveBits - 1).coerceAtMost(90).toDouble())
        val onlineSeconds = medianSpace / 5.0
        val offlineSeconds = medianSpace / 500_000.0

        val (onlineEn, onlineBn) = formatDuration(onlineSeconds)
        val (offlineEn, offlineBn) = formatDuration(offlineSeconds)

        val offlineProgress = (effectiveBits / 100f).coerceIn(0.06f, 1f)
        val onlineProgress = ((effectiveBits + 24) / 100f).coerceIn(0.25f, 1f)

        val (takeawayEn, takeawayBn) = when (assessment.tier) {
            StrengthTier.WEAK -> Pair(
                "Short or dictionary-based keys collapse quickly under offline WPA2 verification math. Always use 14+ random characters.",
                "সংক্ষিপ্ত বা সাধারণ শব্দের পাসওয়ার্ড অফলাইন WPA2 যাচাইয়ে দ্রুত ভেঙে পড়ে। সর্বদা ১৪+ র‍্যান্ডম অক্ষর ব্যবহার করুন।"
            )
            StrengthTier.FAIR -> Pair(
                "Moderate keys slow down online attempts, especially on WPA3, but longer mixed passphrases provide much wider safety margins.",
                "মাঝারি পাসওয়ার্ড অনলাইন প্রচেষ্টা ধীর করে, তবে দীর্ঘ ও জটিল পাসফ্রেজ আরও শক্তিশালী সুরক্ষা দেয়।"
            )
            else -> Pair(
                "High entropy creates an astronomical search space—even theoretical high-speed offline math becomes infeasible.",
                "উচ্চ এন্ট্রপি বিশাল সার্চ-স্পেস তৈরি করে—ফলে তাত্ত্বিক অফলাইন অনুমানও কার্যত অসম্ভব হয়ে পড়ে।"
            )
        }

        return SimulationResult(
            profile = profile,
            entropyBits = assessment.entropyBits,
            onlineDurationEn = onlineEn,
            onlineDurationBn = onlineBn,
            offlineDurationEn = offlineEn,
            offlineDurationBn = offlineBn,
            onlineProgress = onlineProgress,
            offlineProgress = offlineProgress,
            takeawayEn = takeawayEn,
            takeawayBn = takeawayBn
        )
    }

    private fun formatDuration(seconds: Double): Pair<String, String> {
        return when {
            seconds < 60 -> Pair("~${seconds.toInt().coerceAtLeast(1)} seconds", "~${seconds.toInt().coerceAtLeast(1)} সেকেন্ড")
            seconds < 3600 -> {
                val mins = (seconds / 60).toInt()
                Pair("~$mins minutes", "~$mins মিনিট")
            }
            seconds < 86400 -> {
                val hrs = (seconds / 3600).toInt()
                Pair("~$hrs hours", "~$hrs ঘণ্টা")
            }
            seconds < 31_536_000 -> {
                val days = (seconds / 86400).toInt()
                Pair("~$days days", "~$days দিন")
            }
            seconds < 31_536_000.0 * 1000.0 -> {
                val yrs = (seconds / 31_536_000.0).toLong()
                Pair("~$yrs years", "~$yrs বছর")
            }
            else -> Pair("Millions+ years (Infeasible)", "কোটি+ বছর (কার্যত অসম্ভব)")
        }
    }

    private fun hasSequentialCharacters(lower: String): Boolean {
        if (lower.length < 4) return false
        var asc = 1
        var desc = 1
        for (i in 1 until lower.length) {
            val diff = lower[i] - lower[i - 1]
            asc = if (diff == 1) asc + 1 else 1
            desc = if (diff == -1) desc + 1 else 1
            if (asc >= 4 || desc >= 4) return true
        }
        return false
    }

    private fun hasExcessiveRepeats(input: String): Boolean {
        if (input.length < 4) return false
        var count = 1
        for (i in 1 until input.length) {
            count = if (input[i] == input[i - 1]) count + 1 else 1
            if (count >= 4) return true
        }
        return false
    }
}
