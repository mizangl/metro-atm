package command.router

import command.Command
import command.Result
import dev.zacsweers.metro.Inject

@Inject
class CommandRouter(
    private val command: Command
) {

    private val commands: Map<String, Command> = mapOf(command.key to command)

    fun route(input: String): Result {
        val split = split(input)
        if (split.isEmpty()) return Result.invalid().also { println("couldn't understand: $input. please try again.") }

        val commandKey = split.first()
        val command = commands[commandKey] ?: return Result.invalid()
            .also { println("couldn't understand: $input. please try again.") }

        val args = split.subList(1, split.size)
        val result = command.handleInput(args)
        return result.also { println("result: $it") }
    }

    companion object {
        private fun split(input: String): List<String> {
            return input.trim().split("\\s+".toRegex())
        }
    }
}
