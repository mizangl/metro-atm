package command

interface Command {

    val key: String

    fun handleInput(input: List<String>): Result

}

data class Result(
    val status: Status,
) {
    companion object {
        fun handled() = Result(Status.HANDLED)
        fun invalid() = Result(Status.INVALID)
    }
}

enum class Status {
    INVALID,
    HANDLED,
}
