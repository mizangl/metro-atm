package di

import command.Command
import command.DepositCommand
import command.HelloCommand
import command.LoginCommand
import command.router.CommandRouter
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.Multibinds
import dev.zacsweers.metro.StringKey

@DependencyGraph(scope = AppScope::class)
interface AppGraph: OutputterProvider {
    val router: CommandRouter

    @Multibinds
    val commands: Map<String, Command>

    @Binds
    @IntoMap
    @StringKey("hello")
    val HelloCommand.bind: Command

    @Binds
    @IntoMap
    @StringKey("login")
    val LoginCommand.bind: Command

    @Binds
    @IntoMap
    @StringKey("deposit")
    val DepositCommand.bind: Command
}
