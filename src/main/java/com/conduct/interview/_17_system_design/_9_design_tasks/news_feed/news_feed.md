# Design a news feed

### 1. Requirements
- a user posts, followers see the post in their feed
- 10 million users per day, many more reads than writes
- the feed opens fast, and a post may appear a few seconds later (eventual consistency is OK)

### 2. API and data
```
POST /posts               {text}
GET  /feed?cursor=...     -> next 20 posts

posts:   id | user_id | text | created_at
follows: follower_id | followee_id
feed:    user_id -> list of post IDs (in Redis)
```

### 3. Main question: when to build the feed?
| | On write (push) | On read (pull) |
|---|---|---|
| How | a new post is added to the feed of every follower | on opening, collect posts of everyone the user follows |
| Reading | very fast | slow |
| Writing | slow if there are many followers | fast |
| Problem | a star with 50M followers = 50M writes | heavy work on every open |

**Answer: both.** Push for regular users, pull for stars. When the feed is opened, the two are merged.

### 4. Design
```
Post -> Posts service -> DB
              +-> queue -> Feed workers -> Redis (feeds of followers)

Open feed -> Feed service -> Redis + posts of the stars
```

### 5. Details
- Feeds hold only post **IDs**, and only the latest few hundred. The posts come from a cache.
- Images and video: S3 + CDN.
- **Cursor, not offset:** "20 posts older than post 123". With an offset, new posts shift the page and you see duplicates.
