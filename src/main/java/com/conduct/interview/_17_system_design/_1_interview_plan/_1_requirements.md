# Requirements (step 1 of the plan)

Ask what the system must do **before** you design anything. The answers give you the numbers for step 2.

| Ask about | Example for a URL shortener |
|---|---|
| What must it do? | Only shorten and redirect, or also count clicks? |
| How many users? | How many new links per day? How often is each one opened? |
| What matters most? | Must redirects be very fast? Is it OK to see data a few seconds old? |
| What can we skip? | Do we need user accounts? |

If the interviewer says "you decide", choose a number and say it out loud: "Let's assume 10 million links per day."

### Two types of requirements
- **Functional** - what the system does: shorten a link, redirect
- **Non-functional** - how well it does it: speed, number of users, availability, fresh data

### Result: a short list
- shorten a URL, redirect to the long one
- 10 million new links per day, 100 reads per write
- redirects are fast, links are never lost
- out of scope: accounts, click statistics

Next: `estimation.md`
