package command

import dev.zacsweers.metro.Inject

@Inject
class LogoutCommand : Command {
    override val key: String = "logout"

    override fun handleInput(input: List<String>): Result {
        return if (input.isEmpty()) Result.completed() else Result.invalid()
    }
}
