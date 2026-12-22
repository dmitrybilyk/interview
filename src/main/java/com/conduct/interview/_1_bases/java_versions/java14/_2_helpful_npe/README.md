# Helpful NullPointerExceptions

Before: `NullPointerException` at line 42, and line 42 is `a.getB().getC().getName()`. Which one was null?

Now the message says exactly:
```
Cannot invoke "Address.getCity()" because the return value of "User.getAddress()" is null
```
It's on by default since Java 15 (in 14 it needed `-XX:+ShowCodeDetailsInExceptionMessages`).

Demo: `HelpfulNpeDemo`
