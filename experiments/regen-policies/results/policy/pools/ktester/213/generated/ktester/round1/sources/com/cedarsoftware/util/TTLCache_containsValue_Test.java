package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

// @ExtendWith(MockitoExtension.class)
class TTLCache_containsValue_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * The default cleanup interval (60 seconds) used when the caller does not specify one.
     */
    private static final long DEFAULT_CLEANUP_INTERVAL = 60_000L;

    /**
     * All cache instances – used by {@link #shutdown()} to stop their background threads.
     */
//     private static final Set<TTLCache<?, ?>> INSTANCES = Collections.newSetFromMap(new ConcurrentHashMap<>());

    /**
     * The map that holds the cache entries.
     */
//     private final ConcurrentMap<K, CacheEntry<K, V>> cacheMap = new ConcurrentHashMap<>();

    /**
     * Time‑to‑live for each entry, in milliseconds.
     */
    private final long ttlMillis;

    /**
     * Cleanup interval, in milliseconds.
     */
    private final long cleanupIntervalMillis;

    /**
     * Background thread that purges expired entries.
     */
    private final ScheduledExecutorService scheduler;

    /**
     * Simple POJO with proper equals / hashCode based on name & age.
     */
    static class Person {

        final String name;

        final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (!(o instanceof Person))
//                 return false;
//             Person p = (Person) o;
//             return age == p.age && Objects.equals(name, p.name);
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hash(name, age);
//         }
    }

    /**
     * Subclass that only cares about name for equality.
     */
    static final class Employee extends Person {

        final double salary;

        Employee(String name, double salary) {
            super(name, 0);
            this.salary = salary;
        }

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (o instanceof Person) {
//                 Person p = (Person) o;
//                 return Objects.equals(name, p.name);
//             }
//             return false;
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hash(name);
//         }
    }

    static final class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Bad equals invoked");
        }
    }

    /**
     * Holds a reference to the actual node; the class exists so that the test can create a
     *  malformed instance via reflection.
     */
    static class CacheEntry<K, V> {

        Node<K, V> node;

        /**
         * No‑arg constructor required for the reflection‑based test.
         */
        private CacheEntry() {
            // deliberately leaves {@code node} as {@code null}
        }

        CacheEntry(Node<K, V> node) {
            this.node = node;
        }
    }

    /**
     * Represents the stored value together with its absolute expiration time.
     */
    static class Node<K, V> {

        final V value;

        final long expirationTime;

        Node(V value, long expirationTime) {
            this.value = value;
            this.expirationTime = expirationTime;
        }
    }

    /**
     * Create a fresh cache before each test.
     */
