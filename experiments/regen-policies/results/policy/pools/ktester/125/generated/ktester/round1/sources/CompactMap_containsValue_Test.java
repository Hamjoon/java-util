package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_containsValue_Test {

    /**
     * Map instance used in the tests.
     */
    private CompactMap<String, Integer> map;

    /**
     * Access to the private {@code val} field of {@link CompactMap}.
     */
    private static Field valField;

    /**
     * Initialise the reflective access to the internal {@code val} field.
     */
    @BeforeAll
    static void initReflection() throws NoSuchFieldException {
        valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
    }

    /**
     * Creates a {@link CompactMap} with a small {@code compactSize} so that we can easily
     * trigger the transition from the compact array representation to a backing {@link Map}.
     *
     * <p>The anonymous subclass overrides the configuration‑related protected methods so that
     * the test does not depend on the dynamic class‑generation logic of {@code CompactMap}.</p>
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<>() {

            @Override
            protected String getSingleValueKey() {
                // The key used for the single‑value optimisation.
                return "single";
            }

            @Override
            protected int compactSize() {
                // Small size to make the transition to a backing map easy.
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                // Backing map used when the number of entries exceeds {@code compactSize()}.
                return new HashMap<>();
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean map.
        map.clear();
    }

    /**
     * Directly replace the internal {@code val} field with the supplied object.
     */
    private void setInternalVal(Object newVal) {
        try {
            valField.set(map, newVal);
        } catch (IllegalAccessException e) {
            fail("Failed to set internal val field via reflection", e);
        }
    }

    /**
     * Parameter source for the compact‑array scenarios (including an empty array).
     */
    private static Stream<Arguments> arrayStorageProvider() {
        // Normal array with two entries: {"a", 10, "b", 42}
        Object[] normalArray = new Object[] { "a", 10, "b", 42 };
        // Empty array – length 0
        Object[] emptyArray = new Object[0];
        return Stream.of(// value 42 is present in normalArray
        Arguments.of(normalArray, 42, true, "value present in compact array"), // a string that does not exist
        Arguments.of(normalArray, "not‑present", false, "value absent in compact array"), // any value searched in an empty array must return false
        Arguments.of(emptyArray, null, false, "empty compact array returns false for null"), Arguments.of(emptyArray, 99, false, "empty compact array returns false for any value"));
    }

    /**
     * Parameter source for map‑storage scenarios.
     */
    private static Stream<Arguments> mapStorageProvider() {
        Map<String, Integer> mapWithNull = new HashMap<>();
        mapWithNull.put("x", 1);
        mapWithNull.put("y", null);
        mapWithNull.put("z", 3);
        Map<String, Integer> mapWithoutNull = new HashMap<>();
        mapWithoutNull.put("a", 10);
        mapWithoutNull.put("b", 20);
        mapWithoutNull.put("c", 30);
        return Stream.of(Arguments.of(mapWithNull, "found", true, "search for existing non‑null value"), Arguments.of(mapWithNull, "missing", false, "search for absent value"), Arguments.of(mapWithNull, null, true, "search for null when map contains null"), Arguments.of(mapWithoutNull, null, false, "search for null when map has no null"));
    }

    /**
     * Parameter source for single‑entry scenarios, including a null value.
     */
    private static Stream<Arguments> singleEntryProvider() {
        return Stream.of(Arguments.of(42, true, "value matches the single stored value"), Arguments.of(99, false, "value does not match the single stored value"), Arguments.of(null, true, "null matches the stored null value"));
    }

    /**
     * Empty map should never contain any value.
     */
    @Test
    void testContainsValueEmpty() {
        assertTrue(map.isEmpty(), "Map should be empty initially");
        assertFalse(map.containsValue(1), "Empty map must not contain any value");
        assertFalse(map.containsValue(null), "Empty map must not contain null");
    }

    /**
     * Single‑entry map should report containment correctly.
     */
    @Test
    void testContainsValueSingleEntry() {
        assertNull(map.put("single", 42), "First insertion should return null");
        assertTrue(map.containsValue(42), "Map must contain the inserted value");
        assertFalse(map.containsValue(99), "Map must not contain a non‑existent value");
        assertFalse(map.containsValue(null), "Map must not contain null when none was added");
    }

    /**
     * Compact array representation (size 2..compactSize‑1).
     */
    @Test
    void testContainsValueCompactArray() {
        // With compactSize() == 3, adding two entries stays in the compact array state.
        map.put("a", 10);
        map.put("b", 20);
        assertTrue(map.containsValue(10), "Should find first value in compact array");
        assertTrue(map.containsValue(20), "Should find second value in compact array");
        assertFalse(map.containsValue(30), "Should not find a value that was not added");
        assertFalse(map.containsValue(null), "Should not find null when none was added");
    }

    /**
     * Backing map representation (size > compactSize).
     */
    @Test
    void testContainsValueBackingMap() {
        // Adding four entries forces a transition to the backing Map (compactSize == 3).
        map.put("k1", 1);
        map.put("k2", 2);
        map.put("k3", 3);
        // triggers backing map
        map.put("k4", 4);
        assertTrue(map.containsValue(1), "Backing map must contain first value");
        assertTrue(map.containsValue(4), "Backing map must contain last value");
        assertFalse(map.containsValue(99), "Backing map must not contain absent value");
        assertFalse(map.containsValue(null), "Backing map must not contain null when none was added");
    }

    /**
     * Map should correctly handle null values regardless of internal state.
     */
    @Test
    void testContainsValueWithNull() {
        // Empty -> single entry (null) -> compact array (null) -> backing map (null)
        map.put("single", null);
        assertTrue(map.containsValue(null), "Single‑entry map must report containing null");
        map.clear();
        map.put("a", 1);
        // still within compact array (size == 2)
        map.put("b", null);
        assertTrue(map.containsValue(null), "Compact array must report containing null");
        map.clear();
        map.put("x", 10);
        map.put("y", 20);
        map.put("z", 30);
        // transition to backing map (size == 4)
        map.put("w", null);
        assertTrue(map.containsValue(null), "Backing map must report containing null");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("arrayStorageProvider")
    void testContainsValue_ArrayStorage(Object[] internalArray, Object searchValue, boolean expectedResult, String description) {
        setInternalVal(internalArray);
        assertEquals(expectedResult, map.containsValue(searchValue), "containsValue should return " + expectedResult + " for " + description);
    }

    /**
     * Verify that a malformed odd‑length array triggers an {@link ArrayIndexOutOfBoundsException}.
     */
    @Test
    void testContainsValue_MalformedArray_ThrowsException() {
        // Length 3 -> i+1 will overflow on the last iteration
        Object[] malformed = new Object[] { "k1", 1, "k2" };
        setInternalVal(malformed);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.containsValue("any"), "Malformed internal array should cause ArrayIndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("mapStorageProvider")
    void testContainsValue_MapStorage(Map<String, Integer> backingMap, Object searchValue, boolean expectedResult, String description) {
        // Force the map into backing‑map state by injecting the map directly.
        setInternalVal(backingMap);
        assertEquals(expectedResult, map.containsValue(searchValue), "containsValue should return " + expectedResult + " for " + description);
    }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("singleEntryProvider")
//     void testContainsValue_SingleEntry(Object storedValue, boolean expectedResult, String description) {
//         // Insert a single entry using the public API – this puts the map into the
//         // logical‑single‑value state (since we use the configured singleValueKey).
//         map.put("single", storedValue);
//         assertEquals(expectedResult, map.containsValue(storedValue), "containsValue should return " + expectedResult + " for " + description);
//     }

    @Test
    void testContainsValue_EmptyMap() {
        assertTrue(map.isEmpty(), "Map should be empty initially");
        assertFalse(map.containsValue("any"), "Empty map must not contain any value");
        assertFalse(map.containsValue(null), "Empty map must not contain null");
    }
}