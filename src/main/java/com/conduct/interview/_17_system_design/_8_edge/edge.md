# API Gateway and CDN

```
User -> CDN (images, JS)
     -> API Gateway -> Users service
                    -> Orders service
```

### API Gateway
One entry point for all services. It handles what every service needs: authentication, rate limiting, routing,
HTTPS, logging.

- **Plus:** services contain only business logic, and clients know one address
- **Minus:** one more network step, and it must not be a single point of failure
- Examples: Spring Cloud Gateway, Kong, AWS API Gateway

| | Load balancer | API gateway |
|---|---|---|
| Question | which **copy** of a service? | which **service**, and is the client allowed? |

### CDN (Content Delivery Network)
Servers around the world that keep copies of your files. A user in Tokyo gets an image from Tokyo, not from Frankfurt.

- **Good for:** images, video, JS, CSS - everything that is the same for all users
- **Updating files:** put a version in the name (`app.v2.js`), so the old copy is simply not used
- Examples: Cloudflare, CloudFront
