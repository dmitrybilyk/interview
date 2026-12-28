# Testing Spring Applications

Three levels, ordered fastest/most-isolated to slowest/most-realistic -
default to the fastest one that can actually catch the bug you care about:

1. **Plain unit test, no Spring at all**: `new OrderService(mockRepository)`
   with a Mockito mock, then assert on `OrderService`'s own logic. No
   context, no reflection, runs in milliseconds. This should be the vast
   majority of your tests - a class's own logic rarely needs a container
   to verify.
2. **A hand-picked slice of context**: `@ExtendWith(SpringExtension.class)`
   + `@ContextConfiguration(locations = "classpath:...xml")` (or
   `classes = {...}` for JavaConfig) loads *only* the beans you list -
   real DI wiring, real XML parsing, but none of Spring Boot's
   autoconfiguration, no embedded server, no real database unless you
   wire one yourself (as in [_5_transactions](../_5_transactions)'s H2
   setup). Good for "does my wiring/config actually work," without
   paying for the whole app.
3. **`@SpringBootTest`**: boots the *entire* application context,
   exactly like `SpringApplication.run` would - all autoconfiguration,
   all your `@Component`s, optionally a real embedded server
   (`webEnvironment = RANDOM_PORT`). Slowest, most realistic - reserve it
   for a handful of true end-to-end checks, not routine unit testing.

## Run it

`SliceContextTest` (under `src/test/.../_15_testing_spring_apps/`) uses
level 2: `testing-context.xml` wires a real `OrderService` against an
`InMemoryOrderRepository` bean - no mocks, but also no full Boot
context. `PlainUnitTestExample` next to it uses level 1: no Spring
import anywhere except the class under test itself.

## Interview questions

**Test pyramid:** many unit tests, fewer integration tests, very few end-to-end tests.
The higher the level, the slower and more fragile the test.

### Mock vs spy vs stub

| | What it is | Not configured method |
|---|---|---|
| Mock | Fully fake object | Returns `null` / `0` / `false` / empty collection |
| Spy | Wrapper around a **real** object | Calls the real code |
| Stub | A fake that only returns prepared answers | - |

With a spy use `doReturn(x).when(spy).method()`: `when(spy.method())` would call the real method.
A need for many spies usually means the class does too much.

### Annotations

| Annotation | Spring context | Use |
|---|---|---|
| `@Mock` + `@InjectMocks` with `@ExtendWith(MockitoExtension.class)` | no | Unit test |
| `@MockBean` | yes | Replaces a bean in the context. Deprecated since Boot 3.4 in favour of `@MockitoBean` |
| `@WebMvcTest(UserController.class)` | web layer only | Controller: mapping, validation, JSON, status codes. Services must be mocked |
| `@DataJpaTest` | JPA only | Repositories and queries. Rolls back after each test |
| `@SpringBootTest` | everything | Full integration test |

### Unit test example

```java
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock OrderRepository repository;
    @InjectMocks OrderService service;

    @Test
    void throwsWhenOrderDoesNotExist() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> service.cancel(1L));

        verify(repository, never()).save(any());
    }
}
```

If one argument uses a matcher (`any()`), all of them must: `verify(repo).save(eq(1L), any())`.
`ArgumentCaptor` lets you check what exactly was passed to a mock.

### Controller test example

```java
@WebMvcTest(UserController.class)
class UserControllerTest {
    @Autowired MockMvc mvc;
    @MockBean UserService service;

    @Test
    void returns404() throws Exception {
        when(service.find(1L)).thenThrow(new UserNotFoundException());
        mvc.perform(get("/users/1")).andExpect(status().isNotFound());
    }
}
```

This works if `UserNotFoundException` is mapped to 404 (`@ResponseStatus` or `@RestControllerAdvice`).

### Frequent questions

- **Testcontainers or H2?** Testcontainers starts the real PostgreSQL/Kafka in Docker, so the
  SQL dialect, indexes and migrations are the same as in production. H2 is faster to start but can
  hide bugs. In Boot 3.1+ `@ServiceConnection` sets the connection properties.
- **`@DataJpaTest` replaces your DB** with an embedded one by default. For Testcontainers add
  `@AutoConfigureTestDatabase(replace = NONE)`.
- **Why are Spring tests slow?** The context is cached between tests, but every different set of
  mocked beans or properties creates a new context. Keep the configuration the same.
- **`@Transactional` on a test** rolls back at the end. It can hide lazy loading problems, and with
  a real server (`RANDOM_PORT`) the request runs in another thread, so its changes are not rolled back.
- **What to test?** Behaviour and edge cases, not getters or private methods. Coverage shows what is
  untested, but does not prove that the tests are good.
- **How to test time?** Inject `Clock` and use `Clock.fixed(...)`. For async code use Awaitility, not `Thread.sleep`.
