package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.mockito.Mockito.*;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_equals_Test {

    private TestMap<String, String> mapUnderTest;

    private Map<String, String> otherMap;

    /**
     * Concrete implementation used for normal testing – delegates to a plain {@link ConcurrentHashMap}.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Overrides {@code entrySet()} to return {@code null}. Triggers NPE in {@code equals}.
     */
    private static class NullEntrySetMap<K, V> extends TestMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return null;
        }
    }

    /**
     * Overrides {@code entrySet()} to return a set that contains a single {@code null} element.
     */
    private static class NullEntryMap<K, V> extends TestMap<K, V> {

        private final Set<Entry<K, V>> faultySet;

        NullEntryMap(Set<Entry<K, V>> faultySet) {
            super();
            this.faultySet = faultySet;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return faultySet;
        }
    }

    /**
     * Overrides {@code entrySet()} to return a set whose iterator throws {@link ConcurrentModificationException}.
     */
    private static class CmeEntrySetMap<K, V> extends TestMap<K, V> {

        private final Set<Entry<K, V>> cmeSet;

        CmeEntrySetMap(Set<Entry<K, V>> cmeSet) {
            super();
            this.cmeSet = cmeSet;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return cmeSet;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        mapUnderTest = new TestMap<>();
        otherMap = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear maps to avoid cross‑test contamination.
        mapUnderTest.clear();
        otherMap.clear();
    }

    @Test
    void equalsSameInstance_returnsTrue() {
        assertTrue(mapUnderTest.equals(mapUnderTest), "Map should be equal to itself");
    }

    @Test
    void equalsWithNonMapObject_returnsFalse() {
        Object notAMap = "I am not a map";
        assertFalse(mapUnderTest.equals(notAMap), "Map should not be equal to a non‑Map object");
    }

    @Test
    void equalsDifferentSize_returnsFalse() {
        mapUnderTest.put("a", "1");
        otherMap.put("a", "1");
        // extra entry
        otherMap.put("b", "2");
        assertFalse(mapUnderTest.equals(otherMap), "Maps of different sizes must not be equal");
    }

    @Test
    void equalsMissingKey_returnsFalse() {
        mapUnderTest.put("a", "1");
        // same value but different key
        otherMap.put("b", "1");
        assertFalse(mapUnderTest.equals(otherMap), "Maps missing a key should not be equal");
    }

    @Test
    void equalsDifferentValueForSameKey_returnsFalse() {
        mapUnderTest.put("a", "1");
        // same key, different value
        otherMap.put("a", "2");
        assertFalse(mapUnderTest.equals(otherMap), "Maps with different values for the same key must not be equal");
    }

    @Test
    void equalsAllMatchingIncludingNulls_returnsTrue() {
        // Populate both maps with identical content, including null key/value.
        mapUnderTest.put(null, "nullKey");
        mapUnderTest.put("nullValue", null);
        mapUnderTest.put("bothNull", null);
        mapUnderTest.put("k1", "v1");
        otherMap.put(null, "nullKey");
        otherMap.put("nullValue", null);
        otherMap.put("bothNull", null);
        otherMap.put("k1", "v1");
        assertTrue(mapUnderTest.equals(otherMap), "Maps with identical entries (including nulls) must be equal");
    }

    @Test
    void equalsWithNullKeyButDifferentValue_returnsFalse() {
        mapUnderTest.put(null, "value1");
        // same null key, different value
        otherMap.put(null, "value2");
        assertFalse(mapUnderTest.equals(otherMap), "Maps with same null key but different values must not be equal");
    }

    /**
     * Simulates a concurrent modification while {@code equals} iterates over the
     * entry set. The iterator throws {@link ConcurrentModificationException},
     * which must propagate out of the method.
     */
    @Test
    void equalsWhenEntrySetIteratorThrowsCME_propagatesException() {
        // Prepare a mock iterator that throws CME on the first call to next()
        Iterator<Map.Entry<String, String>> mockIter = mock(Iterator.class);
        when(mockIter.hasNext()).thenReturn(true);
        when(mockIter.next()).thenThrow(new ConcurrentModificationException());
        // Mock a Set that returns the above iterator
        Set<Map.Entry<String, String>> mockSet = mock(Set.class);
        when(mockSet.iterator()).thenReturn(mockIter);
        // Use the custom map that delegates to the mocked entrySet()
        CmeEntrySetMap<String, String> cmeMap = new CmeEntrySetMap<>(mockSet);
        // Ensure size() matches the other map (both contain one element)
        cmeMap.put("k", "v");
        otherMap.put("k", "v");
        assertThrows(ConcurrentModificationException.class, () -> cmeMap.equals(otherMap), "ConcurrentModificationException should be propagated by equals()");
    }

    /**
     * {@code entrySet()} returns {@code null}. The enhanced for‑loop in {@code equals}
     * dereferences the result, leading to a {@link NullPointerException}.
     */
    @Test
    void equalsWhenEntrySetIsNull_throwsNullPointerException() {
        NullEntrySetMap<String, String> nullSetMap = new NullEntrySetMap<>();
        nullSetMap.put("a", "1");
        otherMap.put("a", "1");
        assertThrows(NullPointerException.class, () -> nullSetMap.equals(otherMap), "A null entrySet should cause NullPointerException in equals()");
    }

    /**
     * {@code entrySet()} returns a set that contains a {@code null} element.
     * During iteration {@code equals} tries to call {@code entry.getKey()}, which
     * results in a {@link NullPointerException}.
     */
    @Test
    void equalsWhenEntrySetContainsNullEntry_throwsNullPointerException() {
        // Create a set with a single null element
        Set<Map.Entry<String, String>> setWithNull = Collections.singleton(null);
        NullEntryMap<String, String> nullEntryMap = new NullEntryMap<>(setWithNull);
        // Populate the map so that size() matches the other map
        nullEntryMap.put("x", "y");
        otherMap.put("x", "y");
        assertThrows(NullPointerException.class, () -> nullEntryMap.equals(otherMap), "A null entry inside entrySet should cause NullPointerException in equals()");
    }
}