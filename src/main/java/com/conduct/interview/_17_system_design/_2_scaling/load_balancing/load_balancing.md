# Load balancing

You run several copies of a service. A load balancer stands in front of them and decides which copy
gets each request. It also checks `/health` on every copy regularly and stops sending requests to a
dead one.

```
Users -> Load balancer -> server A
                       -> server B
                       -> server C
```

### How it chooses a server
| Algorithm | How it works | Use when |
|---|---|---|
| Round robin | in turn: A, B, C, A... | all requests take about the same time |
| Least connections | the server with the fewest active requests | some requests are much slower than others |
| IP hash | the same user always goes to the same server | the server keeps data that can't be moved out, e.g. WebSocket connections in a chat |

### Layer 4 vs Layer 7: how much of the request it reads
Think of a mail sorter:
- **Layer 4** reads only the address on the envelope (IP and port). It can only choose a server. Fast.
- **Layer 7** opens the envelope and reads the HTTP request (URL, headers, cookies). It can choose the
  right **service** by the URL. A bit slower.

```
Layer 7:  /orders/1  -> Orders service
          /users/5   -> Users service
Layer 4:  everything on port 443 -> any server, without looking inside
```

| | Layer 4 | Layer 7 |
|---|---|---|
| Reads | IP and port | URL, headers, cookies |
| Can route by URL | no | yes |
| Examples | AWS NLB | AWS ALB, Nginx |

**Why it matters:** in microservices, one layer 7 load balancer can send each URL to the right service.
**Usual choice:** layer 7 for web apps. Layer 4 for maximum speed, or for traffic that isn't HTTP,
like database connections.

(Layer 4 and layer 7 are levels of the network model: 4 = TCP connections, 7 = the app's protocol, like HTTP.)

### Don't forget
The load balancer itself can fail, so in production there are at least two. Cloud load balancers
handle this for you.

Examples: `RoundRobinDemo`, `LeastConnectionsDemo`
