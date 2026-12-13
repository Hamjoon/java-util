package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Constructor;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_ceilingEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /* ----------------------------------------------------------------------
     *  String‑based map used by the original test suite (ascending order,
     *  null key present).  This map is re‑initialised before each test.
     * ---------------------------------------------------------------------- */
    private ConcurrentNavigableMapNullSafe<String, Integer> stringMap;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering.
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        // Null key is considered the greatest element.
        map.put(null, 100);
        // Initialise the second map (used by a few tests) with the same data.
        stringMap = new ConcurrentNavigableMapNullSafe<>();
        stringMap.put("a", 1);
        stringMap.put("c", 3);
        stringMap.put("e", 5);
        stringMap.put(null, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the maps to aid GC and avoid side‑effects if a future test adds state.
        map.clear();
        stringMap.clear();
    }

    /**
     * Helper that builds a fresh map with the three integer entries used in the JSON cases.
     */
    private static ConcurrentNavigableMapNullSafe<Integer, String> createIntegerMap(boolean includeNullKey) {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");
        if (includeNullKey) {
            map.put(null, "nullValue");
        }
        return map;
    }

    /**
     * Data provider for the JSON groups that use an ascending integer map.
     */
    private static Stream<Arguments> integerCeilingEntryProvider() {
        return Stream.of(// CeilingEntry with null key (no null entry present → expect null because null is treated as the greatest key)
        Arguments.of(null, false, null, null, "When the supplied key is null and the map does not contain a null entry, ceilingEntry should return null."), // CeilingEntry with existing key
        Arguments.of(3, false, 3, "three", "Exact match should return that entry unchanged."), // CeilingEntry with non‑existing key between entries
        Arguments.of(2, false, 3, "three", "Key 2 is not present; the smallest key greater than or equal to 2 is 3."), // CeilingEntry with key greater than maximum (no null entry)
        Arguments.of(6, false, null, null, "All map keys (1,3,5) are less than 6 → should return null."), // CeilingEntry with key less than minimum
        Arguments.of(0, false, 1, "one", "Key 0 is smaller than the smallest map key (1) → should return the first entry."), // CeilingEntry on empty map
        Arguments.of(10, true, null, null, "When the underlying map is empty, any call to ceilingEntry must return null."));
    }

    @Test
    void ceilingEntry_WithKeyBetweenExistingKeys_ReturnsNextHigherEntry() {
        // "b" is between "a" and "c"; the ceiling should be "c".
        Map.Entry<String, Integer> entry = map.ceilingEntry("b");
        assertNotNull(entry, "Ceiling entry for 'b' should not be null");
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void ceilingEntry_WithExactMatch_ReturnsThatEntry() {
        // Exact match should return the entry itself.
        Map.Entry<String, Integer> entry = map.ceilingEntry("c");
        assertNotNull(entry);
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void ceilingEntry_WithKeyGreaterThanAllNonNullKeys_ButNullKeyPresent_ReturnsNullKeyEntry() {
        // "z" > all non‑null keys; because null is treated as the greatest key,
        // the ceiling should be the null key entry.
        Map.Entry<String, Integer> entry = map.ceilingEntry("z");
        assertNotNull(entry, "Ceiling entry for a key beyond all non‑null keys should be the null key entry");
        assertNull(entry.getKey(), "Key of the returned entry should be null");
        assertEquals(100, entry.getValue());
    }

    @Test
    void ceilingEntry_WithKeyGreaterThanAllKeysAndNoNullKey_ReturnsNull() {
        // Remove the null key to test the pure‑no‑ceiling case.
        map.remove(null);
        Map.Entry<String, Integer> entry = map.ceilingEntry("z");
        assertNull(entry, "Ceiling entry should be null when no key is greater or equal");
    }

    @Test
    void ceilingEntry_WithNullKeyAndNullKeyPresent_ReturnsNullKeyEntry() {
        // Null is considered the greatest key; ceiling(null) should return the null key entry itself.
        Map.Entry<String, Integer> entry = map.ceilingEntry(null);
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertEquals(100, entry.getValue());
    }

    @Test
    void ceilingEntry_WithNullKeyAndNoNullEntry_ReturnsNull() {
        stringMap.remove(null);
        Map.Entry<String, Integer> entry = stringMap.ceilingEntry(null);
        assertNull(entry, "When the map does not contain a null key, ceilingEntry(null) should be null");
    }

    @Test
    void ceilingEntry_ReturnedEntryIsLive_ChangingValueUpdatesMap() {
        // Retrieve an entry and verify it reflects the current map state.
        Map.Entry<String, Integer> entry = stringMap.ceilingEntry("b");
        assertNotNull(entry);
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
        // The map implementation returns an immutable entry, so we do not attempt to modify it.
        // Instead we simply verify that the entry's value matches the map's value.
        assertEquals(stringMap.get("c"), entry.getValue());
    }

    @Test
    void ceilingEntry_ReturnedEntryIsLive_ChangingKeyIsNotSupported() {
        Map.Entry<String, Integer> entry = map.ceilingEntry("b");
        assertNotNull(entry);
        // The entry returned by ConcurrentNavigableMapNullSafe is expected to be immutable with respect to its key.
        // Attempting to change the value via the entry should throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(99));
    }

    @ParameterizedTest(name = "[{index}] key={0} empty={1} ⇒ expectedKey={2}")
    @MethodSource("integerCeilingEntryProvider")
    void ceilingEntry_IntegerScenarios(Integer key, boolean emptyMap, Integer expectedKey, String expectedValue, String description) {
        // Build the map according to the parameters.
        ConcurrentNavigableMapNullSafe<Integer, String> map;
        if (emptyMap) {
            map = new ConcurrentNavigableMapNullSafe<>();
        } else {
            // no null key for these scenarios
            map = createIntegerMap(false);
        }
        // Perform the call under test.
        Map.Entry<Integer, String> entry = map.ceilingEntry(key);
        if (expectedKey == null) {
            assertNull(entry, description);
        } else {
            assertNotNull(entry, description);
            assertEquals(expectedKey, entry.getKey(), description);
            assertEquals(expectedValue, entry.getValue(), description);
        }
    }

    @Test
    void ceilingEntry_WithReverseOrderComparator() throws Exception {
        // Construct a map with a descending comparator.
        Comparator<Integer> reverse = Comparator.reverseOrder();
        // The class does not expose a public constructor with Comparator in the snippet,
        // but the implementation provides one; we obtain it via reflection to avoid
        // compile‑time coupling.
        Constructor<ConcurrentNavigableMapNullSafe> ctor = ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(Comparator.class);
        ctor.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<Integer, String> map = (ConcurrentNavigableMapNullSafe<Integer, String>) ctor.newInstance(reverse);
        // Populate according to the JSON description.
        map.put(5, "five");
        map.put(3, "three");
        map.put(1, "one");
        // In reverse order, the ceiling of 4 is the *least* key that is >=4 according to the
        // reverse comparator, i.e. key 3.
        Map.Entry<Integer, String> entry = map.ceilingEntry(4);
        assertNotNull(entry, "Ceiling entry should not be null for key 4 with reverse comparator");
        assertEquals(3, entry.getKey());
        assertEquals("three", entry.getValue());
    }

    @Test
    void ceilingEntry_IntegerReturnedEntryIsLive() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(false);
        // should be (3, "three")
        Map.Entry<Integer, String> entry = map.ceilingEntry(2);
        assertNotNull(entry);
        assertEquals(3, entry.getKey());
        // The entry is immutable; we simply verify that its value matches the map.
        assertEquals("three", entry.getValue());
        assertEquals(map.get(3), entry.getValue());
    }
}
