package di

import command.router.CommandRouter
import dev.zacsweers.metro.DependencyGraph

@DependencyGraph
interface AppGraph {
    val router: CommandRouter
}
