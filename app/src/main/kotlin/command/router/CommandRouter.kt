package command.router

import command.Command
import command.Result
import dev.zacsweers.metro.Inject
import out.Outputter

@Inject
class CommandRouter(
    private val command: Command,
    private val outputter: Outputter,
) {

    private val commands: Map<String, Command> = mapOf(command.key to command)

    fun route(input: String): Result {
        val split = split(input)
        if (split.isEmpty()) return Result.invalid().also { outputter.output("couldn't understand: $input. please try again.") }

        val commandKey = split.first()
        val command = commands[commandKey] ?: return Result.invalid()
            .also { outputter.output("couldn't understand: $input. please try again.") }

        val args = split.subList(1, split.size)
        val result = command.handleInput(args)
        return result.also { outputter.output("result: $it") }
    }

    companion object {
        private fun split(input: String): List<String> {
            return input.trim().split("\\s+".toRegex())
        }
    }
}
