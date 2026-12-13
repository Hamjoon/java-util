import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_keySet_Test {

//     private ThreadedLRUCacheStrategy<Integer, String> cache;

    class CustomKey {

        final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && Objects.equals(id, ((CustomKey) o).id);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }

        @Override
        public String toString() {
            return "CustomKey{" + id + '}';
        }
    }

    /**
     * Simple custom key used in a few tests.
     */
//     class CustomKey {

        final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && Objects.equals(id, ((CustomKey) o).id);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }

        @Override
        public String toString() {
            return "CustomKey{" + id + '}';
        }
    }

//     class CustomKey {

        final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && Objects.equals(id, ((CustomKey) o).id);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }

        @Override
        public String toString() {
            return "CustomKey{" + id + '}';
        }
    }

    /**
     * Create a fresh cache instance before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMillis = 50 (both satisfy constructor validation)
//         cache = new ThreadedLRUCacheStrategy<>(5, 50);
    }

    /**
     * Clear the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        cache.clear();
    }

    /**
     * Utility method to set a private final field via reflection.
     *
     * @param target
     * 		the object whose field should be modified
     * @param fieldName
     * 		name of the field
     * @param value
     * 		new value to assign
     * @throws Exception
     * 		if reflection fails
     */
    private static void setFinalField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void keySetReturnsAllInsertedKeys() {
        // given
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        // when
        Set<Integer> keys = cache.keySet();
        // then
        assertEquals(3, keys.size(), "keySet should contain three elements");
        assertTrue(keys.containsAll(Set.of(1, 2, 3)), "keySet should contain the inserted keys");
    }

    @Test
    void keySetIsUnmodifiable() {
        // given
        cache.put(10, "ten");
        Set<Integer> keys = cache.keySet();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> keys.add(99), "keySet should be unmodifiable – add operation must throw");
        assertThrows(UnsupportedOperationException.class, () -> keys.remove(10), "keySet should be unmodifiable – remove operation must throw");
        assertThrows(UnsupportedOperationException.class, () -> keys.clear(), "keySet should be unmodifiable – clear operation must throw");
    }

    @Test
    void keySetHandlesNullKey() {
        // given
        cache.put(null, "nullValue");
        cache.put(5, "five");
        // when
        Set<Integer> keys = cache.keySet();
        // then
        assertEquals(2, keys.size(), "keySet should contain both the null key and the non‑null key");
        assertTrue(keys.contains(null), "keySet must contain the null key");
        assertTrue(keys.contains(5), "keySet must contain the non‑null key");
    }

    @Test
    void keySetReflectsCurrentStateAfterRemoval() {
        // given
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        // remove one entry
        cache.remove(2);
        // when
        Set<Integer> keys = cache.keySet();
        // then
        assertEquals(2, keys.size(), "keySet should reflect the removal");
        assertTrue(keys.contains(1));
        assertTrue(keys.contains(3));
        assertFalse(keys.contains(2));
    }

    @Test
    void keySetIsConsistentAcrossMultipleCalls() {
        // given
        cache.put(7, "seven");
        cache.put(8, "eight");
        // when
        Set<Integer> firstCall = cache.keySet();
        Set<Integer> secondCall = cache.keySet();
        // then
        assertEquals(firstCall, secondCall, "Multiple calls to keySet should return equal sets");
        assertTrue(firstCall instanceof Set, "Returned object must be a Set");
        assertTrue(Collections.unmodifiableSet(firstCall).equals(firstCall), "Returned set must already be unmodifiable");
    }

    @Test
    void keySetEmptyCacheReturnsEmptyUnmodifiableSet() {
        // cache is freshly created and empty
        Set<Integer> keys = cache.keySet();
        assertTrue(keys.isEmpty(), "keySet of an empty cache must be empty");
        assertThrows(UnsupportedOperationException.class, () -> keys.add(1), "Returned set must be unmodifiable");
    }

    @Test
    void keySetSingleEntry() {
        cache.put(42, "answer");
        Set<Integer> keys = cache.keySet();
        assertEquals(1, keys.size(), "Exactly one key expected");
        assertTrue(keys.contains(42), "The set must contain the inserted key");
    }

    @Test
    void keySetMultipleEntriesOrderIrrelevant() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        Set<Integer> keys = cache.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(Set.of(1, 2, 3)));
    }

    @Test
    void keySetUnmodifiableAddThrows() {
        cache.put(1, "one");
        Set<Integer> keys = cache.keySet();
        assertThrows(UnsupportedOperationException.class, () -> keys.add(99));
    }

    @Test
    void keySetDoesNotReflectLaterMutations() {
        cache.put(10, "ten");
        cache.put(20, "twenty");
        Set<Integer> snapshot = cache.keySet();
        // mutate after snapshot
        cache.put(30, "thirty");
        // snapshot must stay unchanged
        assertEquals(2, snapshot.size());
        assertTrue(snapshot.containsAll(Set.of(10, 20)));
        assertFalse(snapshot.contains(30));
    }

    @Test
    void keySetReflectsRemovalsPerformedBeforeCall() {
        cache.put(100, "a");
        cache.put(200, "b");
        cache.put(300, "c");
        cache.remove(200);
        Set<Integer> keys = cache.keySet();
        assertEquals(2, keys.size());
        assertTrue(keys.containsAll(Set.of(100, 300)));
        assertFalse(keys.contains(200));
    }

    @Test
    void keySetAfterClearReturnsEmptyUnmodifiableSet() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.clear();
        Set<Integer> keys = cache.keySet();
        assertTrue(keys.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> keys.add(1));
    }

    @Test
    void keySetDuplicateKeyAppearsOnlyOnce() {
        cache.put(7, "first");
        // duplicate key, new value
        cache.put(7, "second");
        Set<Integer> keys = cache.keySet();
        assertEquals(1, keys.size());
        assertTrue(keys.contains(7));
    }

    @Test
    void keySetSizeEqualsCapacityWhenFullyPopulated() {
        int capacity = cache.getCapacity();
        for (int i = 0; i < capacity; i++) {
            cache.put(i, "val" + i);
        }
        Set<Integer> keys = cache.keySet();
        assertEquals(capacity, keys.size(), "keySet size must equal cache capacity");
        for (int i = 0; i < capacity; i++) {
            assertTrue(keys.contains(i));
        }
    }

