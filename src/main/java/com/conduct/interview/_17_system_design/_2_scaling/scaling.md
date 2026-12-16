# Scaling

| | Vertical (scale up) | Horizontal (scale out) |
|---|---|---|
| How | a bigger server | more servers |
| Plus | simple, no code changes | no hard limit, one server can die |
| Minus | has a limit, single point of failure | needs a load balancer and stateless services |

Horizontal scaling needs two things:
- `stateless_services` - any server can handle any request
- `load_balancing` - something shares the requests between the servers

Services are easy to scale this way. The **database** is the hard part, see `_4_database`.

**Interview answer:** "I start with one server, since it's simple. When it's not enough, or it must not
be a single point of failure, I make the service stateless and run several copies behind a load balancer."
