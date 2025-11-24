package data

import java.math.BigDecimal

data class Account(
    val username: String,
) {
    var balance: BigDecimal = BigDecimal.ZERO
        private set

    fun deposit(amount: BigDecimal) {
        balance += amount
    }

    fun withdraw(amount: BigDecimal) {
        balance -= amount
    }
}
