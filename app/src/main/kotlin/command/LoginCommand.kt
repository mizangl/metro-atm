package command

import data.source.Database
import dev.zacsweers.metro.Inject
import out.Outputter

@Inject
class LoginCommand(
    private val outputter: Outputter,
    private val database: Database,
): SingleArgCommand {

    override val key: String = "login"

    override fun handleArg(arg: String): Result {
        val account = database.getAccount(arg)
        outputter.output("${account.username} is logged in with balance ${account.balance}.")
        return Result.handled()
    }
}
