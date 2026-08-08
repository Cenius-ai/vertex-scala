package services

import com.github.t3hnar.bcrypt._
import models._
import models.Tables._
import models.Tables.profile.api._
import play.api.Logging
import play.api.db.slick.DatabaseConfigProvider
import java.time.LocalDateTime
import javax.inject._
import scala.concurrent.{ExecutionContext, Future, Await}
import scala.concurrent.duration._

@Singleton
class SeedService @Inject()(val dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) extends HasDb with Logging {

  // Eagerly seed on construction
  seed()

  def seed(): Unit = {
    val exists = Await.result(db.run(users.exists.result), 10.seconds)

    if (exists) {
      logger.info("Database already seeded, skipping.")
    } else {
      logger.info("Seeding demo data...")
      Await.result(doSeed(), 30.seconds)
      logger.info("Seeding complete.")
    }
  }

  private def doSeed(): Future[Unit] = {
    val now = LocalDateTime.now()

    // Create users
    val demoHash = "cenius".bcrypt(12)
    val userHash = "password123".bcrypt(12)

    val demoUsers = Seq(
      User(0, "cenius",     "cenius@cenius.ai",          demoHash,  "/assets/images/default-avatar.svg", "Full-stack developer & open source enthusiast. Building Vertex to help the community.", now.minusDays(90)),
      User(0, "sarahdev",   "sarah@example.com",         userHash,  "/assets/images/default-avatar.svg", "Senior backend engineer. Rust, Go, and distributed systems.", now.minusDays(60)),
      User(0, "alexcodes",  "alex@example.com",          userHash,  "/assets/images/default-avatar.svg", "Frontend architect. React, TypeScript, and design systems.", now.minusDays(45)),
      User(0, "mariak",     "maria@example.com",         userHash,  "/assets/images/default-avatar.svg", "DevOps & platform engineer. Kubernetes, Terraform, CI/CD.", now.minusDays(30)),
      User(0, "jordanq",    "jordan@example.com",        userHash,  "/assets/images/default-avatar.svg", "ML engineer turned infrastructure. Python, PyTorch, MLOps.", now.minusDays(15)),
      User(0, "patelm",     "patel@example.com",         userHash,  "/assets/images/default-avatar.svg", "Security researcher. AppSec, CTF enthusiast, bug bounty hunter.", now.minusDays(10)),
      User(0, "linwei",     "lin@example.com",           userHash,  "/assets/images/default-avatar.svg", "Mobile developer. Flutter, Kotlin, Swift. Building for iOS & Android.", now.minusDays(5)),
    )

    val insertedUsers = Await.result(db.run((users returning users.map(_.id)) ++= demoUsers), 5.seconds)
    val userIds = demoUsers.zip(insertedUsers).map { case (u, id) => u.copy(id = id) }.toVector

    // Create questions
    val questionData = Seq(
      ("How do I handle database connection pooling properly in a microservice architecture?",
       """I'm building a system with about 12 microservices, each connecting to its own PostgreSQL database. Currently each service opens connections on startup but I'm seeing connection exhaustion under load.

I've read about HikariCP and PgBouncer but I'm not sure which approach is better for my use case. Here's my current setup:

```yaml
database:
  pool:
    maxSize: 10
    minIdle: 2
    connectionTimeout: 30000
```

What's the recommended pattern for connection pooling across multiple services? Should I use a centralized pool or per-service pools? Any pitfalls I should watch out for?""",
       userIds(0).id, now.minusDays(5), None),

      ("Best practices for TypeScript monorepo with shared packages?",
       """We're migrating our codebase to a monorepo structure using pnpm workspaces. We have about 8 packages and are running into issues with TypeScript path resolution.

Current structure:
```
packages/
  shared-types/
  ui-components/
  api-client/
  web-app/
  admin-panel/
```

The main problem: when we import from `@acme/shared-types` in `web-app`, TypeScript resolves to the source `.ts` files in dev but we want it to use the compiled output. We're using `tsconfig.json` paths right now.

What's the current best practice for this in 2024? Is Turborepo the way to go? Or should we look at Nx?""",
       userIds(0).id, now.minusDays(4), None),

      ("Why does my Kubernetes pod keep getting OOMKilled even though limits look fine?",
       """I have a Node.js application running in Kubernetes that keeps getting OOMKilled. Here's my pod spec:

```yaml
resources:
  requests:
    memory: "256Mi"
    cpu: "250m"
  limits:
    memory: "512Mi"
    cpu: "500m"
```

The application is a simple Express API that processes file uploads (max 50MB per file). I'm using `multer` with `memoryStorage`. Even with the 512Mi limit, median RSS is around 200Mi but I still get OOMKilled on some requests.

I suspect it's the file uploads being buffered entirely in memory, but shouldn't the limit prevent that? Or is there something about Node.js garbage collection that causes spikes above the limit?

Running on GKE 1.28, Node.js 20 LTS.""",
       userIds(0).id, now.minusDays(3), None),

      ("What's the deal with React Server Components vs traditional SSR?",
       """I've been doing SSR with Next.js pages router for years and recently tried the app router with React Server Components. I'm genuinely confused about when components run and what state they have access to.

Specifically:
1. Can a Server Component read cookies/headers?
2. If a Server Component fetches data, does it block the entire page?
3. How do you handle authentication state in Server Components?
4. What happens to Server Components when you navigate client-side?

I've read the docs but the mental model isn't clicking. Coming from a getServerSideProps background where the lifecycle was clear. Would love a practical explanation.""",
       userIds(0).id, now.minusDays(2), None),

      ("Handling time zones in distributed systems — what actually works?",
       """After being burned multiple times by timezone bugs in production, I want to establish a solid pattern. Our system spans 3 regions (US, EU, APAC) and we process financial transactions.

Current approach (which failed):
- Store everything as UTC in PostgreSQL `timestamptz`
- Convert to user's local timezone in the frontend
- Java backend with Joda-Time

The failure: recurring scheduled transfers at "9 AM local time" shifted by an hour during DST transitions because we stored the UTC equivalent of 9 AM at creation time, which became 8 AM or 10 AM after the transition.

What's the correct way to handle "wall clock" times that need to stay anchored to a specific local time regardless of DST?""",
       userIds(5).id, now.minusDays(1), None),

      ("Flutter vs React Native in 2024 for a production app?",
       """Starting a new project — a social networking app for developers. Need to ship on both iOS and Android within 6 months. Team of 3 frontend devs, all with React experience but no mobile dev.

I've been evaluating Flutter and React Native. Here's my analysis so far:

Flutter pros: better performance, consistent UI, hot reload is faster
Flutter cons: Dart learning curve, larger app size, fewer third-party native modules

React Native pros: leverage existing React/TS skills, larger ecosystem, Expo is great
React Native cons: bridge performance issues, native module maintenance, UI inconsistencies

The app needs: camera access, push notifications, real-time chat (WebSocket), and a fairly custom UI. Which would you pick and why? Anyone shipped production apps on both?""",
       userIds(6).id, now.minusDays(0), Some(now.minusDays(0))),

      ("How do you actually test distributed sagas?",
       """We implemented the saga pattern for our order processing workflow using temporal.io. It works great in production but testing is a nightmare.

The saga has 4 steps:
1. Reserve inventory
2. Process payment
3. Schedule shipping
4. Send confirmation email

Each step has a compensating transaction. Testing all the failure scenarios combinatorially is impossible — that's 2^4 = 16 paths just for the happy+sad cases of each step.

How are teams actually testing these in practice? Chaos engineering? property-based testing? Just testing the happy path and monitoring production?

Specifically interested in approaches that work with Temporal or Cadence.""",
       userIds(0).id, now.minusDays(1), None),

      ("Rust async — when should I use tokio::spawn vs just await?",
       """I'm building a web scraper in Rust using reqwest + tokio. I have a pipeline that fetches 100 URLs, parses HTML, and stores results.

Current code:
```rust
async fn process_urls(urls: Vec<String>) -> Vec<Result> {
    let mut results = vec![];
    for url in urls {
        let result = fetch_and_parse(&url).await?;
        results.push(result);
    }
    results
}
```

This is sequential and slow. I tried `tokio::spawn` for each URL but ran into issues with too many concurrent tasks overwhelming the system. What's the right pattern here — `FuturesUnordered`? A semaphore-limited spawn loop? Something with streams?

Would love to hear from people who've built production scrapers in Rust.""",
       userIds(1).id, now.minusDays(0), None),

      ("Database index not being used despite matching query pattern",
       """PostgreSQL 16, table with ~5 million rows:

```sql
CREATE TABLE events (
    id BIGSERIAL PRIMARY KEY,
    org_id UUID NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    payload JSONB
);

CREATE INDEX idx_events_org_type_time 
    ON events (org_id, event_type, created_at DESC);
```

Query:
```sql
SELECT * FROM events 
WHERE org_id = 'abc-123' 
  AND event_type = 'page_view'
ORDER BY created_at DESC 
LIMIT 50;
```

`EXPLAIN ANALYZE` shows a sequential scan. Statistics are up to date (`ANALYZE` ran). The index exists but PostgreSQL chooses not to use it. Why?

I've checked: no type mismatch on org_id, event_type selectivity is ~30%, total rows per org is ~100k. What am I missing?""",
       userIds(2).id, now.minusDays(2), None),

      ("Securing a GraphQL API — beyond the basics",
       """We're exposing a GraphQL API to third-party developers and I want to go beyond the obvious (rate limiting, depth limiting, query cost analysis).

What I've already implemented:
- Query depth limit (max 7)
- Query cost analysis (reject if > 1000 points)
- Rate limiting by API key
- Introspection disabled in production

What I'm worried about:
1. **Alias-based attacks** — `{ a: user(id:1), b: user(id:2), ... }` × 100 to bypass cost analysis
2. **Fragment cycling** — recursive fragments that expand infinitely
3. **Batching attacks** — combining multiple expensive queries in one request
4. **Persisted queries** — are they actually worth the operational complexity?

What's the real-world threat model for a public GraphQL API? What attacks have you actually seen in production?""",
       userIds(5).id, now.minusDays(3), None),
    )

    val insertedQs = Await.result(db.run((Tables.questions returning Tables.questions.map(_.id)) ++= questionData.map(q => Question(0, q._1, q._2, q._3, q._4, q._5))), 5.seconds)
    val questionIds = questionData.zip(insertedQs).map { case ((title, body, authorId, createdAt, updatedAt), id) =>
      Question(id, title, body, authorId, createdAt, updatedAt)
    }.toVector

    // Create answers
    val answerData = Seq(
      (questionIds(0).id, userIds(3).id, """Connection pooling per service is the way to go. A centralized pool creates a single point of failure and becomes a bottleneck.

For PostgreSQL specifically, the pattern I've seen work well at scale:

1. **Per-service HikariCP pool** with `maximumPoolSize = (cpu_cores * 2) + 1` as a starting point
2. **PgBouncer in transaction mode** between your services and Postgres — this multiplexes connections so you don't overwhelm the database
3. **Connection timeout** at 30s is good, but also set `leakDetectionThreshold` to catch leaks

Key gotchas:
- Make sure your pool size × number of services doesn't exceed `max_connections` in PostgreSQL (default 100)
- PgBouncer's transaction mode means you can't use prepared statements or listen/notify
- If you use Flyway/Liquibase migrations, those need a dedicated connection outside PgBouncer

At my company (500+ microservices), we run PgBouncer as a sidecar in each pod. Works beautifully."""),

      (questionIds(0).id, userIds(4).id, """To add to the above — also consider connection **validation**. HikariCP does this automatically but you need to set `connectionTestQuery` for older PostgreSQL versions.

```yaml
hikari:
  connectionTestQuery: "SELECT 1"
  validationTimeout: 5000
```

For the OP's setup with 12 services, even with pool size 10 that's 120 connections. PgBouncer is basically mandatory at that scale unless you bump up `max_connections` (which has memory implications)."""),

      (questionIds(1).id, userIds(0).id, """We went through this exact migration last year. Here's what worked for us:

**Structure:**
```
packages/
  shared-types/       → tsc --declaration (emit .d.ts only)
  ui-components/      → tsup (bundles for consumption)
  api-client/         → tsup
  web-app/            → Next.js, imports compiled packages
```

**Key insight:** Don't use `tsconfig.json` `paths` for inter-package imports in a monorepo. Use the `exports` field in each package's `package.json`:

```json
{
  "name": "@acme/shared-types",
  "exports": {
    ".": {
      "types": "./dist/index.d.ts",
      "default": "./dist/index.js"
    }
  }
}
```

This way TypeScript resolves to the `.d.ts` files and Node resolves to the compiled JS.

For the build orchestration, Turborepo is great. We run `turbo build` which handles dependency order automatically."""),

      (questionIds(1).id, userIds(6).id, """Both Turborepo and Nx are solid choices. One thing to add: if you go with Turborepo, use `internalPackage: true` in your `turbo.json` pipeline config so dependent packages get rebuilt when their dependencies change.

Also, for TypeScript specifically, make sure you have `"composite": true` in each package's `tsconfig.json` and use project references. This makes `tsc --build` incremental and fast across packages."""),

      (questionIds(2).id, userIds(5).id, """The OOMKill is happening because Node.js's memory usage spikes during file uploads above your limit. Here's why:

`multer` with `memoryStorage` buffers the ENTIRE file in memory as a Buffer. A 50MB file uploaded by 3 concurrent users = 150MB just in buffers, plus your app's baseline memory.

But the real killer: **V8's garbage collector doesn't return memory to the OS immediately**. So even after the request completes and the Buffer is GC'd, the RSS stays high. If another upload comes in before the GC triggers a memory release to the OS, you spike above 512Mi.

**Fixes (pick one):**

1. **Use `diskStorage`** instead of `memoryStorage` — streams to disk, minimal memory
2. **Stream the upload directly to your destination** (S3, GCS) using `multer-s3` or similar
3. **Increase your memory limit** (but understand this is a band-aid)

For production, option 1 or 2. Memory buffering file uploads in Node.js is an anti-pattern at any scale beyond a demo."""),

      (questionIds(3).id, userIds(1).id, """Here's the mental model that helped me:

**Server Components** = the "data fetching" layer. They run ONCE on the server (or at build time). They can be `async`, read databases, access files, read cookies/headers. They render to a serialized format (not HTML), which React streams to the client.

**Client Components** = the "interactive" layer. They run in the browser. They can use hooks, event handlers, browser APIs. They CAN'T be async or access server resources directly.

The key insight: **Server Components are the default**. You only add `"use client"` when you need interactivity.

For authentication:
```tsx
// Server Component
import { cookies } from 'next/headers';
export default async function Dashboard() {
  const session = await getSession(cookies().get('token')?.value);
  return <ClientDashboard user={session.user} />;
}
```

The data flows ONE way: Server → Client via props. This is the opposite of the old `getServerSideProps` → page component pattern."""),

      (questionIds(4).id, userIds(0).id, """For wall-clock times that must stay anchored, you need a different approach. Store TWO things:

1. The **intended local time** as a string: `"09:00"`
2. The **IANA timezone**: `"America/New_York"`
3. The **recurrence rule**: `"every weekday"`

At runtime, compute the actual instant by resolving the wall clock time in the given timezone for the specific date. This handles DST correctly because `2024-03-11 09:00 America/New_York` and `2024-11-04 09:00 America/New_York` resolve to different UTC instants.

Never store "9 AM local as UTC" — because UTC 9 AM in January might be 4 AM local, and the "9 AM" semantic is lost.

For your financial transactions, I'd also recommend storing the **transaction timestamp** as `timestamptz` (absolute point in time) separately from the **scheduled local time**."""),

      (questionIds(5).id, userIds(3).id, """Shipped production apps on both. For your specific case (3 React devs, 6 months, social app) I'd go **React Native with Expo**.

**Why:**
- Your team already knows React/TS — Dart will slow you down for the first 2 months
- Expo SDK 50+ has first-class camera, push notifications, and the new Expo Modules API means most native modules "just work"
- The new architecture (Fabric renderer + TurboModules) largely eliminates the bridge performance argument
- Social apps are UI-heavy — you'll benefit more from shared web/mobile component patterns than from Flutter's rendering performance

**Caveat:** If your custom UI involves complex animations (Lottie, shared element transitions), React Native Reanimated 3 is excellent now. But Flutter still has an edge for pixel-perfect custom UI.

6 months is tight for either. Focus on shipping MVP features, not polish."""),

      (questionIds(7).id, userIds(4).id, """For concurrent HTTP in Rust, use `FuturesUnordered` with a semaphore. Here's the pattern:

```rust
use tokio::sync::Semaphore;
use futures::stream::{FuturesUnordered, StreamExt};
use std::sync::Arc;

async fn process_urls(urls: Vec<String>, concurrency: usize) -> Vec<Result> {
    let semaphore = Arc::new(Semaphore::new(concurrency));
    let mut tasks = FuturesUnordered::new();

    for url in urls {
        let permit = semaphore.clone().acquire_owned().await.unwrap();
        tasks.push(tokio::spawn(async move {
            let result = fetch_and_parse(&url).await;
            drop(permit); // release the slot
            result
        }));
    }

    let mut results = vec![];
    while let Some(result) = tasks.next().await {
        results.push(result.unwrap());
    }
    results
}
```

`FuturesUnordered` polls all futures concurrently but the semaphore limits how many are actively fetching. `buffer_unordered` from the futures crate is a lighter alternative but doesn't let you control the spawn per-task.

For a scraper hitting 100 URLs, I'd start with concurrency=10 and tune from there based on the target server's behavior."""),

      (questionIds(8).id, userIds(5).id, """This is a classic statistics + composite index issue. My bet: the `event_type` column has uneven distribution and PostgreSQL's planner estimates are off.

Check with:
```sql
SELECT event_type, count(*) FROM events 
WHERE org_id = 'abc-123' 
GROUP BY event_type 
ORDER BY count(*) DESC;
```

If `page_view` is >30% of rows for that org, PostgreSQL might decide a sequential scan is faster than an index scan + heap lookup. The planner doesn't know you only need 50 rows from the end.

**Fix — partial index:**
```sql
CREATE INDEX idx_events_page_view 
    ON events (org_id, created_at DESC) 
    WHERE event_type = 'page_view';
```

This is smaller, faster, and the planner is more likely to use it. For the generic case, keep the composite index but add a partial one for your hot path."""),
    )

    Await.result(db.run(Tables.answers ++= answerData.map { case (qid, uid, body) => Answer(0, body, qid, uid, java.time.LocalDateTime.now(), None) }), 5.seconds)

    // Get inserted answer ids
    val allAnswers = Await.result(db.run(answers.sortBy(_.id).result), 5.seconds)
    val answerIds = allAnswers.toVector

    // Create votes
    val voteData = Seq(
      // Question votes
      (userIds(0).id, "question", questionIds(0).id, 1),
      (userIds(1).id, "question", questionIds(0).id, 1),
      (userIds(2).id, "question", questionIds(0).id, 1),
      (userIds(3).id, "question", questionIds(1).id, 1),
      (userIds(4).id, "question", questionIds(1).id, 1),
      (userIds(0).id, "question", questionIds(1).id, 1),
      (userIds(1).id, "question", questionIds(2).id, 1),
      (userIds(2).id, "question", questionIds(2).id, 1),
      (userIds(5).id, "question", questionIds(3).id, 1),
      (userIds(6).id, "question", questionIds(3).id, 1),
      (userIds(0).id, "question", questionIds(4).id, 1),
      (userIds(3).id, "question", questionIds(5).id, 1),
      (userIds(4).id, "question", questionIds(6).id, 1),
      (userIds(0).id, "question", questionIds(6).id, 1),
      (userIds(1).id, "question", questionIds(7).id, 1),
      (userIds(2).id, "question", questionIds(8).id, 1),
      (userIds(5).id, "question", questionIds(9).id, 1),
      // Answer votes
      (userIds(0).id, "answer", answerIds(0).id, 1),
      (userIds(1).id, "answer", answerIds(0).id, 1),
      (userIds(2).id, "answer", answerIds(1).id, 1),
      (userIds(5).id, "answer", answerIds(2).id, 1),
      (userIds(6).id, "answer", answerIds(2).id, 1),
      (userIds(0).id, "answer", answerIds(3).id, 1),
      (userIds(3).id, "answer", answerIds(4).id, 1),
      (userIds(0).id, "answer", answerIds(5).id, 1),
      (userIds(1).id, "answer", answerIds(5).id, 1),
      (userIds(4).id, "answer", answerIds(6).id, 1),
      (userIds(0).id, "answer", answerIds(6).id, 1),
      (userIds(2).id, "answer", answerIds(7).id, 1),
      (userIds(3).id, "answer", answerIds(7).id, 1),
      (userIds(5).id, "answer", answerIds(8).id, 1),
      (userIds(1).id, "answer", answerIds(9).id, 1),
    )
    Await.result(db.run(votes ++= voteData.map { case (uid, vt, vid, v) => Vote(0, uid, vt, vid, v, now) }), 5.seconds)

    // Create comments
    val commentData = Seq(
      (questionIds(0).id, "question", userIds(5).id, "Great question! I was dealing with this exact issue last week. The PgBouncer sidecar approach worked well for us."),
      (questionIds(0).id, "question", userIds(6).id, "Also consider using connection string `?ApplicationName=my-service` so you can identify connections in `pg_stat_activity` per service."),
      (answerIds(0).id, "answer", userIds(6).id, "The PgBouncer sidecar pattern is underrated. We run it as a DaemonSet with each pod talking to localhost."),
      (questionIds(1).id, "question", userIds(5).id, "Have you looked at `tsup` for building? It handles both CJS and ESM outputs and is much faster than tsc for libraries."),
      (answerIds(2).id, "answer", userIds(1).id, "The `exports` field approach is the way. Just make sure your consumer's `moduleResolution` is set to `bundler` or `node16`."),
      (questionIds(3).id, "question", userIds(0).id, "The key mental shift: think of Server Components as the 'loader' and Client Components as the 'view'. Data flows down, events bubble up via Server Actions."),
      (answerIds(5).id, "answer", userIds(3).id, "One more thing: Server Components can also do streaming with `<Suspense>`. So the page can render progressively as data arrives."),
      (questionIds(6).id, "question", userIds(1).id, "We use property-based testing with `fast-check` for our sagas. It generates random sequences of failures and verifies the final state is consistent. Took a week to set up but caught 3 edge cases we missed."),
      (answerIds(6).id, "answer", userIds(2).id, "For the financial use case, I'd recommend looking at the `moment-timezone` or `luxon` libraries. They handle IANA timezone resolution correctly."),
      (questionIds(9).id, "question", userIds(0).id, "Persisted queries are 100% worth it for public APIs. They eliminate a whole class of attacks because the attacker can only execute queries you've explicitly registered. Use `@graphql-tools/persisted-queries` with Apollo."),
      (answerIds(9).id, "answer", userIds(6).id, "We use Relay's persisted queries in production. The operational complexity is real but manageable. Just version your query IDs."),
    )
    Await.result(db.run(comments ++= commentData.map { case (eid, etype, uid, body) => Comment(0, body, uid, etype, eid, now) }), 5.seconds)

    Future.successful(())
  }
}