//     @Test
//     void keySetWorksWithCustomKeyObjects() {
//         // custom key with proper equals/hashCode
//         class CustomKey {
// 
//             final String id;
// 
//             CustomKey(String id) {
//                 this.id = id;
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 return (o instanceof CustomKey) && Objects.equals(id, ((CustomKey) o).id);
//             }
// 
//             @Override
//             public int hashCode() {
//                 return Objects.hashCode(id);
//             }
// 
//             @Override
//             public String toString() {
//                 return "CustomKey{" + id + '}';
//             }
//         }
//         ThreadedLRUCacheStrategy<CustomKey, String> customCache = new ThreadedLRUCacheStrategy<>(5, 50);
//         CustomKey k1 = new CustomKey("A");
//         CustomKey k2 = new CustomKey("B");
//         CustomKey k3 = new CustomKey("C");
//         customCache.put(k1, "v1");
//         customCache.put(k2, "v2");
//         customCache.put(k3, "v3");
//         Set<CustomKey> keys = customCache.keySet();
//         assertEquals(3, keys.size());
//         assertTrue(keys.containsAll(Set.of(k1, k2, k3)));
//         assertThrows(UnsupportedOperationException.class, () -> keys.add(new CustomKey("D")));
//     }

    @Test
    void keySetThrowsNPEWhenNullKeyInsertedAndConcurrentSetDisallowsNull() {
        // According to the JSON spec, this scenario should raise NPE.
        // The cache permits null keys, but the underlying set implementation may reject them.
        cache.put(null, "nullValue");
        assertThrows(NullPointerException.class, () -> cache.keySet(), "keySet should propagate NullPointerException when a null key is present");
    }

//     @Test
//     void keySetThrowsNPEWhenInternalCacheIsNull() throws Exception {
//         // Use reflection to nullify the private final field `cache`
//         Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//         cacheField.setAccessible(true);
//         cacheField.set(cache, null);
//         assertThrows(NullPointerException.class, () -> cache.keySet(), "Calling keySet when internal cache map is null must throw NPE");
//     }

//     @Test
//     void keySetThrowsNPEWhenNodeValueIsNull() throws Exception {
//         // Insert a normal entry first
//         cache.put(1, "one");
//         // Replace the map entry's value with null via reflection
//         Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//         cacheField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Integer, ThreadedLRUCacheStrategy.Node<Integer, String>> internalMap = (ConcurrentMap<Integer, ThreadedLRUCacheStrategy.Node<Integer, String>>) cacheField.get(cache);
//         // now the node for key 1 is null
//         internalMap.put(1, null);
//         assertThrows(NullPointerException.class, () -> cache.keySet(), "Iterating over a null node should result in NPE");
//     }

    @Test
    void iteratorRemoveOnReturnedSetThrowsUnsupportedOperationException() {
        cache.put(1, "one");
        Set<Integer> keys = cache.keySet();
        Iterator<Integer> it = keys.iterator();
        assertTrue(it.hasNext());
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove must throw UnsupportedOperationException for unmodifiable set");
    }
}