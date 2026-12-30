# Phase 15.2: Known Issues & Limitations Report

## 1. Summary of Known Limitations

1. **Local Room Queries**: Queries run locally on `smartresto_database.db` with `allowMainThreadQueries()` to maintain instantaneous POS response times. In future multi-device phases (Phase 15.3), async Kotlin Coroutines or Executor threads can be introduced for network sync tasks.
2. **Offline Local Focus**: Room database operates 100% locally on device. Multi-device LAN Gateway broadcasting (Phase 15.3) and Spring Boot Cloud delta synchronization (Phase 15.4) will build directly upon this Room schema foundation.
