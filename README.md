# metro-atm (in progress)


## Setup

To explain how to use Metro, we will build a command line ATM application. It will track the balance of accounts and accept commands on the command line:
```text
> deposit 20
> withdraw 10
```

First, we’ll create a Command interface for each of the possible textual commands that the ATM can handle.
And we’ll create a CommandRouter that can collect multiple Commands and route input strings to them based on the first word in the input. To start, we’ll give it an empty map of commands.

Ok. Nothing happens since our CommandRouter is empty.

Let's change our example and use Metro `@DependencyGraph` to create an instance of CommandRouter.
Graphs expose types from the object graph via accessor properties or functions.
```kotlin
@DependencyGraph
interface AppGraph {
    val router: CommandRouter
}
```
We also add `@Inject` to the `CommandRouter` constructor to tell Metro to provide the dependencies for it.
```kotlin
@Inject
class CommandRouter(/*...*/) {
    // ...
}
```
This annotation is used to indicate that the annotated declaration expects to have its dependencies injected.

If you’ve tried to run the example so far, you’ll see that it doesn’t know how to respond to any commands. Let’s change that!

First, let’s create an implementation of Command:

```kotlin
@Inject
class HelloCommand : Command 
```

We can change the CommandRouter dependency and add the HelloCommand now to it, with that we can fill the command map.
But wait, CommandRouter's should depend on any Command
```kotlin
@Inject
class CommandRouter(
    private val command: Command
)
```
Like Dagger, Metro supports this with @Binds; an abstract provider can be specified with the following conditions.
Rules:  
- It must be abstract.
- It must define one extension receiver that is a subtype of its provided type
```kotlin
@Binds val HelloCommand.bind: Command
```
Let's remove `println()` and replace it with another abstraction.
```kotlin
fun interface Outputter {
    fun output(message: String)
}
```
Now, like we did with Command, we have to indicate to Metro how to build it.
Here is where `@Provides` enter to play. This annotation is used on callable declarations in a class to provide instances of a given type to dependency graph
It can be used directly on the Dependency Graph or super types that graphs extend.

```kotlin
interface OutputterProvider {
    @Provides
    fun provideOutputter(): Outputter = Outputter { println(it) }
}
```
and then, our graph ends
```kotlin
@DependencyGraph
interface AppGraph: OutputterProvider {
// ...
}
```
Adding a `LoginCommand`, and then replacing the binding to it, we can run the example.
```kotlin

@Inject
class LoginCommand(
    private val outputter: Outputter
): SingleArgCommand {

    override val key: String = "login"

    override fun handleArg(arg: String): Result {
        outputter.output("logging in as $arg")
        return Result.handled()
    }
}
```

So far, CommandRouter only supports a single command at a time, but we’d like to have it support many commands.
We want CommandRouter to depend on multiple commands instead of just one. Since our CommandRouter wants a map of commands, we’ll use Multibindings.
Multibindings are implicitly declared by the existence of providers annotated with `@IntoSet`, `@IntoMap`, or `@ElementsIntoSet`.
We update our graph
```kotlin
@DependencyGraph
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
}
```
and we can inject the command map into our CommandRouter.
```kotlin
@Inject
class CommandRouter(
    private val commands: Map<String, Command>,
    //...
) {
    //...
}
```
Map multibindings use `@IntoMap` and require a map key annotation. Map keys are any annotation annotated with `@MapKey`. Metro’s runtime includes a number of common ones like `@ClassKey` and `@StringKey`.

Now that users can log in, let’s add some code that is specific to the logged-in user. The following Database class keeps track of each user and their account balance. It can keep track of multiple users and different balances.
Now let’s incorporate the database into LoginCommand to print the current balance when a user logs in.
```kotlin
@Inject
class LoginCommand(
    private val outputter: Outputter,
    private val database: Database,
): SingleArgCommand {

    override val key: String = "login"

    override fun handleArg(arg: String): Result {
        val account = database.getAccount(arg)
        outputter.output("${account.username} is logged in with balance ${account.balance}.")
        return Result.handled()
    }
}
```

Now, we introduced a subtle bug, where the Database it will be created several times. Let's focus on the deposit command.
So, now if we make a deposit, the balance is updated, but if we run a new login with the same username, the balance is not updated.

That's because every time we request a Database instance, a new one is created. To fix this, we can use Scopes to share instances across the object graph.
Scopes must be applied to either the injected class or the provider function providing that binding. They must also match the graph that they are used in.
```kotlin
@SingleIn(AppScope::class)
@Inject
class Database(
    private val accounts: HashMap<String, Account> = hashMapOf()
) { /* ... */ }
```
```kotlin
@DependencyGraph(scope = AppScope::class)
interface AppGraph: OutputterProvider {
    // ...
}
```

Ok. Now we have some weird behavior. We can do a deposit, but we have to enter our username even if we are already logged in.
We have to do a refactor to fix this, introducing a CommandProcessor that will contain a stack of commands. Pushing onto the stack will enable a new set of commands to be processed. Popping from the stack will return to the previous set of commands.
```kotlin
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
```
```kotlin
data class Result(
    val status: Status,
    val nestedCommandRouter: CommandRouter? = null
) {
    companion object {
        fun handled() = Result(Status.HANDLED)
        fun invalid() = Result(Status.INVALID)
        fun completed() = Result(Status.INPUT_COMPLETED)
        fun enterNestedCommandSet(commandRouter: CommandRouter) = Result(
            Status.HANDLED,
            commandRouter
        )
    }
}

enum class Status {
    INVALID,
    HANDLED,
    INPUT_COMPLETED
}
```
Metro already knows how to create a CommandRouter from a Map<String, Command>, but those commands apply to all users. That requires specifying the username for every command. So that we don’t have to do that, let’s add a concept of a user session and commands that only apply while a user is logged in. But how can we create two different CommandRouters with different Maps, one for logged-out users and one for logged-in users?

