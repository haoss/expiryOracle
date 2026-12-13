package com.expiryoracle.app.domain.result

/**
 * Rare conclusions collected in the exhibit journal. [id] is what gets stored,
 * so never change or reuse one; new verdicts go at the end.
 */
enum class RareVerdict(val id: String) {
    ORACLE_BLINKED("rare_01"),
    PROTECTED_LANDMARK("rare_02"),
    AUTOGRAPH("rare_03"),
    LOST_EXPIRY_DATE("rare_04"),
    TOO_FRESH("rare_05"),
    STATISTICALLY_INCONVENIENT("rare_06"),
    CIRCLE_MEASURED_BACK("rare_07"),
    UNTIL_FURTHER_NOTICE("rare_08"),
    FAINTED_LAB_COAT("rare_09"),
    MUSEUM_PIECE("rare_10"),
    ORACLE_EXAMINED("rare_11"),
    GOLDEN_READING("rare_12");

    /** 1-based number shown in the journal. */
    val number: Int get() = ordinal + 1

    companion object {
        fun fromId(id: String): RareVerdict? = entries.firstOrNull { it.id == id }
    }
}
