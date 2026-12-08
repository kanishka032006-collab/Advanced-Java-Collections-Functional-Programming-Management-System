package com.advancedjava.weakmap;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

/**
 * MODULE 4: WeakHashMap Demonstration
 * 
 * Demonstrates:
 * - WeakHashMap creation and internal mechanics
 * - WeakReference vs StrongReference
 * - Key-value storage and automatic garbage collection behavior
 * - Crucial memory management differences between HashMap and WeakHashMap
 * - Practical temporary user session cache feature
 * - Explicit caveat: GC is non-deterministic, JVM does not guarantee immediate collection
 */
public class WeakHashMapDemo {

    /**
     * Custom SessionKey class created dynamically on Heap.
     * Crucial: String literals (e.g. "key1") are interned in the String Pool
     * and NEVER garbage collected. Using a dynamic object ensures the key
     * is eligible for GC when external strong references are removed.
     */
    public static class SessionKey {
        private final String sessionId;

        public SessionKey(String sessionId) {
            this.sessionId = sessionId;
        }

        public String getSessionId() {
            return sessionId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            SessionKey that = (SessionKey) o;
            return Objects.equals(sessionId, that.sessionId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(sessionId);
        }

        @Override
        public String toString() {
            return "SessionKey[" + sessionId + "]";
        }
    }

    public static class UserSessionData {
        private final String userId;
        private final String userName;
        private final long loginTimestamp;

        public UserSessionData(String userId, String userName) {
            this.userId = userId;
            this.userName = userName;
            this.loginTimestamp = System.currentTimeMillis();
        }

        @Override
        public String toString() {
            return "UserSession[User: " + userName + " (" + userId + ") | LoginTime: " + loginTimestamp + "]";
        }
    }

    public static void run() {
        System.out.println("================================================================================");
        System.out.println("                    MODULE 4: WEAKHASHMAP DEMONSTRATION                         ");
        System.out.println("================================================================================");

        explainWeakReferences();
        demonstrateHashMapVsWeakHashMapMemoryRetention();
        demonstrateUserSessionCache();
        explainGarbageCollectionNonDeterminism();
    }

    /**
     * 1. Explanation of Strong vs Weak References
     */
    private static void explainWeakReferences() {
        System.out.println("\n[1] UNDERSTANDING WEAK REFERENCES IN JAVA");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("1. Strong Reference: Object obj = new Object();");
        System.out.println("   The JVM will NEVER garbage-collect an object as long as a strong reference exists.");
        System.out.println("2. Weak Reference: java.lang.ref.WeakReference<Object> weak = new WeakReference<>(obj);");
        System.out.println("   An object referenced ONLY by weak references will be reclaimed on the next GC cycle.");
        System.out.println("3. WeakHashMap Mechanics:");
        System.out.println("   - The map stores keys inside an internal WeakReference subclass (Entry extends WeakReference<Object>).");
        System.out.println("   - When a key's strong reference is set to null, the JVM's GC reclaims the key object.");
        System.out.println("   - WeakHashMap automatically purges the entry (key & value) on subsequent operations!");
    }

