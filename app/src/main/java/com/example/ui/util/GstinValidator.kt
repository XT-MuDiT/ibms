package com.example.ui.util

data class GstinAnalysis(
    val raw: String,
    val normalized: String,
    val isEmpty: Boolean,
    val hasValidLength: Boolean,
    val matchesPattern: Boolean,
    val isChecksumValid: Boolean,
    val stateCode: String,
    val stateName: String,
    val pan: String,
    val entityTypeLabel: String,
    val helperMessage: String
) {
    val isFullyValid: Boolean
        get() = matchesPattern && isChecksumValid
}

/**
 * Deterministic Indian 15-character GSTIN validator with Mod-36 check-digit verification
 * and official 37-State/UT code + PAN Taxpayer Entity decoding.
 */
object GstinValidator {

    private const val MOD36_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private val GSTIN_REGEX = Regex("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$")

    val STATE_CODES: Map<String, String> = mapOf(
        "01" to "Jammu & Kashmir",
        "02" to "Himachal Pradesh",
        "03" to "Punjab",
        "04" to "Chandigarh",
        "05" to "Uttarakhand",
        "06" to "Haryana",
        "07" to "Delhi",
        "08" to "Rajasthan",
        "09" to "Uttar Pradesh",
        "10" to "Bihar",
        "11" to "Sikkim",
        "12" to "Arunachal Pradesh",
        "13" to "Nagaland",
        "14" to "Manipur",
        "15" to "Mizoram",
        "16" to "Tripura",
        "17" to "Meghalaya",
        "18" to "Assam",
        "19" to "West Bengal",
        "20" to "Jharkhand",
        "21" to "Odisha",
        "22" to "Chhattisgarh",
        "23" to "Madhya Pradesh",
        "24" to "Gujarat",
        "25" to "Daman & Diu",
        "26" to "Dadra & Nagar Haveli",
        "27" to "Maharashtra",
        "28" to "Andhra Pradesh (Old)",
        "29" to "Karnataka",
        "30" to "Goa",
        "31" to "Lakshadweep",
        "32" to "Kerala",
        "33" to "Tamil Nadu",
        "34" to "Puducherry",
        "35" to "Andaman & Nicobar",
        "36" to "Telangana",
        "37" to "Andhra Pradesh",
        "38" to "Ladakh",
        "97" to "Other Territory",
        "99" to "Centre Jurisdiction"
    )

    private val PAN_ENTITY_TYPES: Map<Char, String> = mapOf(
        'P' to "Proprietorship / Individual",
        'C' to "Private / Public Company",
        'F' to "Partnership Firm / LLP",
        'H' to "Hindu Undivided Family (HUF)",
        'L' to "Local Authority",
        'A' to "Association of Persons",
        'B' to "Body of Individuals",
        'T' to "Trust",
        'G' to "Government Entity",
        'J' to "Artificial Juridical Person"
    )

    fun computeCheckChar(prefix14: String): Char? {
        val clean = prefix14.trim().uppercase()
        if (clean.length != 14) return null
        var sum = 0
        for (i in 0 until 14) {
            val codePoint = MOD36_CHARS.indexOf(clean[i])
            if (codePoint < 0) return null
            val factor = if (i % 2 == 0) 1 else 2
            val product = codePoint * factor
            sum += (product / 36) + (product % 36)
        }
        val checkCodePoint = (36 - (sum % 36)) % 36
        return MOD36_CHARS[checkCodePoint]
    }

    fun analyze(rawGstin: String): GstinAnalysis {
        val normalized = rawGstin.filter { it.isLetterOrDigit() }.uppercase().take(15)
        if (normalized.isEmpty()) {
            return GstinAnalysis(
                raw = rawGstin,
                normalized = "",
                isEmpty = true,
                hasValidLength = false,
                matchesPattern = false,
                isChecksumValid = false,
                stateCode = "",
                stateName = "",
                pan = "",
                entityTypeLabel = "",
                helperMessage = "Optional • Enter 15-character GSTIN to verify & auto-detect State"
            )
        }

        val stateCode = if (normalized.length >= 2) normalized.take(2) else ""
        val stateName = STATE_CODES[stateCode].orEmpty()
        val pan = if (normalized.length >= 12) normalized.substring(2, 12) else ""
        val entityChar = pan.getOrNull(3)
        val entityLabel = if (entityChar != null) PAN_ENTITY_TYPES[entityChar].orEmpty() else ""

        if (normalized.length < 15) {
            val partialNote = if (stateName.isNotEmpty()) {
                "Detected $stateCode • $stateName • ${15 - normalized.length} more chars needed"
            } else {
                "${normalized.length}/15 characters entered"
            }
            return GstinAnalysis(
                raw = rawGstin,
                normalized = normalized,
                isEmpty = false,
                hasValidLength = false,
                matchesPattern = false,
                isChecksumValid = false,
                stateCode = stateCode,
                stateName = stateName,
                pan = pan,
                entityTypeLabel = entityLabel,
                helperMessage = partialNote
            )
        }

        val patternOk = GSTIN_REGEX.matches(normalized)
        val expectedCheck = computeCheckChar(normalized.take(14))
        val checksumOk = patternOk && expectedCheck != null && normalized[14] == expectedCheck
        val knownState = stateName.isNotEmpty()

        val message = when {
            !patternOk -> "Invalid GSTIN format. Expected 2-digit State + 10-char PAN + Entity + Z + Checksum."
            !knownState -> "Unknown Indian State code '$stateCode'. Verify the first 2 digits."
            !checksumOk -> "Check-digit mismatch (expected '$expectedCheck' at end). Please double-check your GSTIN."
            else -> "Valid GSTIN • $stateCode $stateName${if (entityLabel.isNotBlank()) " • $entityLabel" else ""}"
        }

        return GstinAnalysis(
            raw = rawGstin,
            normalized = normalized,
            isEmpty = false,
            hasValidLength = true,
            matchesPattern = patternOk && knownState,
            isChecksumValid = checksumOk && knownState,
            stateCode = stateCode,
            stateName = stateName,
            pan = pan,
            entityTypeLabel = entityLabel,
            helperMessage = message
        )
    }
}
