package di

import command.Command
import command.DepositCommand
import command.LogoutCommand
import command.router.CommandRouter
import data.Account
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphExtension
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.StringKey

@GraphExtension
interface UserCommandsRouter {

    val router: CommandRouter

    @Binds
    val Account.account: Account?

    @Binds
    @IntoMap
    @StringKey("deposit")
    val DepositCommand.bind: Command

    @Binds
    @IntoMap
    @StringKey("logout")
    val LogoutCommand.bind: Command

    @ContributesTo(AppScope::class)
    @GraphExtension.Factory
    interface Factory {
        fun createUserCommandsRouter(@Provides account: Account): UserCommandsRouter
    }
}
