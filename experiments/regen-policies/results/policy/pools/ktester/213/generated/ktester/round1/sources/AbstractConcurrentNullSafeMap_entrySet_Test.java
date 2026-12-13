package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

class AbstractConcurrentNullSafeMap_entrySet_Test {

    private TestMap map;

    /**
     * Simple concrete implementation of the abstract class for testing purposes.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }

        // expose the internal map for verification (read‑only)
        ConcurrentHashMap<Object, Object> getInternalMap() {
            @SuppressWarnings("unchecked")
            ConcurrentHashMap<Object, Object> map = (ConcurrentHashMap<Object, Object>) internalMap;
            return map;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure no cross‑test contamination
        map.clear();
    }

    @Test
    void entrySetReflectsSizeAndContents() {
        // arrange
        map.put("a", "alpha");
        map.put(null, "nullKey");
        map.put("b", null);
        // overwrites previous null‑key entry with null value
        map.put(null, null);
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // act & assert
        assertEquals(3, entrySet.size(), "entrySet size must match number of distinct keys");
        // contains checks – we use AbstractMap.SimpleEntry for convenience
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("a", "alpha")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(null, null)));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("b", null)));
    }

    @Test
    void iteratorReturnsUnmaskedEntries() {
        map.put("x", "ex");
        map.put(null, "nullKey");
        map.put("y", null);
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // verify each entry returned by the iterator yields the original key/value
        for (Map.Entry<String, String> e : entrySet) {
            if ("x".equals(e.getKey())) {
                assertEquals("ex", e.getValue());
            } else if (e.getKey() == null) {
                assertEquals("nullKey", e.getValue());
            } else if ("y".equals(e.getKey())) {
                assertNull(e.getValue());
            } else {
                fail("Unexpected entry: " + e);
            }
        }
    }

    @Test
    void entrySetRemoveUpdatesUnderlyingMap() {
        map.put("k1", "v1");
        map.put("k2", "v2");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // remove an entry via the Set view
        boolean removed = entrySet.remove(new AbstractMap.SimpleEntry<>("k1", "v1"));
        assertTrue(removed, "remove should return true for existing entry");
        assertFalse(map.containsKey("k1"));
        assertEquals(1, entrySet.size());
        // attempt to remove a non‑existent entry
        boolean notRemoved = entrySet.remove(new AbstractMap.SimpleEntry<>("missing", "value"));
        assertFalse(notRemoved);
    }

    @Test
    void entrySetClearEmptiesMap() {
        map.put("one", "1");
        map.put(null, null);
        map.put("two", "2");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.isEmpty());
        entrySet.clear();
        assertTrue(entrySet.isEmpty());
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetContainsNonEntryObject() {
        map.put("a", "alpha");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.contains("not an entry"), "contains should return false for non‑Map.Entry objects");
    }

    @Test
    void entrySetContainsMatchingEntry() {
        map.put("key", "value");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("key", "value")), "contains should return true when key and value match");
    }

    @Test
    void entrySetContainsMismatchedValue() {
        map.put("key", "value");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>("key", "different")), "contains should return false when value differs");
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetRemoveNonEntryObject() {
        map.put("a", "alpha");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.remove("not an entry"), "remove should return false for non‑Map.Entry objects");
    }

    @Test
    void entrySetRemoveMatchingEntry() {
        map.put("k", "v");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertTrue(entrySet.remove(new AbstractMap.SimpleEntry<>("k", "v")), "remove should return true for an exact match");
        assertFalse(map.containsKey("k"));
    }

    @Test
    void entrySetRemoveMismatchedEntry() {
        map.put("k", "v");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.remove(new AbstractMap.SimpleEntry<>("k", "other")), "remove should return false when key/value do not match");
        assertTrue(map.containsKey("k"));
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorEntryEqualsNonEntry() {
        map.put("a", "alpha");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        assertFalse(entry.equals("string"), "Entry.equals should return false for non‑Map.Entry");
    }

    @Test
    void iteratorEntryEqualsEqualEntry() {
        map.put("a", "alpha");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        assertTrue(entry.equals(new AbstractMap.SimpleEntry<>("a", "alpha")), "Entry.equals should return true for equal key/value");
    }

    @Test
    void iteratorEntryEqualsDifferentEntry() {
        map.put("a", "alpha");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        assertFalse(entry.equals(new AbstractMap.SimpleEntry<>("a", "beta")), "Entry.equals should return false when value differs");
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorEntrySetValueReplacesUnderlyingValue() {
        map.put("k", "oldVal");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        String returnedOld = entry.setValue("newVal");
        assertEquals("oldVal", returnedOld, "setValue should return previous value");
        assertEquals("newVal", map.get("k"), "Underlying map must contain the new value");
    }

    @Test
    void iteratorEntrySetValueToNull() {
        map.put("k", "oldVal");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        String returnedOld = entry.setValue(null);
        assertEquals("oldVal", returnedOld, "setValue should return previous value even when new value is null");
        assertNull(map.get("k"), "Underlying map must store null after setValue(null)");
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetSizeReflectsUnderlyingMap() {
        map.put("x", "1");
        map.put("y", "2");
        map.put(null, null);
        assertEquals(3, map.entrySet().size(), "size() must reflect number of entries");
    }

    @Test
    void entrySetClearEmptiesUnderlyingMap() {
        map.put("a", "A");
        map.put("b", "B");
        map.entrySet().clear();
        assertTrue(map.isEmpty(), "Map should be empty after entrySet().clear()");
        assertEquals(0, map.entrySet().size(), "entrySet size must be zero after clear");
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorRemoveDeletesCurrentEntry() {
        map.put("k1", "v1");
        map.put("k2", "v2");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        // advance to first entry and remove it
        Map.Entry<String, String> first = it.next();
        it.remove();
        assertFalse(map.containsKey(first.getKey()), "Removed key must no longer be present in the map");
        assertEquals(1, map.size(), "Map size should decrease after iterator.remove()");
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorHasNextBeforeAndAfterIteration() {
        map.put("a", "1");
        map.put("b", "2");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertTrue(it.hasNext(), "hasNext should be true when entries are present");
        it.next();
        it.next();
        assertFalse(it.hasNext(), "hasNext should be false after consuming all entries");
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorNextHandlesMaskedNullKeyAndValue() {
        map.put(null, null);
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> e = it.next();
        assertNull(e.getKey(), "Iterator entry key should be null after unmasking");
        assertNull(e.getValue(), "Iterator entry value should be null after unmasking");
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetContainsNullKeyMatchingValue() {
        map.put(null, "val");
        assertTrue(map.entrySet().contains(new AbstractMap.SimpleEntry<>(null, "val")), "contains should succeed for matching null key");
    }

    @Test
    void entrySetContainsNullKeyMismatchedValue() {
        map.put(null, "val");
        assertFalse(map.entrySet().contains(new AbstractMap.SimpleEntry<>(null, "other")), "contains should fail when null key matches but value differs");
    }

    @Test
    void entrySetContainsNullValueMatchingKey() {
        map.put("k", null);
        assertTrue(map.entrySet().contains(new AbstractMap.SimpleEntry<>("k", null)), "contains should succeed for matching null value");
    }

    @Test
    void entrySetContainsNullValueMismatchedKey() {
        map.put("k", null);
        assertFalse(map.entrySet().contains(new AbstractMap.SimpleEntry<>("other", null)), "contains should fail when key differs even if value is null");
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetRemoveNullKeyMatchingValue() {
        map.put(null, "val");
        assertTrue(map.entrySet().remove(new AbstractMap.SimpleEntry<>(null, "val")), "remove should succeed for matching null key/value");
        assertFalse(map.containsKey(null));
    }

    @Test
    void entrySetRemoveNullKeyMismatchedValue() {
        map.put(null, "val");
        assertFalse(map.entrySet().remove(new AbstractMap.SimpleEntry<>(null, "other")), "remove should fail when null key matches but value differs");
        assertTrue(map.containsKey(null));
    }

    @Test
    void entrySetRemoveNullValueMatchingKey() {
        map.put("k", null);
        assertTrue(map.entrySet().remove(new AbstractMap.SimpleEntry<>("k", null)), "remove should succeed for matching null value");
        assertFalse(map.containsKey("k"));
    }

    @Test
    void entrySetRemoveNullValueMismatchedKey() {
        map.put("k", null);
        assertFalse(map.entrySet().remove(new AbstractMap.SimpleEntry<>("other", null)), "remove should fail when key differs even if value is null");
        assertTrue(map.containsKey("k"));
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorEntryHashCodeMatchesXorFormula() {
        map.put("key", "val");
        map.put(null, "val2");
        map.put("k3", null);
        for (Map.Entry<String, String> e : map.entrySet()) {
            int expected = (e.getKey() == null ? 0 : e.getKey().hashCode()) ^ (e.getValue() == null ? 0 : e.getValue().hashCode());
            assertEquals(expected, e.hashCode(), "Entry.hashCode must equal Objects.hashCode(key) ^ Objects.hashCode(value)");
        }
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorEntryToStringWithNullKey() {
        map.put(null, "someVal");
        Map.Entry<String, String> e = map.entrySet().iterator().next();
        assertEquals("null=someVal", e.toString(), "toString must render \"null=someVal\" when key is null");
    }

    @Test
    void iteratorEntryToStringWithNullValue() {
        map.put("someKey", null);
        Map.Entry<String, String> e = map.entrySet().iterator().next();
        assertEquals("someKey=null", e.toString(), "toString must render \"someKey=null\" when value is null");
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorRemoveWithoutNextThrows() {
        map.put("a", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorRemoveTwiceThrows() {
        map.put("a", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        it.next();
        // first removal OK
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Second remove() without intervening next() must throw IllegalStateException");
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetContainsClassCastOnWrongKeyType() {
        map.put("good", "value");
        AbstractMap.SimpleEntry<Integer, String> wrongKey = new AbstractMap.SimpleEntry<>(123, "value");
        assertThrows(ClassCastException.class, () -> map.entrySet().contains(wrongKey), "contains should throw ClassCastException when key type is incompatible");
    }

    @Test
    void entrySetContainsClassCastOnWrongValueType() {
        map.put("good", "value");
        AbstractMap.SimpleEntry<String, Integer> wrongValue = new AbstractMap.SimpleEntry<>("good", 999);
        assertThrows(ClassCastException.class, () -> map.entrySet().contains(wrongValue), "contains should throw ClassCastException when value type is incompatible");
    }

    @Test
    void entrySetRemoveClassCastOnWrongKeyType() {
        map.put("good", "value");
        AbstractMap.SimpleEntry<Integer, String> wrongKey = new AbstractMap.SimpleEntry<>(123, "value");
        assertThrows(ClassCastException.class, () -> map.entrySet().remove(wrongKey), "remove should throw ClassCastException when key type is incompatible");
    }

    @Test
    void entrySetRemoveClassCastOnWrongValueType() {
        map.put("good", "value");
        AbstractMap.SimpleEntry<String, Integer> wrongValue = new AbstractMap.SimpleEntry<>("good", 999);
        assertThrows(ClassCastException.class, () -> map.entrySet().remove(wrongValue), "remove should throw ClassCastException when value type is incompatible");
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorNextAfterExhaustionThrows() {
        map.put("a", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        // consume the only element
        it.next();
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after iterator is exhausted must throw NoSuchElementException");
    }
}
