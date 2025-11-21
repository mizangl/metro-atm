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

interface SingleArgCommand : Command {

    override fun handleInput(input: List<String>): Result {
        return if (input.size == 1) handleArg(input.first()) else {
            Result.invalid()
        }
    }

    fun handleArg(arg: String): Result
}
