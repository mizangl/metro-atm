package command

import data.Account
import data.WithdrawLimiter
import dev.zacsweers.metro.Inject
import out.Outputter
import java.math.BigDecimal

@Inject
class DepositCommand(
    private val account: Account,
    override val outputter: Outputter,
    private val withdrawLimiter: WithdrawLimiter,
) : BigDecimalCommand {

    override val key: String = "deposit"

    override fun handleAmount(amount: BigDecimal) {
        account.deposit(amount)
        withdrawLimiter.recordDeposit(amount)
        outputter.output("${account.username} has deposited ${amount}.")
    }
}
