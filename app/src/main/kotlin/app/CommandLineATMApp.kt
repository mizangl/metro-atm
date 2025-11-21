package app

import command.router.CommandRouter
import java.util.Scanner

fun main() {
    val scanner = Scanner(System.`in`)

    val commandRouter = CommandRouter(emptyMap())

    while (scanner.hasNextLine()) {
        commandRouter.route(scanner.nextLine())
    }
}
