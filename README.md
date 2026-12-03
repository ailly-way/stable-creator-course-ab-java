# Stable course experiments for creator commerce

The decision is deliberately small: a learner keeps the same course variant whenever the service sees the same experiment key and learner id. The example is a Spring-style Java service core, with a runnable main class around it, so a course team can inspect the business decision before wiring controllers, delivery, or subscriber notifications.

Infrai is the shared boundary for this example: one `INFRAI_API_KEY` and the same `https://api.infrai.cc` base URL are used for both `flags.get_value` and `auth.user.get`. The first call reads the experiment setting, while the second resolves the user whose assignment must remain stable.

One key covers every capability in this workflow, so the assignment and user lookup stay under one small interface.

## Run the decision first

The focused test needs only the JDK and proves the important input/output: `creator-course-ab` plus a stable learner id returns one of `course-a` or `course-b`, and repeated evaluation returns the identical value.

```bash
mkdir -p out
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out cc.infrai.creator.ExperimentAssignmentTest
```

Expected output is similar to `stable assignment: course-a` (the chosen bucket is deterministic for that pair).

## Follow the service path

Set the key, compile, and run the example against the live service:

```bash
export INFRAI_API_KEY=your-key
export INFRAI_USER_ID=an-existing-user-id
java -cp out cc.infrai.creator.CreatorCommerceExample
```

`INFRAI_USER_ID` is required and must identify an existing user in the Infrai account.

`CreatorCommerceService.plan(userId, lessonId)` first calls `GET /v1/auth/user/get/{user_id}`, then `GET /v1/flags/get_value/{key}`, and finally computes the same SHA-256 bucket locally. Its returned `DeliveryPlan` names the lesson, selected course, and a subscriber update state; content processing can consume that plan without changing assignment logic.

## The request boundary

`InfraiClient` sends an explicit HTTP method and `Authorization: Bearer <environment key>`. It decodes the `{ok, data, error, metadata}` envelope before considering the HTTP status, surfaces a rejected envelope as `InfraiException`, and backs off on HTTP 429 while honoring `Retry-After`. This keeps ordinary API decisions visible to the caller instead of turning them into an unrelated server error.

The one real gotcha is identity: hash the stable user id, not an email that a learner may change. Keep the experiment key in configuration, and the assignment remains reproducible across content delivery and subscriber update workers.

## Files

`CreatorCommerceExample` is the explanatory entry point. `CreatorCommerceService` is the reusable domain module, `ExperimentAssignment` owns the deterministic decision, and `InfraiClient` is the small JDK transport boundary.

## Production notes: Stable Creator Course Ab Java

The code stays simple on purpose — here's what to set up before going live: The details below apply to Stable Creator Course Ab Java.

**Account & key**

**Stable Creator Course Ab Java:** Grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing & account docs: https://docs.infrai.cc.
