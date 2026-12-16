# Load balancing

A load balancer shares requests between servers and **stops sending them to dead ones** (it checks
`/health` regularly).

| Algorithm | How it works | When |
|---|---|---|
| Round robin | in turn: A, B, C, A... | requests cost about the same |
| Least connections | the least busy server | some requests are much slower |
| IP hash | the same client -> the same server | the server keeps some state (better to avoid) |

- **Layer 4** (TCP) - sees only IP and port. Faster.
- **Layer 7** (HTTP) - sees the URL and headers, so it can send `/orders` and `/users` to different services.

The load balancer can also fail, so in production there are at least two (cloud ones handle this for you).

Examples: `RoundRobinDemo`, `LeastConnectionsDemo`
