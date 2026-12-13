package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TTLCache_toString_Test {

    private TTLCache<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Use a long TTL so entries do not expire during the test
        cache = new TTLCache<>(60_000, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid side‑effects between tests
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache
        TTLCache.shutdown();
    }

    /**
     * Helper to obtain the private {@code lock} field via reflection.
     */
    private ReentrantLock getLock(TTLCache<?, ?> c) throws Exception {
        Field f = TTLCache.class.getDeclaredField("lock");
        f.setAccessible(true);
        return (ReentrantLock) f.get(c);
    }

    private static Stream<Arguments> singleEntryProvider() {
        return Stream.of(Arguments.of("A", 1, "{A=1}"), Arguments.of(null, 5, "{null=5}"), Arguments.of("A", null, "{A=null}"), Arguments.of(null, null, "{null=null}"), Arguments.of("A,B", "C=D", "{A,B=C=D}"), Arguments.of("{X}", "[Y]", "{{X}=[Y]}"));
    }

    @Test
    void testToStringWhenEmpty() {
        assertEquals("{}", cache.toString(), "An empty TTLCache should be represented by {}");
    }

    @Test
    void testToStringWithMultipleEntries() {
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        String result = cache.toString();
        // Basic syntactic checks
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should start with '{' and end with '}'");
        // Extract the inner content and split on the separator used in the implementation
        String inner = result.substring(1, result.length() - 1);
        String[] parts = inner.split(", ");
        // Because the underlying map is a ConcurrentHashMap, order is not guaranteed.
        Set<String> actual = new HashSet<>(Arrays.asList(parts));
        Set<String> expected = Set.of("1=A", "2=B", "3=C");
        assertEquals(expected, actual, "toString() should contain all key‑value pairs irrespective of order");
    }

    /**
     * Helper to obtain the internal map (type {@code ConcurrentMap}) via reflection.
     */
    @SuppressWarnings("unchecked")
    private ConcurrentMap<Object, Object> getInternalMap(TTLCache<?, ?> c) throws Exception {
        // Find the first field of type ConcurrentMap
        for (Field f : TTLCache.class.getDeclaredFields()) {
            if (ConcurrentMap.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (ConcurrentMap<Object, Object>) f.get(c);
            }
        }
        throw new IllegalStateException("Unable to locate internal map field");
    }

//     @ParameterizedTest(name = "toString with key={0}, value={1} => {2}")
//     @MethodSource("singleEntryProvider")
//     void testToStringSingleEntry(Object key, Object value, String expected) throws Exception {
//         // Populate the cache – the generic types are Object/Object, so we can safely put any key/value
//         cache.put(key, value);
//         String actual = cache.toString();
//         assertEquals(expected, actual);
//     }

    @Test
    void testLockIsUnlockedAfterToString() throws Exception {
        cache.put(42, "answer");
        ReentrantLock lock = getLock(cache);
        assertFalse(lock.isLocked(), "Lock should be free before toString");
        cache.toString();
        assertFalse(lock.isLocked(), "Lock must be released after toString returns");
    }

    @Test
    void testReentrantLockWhenAlreadyHeld() throws Exception {
        cache.put(1, "one");
        ReentrantLock lock = getLock(cache);
        // acquire manually
        lock.lock();
        try {
            // toString should acquire the lock again (re‑entrantly) and release only its own acquisition
            String result = cache.toString();
            assertEquals("{1=one}", result);
            assertTrue(lock.isLocked(), "Original lock acquisition must remain after toString");
        } finally {
            // clean up the manual lock acquisition
            lock.unlock();
        }
    }

    @Test
    void testConcurrentModificationSafety() throws Exception {
        cache.put(1, "A");
        cache.put(2, "B");
        // Background thread that attempts to remove an entry while toString is iterating
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<String> future = executor.submit(() -> {
            // Sleep a tiny amount to increase the chance of overlapping with iteration
            Thread.sleep(10);
            cache.remove(1);
            return cache.toString();
        });
        // Main thread also calls toString
        String mainResult = cache.toString();
        // Wait for background thread (timeout ensures no deadlock)
        String bgResult = future.get(2, TimeUnit.SECONDS);
        executor.shutdownNow();
        // Both results must contain the same set of entries (order not guaranteed)
        Set<String> expected = Set.of("1=A", "2=B");
        Set<String> mainSet = new HashSet<>(Arrays.asList(mainResult.substring(1, mainResult.length() - 1).split(", ")));
        Set<String> bgSet = new HashSet<>(Arrays.asList(bgResult.substring(1, bgResult.length() - 1).split(", ")));
        assertEquals(expected, mainSet, "Main thread toString snapshot must be consistent");
        assertEquals(expected, bgSet, "Background thread toString snapshot must be consistent");
    }

//     @Test
//     void testConcurrentModificationExceptionWhenMapMutatedWithoutLock() throws Exception {
//         cache.put(1, "A");
//         cache.put(2, "B");
//         // Obtain the internal map and mutate it directly (bypassing the cache's lock)
//         ConcurrentMap<Object, Object> internalMap = getInternalMap(cache);
//         // Create a thread that will modify the map while the main thread iterates
//         CountDownLatch startIterating = new CountDownLatch(1);
//         CountDownLatch modificationDone = new CountDownLatch(1);
//         Thread modifier = new Thread(() -> {
//             try {
//                 // Wait until the iterator has started
//                 startIterating.await();
//                 // direct mutation without lock
//                 internalMap.put(3, "C");
//             } catch (InterruptedException ignored) {
//             } finally {
//                 modificationDone.countDown();
//             }
//         });
//         modifier.start();
//         // The iterator inside toString is obtained after we lock, but we will release the lock
//         // before the background thread mutates the map, causing a structural change during iteration.
//         // To make the timing deterministic we hook into the lock: acquire it, start iteration,
//         // then release it so the background thread can modify the map while iteration proceeds.
//         ReentrantLock lock = getLock(cache);
//         lock.lock();
//         try {
//             // Start iteration manually to signal the background thread
//             Iterator<Map.Entry<Object, Object>> it = cache.entrySet().iterator();
//             // Signal that iteration has begun
//             startIterating.countDown();
//             // Now call toString which will also acquire the lock (re‑entrantly) and iterate over the same map.
//             // The background thread will modify the map concurrently.
//             assertThrows(ConcurrentModificationException.class, () -> cache.toString(), "Expected ConcurrentModificationException due to unsynchronized modification");
//         } finally {
//             lock.unlock();
//         }
//         // Ensure the modifier thread finished
//         modificationDone.await(2, TimeUnit.SECONDS);
//     }
}