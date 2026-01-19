# ADR 0002: Firebase as Backend Platform

**Date:** 2025-12-21
**Status:** Accepted

## Context

FitLife requires a backend solution for:
- User authentication and authorization
- Real-time data storage and synchronization
- File storage for exercise images
- Crash reporting and analytics
- Offline data persistence

We need a solution that enables rapid development, scales automatically, and minimizes backend infrastructure management.

## Decision

We will use **Firebase as our exclusive backend platform** with the following services:

### Firebase Services

**1. Firebase Authentication**
- Email/password authentication
- Session management
- User state persistence

**2. Cloud Firestore**
- NoSQL document database
- Real-time data synchronization
- Offline persistence (built-in)
- Hierarchical data structure:
  - `users/{uid}` - User profiles
  - `routines/{routineId}` - Workout routines
  - `routines/{routineId}/exercises/{exerciseId}` - Exercises (subcollection)

**3. Firebase Storage**
- Exercise image uploads
- Structured folder organization
- Download URL generation

**4. Firebase Crashlytics**
- Real-time crash reporting
- Error analytics
- Release build monitoring

**5. Firebase Analytics (Optional)**
- User engagement metrics
- Feature usage tracking
- Performance monitoring

### Why Firebase Only (No REST API)

- FitLife's data model (users, routines, exercises) maps naturally to Firestore's document structure
- Real-time listeners provide automatic UI updates without polling
- Security rules enforce authorization at the database level
- Offline persistence works out-of-the-box
- No need to build, deploy, or maintain custom backend servers
- Automatic scaling for user growth
- Built-in Firebase SDKs for Android integrate seamlessly

## Consequences

### Positive

- **Rapid Development:** No backend code to write, deploy, or maintain
- **Real-Time Sync:** UI automatically updates when data changes
- **Offline Support:** Firestore caches data locally and syncs when online
- **Security:** Declarative security rules enforce authorization
- **Scalability:** Automatic scaling to millions of users
- **Cost Effective:** Free tier covers development and small user base
- **Integrated Services:** Auth, database, storage, analytics in one ecosystem
- **Reduced Complexity:** No REST API layer, no server maintenance

### Negative

- **Vendor Lock-In:** Tied to Google Cloud Platform and Firebase pricing
- **Query Limitations:** Firestore has constraints on complex queries
- **Cost Uncertainty:** Pricing scales with reads/writes (can become expensive at scale)
- **Limited Backend Logic:** No server-side business logic (must be client-side)
- **Migration Difficulty:** Moving away from Firebase requires significant refactoring

### Mitigation Strategies

- Abstract Firebase behind repository interfaces for potential migration
- Monitor Firestore usage and optimize queries to reduce costs
- Implement proper indexing to improve query performance
- Use security rules to prevent abuse and excessive reads/writes
- Consider Cloud Functions for future server-side logic if needed

## Alternatives Considered

### 1. REST API + PostgreSQL
- **Pros:** Full control, complex queries, no vendor lock-in
- **Cons:** Must build and maintain backend, no built-in offline support, higher development time
- **Why Not:** Overhead doesn't justify benefits for FitLife's requirements

### 2. GraphQL + Hasura
- **Pros:** Flexible querying, automatic API generation
- **Cons:** Additional infrastructure, learning curve, still needs database
- **Why Not:** Overengineered for FitLife's simple data model

### 3. Supabase
- **Pros:** Open-source Firebase alternative, PostgreSQL backend
- **Cons:** Smaller ecosystem, less mature, fewer Android resources
- **Why Not:** Firebase has better Android SDK support and documentation

### 4. AWS Amplify
- **Pros:** AWS ecosystem, GraphQL support
- **Cons:** More complex setup, less Android-focused than Firebase
- **Why Not:** Steeper learning curve, Firebase simpler for Android apps

## Technical Details

### Firestore Data Structure

```
/users/{uid}
  - email: string
  - displayName: string
  - createdAt: timestamp

/routines/{routineId}
  - name: string
  - description: string
  - createdBy: string (uid)
  - createdAt: timestamp
  - updatedAt: timestamp

  /exercises/{exerciseId} [subcollection]
    - name: string
    - instructions: string
    - equipment: array<string>
    - imageUrl: string
    - done: boolean
    - createdAt: timestamp
    - updatedAt: timestamp
```

### Security Model

- Users can only access their own data
- Security rules enforce ownership checks
- No direct database access without authentication
- Read/write rules at collection level

## References

- [Firebase Documentation](https://firebase.google.com/docs)
- [Cloud Firestore Data Model](https://firebase.google.com/docs/firestore/data-model)
- [Firebase Security Rules](https://firebase.google.com/docs/rules)
- [Firebase Android SDK](https://firebase.google.com/docs/android/setup)
