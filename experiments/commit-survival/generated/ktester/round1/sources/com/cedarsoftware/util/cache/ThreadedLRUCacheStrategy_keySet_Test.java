import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_keySet_Test {

    /**
     * Cache instance used by each test.
     */
//     private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Common configuration for the cache – small enough to keep tests fast.
     */
    private static final int CAPACITY = 10;

    private static final int CLEANUP_DELAY_MILLIS = 50;

    class FaultyKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("hashCode failure");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

//     class FaultyKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("hashCode failure");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

//     class FaultyKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("hashCode failure");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for every test case.
//         cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that a lingering scheduler task does not
        // interfere with subsequent tests.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
//         ThreadedLRUCacheStrategy.shutdown();
    }

    private static Stream<Arguments> simpleKeySetProvider() {
        return Stream.of(Arguments.of(Map.of(), Set.of()), Arguments.of(Map.of("single", 1), Set.of("single")), Arguments.of(Map.of("a", 1, "b", 2), Set.of("a", "b")));
    }

    @Test
    void keySetReturnsAllCurrentKeys() {
        // given
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);
        // when
        Set<String> keySet = cache.keySet();
        // then
        Set<String> expected = new HashSet<>();
        expected.add("alpha");
        expected.add("beta");
        expected.add("gamma");
        assertEquals(expected, keySet, "keySet should contain exactly the keys that were put into the cache");
    }

    @Test
    void keySetIsUnmodifiable() {
        // given
        cache.put("delta", 4);
        Set<String> keySet = cache.keySet();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("epsilon"), "The set returned by keySet() must be unmodifiable");
    }

    @Test
    void keySetReflectsCacheAfterModifications() {
        // given
        cache.put("one", 1);
        cache.put("two", 2);
        Set<String> firstSnapshot = cache.keySet();
        // when
        cache.put("three", 3);
        cache.remove("one");
        Set<String> secondSnapshot = cache.keySet();
        // then
        assertTrue(firstSnapshot.containsAll(Set.of("one", "two")), "First snapshot must contain the keys that existed when it was taken");
        assertTrue(secondSnapshot.containsAll(Set.of("two", "three")), "Second snapshot must contain the keys after modifications");
        assertFalse(secondSnapshot.contains("one"), "Removed key must not appear in the new snapshot");
    }

    @Test
    void keySetEmptyCache() {
        Set<String> keySet = cache.keySet();
        assertTrue(keySet.isEmpty(), "keySet of a newly created cache must be empty");
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("x"));
    }

    @Test
    void keySetSingleEntry() {
        cache.put("alpha", 42);
        Set<String> keySet = cache.keySet();
        assertEquals(Set.of("alpha"), keySet, "keySet should contain exactly the inserted key");
        assertThrows(UnsupportedOperationException.class, () -> keySet.remove("alpha"));
    }

    @Test
    void keySetMultipleEntries() {
        Map<String, Integer> map = Map.of("one", 1, "two", 2, "three", 3);
        cache.putAll(map);
        Set<String> keySet = cache.keySet();
        assertEquals(Set.of("one", "two", "three"), keySet);
        assertThrows(UnsupportedOperationException.class, () -> keySet.clear());
    }

    @Test
    void keySetNullKeyHandling() {
        // The cache API permits null keys; ConcurrentSet also permits null in this library.
        cache.put(null, 999);
        Set<String> keySet = cache.keySet();
        assertTrue(keySet.contains(null), "keySet must contain the null key");
        assertEquals(1, keySet.size());
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("something"));
    }

    @Test
    void keySetSnapshotSemantics() {
        cache.put("A", 1);
        cache.put("B", 2);
        // snapshot 1
        Set<String> firstSnapshot = cache.keySet();
        // modify after snapshot
        cache.put("C", 3);
        // snapshot 2
        Set<String> secondSnapshot = cache.keySet();
        assertEquals(Set.of("A", "B"), firstSnapshot, "First snapshot must reflect state at capture time");
        assertEquals(Set.of("A", "B", "C"), secondSnapshot, "Second snapshot must reflect the later state");
        assertThrows(UnsupportedOperationException.class, () -> firstSnapshot.remove("A"));
    }

    @Test
    void keySetAfterClear() {
        cache.putAll(Map.of("x", 10, "y", 20, "z", 30));
        cache.clear();
        Set<String> keySet = cache.keySet();
        assertTrue(keySet.isEmpty(), "keySet after clear must be empty");
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("new"));
    }

    @Test
    void keySetAfterRemovalSnapshots() {
        cache.putAll(Map.of("A", 1, "B", 2, "C", 3));
        Set<String> firstSnapshot = cache.keySet();
        cache.remove("B");
        Set<String> secondSnapshot = cache.keySet();
        assertEquals(Set.of("A", "B", "C"), firstSnapshot, "First snapshot should contain all three keys");
        assertEquals(Set.of("A", "C"), secondSnapshot, "Second snapshot should reflect removal of B");
        assertThrows(UnsupportedOperationException.class, () -> secondSnapshot.add("D"));
    }

    @Test
    void keySetDuplicateKeyOverwrite() {
        cache.put("dup", 1);
        // overwrite same key
        cache.put("dup", 2);
        Set<String> keySet = cache.keySet();
        assertEquals(Set.of("dup"), keySet, "Key set must not contain duplicates after overwrite");
        assertEquals(1, keySet.size());
    }

    @Test
    void keySetNullValueHandling() {
        cache.put("nullable", null);
        Set<String> keySet = cache.keySet();
        assertEquals(Set.of("nullable"), keySet, "Key set must contain the key even if its value is null");
    }

    @Test
    void keySetLargeNumberOfEntries() {
        Map<String, Integer> many = new HashMap<>();
        for (int i = 0; i < 100; i++) {
            many.put("k" + i, i);
        }
        cache.putAll(many);
        Set<String> keySet = cache.keySet();
        assertEquals(100, keySet.size(), "Key set should contain all 100 inserted keys");
        for (int i = 0; i < 100; i++) {
            assertTrue(keySet.contains("k" + i));
        }
        assertThrows(UnsupportedOperationException.class, () -> keySet.remove("k0"));
    }

    @Test
    void keySetConcurrentModificationSnapshot() throws Exception {
        // Prepare a latch that blocks the background thread before it adds "later".
        CountDownLatch latch = new CountDownLatch(1);
        Thread adder = new Thread(() -> {
            try {
                // wait until main thread captures snapshot
                latch.await();
                cache.put("later", 999);
            } catch (InterruptedException ignored) {
            }
        });
        adder.start();
        // Capture snapshot while background thread is still blocked.
        Set<String> snapshot = cache.keySet();
        // Release background thread and wait for it to finish.
        latch.countDown();
        adder.join();
        // Snapshot must NOT contain the key added after it was taken.
        assertFalse(snapshot.contains("later"), "Snapshot must not include keys added after capture");
        // Verify that a fresh keySet now sees the new entry.
        assertTrue(cache.keySet().contains("later"));
    }