Dependency graphs can be extended via graph extensions. As the name implies, graph extensions extend a parent graph they are declared for and contain a superset of bindings that includes both the parent graph(s) and their own. These are similar in functionality to Dagger’s Subcomponents.

```kotlin
@GraphExtension
interface UserCommandsRouter {

    val router: CommandRouter

    @ContributesTo(AppScope::class)
    @GraphExtension.Factory
    interface Factory {
        fun createUserCommandsRouter(@Provides account: Account): UserCommandsRouter
    }
}
```
`@Provides` is analogous to Dagger’s `@BindsInstance`, which makes arbitrary objects requestable by other binding methods in the graph.

So we can refactor our DepositCommand to use and injected account instance like:
```kotlin
@Inject
class DepositCommand(
    private val account: Account,
    override val outputter: Outputter,
) : BigDecimalCommand {

    override val key: String = "deposit"

    override fun handleAmount(amount: BigDecimal) {
        account.deposit(amount)
        outputter.output("${account.username} has deposited ${amount}.")
    }
}
```

We can notice that after we log in, we can keep executing the login command. We can fix this using Metro optional binding, that is Metro supports optional bindings by leaning on Kotlin’s native support for default parameter values. These are checked at injection sites and are allowed to be missing from the dependency graph when performing a lookup at validation/code-gen time.
Adding a nullable Account to the LoginCommand constructor, we can make the account optional.
```kotlin
@Inject
class LoginCommand(
    /* ... */
    private val account: Account? = null
): SingleArgCommand {/* ... */}
```
Now, we have to deal with there is no `Account?` provider, `Account` provider cannot satisfy a `Account?`. As nullability is a first-class concept in Kotlin, Metro supports it too. In short, Metro will treat nullable types as different type keys than their non-nullable analogues. That is to say, Account and Account? are treated as distinct types in Metro.
We have to add a valid binding to fix that. 

```kotlin
interface UserCommandsRouter {
    @Binds val Account.account: Account?
/* ... */
}
```
Now we can continue with the LogoutCommand. It's a simple command, and it's only visible in the user extension graph.
```kotlin
override fun handleInput(input: List<String>): Result {
        return if (input.isEmpty()) Result.completed() else Result.invalid()
    }
```
Now, we can log in and log out with different users. Let's handle the withdrawal command.

```kotlin
@Inject
class WithdrawCommand(
    override val outputter: Outputter,
    private val account: Account,
    private val minimumBalance: BigDecimal,
    private val maximumAmount: BigDecimal,
): BigDecimalCommand {

    override val key: String = "withdraw"

    override fun handleAmount(amount: BigDecimal) {
        if (amount > maximumAmount) {
            outputter.output("Amount cannot be greater than $maximumAmount.")
            return
        }

        val newBalance = account.balance - amount
        if (newBalance < minimumBalance) {
            outputter.output("Balance cannot be less than $minimumBalance.")
            return
        }

        account.withdraw(amount)
        outputter.output("${account.username} has withdrawn ${amount}.")
    }
}
```
We defined two properties to configure the withdrawal command: the minimum balance and the maximum amount. But we are going to inject two properties of the same Type, and that is a DuplicateBinding error.
To fix that, we can use a qualifier to differentiate the two properties.
```kotlin
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FUNCTION)
annotation class MaximumWithdrawAmount

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FUNCTION)
annotation class MinimumBalance
```
Like Dagger and KI, Metro supports qualifier annotations to allow disambiguation of types. These are applied at injection and provision sites.

Ok, we defined a fixed Maximum withdrawal amount, but if we do, several withdraws can exceed the limit, and we are not taking care if we make a deposit. Let's fix that by introducing a dynamic maximum withdraw amount per user session.

```kotlin
class WithdrawLimiter(
    @MaximumWithdrawAmount val maxAmount: BigDecimal,
) {

    var remainingWithdraw: BigDecimal
        private set

    init {
        remainingWithdraw = maxAmount
    }

    fun recordDeposit(amount: BigDecimal) {
        remainingWithdraw += amount
    }

    fun recordWithdraw(amount: BigDecimal) {
        remainingWithdraw -= amount
    }
}
```
We can inject it into the WithdrawCommand and DepositCommand constructor. However, we will have the same issue with the database, but in this case we cannot use `@SingleIn(AppScope::class)`, since we only want for the user session.
We must create our `Scope`. Like Dagger and KI, Metro supports scopes to limit instances of types on the dependency graph. A scope is any annotation annotated with `@Scope`
```kotlin
@Scope
annotation class Session
```
We add the annotation to the WithdrawLimiter
```kotlin
@SingleIn(Session::class)
class WithdrawLimiter
```
And we also have to add it to the UserCommandsRouter extension graph.

Now we are able to have an initial maximum withdrawal, and if we do a deposit in the same session, we are able to withdraw more.

Let's start with some refactoring to make the code more readable and maintainable (metro style).
