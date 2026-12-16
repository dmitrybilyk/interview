# Stateless services

A stateless service keeps **no user data in its own memory** between requests. Sessions, carts and
files live outside: in Redis, a DB or S3.

**Why:** any server can handle any request, so you can add, restart or lose servers safely.

```
Stateful:   user -> A (session here)    next request -> B -> "who are you?"
Stateless:  user -> A or B -> Redis (session here)
```

**Trade-off:** one more network call to get the state, and the shared store must be reliable too.

**Alternative for login:** a JWT. The user data is inside the token, so no session store is needed, but a
token is hard to cancel before it expires.

Example: `StatefulVsStatelessDemo`
