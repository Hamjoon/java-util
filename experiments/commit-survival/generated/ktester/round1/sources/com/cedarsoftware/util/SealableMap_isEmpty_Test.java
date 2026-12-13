package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableMap_isEmpty_Test {

    private SealableMap<String, Integer> map;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test; populate with a few entries for the
        // non‑empty scenarios. The sealedSupplier reflects the mutable sealedState.
        map = new SealableMap<>(sealedSupplier);
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        map = null;
        sealedState = false;
    }

    @Test
    void isEmptyReturnsTrueWhenMapHasNoEntries() {
        // GIVEN a freshly created SealableMap with no entries
        SealableMap<String, Integer> emptyMap = new SealableMap<>(sealedSupplier);
        // THEN isEmpty should report true
        assertTrue(emptyMap.isEmpty(), "Empty map should be reported as empty");
    }

    @Test
    void isEmptyReturnsFalseWhenMapHasEntries() {
        // GIVEN the map populated in @BeforeEach
        // THEN isEmpty should report false
        assertFalse(map.isEmpty(), "Map with entries should not be reported as empty");
    }

    @Test
    void isEmptyAfterRemovingAllEntriesReturnsTrue() {
        // GIVEN a map with entries
        // clear is allowed because the map is currently unsealed
        map.clear();
        // THEN isEmpty should be true
        assertTrue(map.isEmpty(), "Map should be empty after clearing all entries");
    }

    @Test
    void isEmptyWhenSealedDoesNotThrowAndReflectsCurrentState() {
        // GIVEN the map is sealed
        sealedState = true;
        // WHEN calling isEmpty (should be safe regardless of sealed state)
        boolean empty = map.isEmpty();
        // THEN it should correctly reflect that the map is not empty
        assertFalse(empty, "Sealed map with entries should still report not empty");
    }

    @Test
    void isEmptyOnSealedEmptyMapReturnsTrue() {
        // GIVEN an empty map that is later sealed
        SealableMap<String, Integer> emptyMap = new SealableMap<>(sealedSupplier);
        sealedState = true;
        // WHEN checking emptiness
        assertTrue(emptyMap.isEmpty(), "Sealed empty map should still report empty");
    }

    @Test
    void isEmptyAfterClearOnEmptyMapAndPutNewEntry() {
        // GIVEN an empty map
        SealableMap<String, Integer> emptyMap = new SealableMap<>(sealedSupplier);
        // no‑op clear
        emptyMap.clear();
        // WHEN a new entry is added
        emptyMap.put("newKey", 42);
        // THEN isEmpty must be false
        assertFalse(emptyMap.isEmpty(), "Map after clear‑no‑op and put should not be empty");
    }

    @Test
    void isEmptyAfterRemovingSingleEntry() {
        // GIVEN a map with a single entry
        SealableMap<String, Integer> singleMap = new SealableMap<>(sealedSupplier);
        singleMap.put("only", 99);
        // WHEN the entry is removed
        singleMap.remove("only");
        // THEN the map reports empty
        assertTrue(singleMap.isEmpty(), "Map should be empty after removing its sole entry");
    }

    @Test
    void isEmptyWithNullKey() {
        map.clear();
        map.put(null, 123);
        assertFalse(map.isEmpty(), "Map containing a null key should not be empty");
    }

    @Test
    void isEmptyWithNullValue() {
        map.clear();
        map.put("keyWithNull", null);
        assertFalse(map.isEmpty(), "Map containing a null value should not be empty");
    }

    @Test
    void isEmptyAfterInsertAndRemoveBothNull() {
        map.clear();
        map.put(null, null);
        // remove using the null key
        map.remove(null);
        assertTrue(map.isEmpty(), "Map should be empty after inserting (null→null) and removing it");
    }

    @Test
    void isEmptyAfterPutAllWithEmptySourceOnEmptyMap() {
        SealableMap<String, Integer> emptyMap = new SealableMap<>(sealedSupplier);
        Map<String, Integer> source = Collections.emptyMap();
        emptyMap.putAll(source);
        assertTrue(emptyMap.isEmpty(), "putAll with empty source should leave an empty map empty");
    }

    @Test
    void isEmptyAfterPutAllWithNonEmptySourceOnEmptyMap() {
        SealableMap<String, Integer> emptyMap = new SealableMap<>(sealedSupplier);
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        emptyMap.putAll(source);
        assertFalse(emptyMap.isEmpty(), "putAll with non‑empty source should make the map non‑empty");
    }

    @Test
    void isEmptyAfterPutAllThenClear() {
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 10);
        source.put("y", 20);
        map.putAll(source);
        assertFalse(map.isEmpty(), "Map should not be empty after putAll");
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after clear following putAll");
    }

    @Test
    void isEmptyAfterAddingThreeAndRemovingTwo() {
        SealableMap<String, Integer> testMap = new SealableMap<>(sealedSupplier);
        testMap.put("a", 1);
        testMap.put("b", 2);
        testMap.put("c", 3);
        testMap.remove("a");
        testMap.remove("b");
        assertFalse(testMap.isEmpty(), "Map should report non‑empty when one entry remains after removals");
    }

    @Test
    void isEmptyAfterAddingThreeAndRemovingAll() {
        SealableMap<String, Integer> testMap = new SealableMap<>(sealedSupplier);
        testMap.put("a", 1);
        testMap.put("b", 2);
        testMap.put("c", 3);
        testMap.remove("a");
        testMap.remove("b");
        testMap.remove("c");
        assertTrue(testMap.isEmpty(), "Map should be empty after all entries have been removed");
    }

    @Test
    void isEmptyWhenUnderlyingMapIsNullThrowsNPE() throws Exception {
        // Construct an instance using the public constructor, then force the
        // private 'map' field to null via reflection.
        SealableMap<String, Integer> faulty = new SealableMap<>(sealedSupplier);
        Field mapField = SealableMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        // inject null delegate
        mapField.set(faulty, null);
        // The call must throw NullPointerException because the delegate is null.
        assertThrows(NullPointerException.class, faulty::isEmpty, "Calling isEmpty on a SealableMap with a null internal map should throw NPE");
    }
}
