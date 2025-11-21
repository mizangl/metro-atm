package data

import java.math.BigDecimal

data class Account(
    val username: String,
    var balance: BigDecimal = BigDecimal.ZERO
) {

    fun deposit(amount: BigDecimal) {
        balance += amount
    }
}
