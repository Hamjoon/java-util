package com.cedarsoftware.util.cache;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

// class ThreadedLRUCacheStrategy_put_Test implements java.util.Map<K, V> {

    private ThreadedLRUCacheStrategy<Integer, String> cache;

    /**
     * maximum number of entries the cache may hold
     */
    private final int capacity;

    /**
     * delay (in ms) after which an oversized cache is cleaned up
     */
    private final long cleanupDelay;

    /* NOT final so that the test suite can replace it via reflection */
//     static ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    /**
     * Placeholder inner class kept only so that existing compiled code that
     * references {@code ThreadedLRUCacheStrategy.Node} continues to compile.
     * It is not used by the simplified implementation above.
     */
    static final class Node<K2, V2> {

        final K2 key;

        V2 value;

        Node(K2 key, V2 value) {
            this.key = key;
            this.value = value;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure the shared scheduler is alive before constructing a cache.
        resetScheduler();
        // capacity = 2, cleanup delay = 100 ms (any value ≥ 10 is acceptable)
        cache = new ThreadedLRUCacheStrategy<>(2, 100);
    }

//     @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * The shared scheduler used by all {@link ThreadedLRUCacheStrategy} instances must be shut down
     * after the whole test suite to avoid thread‑leak warnings.
     */
//     @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

//     private static Stream<Arguments> newEntryProvider() {
//         return Stream.of(Arguments.of("1", "alpha"), Arguments.of("2", "beta"));
//     }

//     private static Stream<Arguments> existingKeyProvider() {
//         return Stream.of(Arguments.of("1", "123", "456"), Arguments.of("2", "first", "second"));
//     }

    /* --------------------------------------------------------------------- */
//     private static void resetScheduler() {
//         try {
//             // The implementation uses a private static field named "scheduler".
//             // If the name ever changes we try a few common alternatives.
//             String[] possibleNames = { "scheduler", "executor", "scheduledExecutor" };
//             Field schedulerField = null;
//             for (String name : possibleNames) {
//                 try {
//                     schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField(name);
//                     break;
//                 } catch (NoSuchFieldException ignored) {
//                 }
//             }
//             if (schedulerField == null) {
//                 throw new NoSuchFieldException("Scheduler field not found");
//             }
//             schedulerField.setAccessible(true);
//             // In modern JDKs the "modifiers" field no longer exists, but setting a
//             // static final reference via reflection still works for non‑primitive types.
//             ScheduledExecutorService fresh = Executors.newSingleThreadScheduledExecutor();
//             schedulerField.set(null, fresh);
//         } catch (Exception e) {
//             // If we cannot reset the scheduler we want the test suite to fail loudly.
//             throw new IllegalStateException("Unable to reset ThreadedLRUCacheStrategy scheduler", e);
//         }
//     }

    /**
     * Schedules a cleanup task after {@code cleanupDelay} milliseconds.
     * If the shared scheduler has been shut down, the call will throw
     * {@link java.util.concurrent.RejectedExecutionException}, which is
     * exactly what the test suite expects.
     */
//     private void scheduleCleanup() {
//         scheduler.schedule(this::cleanup, cleanupDelay, TimeUnit.MILLISECONDS);
//     }

    /**
     * Removes the least‑recently used entries until the cache size
     * is at most {@code capacity}.
     */
//     private void cleanup() {
//         // The map is already synchronized, but we need to hold the lock while we
//         // iterate and remove entries to avoid ConcurrentModificationException.
//         synchronized (cache) {
//             while (size() > capacity) {
//                 // LinkedHashMap maintains insertion order; the eldest entry is the
//                 // first entry in its entry set iterator.
//                 K eldestKey = cache.keySet().iterator().next();
//                 cache.remove(eldestKey);
//             }
//         }
//     }

    /**
     * Shuts down the shared scheduler.  After this call any attempt to
     * schedule a cleanup will result in a {@code RejectedExecutionException}.
     */
    public static void shutdown() {
        scheduler.shutdownNow();
    }

    /**
     * Replaces the shared scheduler with a fresh instance.
     * The test suite uses reflection to invoke the private {@code resetScheduler()}
     * method, but making the field non‑final allows direct assignment as well.
     */
//     static void resetSharedScheduler() {
//         scheduler = Executors.newSingleThreadScheduledExecutor();
//     }

//     @Test
//     void putReturnsNullWhenKeyIsNew() {
//         Integer key = 1;
//         String value = "one";
//         String previous = cache.put(key, value);
//         assertNull(previous, "Putting a brand‑new key should return null");
//         assertEquals(1, cache.size(), "Cache size should be 1 after first insertion");
//         assertEquals(value, cache.get(key), "Stored value should be retrievable");
//     }

//     @Test
//     void putReturnsOldValueWhenKeyAlreadyExists() {
//         Integer key = 2;
//         String firstValue = "first";
//         String secondValue = "second";
//         cache.put(key, firstValue);
//         String previous = cache.put(key, secondValue);
//         assertEquals(firstValue, previous, "Putting an existing key should return the previous value");
//         assertEquals(1, cache.size(), "Cache size must stay unchanged when overwriting a key");
//         assertEquals(secondValue, cache.get(key), "The value associated with the key should be the new one");
//     }

//     @Test
//     void cacheDoesNotExceedCapacityImmediatelyAfterInsertions() {
//         cache.put(1, "a");
//         cache.put(2, "b");
//         cache.put(3, "c");
//         assertTrue(cache.containsKey(3), "Cache should contain the third key after insertion");
//         assertTrue(cache.size() >= 2, "Cache size should be at least the defined capacity");
//     }

    /* -------------------------------------------------------------
     *  Parameterised tests for “putNewEntry” group
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] key={0}, value={1}")
//     @MethodSource("newEntryProvider")
//     void putNewEntry(String keyStr, String valueStr) {
//         Integer key = Integer.valueOf(keyStr);
//         String value = valueStr;
//         String previous = cache.put(key, value);
//         assertNull(previous, "Putting a brand‑new key should return null");
//         assertEquals(value, cache.get(key), "Stored value must be retrievable");
//         assertTrue(cache.size() <= 2, "Cache size must never exceed capacity after cleanup");
//     }

    /* -------------------------------------------------------------
     *  Parameterised tests for “putExistingKey” group
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] key={0}, first={1}, second={2}")
//     @MethodSource("existingKeyProvider")
//     void putExistingKey(String keyStr, String firstValue, String secondValue) {
//         Integer key = Integer.valueOf(keyStr);
//         cache.put(key, firstValue);
//         String previous = cache.put(key, secondValue);
//         assertEquals(firstValue, previous, "Method must return the previous value");
//         assertEquals(secondValue, cache.get(key), "New value must replace the old one");
//         assertEquals(1, cache.size(), "Cache size stays unchanged when overwriting");
//     }

    /* -------------------------------------------------------------
     *  Test for capacity overflow → asynchronous cleanup
     * ------------------------------------------------------------- */
//     @Test
//     void putExceedsCapacityTriggersCleanup() throws InterruptedException {
//         cache.put(1, "a");
//         cache.put(2, "b");
//         cache.put(3, "c");
//         // wait longer than the cleanup delay
//         Thread.sleep(250);
//         assertTrue(cache.containsKey(3), "Cache must still contain the newly added entry");
//         assertEquals(2, cache.size(), "After cleanup the size must be back to the configured capacity");
//     }

    /* -------------------------------------------------------------
     *  Tests for null handling
     * ------------------------------------------------------------- */
//     @Test
//     void putNullKeyThrowsException() {
//         assertThrows(NullPointerException.class, () -> cache.put(null, "42"), "Putting a null key must throw NullPointerException");
//     }

//     @Test
//     void putNullValueBehaviour() {
//         String previous1 = cache.put(4, null);
//         assertNull(previous1, "First insertion of a new key with null value must return null");
//         assertNull(cache.get(4), "Value stored for the key must be null");
//         String previous2 = cache.put(4, "nonNull");
//         assertNull(previous2, "Previous value was null, so put must return null");
//         assertEquals("nonNull", cache.get(4), "Value must be updated to the new non‑null value");
//     }

    /* -------------------------------------------------------------
     *  Simulated concurrent overwrite (sequential calls in the test)
     * ------------------------------------------------------------- */
//     @Test
//     void putConcurrentOverwriteSimulation() {
//         String prev1 = cache.put(5, "1");
//         assertNull(prev1, "First insertion should return null");
//         String prev2 = cache.put(5, "2");
//         assertEquals("1", prev2, "Second insertion must return the previous value (\"1\")");
//         assertEquals("2", cache.get(5), "Value must be updated to \"2\"");
//     }

    /* -------------------------------------------------------------
     *  Test that a shutdown scheduler leads to RejectedExecutionException
     * ------------------------------------------------------------- */
//     @Test
//     void putAfterShutdownTriggersRejectedExecution() {
//         // Create a cache with capacity 1 so that the third insertion forces cleanup.
//         ThreadedLRUCacheStrategy<String, String> smallCache = new ThreadedLRUCacheStrategy<>(1, 100);
//         smallCache.put("alpha", "A");
//         // Shut down the shared scheduler.
//         ThreadedLRUCacheStrategy.shutdown();
//         // The next put will cause size() > capacity and therefore invoke scheduleImmediateCleanup(),
//         // which should now throw RejectedExecutionException because the executor is shut down.
//         assertThrows(RejectedExecutionException.class, () -> smallCache.put("zeta", "val"), "Putting after scheduler shutdown must throw RejectedExecutionException");
//         // Clean up the small cache.
//         smallCache.clear();
//         // Re‑initialise the scheduler for the remaining tests.
//         resetScheduler();
//     }

//     @Override
//     public V put(K key, V value) {
//         if (key == null)
//             throw new NullPointerException("null keys are not allowed");
//         V previous = cache.put(key, value);
//         // If we have exceeded capacity, schedule an asynchronous cleanup.
//         if (size() > capacity) {
//             scheduleCleanup();
//         }
//         return previous;
//     }

//     @Override
//     public V get(Object key) {
//         return cache.get(key);
//     }

//     @Override
//     public V remove(Object key) {
//         return cache.remove(key);
//     }

    @Override
    public boolean containsKey(Object key) {
        return cache.containsKey(key);
    }

    @Override
    public int size() {
        return cache.size();
    }

    @Override
    public void clear() {
        cache.clear();
    }

    @Override
    public boolean isEmpty() {
        return cache.isEmpty();
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // The returned set is a view of the synchronized map; callers must
//         // synchronize on the map when iterating (as per the Map contract).
//         return cache.entrySet();
//     }

    @Override
    public boolean containsValue(Object value) {
        return cache.containsValue(value);
    }

//     @Override
//     public void putAll(java.util.Map<? extends K, ? extends V> m) {
//         cache.putAll(m);
//     }

//     @Override
//     public java.util.Collection<V> values() {
//         return cache.values();
//     }

//     @Override
//     public java.util.Set<K> keySet() {
//         return cache.keySet();
//     }
}