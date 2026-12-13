import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_equals_Test {

    private static final int CAPACITY = 10;

//     private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Simple subclass of {@link HashMap} used in a few providers.
     */
    static class CustomMapSubclass<K, V> extends HashMap<K, V> {
    }

    /**
     * Subclass that deliberately returns {@code null} from {@code entrySet()}.
     */
//     static class NullEntrySetCache<K, V> extends LockingLRUCacheStrategy<K, V> {

        NullEntrySetCache(int capacity) {
            super(capacity);
        }

//         @Override
//         public Set<Map.Entry<K, V>> entrySet() {
//             // simulate a buggy implementation
//             return null;
//         }
    }

    /**
     * Map whose {@code entrySet()} method throws an {@link IllegalStateException}.
     */
    static class ExceptionEntrySetMap<K, V> extends HashMap<K, V> {

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            throw new IllegalStateException("entrySet failure");
        }
    }

    /**
     * Subclass whose {@code entrySet()} returns a {@link Set} whose {@code equals}
     * method throws {@link UnsupportedOperationException}.
     */
    static class EqualsThrowingSet<E> implements Set<E> {

        @Override
        public boolean equals(Object o) {
            throw new UnsupportedOperationException("equals not supported");
        }

        // Minimal stub implementations – the test never reaches them.
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    /**
     * Cache whose {@code entrySet()} returns a set whose {@code equals}
     * throws {@link UnsupportedOperationException}.
     */
//     static class EqualsThrowingCache<K, V> extends LockingLRUCacheStrategy<K, V> {

        EqualsThrowingCache(int capacity) {
            super(capacity);
        }

//         @Override
//         public Set<Map.Entry<K, V>> entrySet() {
//             @SuppressWarnings("unchecked")
//             Set<Map.Entry<K, V>> set = (Set<Map.Entry<K, V>>) (Set<?>) new EqualsThrowingSet<>();
//             return set;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test
//         cache = new LockingLRUCacheStrategy<>(CAPACITY);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        cache = null;
    }

    private static Stream<Arguments> selfEqualityProvider() {
        return Stream.of(Arguments.of("sameInstance", true));
    }

    private static Stream<Arguments> nullAndTypeMismatchProvider() {
        return Stream.of(Arguments.of(null, false), Arguments.of("some string", false));
    }

    private static Stream<Arguments> equalityWithOtherMapProvider() {
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        Map<String, Integer> linkedMap = new LinkedHashMap<>();
        linkedMap.put("b", 2);
        // reverse order – should not matter
        linkedMap.put("a", 1);
        Map<String, Integer> customMap = new CustomMapSubclass<>();
        customMap.putAll(hashMap);
        return Stream.of(Arguments.of(hashMap, true), Arguments.of(linkedMap, true), Arguments.of(customMap, true));
    }

    private static Stream<Arguments> inequalityWithOtherMapProvider() {
        Map<String, Integer> diffValue = new HashMap<>();
        diffValue.put("a", 1);
        // different value for "b"
        diffValue.put("b", 3);
        Map<String, Integer> missingKey = new HashMap<>();
        // "b" missing
        missingKey.put("a", 1);
        Map<String, Integer> extraKey = new HashMap<>();
        extraKey.put("a", 1);
        extraKey.put("b", 2);
        // extra entry
        extraKey.put("c", 3);
        return Stream.of(Arguments.of(diffValue, false), Arguments.of(missingKey, false), Arguments.of(extraKey, false));
    }

    private static Stream<Arguments> emptyCacheEqualityProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap(), true), Arguments.of(Collections.singletonMap("x", 10), false));
    }

    private static Stream<Arguments> nullKeyValueEqualityProvider() {
        Map<Object, Object> nullEntry = new HashMap<>();
        nullEntry.put(null, null);
        Map<Object, Object> nullKeyDiffValue = new HashMap<>();
        nullKeyDiffValue.put(null, "different");
        return Stream.of(Arguments.of(nullEntry, true), Arguments.of(nullKeyDiffValue, false));
    }

    private static Stream<Arguments> differentKeyTypesInequalityProvider() {
        Map<Integer, String> intKeyMap = new HashMap<>();
        intKeyMap.put(1, "one");
        Map<String, String> stringKeyMap = new HashMap<>();
        stringKeyMap.put("1", "one");
        // cache will contain Integer key 1, other uses String "1"
        return Stream.of(Arguments.of(intKeyMap, false));
    }

    private static Stream<Arguments> concurrentAndUnmodifiableProvider() {
        Map<String, Integer> concurrent = new ConcurrentHashMap<>();
        concurrent.put("a", 1);
        concurrent.put("b", 2);
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>(concurrent));
        return Stream.of(Arguments.of(concurrent, true), Arguments.of(unmodifiable, true));
    }

    @Test
    void equalsSameInstance_returnsTrue() {
        assertTrue(cache.equals(cache), "Cache should be equal to itself");
    }

    @Test
    void equalsNull_returnsFalse() {
        assertFalse(cache.equals(null), "Cache should not be equal to null");
    }

    @Test
    void equalsNonMapObject_returnsFalse() {
        String notAMap = "I am not a map";
        assertFalse(cache.equals(notAMap), "Cache should not be equal to an object that is not a Map");
    }

    @Test
    void equalsMapWithSameEntries_returnsTrue() {
        Map<String, Integer> other = new HashMap<>();
        other.put("one", 1);
        other.put("two", 2);
        other.put("three", 3);
        assertTrue(cache.equals(other), "Cache should be equal to another map with the same entries");
        // Symmetry check
        assertTrue(other.equals(cache), "Other map should be equal to the cache (via Map.equals implementation)");
    }

    @Test
    void equalsMapWithDifferentEntries_returnsFalse() {
        Map<String, Integer> other = new HashMap<>();
        other.put("one", 1);
        other.put("two", 2);
        // different entry set
        other.put("four", 4);
        assertFalse(cache.equals(other), "Cache should not be equal to a map with different entries");
    }

    @Test
    void equalsEmptyMapWhenBothEmpty_returnsTrue() {
        cache.clear();
        Map<String, Integer> other = new HashMap<>();
        assertTrue(cache.equals(other), "Two empty maps should be equal");
    }

    @Test
    void equalsMapWithNullKeyAndValue_returnsTrue() {
        cache.clear();
        cache.put(null, null);
        Map<String, Integer> other = new HashMap<>();
        other.put(null, null);
        assertTrue(cache.equals(other), "Cache with a null key/value should equal a map with the same null entry");
    }

    @ParameterizedTest(name = "[{index}] Self Equality – {0}")
    @MethodSource("selfEqualityProvider")
    void selfEquality(String description, boolean expected) {
        // The only valid value for this group is the same instance.
        assertTrue(cache.equals(cache), "Cache must be equal to itself");
    }

    @ParameterizedTest(name = "[{index}] Null and Type Mismatch – {0}")
    @MethodSource("nullAndTypeMismatchProvider")
    void nullAndTypeMismatch(Object other, boolean expected) {
        assertEquals(expected, cache.equals(other), "Equality with null or non‑Map should return false");
    }

    @ParameterizedTest(name = "[{index}] Equality with other Map – {0}")
    @MethodSource("equalityWithOtherMapProvider")
    void equalityWithOtherMap(Map<String, Integer> other, boolean expected) {
        cache.clear();
        cache.putAll(other);
        assertEquals(expected, cache.equals(other), "Cache should be equal to other map with identical entries");
    }

    @ParameterizedTest(name = "[{index}] Inequality with other Map – {0}")
    @MethodSource("inequalityWithOtherMapProvider")
    void inequalityWithOtherMap(Map<String, Integer> other, boolean expected) {
        // Cache already contains {"one"=1,"two"=2,"three"=3}
        assertEquals(expected, cache.equals(other), "Cache should not be equal to a map with differing entries");
    }

    @ParameterizedTest(name = "[{index}] Empty Cache Equality – {0}")
    @MethodSource("emptyCacheEqualityProvider")
    void emptyCacheEquality(Map<String, Integer> other, boolean expected) {
        cache.clear();
        assertEquals(expected, cache.equals(other), "Empty cache equality semantics");
    }

    @ParameterizedTest(name = "[{index}] Null Key/Value Equality – {0}")
    @MethodSource("nullKeyValueEqualityProvider")
    void nullKeyValueEquality(Map<Object, Object> other, boolean expected) {
        cache.clear();
        cache.put(null, null);
        assertEquals(expected, cache.equals(other), "Equality when cache contains a null key/value");
    }

    @Test
    void differentKeyTypesInequality() {
        cache.clear();
        // Integer key/value
        cache.put(1, 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("1", 1);
        assertFalse(cache.equals(other), "Different key types should make the maps unequal");
    }

    @ParameterizedTest(name = "[{index}] Equality with Concurrent/Unmodifiable Map – {0}")
    @MethodSource("concurrentAndUnmodifiableProvider")
    void equalityWithConcurrentAndUnmodifiable(Map<String, Integer> other, boolean expected) {
        cache.clear();
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(expected, cache.equals(other), "Equality should work with ConcurrentHashMap and unmodifiable maps");
    }

//     @Test
//     void cacheEntrySetReturnsNull_throwsNPE() {
//         LockingLRUCacheStrategy<String, Integer> buggyCache = new NullEntrySetCache<>(CAPACITY);
//         Map<String, Integer> other = new HashMap<>();
//         other.put("x", 1);
//         assertThrows(NullPointerException.class, () -> buggyCache.equals(other), "When entrySet() returns null, equals should throw NPE");
//     }

    @Test
    void otherMapEntrySetThrowsException_propagates() {
        ExceptionEntrySetMap<String, Integer> badMap = new ExceptionEntrySetMap<>();
        badMap.put("a", 1);
        assertThrows(IllegalStateException.class, () -> cache.equals(badMap), "Exception from other.map.entrySet() must propagate");
    }

//     @Test
//     void cacheEntrySetEqualsThrowsException_propagates() {
//         LockingLRUCacheStrategy<String, Integer> badCache = new EqualsThrowingCache<>(CAPACITY);
//         Map<String, Integer> other = new HashMap<>();
//         other.put("x", 1);
//         assertThrows(UnsupportedOperationException.class, () -> badCache.equals(other), "Exception from entrySet().equals() must propagate");
//     }
}