package app

import dev.zacsweers.metro.createGraph
import di.AppGraph
import java.util.Scanner

fun main() {
    val scanner = Scanner(System.`in`)

    val commandRouter = createGraph<AppGraph>().processor

    while (scanner.hasNextLine()) {
        commandRouter.process(scanner.nextLine())
    }
}
