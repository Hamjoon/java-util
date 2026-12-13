package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_size_Test {

    private CaseInsensitiveMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor for a clean map before each test.
        map = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple in‑memory map.
        map = null;
    }

    /**
     * Helper that uses reflection to replace the private {@code map} field of a
     * {@link CaseInsensitiveMap} with a custom implementation.
     *
     * @param target the CaseInsensitiveMap instance whose internal map is to be replaced
     * @param newMap the map instance to inject
     * @throws Exception if reflection fails
     */
    private static void injectUnderlyingMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> newMap) throws Exception {
        Field field = CaseInsensitiveMap.class.getDeclaredField("map");
        field.setAccessible(true);
        field.set(target, newMap);
    }

    @Test
    void sizeOnNewEmptyMapIsZero() {
        assertEquals(0, map.size(), "A newly created map should have size 0");
    }

    @Test
    void sizeReflectsNumberOfPutEntries() {
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);
        assertEquals(3, map.size(), "Size should equal number of distinct keys added");
    }

    @Test
    void sizeDecreasesAfterRemoval() {
        map.put("Alpha", 10);
        map.put("Beta", 20);
        assertEquals(2, map.size(), "Map should contain two entries before removal");
        map.remove("Alpha");
        assertEquals(1, map.size(), "Size should decrement after a key is removed");
    }

    @Test
    void sizeIsCaseInsensitiveForStringKeys() {
        map.put("Key", 100);
        // Adding the same key with different case should replace the existing entry,
        // not increase the size, because the map treats string keys case‑insensitively.
        map.put("kEy", 200);
        assertEquals(1, map.size(), "Case‑insensitive keys should not increase map size");
    }

    @Test
    void sizeMatchesSourceMapWhenUsingCopyConstructor() {
        // Prepare a source map with several entries.
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("A", 1);
        source.put("B", 2);
        source.put("C", 3);
        // Use the constructor that copies from a source map into a supplied map instance.
        CaseInsensitiveMap<String, Integer> copiedMap = new CaseInsensitiveMap<>(source, new LinkedHashMap<>());
        assertEquals(source.size(), copiedMap.size(), "Size of the copied map must equal the size of the source map");
    }

    @Test
    void sizeReflectsInitialCapacityConstructor() {
        // The constructor with initial capacity does not affect logical size.
        CaseInsensitiveMap<String, Integer> capacityMap = new CaseInsensitiveMap<>(10);
        assertEquals(0, capacityMap.size(), "Map created with initial capacity should still be empty");
    }

    @Test
    void sizeAfterClearReturnsZero() {
        map.put("X", 1);
        map.put("Y", 2);
        assertEquals(2, map.size(), "Pre‑condition: map should contain two entries");
        map.clear();
        assertEquals(0, map.size(), "Calling clear() must remove all entries, resulting in size 0");
    }

    @Test
    void sizeWithUnderlyingConcurrentHashMap() throws Exception {
        // Populate a ConcurrentHashMap with 1,000 entries.
        ConcurrentHashMap<String, Integer> concurrentMap = new ConcurrentHashMap<>();
        for (int i = 0; i < 1000; i++) {
            concurrentMap.put("k" + i, i);
        }
        // Inject the concurrent map into the CaseInsensitiveMap instance via reflection.
        injectUnderlyingMap(map, concurrentMap);
        // The size() method should delegate to the underlying map.
        assertEquals(1000, map.size(), "When the wrapped map is a ConcurrentHashMap with 1,000 entries, size() must report 1000");
    }

    @Test
    void sizeCountsEntryWithNullValue() {
        map.put("nullValueKey", null);
        assertEquals(1, map.size(), "Putting a key with a null value should still count as an entry");
    }

    @Test
    void sizeCountsEntryWithNullKeyIfSupported() {
        // The default wrapped map is a HashMap which permits null keys.
        map.put(null, 42);
        assertEquals(1, map.size(), "Putting a null key (when the underlying map permits it) should be counted");
    }

    /* -------------------------------------------------------------
     * Parameterized test covering the three‑entry scenario and the
     * subsequent removal case (size 3 → 2). Demonstrates reuse of test
     * data while keeping each assertion clear.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] after {0} puts and {1} removals size = {2}")
    @CsvSource({ // puts, removals, expectedSize, description (ignored by CsvSource)
    // three distinct puts, no removals
    "3,0,3", // three puts then one removal
    "3,1,2" })
    void sizeWithVariablePutsAndRemovals(int puts, int removals, int expectedSize) {
        // Populate the map with distinct keys.
        for (int i = 0; i < puts; i++) {
            map.put("k" + i, i);
        }
        // Perform removals (always remove the first key for simplicity).
        for (int i = 0; i < removals; i++) {
            map.remove("k0");
        }
        assertEquals(expectedSize, map.size(), "Size should reflect the number of puts minus removals");
    }
}