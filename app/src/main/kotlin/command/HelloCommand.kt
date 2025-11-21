package command

import dev.zacsweers.metro.Inject
import out.Outputter
import kotlin.collections.isNotEmpty

@Inject
class HelloCommand(
    private val outputter: Outputter
): Command {

    override val key: String = "hello"

    override fun handleInput(input: List<String>): Result {
        if (input.isNotEmpty()) return Result.invalid()

        outputter.output("World!")

        return Result.handled()
    }
}
