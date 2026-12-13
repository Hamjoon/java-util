package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.concurrent.ConcurrentSkipListMap;

// Mockito not used but kept to match template
@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_lastEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear map to avoid cross‑test contamination
        map.clear();
    }

    @Test
    void lastEntry_returnsHighestKey_whenMapIsNonEmpty() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // when
        Map.Entry<String, Integer> last = map.lastEntry();
        // then
        assertNotNull(last, "lastEntry should not be null for a non‑empty map");
        assertEquals("c", last.getKey(), "The highest key should be returned");
        assertEquals(3, last.getValue());
    }

    @Test
    void lastEntry_considersNullKeyAsLast() {
        // given
        map.put("x", 10);
        // null is treated as the greatest key
        map.put(null, 99);
        // when
        Map.Entry<String, Integer> last = map.lastEntry();
        // then
        assertNotNull(last);
        assertNull(last.getKey(), "Null key should be considered the last entry");
        assertEquals(99, last.getValue());
    }

    @Test
    void lastEntry_returnsNull_whenMapIsEmpty() {
        // given: an empty map (setup already provides this)
        // when
        Map.Entry<String, Integer> last = map.lastEntry();
        // then
        assertNull(last, "lastEntry should return null for an empty map");
    }

    @Test
    void lastEntry_reflectsUpdatesThroughEntrySetValue() {
        // given
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        // when
        Map.Entry<String, Integer> last = map.lastEntry();
        assertEquals("gamma", last.getKey());
        // mutate via the entry
        last.setValue(30);
        // then
        assertEquals(30, map.get("gamma"));
        // ensure the entry still reflects the new value
        assertEquals(30, last.getValue());
    }

    @Test
    void lastEntry_updatesAfterRemovingCurrentLast() {
        // given
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        // current last is "three"
        assertEquals("three", map.lastEntry().getKey());
        // when
        map.remove("three");
        // then
        Map.Entry<String, Integer> newLast = map.lastEntry();
        assertNotNull(newLast);
        assertEquals("two", newLast.getKey());
        assertEquals(2, newLast.getValue());
    }

    @Test
    void lastEntry_emptyMap_returnsNull() {
        // This mirrors the JSON case "lastEntry - empty map".
        // The map is already empty thanks to @BeforeEach.
        assertNull(map.lastEntry(), "Expected null when the map is empty");
    }

    @Test
    void lastEntry_singleEntry_returnsThatEntry() {
        // JSON case "lastEntry - single entry"
        map.put("alpha", 42);
        Map.Entry<String, Integer> entry = map.lastEntry();
        assertNotNull(entry, "Entry should not be null for a single‑element map");
        assertEquals("alpha", entry.getKey());
        assertEquals(42, entry.getValue());
    }

    @Test
    void lastEntry_multipleOrderedEntries_returnsGreatestKey() {
        // JSON case "lastEntry - multiple ordered entries"
        // keys are Strings; natural order is lexical
        map.put("1", 1);
        map.put("2", 2);
        map.put("3", 3);
        Map.Entry<String, Integer> entry = map.lastEntry();
        assertNotNull(entry);
        assertEquals("3", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void lastEntry_nullKey_isMaskedAndUnmaskedCorrectly() {
        // JSON case "lastEntry - handling of null key (mask/unmask)"
        map.put(null, 777);
        Map.Entry<String, Integer> entry = map.lastEntry();
        assertNotNull(entry);
        assertNull(entry.getKey(), "The key should be unmasked back to null");
        assertEquals(777, entry.getValue());
    }

    @Test
    void lastEntry_internalMapNull_throwsNullPointerException() throws Exception {
        // JSON case "lastEntry - internal map is null (defensive check)"
        // Use reflection to set the protected internalMap field to null.
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        assertThrows(NullPointerException.class, () -> map.lastEntry(), "Calling lastEntry() when internalMap is null should throw NPE");
    }

    @Test
    void lastEntry_internalMapWrongType_throwsClassCastException() throws Exception {
        // JSON case "lastEntry - internal map wrong type (ClassCastException)"
        // Replace the internal map with a HashMap (not a ConcurrentSkipListMap).
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new HashMap<>());
        assertThrows(ClassCastException.class, () -> map.lastEntry(), "Calling lastEntry() when internalMap is not a ConcurrentSkipListMap should throw CCE");
    }
}
