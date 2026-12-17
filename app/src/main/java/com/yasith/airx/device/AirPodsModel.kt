package com.yasith.airx.device

/** Normalized product families. Exact hardware identifiers remain unknown until observed. */
enum class AirPodsModel(
    val displayName: String,
    val hasActiveNoiseControlHardware: Boolean
) {
    AIRPODS_1("AirPods (1st generation)", false),
    AIRPODS_2("AirPods (2nd generation)", false),
    AIRPODS_3("AirPods (3rd generation)", false),
    AIRPODS_4("AirPods 4", false),
    AIRPODS_4_ANC("AirPods 4 with ANC", true),
    AIRPODS_PRO_1("AirPods Pro (1st generation)", true),
    AIRPODS_PRO_2("AirPods Pro (2nd generation)", true),
    AIRPODS_PRO_3("AirPods Pro 3", true),
    AIRPODS_MAX_1("AirPods Max", true),
    AIRPODS_MAX_2("AirPods Max (2nd generation)", true),
    UNKNOWN("Unknown AirPods model", false)
}

enum class ModelMatchConfidence { EXACT_IDENTIFIER, NAME_ALIAS, UNKNOWN }

data class ModelMatch(
    val model: AirPodsModel,
    val confidence: ModelMatchConfidence,
    val evidence: String
)

/**
 * Bluetooth names are user-editable hints, not authenticated hardware identifiers.
 * A match here must never be used by itself to enable a proprietary command.
 */
object AirPodsModelRegistry {
    private val aliases = mapOf(
        AirPodsModel.AIRPODS_1 to listOf("airpods 1", "airpods (1st generation)", "airpods gen 1"),
        AirPodsModel.AIRPODS_2 to listOf("airpods 2", "airpods (2nd generation)", "airpods gen 2"),
        AirPodsModel.AIRPODS_3 to listOf("airpods 3", "airpods (3rd generation)", "airpods gen 3"),
        AirPodsModel.AIRPODS_4_ANC to listOf("airpods 4 anc", "airpods 4 with anc"),
        AirPodsModel.AIRPODS_4 to listOf("airpods 4", "airpods (4th generation)"),
        AirPodsModel.AIRPODS_PRO_1 to listOf("airpods pro 1", "airpods pro (1st generation)", "airpods pro gen 1"),
        AirPodsModel.AIRPODS_PRO_2 to listOf("airpods pro 2", "airpods pro (2nd generation)", "airpods pro gen 2"),
        AirPodsModel.AIRPODS_PRO_3 to listOf("airpods pro 3", "airpods pro (3rd generation)", "airpods pro gen 3"),
        AirPodsModel.AIRPODS_MAX_2 to listOf("airpods max 2", "airpods max (2nd generation)", "airpods max gen 2"),
        AirPodsModel.AIRPODS_MAX_1 to listOf("airpods max")
    )

    fun resolveBluetoothName(name: String?): ModelMatch {
        val normalized = normalize(name.orEmpty())
        if (normalized.isBlank()) return unknown("Bluetooth name is empty.")

        val exactMatch = aliases.entries.firstOrNull { (_, values) ->
            values.any { normalize(it) == normalized }
        }
        val match = exactMatch ?: aliases.entries
            .sortedByDescending { (_, values) -> values.maxOfOrNull { normalize(it).length } ?: 0 }
            .firstOrNull { (_, values) ->
                values.any { alias ->
                    val normalizedAlias = normalize(alias)
                    normalizedAlias.isNotBlank() && normalized.contains(normalizedAlias)
                }
            }

        return if (match != null) {
            ModelMatch(
                match.key,
                ModelMatchConfidence.NAME_ALIAS,
                "Bluetooth name matched a model alias; exact hardware identity is not verified."
            )
        } else {
            unknown("No unambiguous known model alias matched the Bluetooth name.")
        }
    }

    private fun normalize(value: String): String =
        value.lowercase()
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")

    private fun unknown(reason: String) =
        ModelMatch(AirPodsModel.UNKNOWN, ModelMatchConfidence.UNKNOWN, reason)
}
