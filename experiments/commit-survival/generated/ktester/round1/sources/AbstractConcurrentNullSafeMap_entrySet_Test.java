package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import java.util.function.BiFunction;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_entrySet_Test {

    /**
     * The concrete map we are testing – it simply forwards to a real ConcurrentHashMap.
     */
    private TestMap<String, String> map;

    /**
     * The internal map used by the abstract class – we control its contents directly.
     */
    private ConcurrentMap<Object, Object> internalMap;

    /**
     * Simple concrete subclass that exposes the protected constructor of the abstract class.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        internalMap = new ConcurrentHashMap<>();
        map = new TestMap<>(internalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear both maps to avoid cross‑test contamination.
        if (map != null) {
            map.clear();
        }
        if (internalMap != null) {
            internalMap.clear();
        }
    }

    @Test
    void entrySetSizeReflectsInternalMapSize() {
        internalMap.put("a", "1");
        internalMap.put("b", "2");
        internalMap.put("c", "3");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertEquals(3, entrySet.size(), "entrySet size should match internal map size");
    }

    @Test
    void iteratorReturnsCorrectEntriesAndSetValueUpdatesMap() {
        internalMap.put("key1", "val1");
        internalMap.put("key2", "val2");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        Map<String, String> collected = new HashMap<>();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            collected.put(e.getKey(), e.getValue());
            // mutate the entry – this should affect the underlying map
            String newValue = e.getValue() + "_changed";
            e.setValue(newValue);
            assertEquals(newValue, map.get(e.getKey()), "setValue must update the underlying map");
        }
        assertEquals(2, collected.size());
        assertEquals("val1", collected.get("key1"));
        assertEquals("val2", collected.get("key2"));
    }

    @Test
    void containsDetectsExistingEntry() {
        internalMap.put("x", "y");
        Map.Entry<String, String> probe = new AbstractMap.SimpleEntry<>("x", "y");
        assertTrue(map.entrySet().contains(probe), "entrySet should contain an entry that matches the internal map");
    }

    @Test
    void containsRejectsNonMatchingEntry() {
        internalMap.put("x", "y");
        Map.Entry<String, String> wrongKey = new AbstractMap.SimpleEntry<>("z", "y");
        Map.Entry<String, String> wrongValue = new AbstractMap.SimpleEntry<>("x", "z");
        assertFalse(map.entrySet().contains(wrongKey), "entrySet must not contain entry with wrong key");
        assertFalse(map.entrySet().contains(wrongValue), "entrySet must not contain entry with wrong value");
    }

    @Test
    void removeDeletesEntryFromUnderlyingMap() {
        internalMap.put("k1", "v1");
        internalMap.put("k2", "v2");
        Map.Entry<String, String> toRemove = new AbstractMap.SimpleEntry<>("k1", "v1");
        boolean removed = map.entrySet().remove(toRemove);
        assertTrue(removed, "remove should return true for an existing entry");
        assertNull(map.get("k1"), "underlying map must no longer contain the removed key");
        assertEquals(1, map.size(), "size must reflect removal");
    }

    @Test
    void clearEmptiesBothEntrySetAndUnderlyingMap() {
        internalMap.put("a", "1");
        internalMap.put("b", "2");
        map.entrySet().clear();
        assertTrue(map.isEmpty(), "map should be empty after clear");
        assertTrue(internalMap.isEmpty(), "internal map should be empty after clear");
        assertEquals(0, map.entrySet().size(), "entrySet size must be zero after clear");
    }

    @Test
    void iteratorRemoveDelegatesToInternalIterator() {
        internalMap.put("one", "1");
        internalMap.put("two", "2");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("one".equals(e.getKey())) {
                // should remove the entry from internalMap
                it.remove();
            }
        }
        assertNull(map.get("one"));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("two"));
    }

    @Test
    @DisplayName("size and iterator basics – iterator hasNext sequence")
    void sizeAndIteratorBasics_hasNextSequence() {
        // Populate internalMap with two entries.
        map.put("a", "1");
        map.put("b", "2");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertEquals(2, entrySet.size(), "size must be 2");
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        // First element
        assertTrue(it.hasNext(), "first hasNext should be true");
        Map.Entry<String, String> e1 = it.next();
        assertEquals("a", e1.getKey());
        assertEquals("1", e1.getValue());
        // Second element
        assertTrue(it.hasNext(), "second hasNext should be true");
        Map.Entry<String, String> e2 = it.next();
        assertEquals("b", e2.getKey());
        assertEquals("2", e2.getValue());
        // No more elements
        assertFalse(it.hasNext(), "hasNext should be false after consuming all entries");
    }

    @Test
    @DisplayName("size and iterator basics – setValue returns old value")
    void sizeAndIteratorBasics_setValueReturnsOld() {
        map.put("a", "1");
        map.put("b", "2");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> first = it.next();
        // setValue should return the previous value ("1")
        String old = first.setValue("10");
        assertEquals("1", old, "setValue must return the previous value");
        assertEquals("10", map.get("a"), "underlying map must contain the new value");
        assertEquals("10", first.getValue(), "subsequent getValue must reflect the new value");
    }

    @Test
    @DisplayName("size and iterator basics – toString format")
    void sizeAndIteratorBasics_toString() {
        map.put("a", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        // Change value to verify that toString reflects the change
        entry.setValue("10");
        assertEquals("a=10", entry.toString(), "toString must be key=value");
    }

    @Test
    @DisplayName("Entry equals, hashCode and toString")
    void entryEqualsHashCodeToString() {
        map.put("a", "10");
        Map.Entry<String, String> entry = map.entrySet().iterator().next();
        // equals with non‑Map.Entry
        assertFalse(entry.equals("some string"), "equals must return false for non‑Entry");
        // equals with another entry having same key/value
        Map.Entry<String, String> same = new AbstractMap.SimpleEntry<>("a", "10");
        assertTrue(entry.equals(same), "equals must be true for same key/value");
        // equals with same key but different value
        Map.Entry<String, String> diffValue = new AbstractMap.SimpleEntry<>("a", "99");
        assertFalse(entry.equals(diffValue), "equals must be false when values differ");
        // hashCode calculation
        int expectedHash = Objects.hashCode("a") ^ Objects.hashCode("10");
        assertEquals(expectedHash, entry.hashCode(), "hashCode must match Objects.hashCode(key) ^ Objects.hashCode(value)");
    }

    @Test
    @DisplayName("contains method – null value handling")
    void containsHandlesNullValue() {
        // Use the public API to store a null value (masking is performed internally)
        map.put("x", null);
        Map.Entry<String, String> probe = new AbstractMap.SimpleEntry<>("x", null);
        assertTrue(map.entrySet().contains(probe), "contains must return true for entry with null value");
    }

    @Test
    @DisplayName("contains method – non‑Entry object")
    void containsRejectsNonEntryObject() {
        map.put("x", "y");
        assertFalse(map.entrySet().contains(5), "contains must return false for non‑Entry argument");
    }

    @Test
    @DisplayName("contains method – mismatching value")
    void containsRejectsMismatchingValue() {
        map.put("x", "y");
        Map.Entry<String, String> probe = new AbstractMap.SimpleEntry<>("x", "different");
        assertFalse(map.entrySet().contains(probe), "contains must return false when value does not match");
    }

    @Test
    @DisplayName("remove method – successful removal")
    void removeSuccessful() {
        map.put("k", "v");
        Map.Entry<String, String> toRemove = new AbstractMap.SimpleEntry<>("k", "v");
        assertTrue(map.entrySet().remove(toRemove), "remove must return true for existing entry");
        assertFalse(map.containsKey("k"), "key must be absent after removal");
    }

    @Test
    @DisplayName("remove method – non‑Entry argument")
    void removeRejectsNonEntry() {
        map.put("k", "v");
        assertFalse(map.entrySet().remove(new Object()), "remove must return false for non‑Entry argument");
        assertTrue(map.containsKey("k"), "map must be unchanged");
    }

    @Test
    @DisplayName("remove method – mismatching key/value")
    void removeMismatchingPair() {
        map.put("k", "v");
        Map.Entry<String, String> wrong = new AbstractMap.SimpleEntry<>("k", "wrong");
        assertFalse(map.entrySet().remove(wrong), "remove must return false when key/value pair does not match");
        assertTrue(map.containsKey("k"), "map must be unchanged");
    }

    @Test
    @DisplayName("clear operation – size becomes zero")
    void clearOperationSizeZero() {
        map.put("a", "1");
        map.put("b", "2");
        map.put("c", "3");
        map.entrySet().clear();
        assertEquals(0, internalMap.size(), "internal map size must be zero after clear");
        assertTrue(map.entrySet().isEmpty(), "entrySet must be empty after clear");
    }

    @Test
    @DisplayName("iterator remove operation – removes correct entry")
    void iteratorRemoveOperation() {
        map.put("a", "1");
        map.put("b", "2");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, String> first = it.next();
        assertEquals("a", first.getKey());
        // should delete key "a"
        it.remove();
        assertNull(map.get("a"));
        assertEquals(1, map.size());
        assertTrue(it.hasNext(), "iterator should still have the second element");
    }

    @Test
    @DisplayName("iterator next throws NoSuchElementException")
    void iteratorNextThrowsException() {
        map.put("only", "value");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        // consume the only element
        it.next();
        assertThrows(NoSuchElementException.class, it::next, "second next() must throw NoSuchElementException");
    }

    @Test
    @DisplayName("iterator remove illegal state – remove before next")
    void iteratorRemoveIllegalStateBeforeNext() {
        map.put("a", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertThrows(IllegalStateException.class, it::remove, "remove before next must throw IllegalStateException");
    }

    @Test
    @DisplayName("iterator remove illegal state – double remove")
    void iteratorRemoveIllegalStateDoubleRemove() {
        map.put("a", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        it.next();
        // first remove is legal
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "second remove without intervening next must throw IllegalStateException");
    }

    @Test
    @DisplayName("contains with incompatible key type throws ClassCastException")
    void containsIncompatibleKeyType() {
        map.put("valid", "value");
        // key is Integer, map expects String
        Map.Entry<Integer, String> badKeyEntry = new AbstractMap.SimpleEntry<>(123, "value");
        assertThrows(ClassCastException.class, () -> map.entrySet().contains(badKeyEntry), "contains must throw ClassCastException for wrong key type");
    }

    @Test
    @DisplayName("contains with incompatible value type throws ClassCastException")
    void containsIncompatibleValueType() {
        map.put("valid", "value");
        // value is Double, map expects String
        Map.Entry<String, Double> badValueEntry = new AbstractMap.SimpleEntry<>("valid", 3.14);
        assertThrows(ClassCastException.class, () -> map.entrySet().contains(badValueEntry), "contains must throw ClassCastException for wrong value type");
    }

    @Test
    @DisplayName("remove with incompatible key type throws ClassCastException")
    void removeIncompatibleKeyType() {
        map.put("k", "v");
        Map.Entry<Long, String> badKeyEntry = new AbstractMap.SimpleEntry<>(999L, "v");
        assertThrows(ClassCastException.class, () -> map.entrySet().remove(badKeyEntry), "remove must throw ClassCastException for wrong key type");
    }

    @Test
    @DisplayName("remove with incompatible value type throws ClassCastException")
    void removeIncompatibleValueType() {
        map.put("k", "v");
        Map.Entry<String, Boolean> badValueEntry = new AbstractMap.SimpleEntry<>("k", true);
        assertThrows(ClassCastException.class, () -> map.entrySet().remove(badValueEntry), "remove must throw ClassCastException for wrong value type");
    }
}
