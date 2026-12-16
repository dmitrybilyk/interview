# System Design

System design = choosing parts (cache, DB, queue...) and **explaining the trade-off** of each choice.

```
Client -> CDN / API Gateway -> Load balancer -> Services -> Cache -> DB (primary + replicas)
                                                    |
                                                    +-> Queue -> Workers
```

| Folder | Question it answers |
|---|---|
| `_1_interview_plan` | I'm asked to "design X": what do I do in the 45 minutes? |
| `_2_scaling` | How do I handle more users? |
| `_3_caching` | How do I make reads fast? |
| `_4_database` | What if one DB is not enough? |
| `_5_consistency` | Can users see old data? |
| `_6_async` | What can be done later, without making the user wait? |
| `_7_reliability` | What if something fails or is called twice? |
| `_8_edge` | What stands between the user and my services? |
| `_9_design_tasks` | How does it all work together? |

### Main rules
- Start simple and add a part only when you can name the problem it solves.
- For every choice say what you **get** and what you **pay**.
- Any network call can fail, and any server can die.
- Short on time? Learn `_3_caching`, `_4_database`, `_7_reliability` and `url_shortener` first.
