package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_containsValue_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private CaseInsensitiveMap<String, Object> ciMap;

    /**
     * A simple backing map that we can inspect if needed.
     */
    private Map<String, Object> backingMap;

    /**
     * Simple custom class whose {@code equals} method compares internal state.
     */
    private static final class CustomEqualObject {

        private final int id;

        private final String name;

        CustomEqualObject(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof CustomEqualObject))
                return false;
            CustomEqualObject that = (CustomEqualObject) o;
            return this.id == that.id && Objects.equals(this.name, that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);
        }
    }

    /**
     * Map implementation that deliberately throws {@link UnsupportedOperationException}
     * from {@code containsValue}.
     */
    private static final class UnsupportedContainsMap<K, V> extends HashMap<K, V> {

        @Override
        public boolean containsValue(Object value) {
            throw new UnsupportedOperationException("containsValue not supported");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates a LinkedHashMap internally.
        ciMap = new CaseInsensitiveMap<>();
        // Keep a reference to the wrapped map for possible debugging (not required for the test).
        backingMap = ciMap.getWrappedMap();
        // Populate with a deterministic set of entries.
        ciMap.put("KeyOne", "ValueOne");
        ciMap.put("KeyTwo", 12345);
        ciMap.put("KeyThree", null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the pattern consistent.
        ciMap.clear();
        ciMap = null;
        backingMap = null;
    }

    /**
     * Creates a {@link CaseInsensitiveMap} that delegates to the supplied
     * backing map by overwriting the private {@code map} field via reflection.
     */
    private static CaseInsensitiveMap<String, Object> withBackingMap(Map<String, Object> backing) {
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();
        try {
            Field f = CaseInsensitiveMap.class.getDeclaredField("map");
            f.setAccessible(true);
            f.set(map, backing);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject backing map", e);
        }
        return map;
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// empty map, null value -> false
        Arguments.of(new HashMap<String, Object>(), null, false, "Empty map should return false for null value"), // map with ("Key","Hello") -> true for "Hello"
        Arguments.of(mapOf(entry("Key", "Hello")), "Hello", true, "Exact stored value must be found"), // case‑sensitive value check
        Arguments.of(mapOf(entry("Key", "Hello")), "hello", false, "Value comparison is case‑sensitive"), // map with explicit null value
        Arguments.of(mapOf(entry("k", null)), null, true, "Null stored as a value must be reported"), // map with non‑numeric values, search for integer not present
        Arguments.of(mapOf(entry("a", "A"), entry("b", "B")), 123, false, "Integer not present should yield false"), // map with several entries, value "World" present
        Arguments.of(mapOf(entry("x", "World"), entry("y", 42), entry("z", "Foo")), "World", true, "Existing value among many entries should be found"), // map with many entries, absent value
        Arguments.of(mapOf(entry("a", "Alpha"), entry("b", "Beta")), "Gamma", false, "Absent value must return false"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> additionalScenariosProvider() {
        // custom equal objects
        CustomEqualObject obj1 = new CustomEqualObject(1, "test");
        // equal to obj1
        CustomEqualObject obj2 = new CustomEqualObject(1, "test");
        // list equality
        List<Integer> list = Arrays.asList(1, 2, 3);
        List<Integer> listCopy = Arrays.asList(1, 2, 3);
        return Stream.of(// duplicate values "Dup"
        Arguments.of(mapOf(entry("A", "Dup"), entry("B", "Dup")), "Dup", true, "Value appearing under multiple keys must be found"), // custom equal object
        Arguments.of(mapOf(entry("c1", obj1)), obj2, true, "Objects with equal state must be recognised via equals()"), // type mismatch: Integer stored, query Long
        Arguments.of(mapOf(entry("num", 5)), 5L, false, "Different numeric types must not be considered equal"), // remove after put
        Arguments.of(mapOf(entry("k1", "ToBeRemoved")), "ToBeRemoved", false, "Removed entry's value must no longer be found"), // clear after put
        Arguments.of(mapOf(entry("x", "OldValue")), "OldValue", false, "Cleared map must not contain previous values"), // list equality
        Arguments.of(mapOf(entry("list", list)), listCopy, true, "Equal List instances must be recognised"));
    }

    /* --------------------------------------------------------------------- */
    private static Map<String, Object> mapOf(Map.Entry<String, Object>... entries) {
        Map<String, Object> m = new HashMap<>();
        for (Map.Entry<String, Object> e : entries) {
            m.put(e.getKey(), e.getValue());
        }
        return m;
    }

    private static Map.Entry<String, Object> entry(String key, Object value) {
        return new AbstractMap.SimpleEntry<>(key, value);
    }

    @Test
    void containsValue_ShouldReturnTrue_WhenValueIsPresent() {
        // given
        String expected = "ValueOne";
        // when
        boolean result = ciMap.containsValue(expected);
        // then
        assertTrue(result, "containsValue should return true for an existing value");
    }

    @Test
    void containsValue_ShouldReturnFalse_WhenValueIsAbsent() {
        // given
        String absent = "NonExistingValue";
        // when
        boolean result = ciMap.containsValue(absent);
        // then
        assertFalse(result, "containsValue should return false for a value that is not stored");
    }

    @Test
    void containsValue_ShouldReturnTrue_WhenValueIsNullAndMapContainsNull() {
        // given
        // The map was populated with a null value for "KeyThree" in setupBeforeEach.
        // when
        boolean result = ciMap.containsValue(null);
        // then
        assertTrue(result, "containsValue should return true when null is stored as a value");
    }

    @Test
    void containsValue_ShouldReturnFalse_WhenValueIsNullAndMapDoesNotContainNull() {
        // given
        // remove the entry that held a null value
        ciMap.remove("KeyThree");
        // when
        boolean result = ciMap.containsValue(null);
        // then
        assertFalse(result, "containsValue should return false when null is not stored as a value");
    }

    @Test
    void containsValue_ShouldHandleDifferentObjectTypes() {
        // given
        Integer intValue = 12345;
        // not present
        Double doubleValue = 12345.0;
        // when
        boolean containsInt = ciMap.containsValue(intValue);
        boolean containsDouble = ciMap.containsValue(doubleValue);
        // then
        assertTrue(containsInt, "containsValue should correctly identify an Integer value");
        assertFalse(containsDouble, "containsValue should return false for a value of a different type");
    }

    @Test
    void containsValue_ShouldBeCaseSensitiveForValues() {
        // given
        // different case from stored "ValueOne"
        String lowerCase = "valueone";
        // when
        boolean result = ciMap.containsValue(lowerCase);
        // then
        assertFalse(result, "containsValue is case‑sensitive for values, even though keys are case‑insensitive");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("basicFunctionalityProvider")
    void containsValue_BasicFunctionality(Map<String, Object> backing, Object query, boolean expected, String description) {
        CaseInsensitiveMap<String, Object> map = withBackingMap(backing);
        assertEquals(expected, map.containsValue(query), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("additionalScenariosProvider")
    void containsValue_AdditionalScenarios(Map<String, Object> backing, Object query, boolean expected, String description) {
        // For the two cases that involve removal/clear we need to perform the operation
        // after the map has been constructed.
        CaseInsensitiveMap<String, Object> map = withBackingMap(backing);
        if (description.contains("Removed")) {
            map.remove("k1");
        }
        if (description.contains("Cleared")) {
            map.clear();
        }
        assertEquals(expected, map.containsValue(query), description);
    }

    // -----------------------------------------------------------------
    @Test
    void containsValue_ShouldPropagate_NullPointerException_WithConcurrentHashMap() {
        // ConcurrentHashMap does not allow null values; containsValue(null) throws NPE.
        Map<String, Object> concurrentMap = new ConcurrentHashMap<>();
        // normal entry
        concurrentMap.put("a", "A");
        CaseInsensitiveMap<String, Object> map = withBackingMap(concurrentMap);
        assertThrows(NullPointerException.class, () -> map.containsValue(null), "ConcurrentHashMap should propagate NullPointerException for null value");
    }

    @Test
    void containsValue_ShouldPropagate_NullPointerException_WithConcurrentSkipListMap() {
        // ConcurrentSkipListMap also forbids null values.
        Map<String, Object> skipListMap = new ConcurrentSkipListMap<>();
        skipListMap.put("a", "A");
        CaseInsensitiveMap<String, Object> map = withBackingMap(skipListMap);
        assertThrows(NullPointerException.class, () -> map.containsValue(null), "ConcurrentSkipListMap should propagate NullPointerException for null value");
    }

    @Test
    void containsValue_ShouldPropagate_UnsupportedOperationException_WithUnmodifiableMap() {
        // Wrap a regular HashMap with Collections.unmodifiableMap – its containsValue
        // throws UnsupportedOperationException.
        Map<String, Object> unmodifiable = Collections.unmodifiableMap(new HashMap<>(Map.of("k", "v")));
        CaseInsensitiveMap<String, Object> map = withBackingMap(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> map.containsValue("v"), "Unmodifiable map should propagate UnsupportedOperationException");
    }

    @Test
    void containsValue_ShouldPropagate_UnsupportedOperationException_WithCustomMap() {
        // Custom map that throws from containsValue.
        Map<String, Object> custom = new UnsupportedContainsMap<>();
        custom.put("x", "y");
        CaseInsensitiveMap<String, Object> map = withBackingMap(custom);
        assertThrows(UnsupportedOperationException.class, () -> map.containsValue("y"), "Custom map should propagate UnsupportedOperationException");
    }
}