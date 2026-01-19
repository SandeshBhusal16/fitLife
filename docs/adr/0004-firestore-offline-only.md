# ADR 0004: Firestore Offline Persistence Only (No Room)

**Date:** 2025-12-21
**Status:** Accepted

## Context

FitLife requires offline functionality so users can:
- View their workout routines without internet
- Mark exercises as complete offline
- Make changes that sync when connectivity returns

We need to decide on the offline persistence strategy:
1. Use Firestore's built-in offline persistence
2. Use Room database with manual Firebase sync
3. Hybrid approach (Room as source of truth + Firestore sync)

## Decision

We will use **Firestore's native offline persistence exclusively** without implementing Room database.

### Configuration

```kotlin
val firestore = FirebaseFirestore.getInstance().apply {
    firestoreSettings = FirebaseFirestoreSettings.Builder()
        .setPersistenceEnabled(true)  // Enable offline support
        .build()
}
```

### How It Works

- Firestore automatically caches all documents retrieved via listeners
- Writes are cached locally and synced when online
- Real-time listeners continue to work offline from cache
- No additional code needed for offline functionality
- Automatic conflict resolution on sync

## Consequences

### Positive

- **Zero Configuration:** Offline support works out-of-the-box
- **Automatic Sync:** No manual sync logic required
- **Conflict Resolution:** Firestore handles concurrent updates
- **Reduced Complexity:** No Room entities, DAOs, or migrations
- **Smaller APK:** No Room dependencies (~1.5 MB saved)
- **Consistent API:** Same repository code for online and offline
- **Real-Time Updates:** Listeners work seamlessly in both states
- **Less Code:** Eliminates entire local database layer

### Negative

- **Limited Control:** Cannot customize sync behavior
- **Cache Size Limits:** Firestore cache is bounded (40 MB default)
- **No Complex Queries Offline:** Limited to cached documents
- **Data Inspection:** Cannot easily inspect cached data (Room Inspector in Android Studio)
- **Single Source:** Firestore must always be accessible (no alternative backend)
- **Migration Difficulty:** If we need Room later, significant refactoring required

### Mitigation Strategies

- Monitor cache size usage in production
- Implement pagination for large lists to reduce cache burden
- Clear old data periodically to stay under cache limits
- Document cache behavior in user guide
- Use Firestore offline metrics to track sync issues

## Alternatives Considered

### 1. Room + Firestore Sync (Offline-First)
- **Pros:** Full control over caching, complex offline queries, data inspection
- **Cons:** Manual sync logic, conflict resolution code, Room migrations, more code
- **Why Not:** Overengineered for FitLife's simple data model; Firestore offline is sufficient

### 2. Firestore Only (No Offline)
- **Pros:** Simplest implementation, smallest code footprint
- **Cons:** App unusable without internet, poor UX
- **Why Not:** Offline functionality is essential for fitness tracking

### 3. Hybrid (Room for Critical Data Only)
- **Pros:** Best offline experience for key features
- **Cons:** Complex sync logic, data duplication, hard to maintain
- **Why Not:** Unnecessary complexity; Firestore offline handles all use cases

## Technical Details

### Offline Behavior

**Reading Data:**
```kotlin
// Real-time listener works offline from cache
firestore.collection("routines")
    .whereEqualTo("createdBy", userId)
    .addSnapshotListener { snapshot, error ->
        // Gets data from cache if offline
    }
```

**Writing Data:**
```kotlin
// Writes are cached and synced when online
firestore.collection("routines")
    .document(routineId)
    .set(routine)  // Succeeds offline, syncs later
```

**Offline Detection:**
```kotlin
// Optional: Listen to network state
snapshot?.metadata?.isFromCache  // true if offline
```

### Cache Configuration

**Default Settings:**
- Cache size: 40 MB
- Persistence enabled by default on Android
- LRU eviction when cache is full

**Custom Settings (if needed):**
```kotlin
FirebaseFirestoreSettings.Builder()
    .setCacheSizeBytes(100 * 1024 * 1024)  // 100 MB
    .setPersistenceEnabled(true)
    .build()
```

## Use Case Coverage

| Feature | Works Offline? | Notes |
|---------|---------------|-------|
| View routines | ✅ Yes | From cache |
| Create routine | ✅ Yes | Syncs when online |
| Edit routine | ✅ Yes | Syncs when online |
| Delete routine | ✅ Yes | Syncs when online |
| View exercises | ✅ Yes | From cache |
| Mark exercise done | ✅ Yes | Syncs when online |
| Generate checklist | ✅ Yes | Uses cached data |
| SMS delegation | ✅ Yes | Uses cached data |
| View images | ⚠️ Partial | Only if previously loaded |

## Risks and Monitoring

### Potential Issues

1. **Cache Overflow:** Users with hundreds of routines may hit cache limit
2. **Image Storage:** Exercise images not cached by Firestore (use Coil's disk cache)
3. **First Launch:** No data available offline on first app install
4. **Sync Conflicts:** Rare, but possible with concurrent edits

### Monitoring Strategy

- Track Firestore offline events in Analytics
- Monitor error rates for sync failures
- Measure time to sync after going online
- User feedback on offline experience

## Future Considerations

If Firestore offline becomes insufficient, we can:
- Implement Room for specific features (not entire app)
- Use WorkManager for background sync operations
- Add custom conflict resolution logic
- Implement selective sync (only recent data)

**Estimated Effort to Migrate to Room:** 3-4 weeks (significant refactoring)

## References

- [Firestore Offline Persistence](https://firebase.google.com/docs/firestore/manage-data/enable-offline)
- [Firestore Cache Behavior](https://firebase.google.com/docs/firestore/manage-data/enable-offline#configure_cache_size)
- [Handling Offline Data](https://firebase.google.com/docs/firestore/manage-data/enable-offline#listen_to_offline_data)
