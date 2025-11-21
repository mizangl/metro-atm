package app

import command.router.CommandRouter
import dev.zacsweers.metro.createGraph
import di.AppGraph
import java.util.Scanner

fun main() {
    val scanner = Scanner(System.`in`)

    val commandRouter = createGraph<AppGraph>().router

    while (scanner.hasNextLine()) {
        commandRouter.route(scanner.nextLine())
    }
}
