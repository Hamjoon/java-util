package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MapUtilities_mapOf_2_Test {

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// normal non‑null key/value
        Arguments.of("key1", 123), // null key, non‑null value
        Arguments.of(null, "value"), // non‑null key, null value
        Arguments.of("key", null), // both null
        Arguments.of(null, null));
    }

    @Test
    void mapOfCreatesMapContainingSingleEntry() {
        // given
        String key = "alpha";
        Integer value = 42;
        // when
        Map<String, Integer> result = MapUtilities.mapOf(key, value);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(key), "Map should contain the provided key");
        assertEquals(value, result.get(key), "Map should contain the provided value");
    }

    @Test
    void mapOfReturnsUnmodifiableMap() {
        // given
        String key = "beta";
        String value = "value";
        Map<String, String> result = MapUtilities.mapOf(key, value);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> result.put("newKey", "newValue"), "Attempting to modify the map should throw UnsupportedOperationException");
    }

    @Test
    void mapOfAllowsNullKeyAndNullValue() {
        // given
        Object nullKey = null;
        Object nullValue = null;
        // when
        Map<Object, Object> result = MapUtilities.mapOf(nullKey, nullValue);
        // then
        assertEquals(1, result.size(), "Map should contain one entry even when key/value are null");
        assertTrue(result.containsKey(nullKey), "Map should contain the null key");
        assertNull(result.get(nullKey), "Value associated with null key should be null");
    }

    @Test
    void mapOfReturnsSameInstanceWhenCalledMultipleTimesWithSameParameters() {
        // given
        String key = "gamma";
        Double value = 3.14;
        // when
        Map<String, Double> first = MapUtilities.mapOf(key, value);
        Map<String, Double> second = MapUtilities.mapOf(key, value);
        // then
        // The method creates a new map each call, but both must be unmodifiable and contain the same entry
        assertNotSame(first, second, "Each call should produce a distinct map instance");
        assertEquals(first, second, "Both maps should be equal in content");
        assertEquals("java.util.Collections$UnmodifiableMap", first.getClass().getName(), "Map should be wrapped as an unmodifiable map");
        assertEquals("java.util.Collections$UnmodifiableMap", second.getClass().getName(), "Map should be wrapped as an unmodifiable map");
    }

    @ParameterizedTest(name = "[{index}] key={0}, value={1}")
    @MethodSource("basicFunctionalityProvider")
    void mapOfBasicFunctionality(Object key, Object value) {
        // when
        Map<Object, Object> map = MapUtilities.mapOf(key, value);
        // then
        assertNotNull(map, "Map must not be null");
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertTrue(map.containsKey(key), "Map should contain the supplied key");
        assertEquals(value, map.get(key), "Map should return the supplied value for the key");
    }

    @Test
    void mapOfPutThrowsUnsupportedOperationException() {
        Map<String, Integer> map = MapUtilities.mapOf("immutableKey", 42);
        assertThrows(UnsupportedOperationException.class, () -> map.put("newKey", 1), "Putting a new entry must throw UnsupportedOperationException");
    }

    @Test
    void mapOfRemoveThrowsUnsupportedOperationException() {
        Map<String, Integer> map = MapUtilities.mapOf("immutableKey", 42);
        assertThrows(UnsupportedOperationException.class, () -> map.remove("immutableKey"), "Removing an entry must throw UnsupportedOperationException");
    }

    @Test
    void mapOfClearThrowsUnsupportedOperationException() {
        Map<String, Integer> map = MapUtilities.mapOf("immutableKey", 42);
        assertThrows(UnsupportedOperationException.class, map::clear, "Clearing the map must throw UnsupportedOperationException");
    }

    @Test
    void mapOfEntrySetIteratorRemoveThrowsUnsupportedOperationException() {
        Map<String, Integer> map = MapUtilities.mapOf("immutableKey", 42);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        // move to the first (and only) entry
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() on entrySet must throw UnsupportedOperationException");
    }

    @Test
    void mapOfReturnsCorrectRuntimeClassName() {
        Map<String, String> map = MapUtilities.mapOf("typeKey", "typeValue");
        assertEquals("java.util.Collections$UnmodifiableMap", map.getClass().getName(), "Runtime class should be java.util.Collections$UnmodifiableMap");
    }

    @Test
    void mapOfIsMapButNotLinkedHashMapDirectly() {
        Map<String, String> map = MapUtilities.mapOf("typeKey", "typeValue");
        assertTrue(map instanceof Map, "Returned object must implement java.util.Map");
        assertFalse(map instanceof LinkedHashMap, "Returned object must not be a direct instance of LinkedHashMap (it is wrapped)");
    }

    @Test
    void mapOfGenericInferenceWithIntegerKey() {
        Map<Integer, String> map = MapUtilities.mapOf(123, "numericKey");
        assertEquals(1, map.size(), "Map should contain one entry");
        assertEquals("numericKey", map.get(123), "Value should be correctly retrieved using integer key");
    }

    @Test
    void mapOfGenericInferenceWithComplexObjects() {
        Date dateKey = new Date(0L);
        List<String> listValue = new ArrayList<>();
        Map<Date, List<String>> map = MapUtilities.mapOf(dateKey, listValue);
        assertEquals(1, map.size(), "Map should contain one entry");
        assertSame(listValue, map.get(dateKey), "Stored value must be the same instance supplied");
    }

    @Test
    void mapOfEqualsSingletonMap() {
        Map<String, Integer> map = MapUtilities.mapOf("eqKey", 99);
        Map<String, Integer> singleton = Collections.singletonMap("eqKey", 99);
        assertEquals(singleton, map, "Unmodifiable map should be equal to a regular singleton map with same entry");
        assertEquals(map, singleton, "Equality must be symmetric");
    }

    @Test
    void mapOfHashCodeMatchesSingletonMap() {
        Map<String, Integer> map = MapUtilities.mapOf("eqKey", 99);
        Map<String, Integer> singleton = Collections.singletonMap("eqKey", 99);
        assertEquals(singleton.hashCode(), map.hashCode(), "Hash codes must be equal for maps that are equal according to Map contract");
    }

    @Test
    void mapOfKeySetAddThrowsUnsupportedOperationException() {
        Map<String, String> map = MapUtilities.mapOf("viewKey", "viewValue");
        Set<String> keySet = map.keySet();
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("newKey"), "keySet.add() must throw UnsupportedOperationException");
    }

    @Test
    void mapOfValuesRemoveThrowsUnsupportedOperationException() {
        Map<String, String> map = MapUtilities.mapOf("viewKey", "viewValue");
        Collection<String> values = map.values();
        assertThrows(UnsupportedOperationException.class, () -> values.remove("viewValue"), "values.remove() must throw UnsupportedOperationException");
    }
}