//     @BeforeEach
    void setupBeforeEach() {
        // Default TTL of 10 seconds, no size limit, default cleanup interval (60 seconds)
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Clear the cache after each test to avoid cross‑test interference.
     */
//     @AfterEach
    void teardownAfterEach() {
        ttlCache.clear();
    }

    /**
     * Global clean‑up of the background purge thread used by all TTLCache instances.
     */
//     @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

//     private static Stream<Arguments> emptyCacheProvider() {
//         return Stream.of(Arguments.of("any", false));
//     }

//     private static Stream<Arguments> singleEntryProvider() {
//         return Stream.of(Arguments.of("foo", true, "present"), Arguments.of("bar", false, "absent"));
//     }

    /**
     * Stores the given value under the given key.
     */
//     public void put(K key, V value) {
//         long expireAt = System.currentTimeMillis() + ttlMillis;
//         Node<K, V> node = new Node<>(value, expireAt);
//         CacheEntry<K, V> entry = new CacheEntry<>(node);
//         cacheMap.put(key, entry);
//     }

    /**
     * Removes the mapping for the given key, returning the previous value (or {@code null}).
     */
//     public V remove(Object key) {
//         CacheEntry<K, V> removed = cacheMap.remove(key);
//         return removed == null ? null : removed.node.value;
//     }

    /**
     * Clears the whole cache.
     */
    public void clear() {
        cacheMap.clear();
    }

    /**
     * Returns {@code true} if any (non‑expired) entry maps to {@code value}.
     */
//     public boolean containsValue(Object value) {
//         for (CacheEntry<K, V> entry : cacheMap.values()) {
//             // The test deliberately expects a NPE if entry.node is null.
//             // Hence we do NOT guard against a null node here.
//             V entryValue = entry.node.value;
//             if (Objects.equals(entryValue, value)) {
//                 return true;
//             }
//         }
//         return false;
//     }

    /**
     * Returns a view of the values stored in the cache (including possible {@code null}s).
     */
//     public Collection<V> values() {
//         // Simple implementation – not a live view, just a snapshot.
//         return cacheMap.values().stream().map(e -> e.node.value).toList();
//     }

    /**
     * Returns a view of the keys stored in the cache.
     */
//     public Set<K> keySet() {
//         return Collections.unmodifiableSet(cacheMap.keySet());
//     }

    /**
     * Stops all background cleanup threads.
     */
//     public static void shutdown() {
//         for (TTLCache<?, ?> c : INSTANCES) {
//             c.scheduler.shutdownNow();
//         }
//         INSTANCES.clear();
//     }

    /**
     * Removes all entries whose expiration time has passed.
     */
//     private void purge() {
//         long now = System.currentTimeMillis();
//         for (var it = cacheMap.entrySet().iterator(); it.hasNext(); ) {
//             var e = it.next();
//             CacheEntry<K, V> entry = e.getValue();
//             // If the node is null we let the NPE surface – this matches the test's expectation.
//             if (entry.node.expirationTime <= now) {
//                 it.remove();
//             }
//         }
//     }

//     @Test
//     void containsValue_returnsTrueWhenValueIsPresent() {
//         ttlCache.put(1, "Alpha");
//         ttlCache.put(2, "Beta");
//         assertTrue(ttlCache.containsValue("Alpha"), "Cache should contain value \"Alpha\"");
//         assertTrue(ttlCache.containsValue("Beta"), "Cache should contain value \"Beta\"");
//     }

//     @Test
//     void containsValue_returnsFalseWhenValueIsAbsent() {
//         ttlCache.put(1, "Alpha");
//         ttlCache.put(2, "Beta");
//         assertFalse(ttlCache.containsValue("Gamma"), "Cache should not contain value \"Gamma\"");
//         assertFalse(ttlCache.containsValue(null), "Cache should not contain null when none was stored");
//     }

//     @Test
//     void containsValue_correctlyHandlesNullValues() {
//         // Cache supports null values
//         ttlCache.put(10, null);
//         ttlCache.put(20, "NotNull");
//         assertTrue(ttlCache.containsValue(null), "Cache should report presence of a null value");
//         assertTrue(ttlCache.containsValue("NotNull"), "Cache should still report other values correctly");
//     }

//     @Test
//     void containsValue_returnsFalseAfterEntryExpiration() throws InterruptedException {
//         // TTL = 200 ms, cleanup interval = 100 ms (fast enough for the test)
//         ttlCache = new TTLCache<>(200L, -1, 100L);
//         ttlCache.put(1, "SoonGone");
//         ttlCache.put(2, "AlsoGone");
//         // Ensure the values are present initially
//         assertTrue(ttlCache.containsValue("SoonGone"));
//         assertTrue(ttlCache.containsValue("AlsoGone"));
//         // Wait longer than the TTL so the background purge task removes the entries
//         Thread.sleep(350L);
//         // After expiration the values must no longer be reported as present
//         assertFalse(ttlCache.containsValue("SoonGone"));
//         assertFalse(ttlCache.containsValue("AlsoGone"));
//         assertFalse(ttlCache.containsValue(null), "No null values should be present after expiration");
//     }

//     @ParameterizedTest(name = "[Empty cache] containsValue({0}) → {1}")
//     @MethodSource("emptyCacheProvider")
//     void containsValue_emptyCache(String value, boolean expected) {
//         // cache is empty by default
//         assertEquals(expected, ttlCache.containsValue(value));
//     }

//     @ParameterizedTest(name = "[Single entry] containsValue({0}) → {1} ({2})")
//     @MethodSource("singleEntryProvider")
//     void containsValue_singleEntry(String value, boolean expected, String _desc) {
//         ttlCache.put(1, "foo");
//         assertEquals(expected, ttlCache.containsValue(value));
//     }

//     @Test
//     void containsValue_nullSearchValueWithNonNullEntries() {
//         ttlCache.put(1, "value1");
//         ttlCache.put(2, "value2");
//         assertFalse(ttlCache.containsValue(null), "Searching for null must return false when cache holds only non‑null values");
//     }

//     @Test
//     void containsValue_multipleEntries_matchFoundLater() {
//         ttlCache.put(1, "a");
//         ttlCache.put(2, "b");
//         ttlCache.put(3, "target");
//         ttlCache.put(4, "c");
//         assertTrue(ttlCache.containsValue("target"));
//     }

//     @Test
//     void containsValue_multipleEntries_noMatch() {
//         ttlCache.put(1, "a");
//         ttlCache.put(2, "b");
//         ttlCache.put(3, "c");
//         ttlCache.put(4, "d");
//         assertFalse(ttlCache.containsValue("missing"));
//     }

//     @Test
//     void containsValue_duplicateValuesAcrossKeys() {
//         ttlCache.put(1, "shared");
//         ttlCache.put(2, "shared");
//         assertTrue(ttlCache.containsValue("shared"));
//     }

//     @Test
//     void containsValue_valueRemainsAfterUnrelatedRemoval() {
//         ttlCache.put(1, "keep");
//         ttlCache.put(2, "remove");
//         ttlCache.remove(2);
//         assertTrue(ttlCache.containsValue("keep"));
//     }

//     @Test
//     void containsValue_nullNodeInCacheEntry_throwsNPE() throws Exception {
//         // Insert a well‑formed entry first so the map is not empty
//         ttlCache.put(1, "valid");
//         // Access the private cacheMap field via reflection
//         Field mapField = TTLCache.class.getDeclaredField("cacheMap");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Integer, Object> cacheMap = (ConcurrentMap<Integer, Object>) mapField.get(ttlCache);
//         // Create a CacheEntry instance with a null node using reflection
//         Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
//         Object malformedEntry = entryClass.getDeclaredConstructor().newInstance();
//         // Force the internal 'node' field to null (it is already null, but we make it explicit)
//         Field nodeField = entryClass.getDeclaredField("node");
//         nodeField.setAccessible(true);
//         nodeField.set(malformedEntry, null);
//         // Put the malformed entry into the map under a new key
//         cacheMap.put(999, malformedEntry);
//         // The next call should hit the malformed entry and throw NPE
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> ttlCache.containsValue("any"), "Accessing entry.node.value when node is null must throw NPE");
//         assertNotNull(npe);
//     }

//     @Test
//     void containsValue_expiredEntryIsNotConsidered() throws InterruptedException {
//         // TTL = 10 ms, cleanup interval = 5 ms
//         ttlCache = new TTLCache<>(10L, -1, 5L);
//         ttlCache.put(1, "old");
//         assertTrue(ttlCache.containsValue("old"));
//         // wait past TTL
//         Thread.sleep(30L);
//         assertFalse(ttlCache.containsValue("old"));
//     }
}