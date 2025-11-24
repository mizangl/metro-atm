package command

import data.source.Database
import dev.zacsweers.metro.Inject
import out.Outputter

@Inject
class DepositCommand(
    private val database: Database,
    private val outputter: Outputter,
): Command {

    override val key: String = "deposit"

    override fun handleInput(input: List<String>): Result {
        if (input.size != 2) return Result.invalid()
        val account = database.getAccount(input.first())
        account.deposit(input.last().toBigDecimal())
        outputter.output("${account.username} has deposited ${input.last()}.")
        return Result.handled()
    }
}