    /**
     * 2. Side-by-side comparison: HashMap vs WeakHashMap when strong references are cleared
     */
    private static void demonstrateHashMapVsWeakHashMapMemoryRetention() {
        System.out.println("\n[2] HASHMAP VS WEAKHASHMAP RETENTION COMPARISON");
        System.out.println("--------------------------------------------------------------------------------");

        Map<SessionKey, String> standardMap = new HashMap<>();
        Map<SessionKey, String> weakMap = new WeakHashMap<>();

        // Create keys
        SessionKey keyStandard = new SessionKey("SESSION-STANDARD-01");
        SessionKey keyWeak = new SessionKey("SESSION-WEAK-01");

        standardMap.put(keyStandard, "Active Token for Standard HashMap");
        weakMap.put(keyWeak, "Active Token for WeakHashMap");

        System.out.println("Before clearing strong references:");
        System.out.println("  standardMap.size(): " + standardMap.size() + " | Content: " + standardMap.get(keyStandard));
        System.out.println("  weakMap.size()    : " + weakMap.size() + " | Content: " + weakMap.get(keyWeak));

        // Clear strong references
        System.out.println("\nSetting both strong reference variables (keyStandard = null, keyWeak = null)...");
        keyStandard = null;
        keyWeak = null;
        System.out.printf("  Verified references cleared: keyStandard=%s, keyWeak=%s%n", keyStandard, keyWeak);

        // Suggest Garbage Collection
        System.out.println("Triggering System.gc() to request JVM garbage collection...");
        triggerGarbageCollection();

        System.out.println("\nAfter Garbage Collection:");
        System.out.println("  standardMap.size(): " + standardMap.size() + " -> [Key retained! Still held strongly inside HashMap - risk of memory leak]");
        System.out.println("  weakMap.size()    : " + weakMap.size() + " -> [Key RECLAIMED! Entry automatically evicted from WeakHashMap]");
    }

    /**
     * 3. Practical Temporary User Session Cache Feature
     */
    private static void demonstrateUserSessionCache() {
        System.out.println("\n[3] PRACTICAL TEMPORARY USER SESSION CACHE FEATURE");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Simulating a web application managing temporary user login sessions...");

        Map<SessionKey, UserSessionData> sessionCache = new WeakHashMap<>();

        // Create 3 active sessions with external strong references
        SessionKey sessionAdmin = new SessionKey("SESSION-TOKEN-ADMIN");
        SessionKey sessionUser1 = new SessionKey("SESSION-TOKEN-USER-1");
        SessionKey sessionUser2 = new SessionKey("SESSION-TOKEN-USER-2");

        sessionCache.put(sessionAdmin, new UserSessionData("ADM01", "Priya Sharma (Admin)"));
        sessionCache.put(sessionUser1, new UserSessionData("USR01", "Rajesh Kumar (Active User)"));
        sessionCache.put(sessionUser2, new UserSessionData("USR02", "Neha Kapoor (Logging Off User)"));

        System.out.println("Active sessions in cache: " + sessionCache.size());
        sessionCache.forEach((k, v) -> System.out.println("  " + k + " => " + v));

        System.out.println("\nUser 'Neha Kapoor' logs off: external token reference is discarded (sessionUser2 = null)...");
        sessionUser2 = null; // Simulate logout/connection drop
        System.out.println("  Verified token reference cleared: sessionUser2=" + sessionUser2);

        triggerGarbageCollection();

        System.out.println("\nSession Cache status after logout & GC purge (size = " + sessionCache.size() + "):");
        sessionCache.forEach((k, v) -> System.out.println("  " + k + " => " + v));

        System.out.println("Remaining active sessions: Admin & User1 are safely preserved!");
        // Keep references alive till here
        if (sessionAdmin.hashCode() == 0 || sessionUser1.hashCode() == 0) {
            // No-op to prevent premature optimization
        }
    }

    /**
     * Helper to invoke GC and give thread a moment to finalize references
     */
    private static void triggerGarbageCollection() {
        System.gc();
        try {
            Thread.sleep(100); // Give GC and ReferenceQueue thread a brief moment to process
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 4. Educational explanation of GC non-determinism
     */
    private static void explainGarbageCollectionNonDeterminism() {
        System.out.println("\n[4] IMPORTANT: GARBAGE COLLECTION NON-DETERMINISM");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("  * System.gc() is merely a suggestion / hint to the JVM, NOT a guaranteed command.");
        System.out.println("  * The JVM specification provides NO guarantee that GC will run immediately or collect");
        System.out.println("    all unreferenced weak references instantly.");
        System.out.println("  * Therefore, WeakHashMap is ideally suited for caches, canonical mappings, and metadata");
        System.out.println("    where eviction is harmless, but MUST NEVER be used for critical business state requiring");
        System.out.println("    deterministic lifecycle guarantees.");
        System.out.println("================================================================================\n");
    }
}
