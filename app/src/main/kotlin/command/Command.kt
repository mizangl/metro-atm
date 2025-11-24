package command

import command.router.CommandRouter
import out.Outputter
import java.math.BigDecimal

interface Command {

    val key: String

    fun handleInput(input: List<String>): Result

}

data class Result(
    val status: Status,
    val nestedCommandRouter: CommandRouter? = null
) {
    companion object {
        fun handled() = Result(Status.HANDLED)
        fun invalid() = Result(Status.INVALID)
        fun completed() = Result(Status.INPUT_COMPLETED)
        fun enterNestedCommandSet(commandRouter: CommandRouter) = Result(
            Status.HANDLED,
            commandRouter
        )
    }
}

enum class Status {
    INVALID,
    HANDLED,
    INPUT_COMPLETED
}

interface SingleArgCommand : Command {

    override fun handleInput(input: List<String>): Result {
        return if (input.size == 1) handleArg(input.first()) else {
            Result.invalid()
        }
    }

    fun handleArg(arg: String): Result
}

interface BigDecimalCommand: SingleArgCommand {

    val outputter: Outputter

    override fun handleArg(arg: String): Result {
        val amount = runCatching {arg.toBigDecimal() }.getOrNull()
        if (amount == null) {
            outputter.output("Invalid amount: $arg")
        } else if (amount.signum() < 0) {
            outputter.output("Invalid amount: $arg. Amount must be positive.")
        } else {
            handleAmount(amount)
        }

        return Result.handled()
    }

    fun handleAmount(amount: BigDecimal)
}

