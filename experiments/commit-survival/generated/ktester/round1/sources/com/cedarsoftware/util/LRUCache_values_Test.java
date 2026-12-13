import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.TestAbortedException;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@TestInstance(Lifecycle.PER_CLASS)
class LRUCache_values_Test {

//     private LRUCache<Integer, String> lruCache;

    class LocalCollidingKey {

        private final int id;

        LocalCollidingKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof LocalCollidingKey) && ((LocalCollidingKey) o).id == this.id;
        }

        @Override
        public String toString() {
            return "Key" + id;
        }
    }

    /**
     * Simple key class that deliberately collides on hashCode.
     */
//     class LocalCollidingKey {

        private final int id;

        LocalCollidingKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof LocalCollidingKey) && ((LocalCollidingKey) o).id == this.id;
        }

        @Override
        public String toString() {
            return "Key" + id;
        }
    }

    /**
     * Simple key class that deliberately collides on hashCode.
     */
    class CollidingKey {

        private final int id;

        CollidingKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CollidingKey) && ((CollidingKey) o).id == this.id;
        }

        @Override
        public String toString() {
            return "Key" + id;
        }
    }

//     class LocalCollidingKey {

        private final int id;

        LocalCollidingKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof LocalCollidingKey) && ((LocalCollidingKey) o).id == this.id;
        }

        @Override
        public String toString() {
            return "Key" + id;
        }
    }

    /**
     * Simple key class that deliberately collides on hashCode.
     */
    @AfterEach
    void teardownAfterEach() {
        // ensure the cache is cleared between tests to avoid cross‑test contamination
        if (lruCache != null) {
            lruCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the thread pool used by the threaded strategy (if any)
//         ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * ----------  helpers ---------- **
     */
//     static Stream<LRUCache.StrategyType> strategies() {
//         return Stream.of(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
//     }

//     void setUp(LRUCache.StrategyType strategy) {
//         // capacity 3 is enough to test eviction behaviour
//         lruCache = new LRUCache<>(3, strategy);
//     }

    // Helper to conditionally skip tests based on strategy
    private static void assumeTrue(boolean condition, String reason) {
        if (!condition) {
            throw new TestAbortedException(reason);
        }
    }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesReflectsCurrentCacheContent(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, "A");
//         lruCache.put(2, "B");
//         lruCache.put(3, "C");
//         Collection<String> values = lruCache.values();
//         // basic assertions on the view
//         Assertions.assertEquals(3, values.size(), "Values collection should have three elements");
//         Assertions.assertTrue(values.containsAll(Arrays.asList("A", "B", "C")));
//         // modify the underlying map and verify the view updates
//         // this will cause eviction of the least‑recently‑used entry
//         lruCache.put(4, "D");
//         // give the threaded strategy a moment to clean up (if applicable)
//         if (strategy == LRUCache.StrategyType.THREADED) {
//             try {
//                 Thread.sleep(200);
//             } catch (InterruptedException ignored) {
//                 Thread.currentThread().interrupt();
//             }
//         }
//         // after eviction, the collection view must reflect the new state
//         Assertions.assertEquals(3, values.size(), "Values collection should still report three elements after eviction");
//         Assertions.assertTrue(values.contains("D"));
//         // the evicted entry is key 2 (the LRU) – its value "B" must no longer be present
//         Assertions.assertFalse(values.contains("B"));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesCollectionSupportsRemoval(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(10, "X");
//         lruCache.put(20, "Y");
//         lruCache.put(30, "Z");
//         Collection<String> values = lruCache.values();
//         // remove a value via iterator
//         Iterator<String> it = values.iterator();
//         while (it.hasNext()) {
//             String v = it.next();
//             if ("Y".equals(v)) {
//                 // should remove the corresponding entry from the cache
//                 it.remove();
//                 break;
//             }
//         }
//         // verify map state reflects the removal
//         Assertions.assertEquals(2, lruCache.size());
//         Assertions.assertFalse(lruCache.containsKey(20));
//         Assertions.assertFalse(lruCache.containsValue("Y"));
//         Assertions.assertTrue(lruCache.containsKey(10));
//         Assertions.assertTrue(lruCache.containsKey(30));
//         Assertions.assertTrue(values.contains("X"));
//         Assertions.assertTrue(values.contains("Z"));
//         Assertions.assertFalse(values.contains("Y"));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesHandlesNulls(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(null, null);
//         lruCache.put(1, null);
//         lruCache.put(2, "two");
//         Collection<String> values = lruCache.values();
//         Assertions.assertEquals(3, values.size());
//         Assertions.assertTrue(values.contains(null));
//         Assertions.assertTrue(values.contains("two"));
//         // remove the null value via collection
//         Assertions.assertTrue(values.remove(null));
//         Assertions.assertEquals(2, lruCache.size());
//         Assertions.assertFalse(lruCache.containsKey(null));
//         Assertions.assertFalse(lruCache.containsValue(null));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesEmptyCacheReturnsEmptyCollection(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         Collection<String> values = lruCache.values();
//         Assertions.assertNotNull(values, "values() must never return null");
//         Assertions.assertTrue(values.isEmpty(), "Newly created cache should return an empty collection");
//         Assertions.assertEquals(0, values.size());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesNonEmptyCacheContainsInsertedValuesInInsertionOrder(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, "first");
//         lruCache.put(2, "second");
//         lruCache.put(3, "third");
//         Collection<String> values = lruCache.values();
//         Assertions.assertEquals(3, values.size());
//         // The contract of Map.values() does not guarantee order, but the underlying
//         // strategy returns a view that preserves LRU order. We verify the expected order.
//         Iterator<String> it = values.iterator();
//         Assertions.assertEquals("first", it.next());
//         Assertions.assertEquals("second", it.next());
//         Assertions.assertEquals("third", it.next());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesReflectsLiveChanges(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, "A");
//         lruCache.put(2, "B");
//         Collection<String> values = lruCache.values();
//         // add new entry
//         lruCache.put(3, "C");
//         Assertions.assertTrue(values.contains("C"));
//         Assertions.assertEquals(3, values.size());
//         // update existing entry
//         lruCache.put(2, "B-updated");
//         Assertions.assertTrue(values.contains("B-updated"));
//         Assertions.assertFalse(values.contains("B"));
//         Assertions.assertEquals(3, values.size());
//         // remove an entry
//         lruCache.remove(1);
//         Assertions.assertFalse(values.contains("A"));
//         Assertions.assertEquals(2, values.size());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesAfterClearReturnsEmptyCollection(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, "x");
//         lruCache.put(2, "y");
//         lruCache.clear();
//         Collection<String> values = lruCache.values();
//         Assertions.assertTrue(values.isEmpty());
//         Assertions.assertEquals(0, values.size());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesWithNullValuesIncludesNullElement(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, null);
//         lruCache.put(2, "not-null");
//         Collection<String> values = lruCache.values();
//         Assertions.assertEquals(2, values.size());
//         Assertions.assertTrue(values.contains(null));
//         Assertions.assertTrue(values.contains("not-null"));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesReturnsSameCollectionAsUnderlyingLockingStrategy(LRUCache.StrategyType strategy) throws Exception {
//         // Only applicable for LOCKING strategy
//         assumeTrue(strategy == LRUCache.StrategyType.LOCKING, "Test only for LOCKING strategy");
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         Collection<String> mockValues = new ArrayList<>(Arrays.asList("v1", "v2"));
//         when(mockMap.values()).thenReturn(mockValues);
//         setUp(strategy);
//         // Replace the internal strategy with the mock via reflection
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(lruCache, mockMap);
//         Collection<String> values = lruCache.values();
//         Assertions.assertSame(mockValues, values, "values() should return the exact collection from the underlying strategy");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesReturnsSameCollectionAsUnderlyingThreadedStrategy(LRUCache.StrategyType strategy) throws Exception {
//         // Only applicable for THREADED strategy
//         assumeTrue(strategy == LRUCache.StrategyType.THREADED, "Test only for THREADED strategy");
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         Collection<String> mockValues = new LinkedHashSet<>(Arrays.asList("t1", "t2"));
//         when(mockMap.values()).thenReturn(mockValues);
//         setUp(strategy);
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(lruCache, mockMap);
//         Collection<String> values = lruCache.values();
//         Assertions.assertSame(mockValues, values, "values() should return the exact collection from the threaded strategy");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesAfterShutdownThrowsIllegalStateException(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, "a");
//         lruCache.shutdown();
//         Assertions.assertThrows(IllegalStateException.class, () -> lruCache.values(), "Calling values() after shutdown should throw IllegalStateException");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesOrderAfterLRUEvictionReflectsCurrentCache(LRUCache.StrategyType strategy) throws InterruptedException {
//         setUp(strategy);
//         // capacity is 3 (set in setUp)
//         lruCache.put(1, "one");
//         lruCache.put(2, "two");
//         lruCache.put(3, "three");
//         // Access key 2 to make it most-recently used
//         lruCache.get(2);
//         // Insert fourth entry, causing eviction of the least-recently-used (key 1)
//         lruCache.put(4, "four");
//         // Give threaded strategy time to evict, if needed
//         if (strategy == LRUCache.StrategyType.THREADED) {
//             Thread.sleep(250);
//         }
//         Collection<String> values = lruCache.values();
//         Assertions.assertEquals(3, values.size());
//         // Expected order: most-recent -> least-recent: 4,2,3
//         Iterator<String> it = values.iterator();
//         Assertions.assertEquals("four", it.next());
//         Assertions.assertEquals("two", it.next());
//         Assertions.assertEquals("three", it.next());
//         Assertions.assertFalse(it.hasNext());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesViewConsistencyAcrossMultipleCalls(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, "A");
//         lruCache.put(2, "B");
//         Collection<String> view1 = lruCache.values();
//         Collection<String> view2 = lruCache.values();
//         // Both views should be equal initially
//         Assertions.assertEquals(view1, view2);
//         Assertions.assertEquals(2, view1.size());
//         // Add a new entry
//         lruCache.put(3, "C");
//         // Both previously obtained views must reflect the new entry
//         Assertions.assertEquals(3, view1.size());
//         Assertions.assertEquals(3, view2.size());
//         Assertions.assertTrue(view1.contains("C"));
//         Assertions.assertTrue(view2.contains("C"));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesIteratorRemoveReflectsCache(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, "alpha");
//         lruCache.put(2, "beta");
//         lruCache.put(3, "gamma");
//         Collection<String> values = lruCache.values();
//         Iterator<String> it = values.iterator();
//         while (it.hasNext()) {
//             String v = it.next();
//             if ("beta".equals(v)) {
//                 it.remove();
//                 break;
//             }
//         }
//         Assertions.assertEquals(2, lruCache.size());
//         Assertions.assertFalse(lruCache.containsKey(2));
//         Assertions.assertFalse(lruCache.containsValue("beta"));
//         Assertions.assertTrue(values.contains("alpha"));
//         Assertions.assertTrue(values.contains("gamma"));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesCollectionModificationThrowsUnsupportedOperationException(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, "one");
//         Collection<String> values = lruCache.values();
//         Assertions.assertThrows(UnsupportedOperationException.class, () -> values.add("new"));
//         Assertions.assertThrows(UnsupportedOperationException.class, () -> values.addAll(Arrays.asList("a", "b")));
//         Assertions.assertThrows(UnsupportedOperationException.class, values::clear);
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesAfterPutAllContainsAllValues(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         Map<Integer, String> source = new HashMap<>();
//         source.put(10, "ten");
//         source.put(20, "twenty");
//         source.put(30, "thirty");
//         lruCache.putAll(source);
//         Collection<String> values = lruCache.values();
//         Assertions.assertEquals(source.size(), values.size());
//         Assertions.assertTrue(values.containsAll(source.values()));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesWithDuplicateValuesReflectsDuplicates(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, "dup");
//         lruCache.put(2, "dup");
//         lruCache.put(3, "unique");
//         Collection<String> values = lruCache.values();
//         Assertions.assertEquals(3, values.size());
//         long dupCount = values.stream().filter("dup"::equals).count();
//         Assertions.assertEquals(2, dupCount, "Duplicate value should appear twice");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesWhenCacheCapacityIsZeroAlwaysEmpty(LRUCache.StrategyType strategy) {
//         // capacity 0 cache
//         lruCache = new LRUCache<>(0, strategy);
//         lruCache.put(1, "a");
//         lruCache.put(2, "b");
//         Collection<String> values = lruCache.values();
//         Assertions.assertTrue(values.isEmpty(), "Cache with capacity 0 must always return empty collection");
//         Assertions.assertEquals(0, lruCache.size());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesWithCollidingHashCodesHandlesBothEntries(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         // Two distinct keys with same hashCode
//         class LocalCollidingKey {
// 
//             private final int id;
// 
//             LocalCollidingKey(int id) {
//                 this.id = id;
//             }
// 
//             @Override
//             public int hashCode() {
//                 return 42;
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 return (o instanceof LocalCollidingKey) && ((LocalCollidingKey) o).id == this.id;
//             }
// 
//             @Override
//             public String toString() {
//                 return "Key" + id;
//             }
//         }
//         LocalCollidingKey k1 = new LocalCollidingKey(1);
//         LocalCollidingKey k2 = new LocalCollidingKey(2);
//         // Use raw LRUCache with Object keys to avoid generic type mismatch
//         @SuppressWarnings("unchecked")
//         LRUCache<Object, String> cache = new LRUCache<>(3, strategy);
//         cache.put(k1, "v1");
//         cache.put(k2, "v2");
//         Collection<String> values = cache.values();
//         Assertions.assertEquals(2, values.size());
//         Assertions.assertTrue(values.containsAll(Arrays.asList("v1", "v2")));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesThrowsNullPointerExceptionWhenUnderlyingStrategyIsNull(LRUCache.StrategyType strategy) throws Exception {
//         setUp(strategy);
//         // Force internal strategy to null via reflection
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(lruCache, null);
//         Assertions.assertThrows(NullPointerException.class, () -> lruCache.values(), "Calling values() with a null internal strategy should throw NPE");
//     }
}