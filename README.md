# metro-atm


## Setup

To explain how to use Metro, we will build a command line ATM application. It will track the balance of accounts and accept commands on the command line:
```agsl
> deposit 20
> withdraw 10
```

First, we’ll create a Command interface for each of the possible textual commands that the ATM can handle.
And we’ll create a CommandRouter that can collect multiple Commands and route input strings to them based on the first word in the input. To start, we’ll give it an empty map of commands.
