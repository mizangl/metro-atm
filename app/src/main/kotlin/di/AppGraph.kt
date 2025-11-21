package di

import command.Command
import command.HelloCommand
import command.router.CommandRouter
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.DependencyGraph

@DependencyGraph
interface AppGraph: OutputterProvider {
    val router: CommandRouter

    @Binds val HelloCommand.bind: Command
}
