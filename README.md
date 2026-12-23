# FieldSync Mobile
 
An offline-first Android client for [FieldSync](https://github.com/smarquez-jpg/FieldSync) — a multi-tenant backend for a mobile field-data app. Field users log customer visits on their phones, often offline, and the app syncs reliably when they reconnect.
 
**Backend:** https://github.com/smarquez-jpg/FieldSync (Kotlin/Spring Boot, live on Fly.io)
 
## What it does
 
- **Auth** — logs in against the backend, stores the JWT in DataStore, and attaches it to every request via an OkHttp interceptor.
- **Offline-first visits** — the UI reads from a local Room database as the single source of truth, so the list is instant and fully usable with no network. The network only *fills* the local store.
- **Sync engine client** — queued local changes are pushed to the backend's batch `/api/sync` endpoint using client-generated IDs and a `baseVersion`, so:
  - creates are **idempotent** — a replayed sync never duplicates a record;
  - edits are checked for **conflicts** by version — a stale edit is surfaced (not silently overwritten);
  - each change comes back as `applied` / `conflict` / `rejected`, handled per-item so one bad change doesn't sink the batch.
- **Status at a glance** — rows show `v{n}` when synced, `● pending` when they have unsynced local changes, and `⚠ conflict` when the server rejected the base version.
 
## Tech & architecture
 
| Layer | Choice |
|---|---|
| Language / UI | Kotlin, Jetpack Compose (Material 3) |
| Architecture | MVVM, unidirectional state via `StateFlow` |
| DI | Hilt |
| Networking | Retrofit + OkHttp, kotlinx.serialization |
| Local storage | Room (single source of truth) + DataStore (token) |
| Async | Coroutines + Flow |
| Navigation | Navigation Compose |
 
The data flow is offline-first: **UI ← Room ← network**. The repository exposes a Room `Flow` to the ViewModel; `refresh()` writes server data *into* Room; `sync()` pushes dirty rows to `/api/sync` and applies the results back to Room. The UI never waits on the network to read.
 
## Running it
 
Requires Android Studio and an emulator (or device).
 
1. Open the project in Android Studio and let Gradle sync.
2. Point it at a backend in `NetworkModule.kt` → `BASE_URL`:
   - **Live:** `https://fieldsync-falling-resonance-7694.fly.dev/`
   - **Local backend:** `http://10.0.2.2:8080/` (the emulator's alias for your host's `localhost`; requires the included cleartext network-security config).
3. Run on the emulator and log in with a FieldSync account.
 
## Status
 
Built milestone by milestone: project scaffold → networking/auth → login → remote list+create → Room offline cache → offline-first sync with conflict handling. The companion backend implements the auth, multi-tenancy, sync engine, and audit log this client talks to.
 
