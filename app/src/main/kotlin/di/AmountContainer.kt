package di

import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import java.math.BigDecimal

@BindingContainer
object AmountContainer {

    @Provides
    @MaximumWithdrawAmount
    fun provideMaximumWithdrawAmount(): BigDecimal = BigDecimal("1000")

    @Provides
    @MinimumBalance
    fun provideMinimumBalance(): BigDecimal = BigDecimal.ZERO
}
