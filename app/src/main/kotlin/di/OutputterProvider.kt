package di

import dev.zacsweers.metro.Provides
import out.Outputter

interface OutputterProvider {
    @Provides
    fun provideOutputter(): Outputter = Outputter { println(it) }
}
