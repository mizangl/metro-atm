package command

import data.Account
import data.source.Database
import dev.zacsweers.metro.Inject
import di.UserCommandsRouter
import out.Outputter

@Inject
class LoginCommand(
    private val outputter: Outputter,
    private val database: Database,
    private val userCommandsRouterFactory: UserCommandsRouter.Factory,
    private val account: Account? = null
) : SingleArgCommand {

    override val key: String = "login"

    override fun handleArg(arg: String): Result {
        if (account != null) return Result.handled()

        val account = database.getAccount(arg)

        outputter.output("${account.username} is logged in with balance ${account.balance}.")

        return Result.enterNestedCommandSet(
            userCommandsRouterFactory.createUserCommandsRouter(account).router
        )
    }
}
