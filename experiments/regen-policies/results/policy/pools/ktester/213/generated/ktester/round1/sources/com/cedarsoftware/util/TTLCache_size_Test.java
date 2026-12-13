import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Consumer;
import java.util.stream.Stream;

class TTLCache_size_Test {

//     private TTLCache<Integer, String> ttlCache;

    class BadMap<K, V> extends ConcurrentHashMap<K, V> {

        @Override
        public int size() {
            throw new IllegalStateException("size not supported");
        }
    }

    /**
     * A map implementation that deliberately throws an exception from {@code size()}.
     * Used to verify that {@code TTLCache.size()} propagates underlying map exceptions.
     */
//     class BadMap<K, V> extends ConcurrentHashMap<K, V> {

        @Override
        public int size() {
            throw new IllegalStateException("size not supported");
        }
    }

//     class BadMap<K, V> extends ConcurrentHashMap<K, V> {

        @Override
        public int size() {
            throw new IllegalStateException("size not supported");
        }
    }

    /**
     * Runs once before any tests. No global resources are required for the size() tests,
     * but we make sure any previously started background threads are stopped.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // Ensure a clean state for the static purge‑thread pool used by TTLCache.
//         TTLCache.shutdown();
    }

    /**
     * Creates a fresh cache instance before each test. The default constructor used
     * here gives a long TTL (10 seconds) and disables LRU eviction, which is suitable
     * for the size‑related tests that do not depend on expiration timing.
     */
    @BeforeEach
    void setupBeforeEach() {
        // TTL 10 s, no max size
//         ttlCache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Clears the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
        ttlCache = null;
    }

    /**
     * Shuts down the shared background executor after all tests have run.
     */
    @AfterAll
    static void teardownAfterAll() {
//         TTLCache.shutdown();
    }

    /**
     * Supplies the arguments for {@link #sizeBasicTests}.
     */
//     private static Stream<Arguments> sizeBasicProvider() {
//         return Stream.of(Arguments.of("A newly created TTLCache should report size 0 because it contains no entries.", (Consumer<TTLCache<Integer, String>>) cache -> {
//         }, 0), Arguments.of("After inserting a single key/value pair with put(k, v), size() should return 1.", (Consumer<TTLCache<Integer, String>>) cache -> cache.put(1, "A"), 1), Arguments.of("After inserting three distinct entries, size() must reflect the number of unique keys (3).", (Consumer<TTLCache<Integer, String>>) cache -> {
//             cache.put(1, "A");
//             cache.put(2, "B");
//             cache.put(3, "C");
//         }, 3), Arguments.of("Inserting a value for an existing key replaces the old value but does not change the number of keys; size() stays 3.", (Consumer<TTLCache<Integer, String>>) cache -> {
//             cache.put(1, "A");
//             cache.put(2, "B");
//             cache.put(3, "C");
//             cache.put(1, "newA");
//         }, 3));
//     }

    @Test
    void sizeReturnsZeroForNewCache() {
        Assertions.assertEquals(0, ttlCache.size(), "A newly created cache should report size 0.");
    }

    @Test
    void sizeReflectsNumberOfInsertedEntries() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        Assertions.assertEquals(3, ttlCache.size(), "Cache size should equal the number of distinct keys inserted.");
    }

    @Test
    void sizeDecreasesWhenEntriesAreRemoved() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        Assertions.assertEquals(3, ttlCache.size());
        ttlCache.remove(2);
        Assertions.assertEquals(2, ttlCache.size(), "Cache size should decrease after a key is removed.");
        ttlCache.clear();
        Assertions.assertEquals(0, ttlCache.size(), "Cache size should be zero after clear().");
    }

//     @Test
//     void sizeReflectsExpirationAfterTTL() throws InterruptedException {
//         // Use a short TTL (200 ms) and a short cleanup interval (50 ms) so the test runs quickly.
//         ttlCache = new TTLCache<>(200L, -1, 50L);
//         ttlCache.put(1, "A");
//         ttlCache.put(2, "B");
//         Assertions.assertEquals(2, ttlCache.size(), "Size should be 2 immediately after inserting two entries.");
//         // Wait longer than the TTL; the background purge task should have removed the entries.
//         Thread.sleep(350L);
//         Assertions.assertEquals(0, ttlCache.size(), "Size should be 0 after entries have expired.");
//     }

//     @Test
//     void sizeIsConsistentDuringConcurrentAccess() throws InterruptedException {
//         // This test is not about thread‑safety of size() itself (the implementation uses a
//         // ConcurrentMap), but it demonstrates that size() can be called safely while other
//         // threads are mutating the cache.
//         ttlCache = new TTLCache<>(10_000L, -1);
//         final int threadCount = 5;
//         final int entriesPerThread = 100;
//         Thread[] workers = new Thread[threadCount];
//         for (int i = 0; i < threadCount; i++) {
//             final int threadId = i;
//             workers[i] = new Thread(() -> {
//                 for (int j = 0; j < entriesPerThread; j++) {
//                     ttlCache.put(threadId * entriesPerThread + j, "V");
//                 }
//             });
//             workers[i].start();
//         }
//         // Wait for all put‑operations to finish.
//         for (Thread t : workers) {
//             t.join();
//         }
//         Assertions.assertEquals(threadCount * entriesPerThread, ttlCache.size(), "Size should equal total number of entries inserted by all threads.");
//     }

    /**
     * Parameterized test that covers the basic size scenarios described in the
     * {@code sizeBasic} group of the JSON test specification.
     *
     * Each argument supplies:
     *   1. A textual description (used as the assertion message)
     *   2. A {@link Consumer} that mutates the cache before the size check
     *   3. The expected size after the mutation
     */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("sizeBasicProvider")
//     void sizeBasicTests(String description, Consumer<TTLCache<Integer, String>> mutator, int expectedSize) {
//         // Apply the mutation (could be a no‑op for the “new cache” case)
//         mutator.accept(ttlCache);
//         // Verify size matches expectation
//         Assertions.assertEquals(expectedSize, ttlCache.size(), description);
//     }

//     @Test
//     void sizeThrowsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
//         // Use reflection to set the private field `cacheMap` to null.
//         Field mapField = TTLCache.class.getDeclaredField("cacheMap");
//         mapField.setAccessible(true);
//         mapField.set(ttlCache, null);
//         // The implementation directly calls cacheMap.size(), so a NPE is expected.
//         Assertions.assertThrows(NullPointerException.class, ttlCache::size, "Calling size() when internal cacheMap is null should throw NullPointerException.");
//     }

//     @Test
//     void sizePropagatesExceptionFromUnderlyingMap() throws Exception {
//         // Create a ConcurrentMap whose size() deliberately throws IllegalStateException.
//         class BadMap<K, V> extends ConcurrentHashMap<K, V> {
// 
//             @Override
//             public int size() {
//                 throw new IllegalStateException("size not supported");
//             }
//         }
//         BadMap<Integer, TTLCache.CacheEntry<Integer, String>> badMap = new BadMap<>();
//         // Inject the bad map via reflection.
//         Field mapField = TTLCache.class.getDeclaredField("cacheMap");
//         mapField.setAccessible(true);
//         mapField.set(ttlCache, badMap);
//         // Expect the IllegalStateException to bubble up unchanged.
//         IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, ttlCache::size, "size() should propagate IllegalStateException thrown by the underlying map.");
//         Assertions.assertEquals("size not supported", ex.getMessage());
//     }
}