package command

import dev.zacsweers.metro.Inject
import out.Outputter

@Inject
class LoginCommand(
    private val outputter: Outputter
): SingleArgCommand {

    override val key: String = "login"

    override fun handleArg(arg: String): Result {
        outputter.output("logging in as $arg")
        return Result.handled()
    }
}
