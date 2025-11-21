package command

import dev.zacsweers.metro.Inject
import kotlin.collections.isNotEmpty

@Inject
class HelloCommand: Command {

    override val key: String = "hello"

    override fun handleInput(input: List<String>): Result {
        if (input.isNotEmpty()) return Result.invalid()

        println("World!")

        return Result.handled()
    }
}
