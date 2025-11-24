package data

import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import di.MaximumWithdrawAmount
import di.Session
import java.math.BigDecimal
import kotlin.minus
import kotlin.plus

@SingleIn(Session::class)
@Inject
class WithdrawLimiter(
    @MaximumWithdrawAmount val maxAmount: BigDecimal,
) {

    var remainingWithdraw: BigDecimal
        private set

    init {
        remainingWithdraw = maxAmount
    }

    fun recordDeposit(amount: BigDecimal) {
        remainingWithdraw += amount
    }

    fun recordWithdraw(amount: BigDecimal) {
        remainingWithdraw -= amount
    }
}
