package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class SealableMap_size_Test {

    private SealableMap<String, Integer> map;

    private volatile boolean sealedState;

    private Supplier<Boolean> sealedSupplier;

    @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        sealedSupplier = () -> sealedState;
        // The constructor used in the original framework takes a Supplier<Boolean>
        map = new SealableMap<>(sealedSupplier);
        // Populate map with a known number of entries (including a null key/value)
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, null);
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
        sealedSupplier = null;
    }

    @Test
    void testSizeInitiallyPopulated() {
        // The map is populated with four entries in setUp
        assertEquals(4, map.size(), "Size should reflect the number of entries added in setUp");
    }

    @Test
    void testSizeAfterAddingEntry() {
        map.put("four", 4);
        assertEquals(5, map.size(), "Size should increase after adding a new entry");
    }

    @Test
    void testSizeAfterRemovingEntry() {
        map.remove("two");
        assertEquals(3, map.size(), "Size should decrease after removing an existing entry");
    }

    @Test
    void testSizeWhenSealed() {
        // seal the map
        sealedState = true;
        // size() must still work regardless of sealed state
        assertEquals(4, map.size(), "Size should be unaffected by sealed state");
    }

    @Test
    void testSizeOnEmptyMap() {
        // Create a fresh empty SealableMap
        SealableMap<String, Integer> emptyMap = new SealableMap<>(sealedSupplier);
        assertEquals(0, emptyMap.size(), "Newly created map should have size 0");
    }

    @Test
    void testSizeAfterClear() {
        map.clear();
        assertEquals(0, map.size(), "Size should be 0 after clear()");
    }

    @Test
    void testSizeWithNullKeyAndNullValue() {
        // The map already contains a null key with a null value from setUp
        assertTrue(map.containsKey(null), "Map should contain the null key");
        assertTrue(map.containsValue(null), "Map should contain the null value");
        assertEquals(4, map.size(), "Size should count the null entry as a regular entry");
    }

    @Test
    @DisplayName("size with empty map")
    void size_with_empty_map() {
        SealableMap<String, Integer> emptyMap = new SealableMap<>(sealedSupplier);
        assertEquals(0, emptyMap.size(), "A newly created SealableMap wrapping an empty HashMap should report size 0.");
    }

    @Test
    @DisplayName("size with single entry")
    void size_with_single_entry() {
        SealableMap<String, Integer> singleMap = new SealableMap<>(sealedSupplier);
        singleMap.put("only", 42);
        assertEquals(1, singleMap.size(), "After putting one key‑value pair, size() should return 1.");
    }

    @Test
    @DisplayName("size after multiple puts")
    void size_after_multiple_puts() {
        SealableMap<String, Integer> multiMap = new SealableMap<>(sealedSupplier);
        multiMap.put("a", 1);
        multiMap.put("b", 2);
        multiMap.put("c", 3);
        multiMap.put("d", 4);
        multiMap.put("e", 5);
        assertEquals(5, multiMap.size(), "After putting five distinct entries, size() should return 5.");
    }

    @Test
    @DisplayName("size after removing existing key")
    void size_after_removing_existing_key() {
        SealableMap<String, Integer> threeMap = new SealableMap<>(sealedSupplier);
        threeMap.put("x", 10);
        threeMap.put("y", 20);
        threeMap.put("z", 30);
        threeMap.remove("y");
        assertEquals(2, threeMap.size(), "Removing an existing key should decrease the size accordingly.");
    }

    @Test
    @DisplayName("size after removing non‑existent key")
    void size_after_removing_nonexistent_key() {
        SealableMap<String, Integer> threeMap = new SealableMap<>(sealedSupplier);
        threeMap.put("p", 1);
        threeMap.put("q", 2);
        threeMap.put("r", 3);
        threeMap.remove("nonexistent");
        assertEquals(3, threeMap.size(), "Attempting to remove a missing key must leave the size unchanged.");
    }

    @Test
    @DisplayName("size after clear on non‑empty map")
    void size_after_clear_on_non_empty_map() {
        SealableMap<String, Integer> mapWithEntries = new SealableMap<>(sealedSupplier);
        mapWithEntries.put("k1", 100);
        mapWithEntries.put("k2", 200);
        mapWithEntries.put("k3", 300);
        mapWithEntries.clear();
        assertEquals(0, mapWithEntries.size(), "clear() must reset the size to 0.");
    }

    @Test
    @DisplayName("size after putAll with disjoint keys")
    void size_after_putAll_with_disjoint_keys() {
        SealableMap<String, Integer> base = new SealableMap<>(sealedSupplier);
        base.put("a", 1);
        base.put("b", 2);
        Map<String, Integer> other = new HashMap<>();
        other.put("c", 3);
        other.put("d", 4);
        base.putAll(other);
        assertEquals(4, base.size(), "putAll() with disjoint keys should increase size by the number of new entries.");
    }

    @Test
    @DisplayName("size after putAll with overlapping keys")
    void size_after_putAll_with_overlapping_keys() {
        SealableMap<String, Integer> base = new SealableMap<>(sealedSupplier);
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);
        Map<String, Integer> other = new HashMap<>();
        // overlapping key
        other.put("b", 20);
        // overlapping key
        other.put("c", 30);
        // new key
        other.put("d", 40);
        base.putAll(other);
        // Two keys were replaced, one new key added → total 4 entries
        assertEquals(4, base.size(), "putAll() with overlapping keys should replace existing entries and add new ones.");
    }

    @Test
    @DisplayName("size after updating existing key (no size change)")
    void size_after_updating_existing_key() {
        SealableMap<String, Integer> threeMap = new SealableMap<>(sealedSupplier);
        threeMap.put("k1", 10);
        threeMap.put("k2", 20);
        threeMap.put("k3", 30);
        // Update value for an existing key
        threeMap.put("k2", 999);
        assertEquals(3, threeMap.size(), "Updating an existing key must not change the map size.");
    }

    @Test
    @DisplayName("size with null values")
    void size_with_null_values() {
        SealableMap<String, Integer> mapWithNulls = new SealableMap<>(sealedSupplier);
        mapWithNulls.put("a", null);
        mapWithNulls.put("b", 2);
        mapWithNulls.put("c", null);
        assertEquals(3, mapWithNulls.size(), "Entries with null values are still counted toward the size.");
    }

    @Test
    @DisplayName("size after successive modifications")
    void size_after_successive_modifications() {
        SealableMap<String, Integer> modMap = new SealableMap<>(sealedSupplier);
        modMap.put("first", 1);
        modMap.put("second", 2);
        // size = 1
        modMap.remove("first");
        // size = 2
        modMap.put("third", 3);
        // size = 0
        modMap.clear();
        // size = 1
        modMap.put("final", 99);
        assertEquals(1, modMap.size(), "After a sequence of puts, removes and a clear, the final size should be 1.");
    }

    @Test
    @DisplayName("size with null underlying map")
    void size_with_null_underlying_map() throws Exception {
        // Create a normal instance first
        SealableMap<String, Integer> faultyMap = new SealableMap<>(sealedSupplier);
        // Use reflection to set the private 'map' field to null
        Field mapField = SealableMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(faultyMap, null);
        // The contract states that a NullPointerException should be thrown
        assertThrows(NullPointerException.class, faultyMap::size, "Calling size() when the internal map reference is null must throw NPE.");
    }
}
