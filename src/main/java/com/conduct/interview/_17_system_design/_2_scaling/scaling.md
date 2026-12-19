# Scaling

| | Vertical (scale up) | Horizontal (scale out) |
|---|---|---|
| How | a bigger server | more servers |
| Plus | simple, no code changes | need more power? add another server. One server dies? the others keep working |
| Minus | even the biggest server has a limit. It dies? everything stops | needs a load balancer and stateless services |

Horizontal scaling needs two things:
- `stateless_services` - any server can handle any request
- `load_balancing` - something shares the requests between the servers

Services are easy to scale this way. The **database** is the hard part, see `_4_database`.

**Interview answer:** "I start with one server, since it's simple. I add more servers in two cases:
one server can't handle the traffic, or the service must keep working when a server dies. Then I make
the service stateless and run several copies behind a load balancer."

**Example:** an online shop on one server. The server crashes on Black Friday, and nobody can buy
anything until it's restarted. With 3 servers, one crashes and the other 2 keep selling.
