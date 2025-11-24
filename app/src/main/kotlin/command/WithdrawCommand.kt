package command

import data.Account
import data.WithdrawLimiter
import dev.zacsweers.metro.Inject
import di.MaximumWithdrawAmount
import di.MinimumBalance
import out.Outputter
import java.math.BigDecimal

@Inject
class WithdrawCommand(
    override val outputter: Outputter,
    private val account: Account,
    @MinimumBalance private val minimumBalance: BigDecimal,
    private val withdrawLimiter: WithdrawLimiter,
): BigDecimalCommand {

    override val key: String = "withdraw"

    override fun handleAmount(amount: BigDecimal) {
        val remainingWithdraw = withdrawLimiter.remainingWithdraw

        if (amount > remainingWithdraw) {
            outputter.output("Amount cannot be greater than $remainingWithdraw.")
            return
        }

        val newBalance = account.balance - amount
        if (newBalance < minimumBalance) {
            outputter.output("Balance cannot be less than $minimumBalance.")
            return
        }

        account.withdraw(amount)
        withdrawLimiter.recordWithdraw(amount)
        outputter.output("${account.username} has withdrawn ${amount}.")
    }
}
