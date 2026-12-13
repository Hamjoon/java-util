package com.cedarsoftware.util;

import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CompactSet}'s {@code toString()} implementation.
 */
@ExtendWith(MockitoExtension.class)
class CompactSet_toString_Test {

    /**
     * Minimal wrapper around a {@link java.util.Map} that mimics the API used by
     * {@link CompactSet}. Only the methods exercised by the tests are provided.
     *
     * @param <K> key type
     * @param <V> value type
     */
    static class CompactMap<K, V> {

        private final Map<K, V> backingMap;

        CompactMap(Map<K, V> backingMap) {
            this.backingMap = backingMap;
        }

        public V put(K key, V value) {
            return backingMap.put(key, value);
        }

        public V remove(Object key) {
            return backingMap.remove(key);
        }

        public boolean containsKey(Object key) {
            return backingMap.containsKey(key);
        }

        public Set<K> keySet() {
            return backingMap.keySet();
        }

        public int size() {
            return backingMap.size();
        }

        public void clear() {
            backingMap.clear();
        }
    }

    /**
     * Provides test data derived from the supplied JSON:
     * <ul>
     *   <li>Empty set → "[]"</li>
     *   <li>Single element set containing "a" → "[a]"</li>
     * </ul>
     */
    private static Stream<Arguments> provideToStringCases() {
        return Stream.of(
                Arguments.of(new CompactSet<String>(), "[]", "Empty Set"),
                Arguments.of(createSetWithElements("a"), "[a]", "Single Element")
        );
    }

    /**
     * Helper that creates a {@link CompactSet} and adds the supplied elements.
     */
    private static CompactSet<String> createSetWithElements(String... elements) {
        CompactSet<String> set = new CompactSet<>();
        for (String e : elements) {
            set.add(e);
        }
        return set;
    }

    @Test
    void emptySetToString() {
        Set<String> set = new CompactSet<>();
        assertTrue(set.isEmpty(), "Set should be empty");
        assertEquals("[]", set.toString(), "Empty set must be represented as []");
    }

    @Test
    void insertionOrderToString() {
        // Build a CompactSet that preserves insertion order
        CompactSet<String> set = CompactSet.<String>builder().insertionOrder().build();
        set.add("b");
        set.add("a");
        set.add("c");
        // Insertion order → iteration order → toString order
        assertEquals("[b, a, c]", set.toString(),
                "Insertion‑ordered set should retain the order of insertion");
    }

    @Test
    void sortedOrderToString() {
        // Build a CompactSet that sorts its elements
        CompactSet<String> set = CompactSet.<String>builder().sortedOrder().build();
        set.add("b");
        set.add("a");
        set.add("c");
        // Sorted order → natural ordering of strings
        assertEquals("[a, b, c]", set.toString(),
                "Sorted set should present elements in natural order");
    }

    @Test
    void caseInsensitiveInsertionOrderToString() {
        // Case‑insensitive set with insertion ordering
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false)
                .insertionOrder()
                .build();
        // First insertion wins; second is considered duplicate
        set.add("Apple");
        // duplicate, ignored
        set.add("apple");
        // The underlying map keeps the first key ("Apple")
        assertEquals(1, set.size(),
                "Duplicate (case‑insensitive) element must not increase size");
        assertEquals("[Apple]", set.toString(),
                "Case‑insensitive set should contain only the first inserted key");
    }

    @Test
    void constructFromCollectionToString() {
        // Use the public constructor that accepts a collection
        Set<String> source = Set.of("x", "y", "z");
        CompactSet<String> set = new CompactSet<>(source);
        // The order of a Set.of() is unspecified, but the string must contain the three elements.
        String result = set.toString();
        // Verify that the result starts with '[' and ends with ']' and contains all elements.
        assertTrue(result.startsWith("[") && result.endsWith("]"),
                "Result should be wrapped in brackets");
        assertTrue(result.contains("x") && result.contains("y") && result.contains("z"),
                "All inserted elements must appear in the string representation");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideToStringCases")
    void jsonBasedToStringTests(Set<String> set, String expected, String description) {
        // The description is only used for the test name; the assertion checks the contract.
        assertEquals(expected, set.toString(),
                () -> "toString() for case: " + description);
    }

    @Test
    void toStringUsesUnderlyingMap() throws Exception {
        // Create a mock CompactMap that returns a deterministic key set
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> mockMap = mock(CompactMap.class);
        Set<String> mockKeySet = new LinkedHashSet<>(Arrays.asList("alpha", "beta"));
        when(mockMap.keySet()).thenReturn(mockKeySet);
        // Instantiate a real CompactSet (uses its own internal map)
        CompactSet<String> set = new CompactSet<>();
        // Replace the private final 'map' field with the mock via reflection
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, mockMap);
        // Exercise the method under test
        String result = set.toString();
        // Verify that the result is exactly the toString() of the mocked key set
        assertEquals("[alpha, beta]", result,
                "toString() should delegate to map.keySet().toString()");
        // Ensure the mock was interacted with exactly once
        verify(mockMap, times(1)).keySet();
        verifyNoMoreInteractions(mockMap);
    }
}