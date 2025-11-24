package command

import data.Account
import dev.zacsweers.metro.Inject
import out.Outputter
import java.math.BigDecimal

@Inject
class DepositCommand(
    private val account: Account,
    override val outputter: Outputter,
) : BigDecimalCommand {

    override val key: String = "deposit"

    override fun handleAmount(amount: BigDecimal) {
        account.deposit(amount)
        outputter.output("${account.username} has deposited ${amount}.")
    }
}