package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.util.ConcurrentModificationException;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_equals_Test {

    private static Stream<Arguments> simpleBooleanScenarios() {
        return Stream.of(// same instance (already covered above but kept for completeness)
        Arguments.of(new CaseInsensitiveMap<String, Integer>() {

            {
                put("x", 1);
            }
        }, null, true, "sameInstance"), // null argument
        Arguments.of(new CaseInsensitiveMap<String, Integer>() {

            {
                put("x", 1);
            }
        }, null, false, "null"), // non‑map argument
        Arguments.of(new CaseInsensitiveMap<String, Integer>() {

            {
                put("x", 1);
            }
        }, "plain String", false, "\"a plain String\""));
    }

    @Test
    void equalsSameInstance_returnsTrue() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        assertTrue(map.equals(map), "A map should be equal to itself");
    }

    @Test
    void equalsDifferentType_returnsFalse() {
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("One", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("One", 1);
        assertFalse(ciMap.equals(other), "A CaseInsensitiveMap should not be equal to a plain Map");
    }

    @Test
    void equalsDifferentSize_returnsFalse() {
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("One", 1);
        map1.put("Two", 2);
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("One", 1);
        assertFalse(map1.equals(map2), "Maps with different sizes must not be equal");
    }

    @Test
    void equalsMissingKey_returnsFalse() {
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("One", 1);
        map1.put("Two", 2);
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("One", 1);
        // "Two" key is missing
        assertFalse(map1.equals(map2), "If a key is missing in the other map, equals must return false");
    }

    @Test
    void equalsDifferentValueForSameKey_returnsFalse() {
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("One", 1);
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        // different value
        map2.put("One", 2);
        assertFalse(map1.equals(map2), "Same key with different values must cause equals to return false");
    }

    @Test
    void equalsCaseInsensitiveStringKeys_returnsTrue() {
        CaseInsensitiveMap<String, String> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", "value");
        // Build a plain map with a different case for the key
        Map<String, String> other = new HashMap<>();
        other.put("key", "value");
        // The equals implementation should treat the string keys case‑insensitively
        assertTrue(map1.equals(other), "String keys should be compared without case sensitivity");
    }

    @Test
    void equalsNullValues_returnsTrue() {
        CaseInsensitiveMap<String, String> map1 = new CaseInsensitiveMap<>();
        map1.put("A", null);
        map1.put("B", "value");
        CaseInsensitiveMap<String, String> map2 = new CaseInsensitiveMap<>();
        // different case, null value
        map2.put("a", null);
        map2.put("b", "value");
        assertTrue(map1.equals(map2), "Maps with null values and case‑insensitive keys should be equal");
    }

    @Test
    void equalsWithNonStringKey_behavesNormally() {
        CaseInsensitiveMap<Integer, String> map1 = new CaseInsensitiveMap<>();
        map1.put(1, "one");
        map1.put(2, "two");
        CaseInsensitiveMap<Integer, String> map2 = new CaseInsensitiveMap<>();
        map2.put(1, "one");
        map2.put(2, "two");
        assertTrue(map1.equals(map2), "Non‑String keys should be compared using normal equality");
    }

    @Test
    void equalsNullArgument_returnsFalse() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        assertFalse(map.equals(null), "null is not a Map, should return false");
    }

    @Test
    void equalsNonMapArgument_returnsFalse() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        assertFalse(map.equals("I am not a map"), "Non‑Map argument should return false");
    }

    @Test
    void equalsEmptyMaps_returnsTrue() {
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        Map<String, Integer> hashMap = new HashMap<>();
        assertTrue(ciMap.equals(hashMap), "Two empty maps must be equal");
    }

    @Test
    void equalsHashMapSameEntriesDifferentKeyCase_returnsTrue() {
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Key", "value");
        Map<String, String> hashMap = new HashMap<>();
        // different case
        hashMap.put("key", "value");
        assertTrue(ciMap.equals(hashMap), "Case‑insensitive key comparison should succeed");
    }

    @Test
    void equalsHashMapSameKeyDifferentCaseAndDifferentValue_returnsFalse() {
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Key", "value1");
        Map<String, String> hashMap = new HashMap<>();
        // same logical key, different value
        hashMap.put("key", "value2");
        assertFalse(ciMap.equals(hashMap), "Different values for the same logical key must yield false");
    }

    @Test
    void equalsHashMapWithNullKeyAndNullValue_returnsTrue() {
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put(null, null);
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put(null, null);
        assertTrue(ciMap.equals(hashMap), "Maps with a null key/value pair should be equal");
    }

    @Test
    void equalsHashMapWithNullKeyNonNullValue_returnsFalse() {
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put(null, null);
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put(null, "something");
        assertFalse(ciMap.equals(hashMap), "Null key with differing values must return false");
    }

    @Test
    void equalsHashMapWithNonStringKey_returnsTrue() {
        CaseInsensitiveMap<Integer, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put(42, "answer");
        Map<Integer, String> hashMap = new HashMap<>();
        hashMap.put(42, "answer");
        assertTrue(ciMap.equals(hashMap), "Non‑String keys are compared normally");
    }

    @Test
    void equalsHashMapWithArrayValueSameReference_returnsTrue() {
        int[] sharedArray = new int[] { 1, 2, 3 };
        CaseInsensitiveMap<String, int[]> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("arr", sharedArray);
        Map<String, int[]> hashMap = new HashMap<>();
        // same reference
        hashMap.put("arr", sharedArray);
        assertTrue(ciMap.equals(hashMap), "Objects.equals on identical array references returns true");
    }

    @Test
    void equalsHashMapWithArrayValueDifferentInstancesSameContent_returnsFalse() {
        CaseInsensitiveMap<String, int[]> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("arr", new int[] { 1, 2, 3 });
        Map<String, int[]> hashMap = new HashMap<>();
        // different instance
        hashMap.put("arr", new int[] { 1, 2, 3 });
        assertFalse(ciMap.equals(hashMap), "Objects.equals on different array instances returns false");
    }

    @Test
    void equalsConcurrentModification_throwsConcurrentModificationException() {
        // Subject map with a single entry
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("one", 1);
        // Mocked Map that will throw CME during iteration
        @SuppressWarnings("unchecked")
        Map<String, Integer> mockMap = mock(Map.class);
        Set<Map.Entry<String, Integer>> mockEntrySet = mock(Set.class);
        Iterator<Map.Entry<String, Integer>> mockIterator = mock(Iterator.class);
        // size matches ciMap
        when(mockMap.size()).thenReturn(1);
        when(mockMap.entrySet()).thenReturn(mockEntrySet);
        when(mockEntrySet.iterator()).thenReturn(mockIterator);
        // First call to hasNext() throws CME
        when(mockIterator.hasNext()).thenThrow(new ConcurrentModificationException());
        assertThrows(ConcurrentModificationException.class, () -> ciMap.equals(mockMap), "Concurrent modification during iteration should propagate the exception");
    }

    @Test
    void equalsNullEntrySet_throwsNullPointerException() {
        // Subject map with no entries (size 0)
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        Map<String, Integer> mockMap = mock(Map.class);
        when(mockMap.size()).thenReturn(0);
        // entrySet is null
        when(mockMap.entrySet()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ciMap.equals(mockMap), "A null entrySet should cause a NullPointerException");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("simpleBooleanScenarios")
    void equalsParameterized(CaseInsensitiveMap<String, Integer> subject, Object other, boolean expected, String description) {
        // The description is only for readability; the assertion follows the expected result.
        boolean result = subject.equals(other);
        assertEquals(expected, result, description);
    }
}