# 3. The app reads prices from a local database

Status: accepted, January 2027

## Context

People check fuel prices in the street, often with poor coverage, and the official service fails now
and then. An old price is still useful if the app says how old it is. A blank screen is not.

## Decision

- The screen only observes the database (Room, on every platform). The network only writes to it.
- A refresh replaces the whole province in one transaction, together with the time of the
  consultation. Prices are never shown with the time of another consultation, and a refresh that
  fails halfway leaves the previous prices untouched.
- The app asks again when it comes to the foreground and the prices are more than 30 minutes old, or
  when the user asks for it.
- The screen says the day as well as the time: today, yesterday or the date.
- This database is a disposable copy. A schema change drops it and the prices are downloaded again,
  so there are no migrations to maintain. What the user creates (their car, their usual station) will
  live in a separate store that is never dropped.
- Database tests use a real SQLite file on the JVM. That is the only reason for the `jvm()` target.
  A test on an emulator checks that the app opens with saved prices, because Android loads its own
  build of SQLite.

## Alternatives

- **Keeping the JSON answer in a file:** less code, but every read parses the whole province and
  there are no partial queries when the app covers all of Spain.
- **SQLDelight:** mature and a good fit. Room is the option most Android teams already use.
- **Prices in their own table, one row per fuel:** more flexible, but they are always read and
  written together, and it would mean several rows per station for no benefit.

## Consequences

- The app includes its own SQLite, which adds some weight and gives the same version on every phone.
- Adding a fuel means a new column and a new database version.
