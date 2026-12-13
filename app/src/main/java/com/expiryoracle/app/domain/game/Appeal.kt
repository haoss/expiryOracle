package com.expiryoracle.app.domain.game

/**
 * "Appeal to the oracle": a three-step story told after a normal result.
 * It never touches the [com.expiryoracle.app.domain.result.ScanResult]; the
 * chosen branch lives in memory only. [id] values identify a branch.
 */
enum class AppealArgument(val id: String) {
    MONDAY("monday"),
    NO_TEA("no_tea"),
    DRAWER_WITNESS("drawer_witness");

    val answers: List<AppealAnswer> get() = AppealAnswer.entries.filter { it.argument == this }

    companion object {
        fun fromId(id: String?): AppealArgument? = entries.firstOrNull { it.id == id }
    }
}

enum class AppealAnswer(val id: String, val argument: AppealArgument) {
    MONDAY_CALENDAR("monday_calendar", AppealArgument.MONDAY),
    MONDAY_SILENCE("monday_silence", AppealArgument.MONDAY),
    TEA_BLACK("tea_black", AppealArgument.NO_TEA),
    TEA_COFFEE("tea_coffee", AppealArgument.NO_TEA),
    DRAWER_BATTERY("drawer_battery", AppealArgument.DRAWER_WITNESS),
    DRAWER_WIRES("drawer_wires", AppealArgument.DRAWER_WITNESS);

    companion object {
        fun fromId(id: String?): AppealAnswer? = entries.firstOrNull { it.id == id }
    }
}

/** Where the player is: choosing an argument, answering, or reading the ruling. */
data class AppealProgress(
    val argument: AppealArgument? = null,
    val answer: AppealAnswer? = null
) {
    init {
        require(answer == null || answer.argument == argument) { "Answer does not fit the argument" }
    }

    /** 1 = argument, 2 = question, 3 = ruling. */
    val step: Int get() = when {
        argument == null -> 1
        answer == null -> 2
        else -> 3
    }

    fun choose(argument: AppealArgument) = AppealProgress(argument = argument)

    fun choose(answer: AppealAnswer) = copy(answer = answer)

    /** One step back, or null when the player leaves the appeal. */
    fun back(): AppealProgress? = when (step) {
        3 -> copy(answer = null)
        2 -> AppealProgress()
        else -> null
    }
}