//     @Test
//     void keySetNullCacheFieldThrowsNPE() throws Exception {
//         // Use reflection to set the internal cache field to null.
//         Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//         cacheField.setAccessible(true);
//         cacheField.set(cache, null);
//         assertThrows(NullPointerException.class, () -> cache.keySet(), "Calling keySet when internal cache is null should throw NPE");
//     }

    @Test
    void keySetNodeWithNullKeyWhenConcurrentSetDisallowsNull() throws Exception {
        // Insert a null key (the cache API permits it). Some ConcurrentSet implementations
        // reject null, causing NPE when keySet tries to add it.
        cache.put(null, 123);
        // The behaviour depends on the concrete ConcurrentSet; we assert that an exception is thrown.
        assertThrows(RuntimeException.class, () -> cache.keySet(), "keySet should propagate exception when ConcurrentSet cannot accept null key");
    }

    @Test
    void keySetKeyWithFaultyHashCode() {
        class FaultyKey {

            @Override
            public int hashCode() {
                throw new RuntimeException("hashCode failure");
            }

            @Override
            public boolean equals(Object o) {
                return this == o;
            }
        }
        FaultyKey badKey = new FaultyKey();
        // cast to bypass generic compile‑time checks
        cache.put(((String) (Object) (badKey)), 1);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.keySet(), "Exception from faulty key's hashCode should propagate");
        assertTrue(ex.getMessage().contains("hashCode failure"));
    }

//     @Test
//     void keySetConcurrentMapIterationThrowsRuntimeException() throws Exception {
//         // Create a mock ConcurrentMap whose values() iterator throws.
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<String, ThreadedLRUCacheStrategy.Node<String, Integer>> throwingMap = mock(ConcurrentMap.class);
//         when(throwingMap.values()).thenAnswer(invocation -> {
//             Collection<ThreadedLRUCacheStrategy.Node<String, Integer>> coll = mock(Collection.class);
//             when(coll.iterator()).thenThrow(new RuntimeException("iteration failure"));
//             return coll;
//         });
//         // Inject the mock into the cache.
//         Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//         cacheField.setAccessible(true);
//         cacheField.set(cache, throwingMap);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.keySet(), "Exception from iterating over cache.values() should propagate");
//         assertTrue(ex.getMessage().contains("iteration failure"));
//     }

    @ParameterizedTest
    @MethodSource("simpleKeySetProvider")
    void keySetParameterized(Map<String, Integer> input, Set<String> expected) {
        cache.putAll(input);
        assertEquals(expected, cache.keySet());
    }
}