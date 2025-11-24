package command.processor

import command.Status
import command.router.CommandRouter
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@Inject
class CommandProcessor(
    commandRouter: CommandRouter,
    private val commandRouterStack: ArrayDeque<CommandRouter> = ArrayDeque()
) {

    init {
        commandRouterStack.addLast(commandRouter)
    }

    fun process(input: String): Status {
        val result = commandRouterStack.first().route(input)
        if (result.status == Status.INPUT_COMPLETED) {
            commandRouterStack.removeFirst()
            return if (commandRouterStack.isEmpty()) Status.INPUT_COMPLETED else Status.HANDLED
        }
        result.nestedCommandRouter?.let(commandRouterStack::addFirst)

        return result.status
    }
}
