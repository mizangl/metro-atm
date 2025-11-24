package data.source

import data.Account
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@Inject
class Database(
    private val accounts: HashMap<String, Account> = hashMapOf()
) {

    fun getAccount(username: String): Account {
        return accounts.computeIfAbsent(username) { Account(it) }
    }
}
