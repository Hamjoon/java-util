package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import java.util.function.BiFunction;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_entrySet_Test {

    private ConcurrentMap<Object, Object> internalMap;

    private TestMap map;

    // <String,Integer> for class‑cast tests
    private GenericTestMap<String, Integer> intMap;

    /**
     * Concrete implementation used only for testing the abstract class with <String,String>.
     */
    private static final class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    /**
     * Generic concrete implementation to allow different key/value types in tests.
     */
    private static final class GenericTestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        GenericTestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        internalMap = new ConcurrentHashMap<>();
        map = new TestMap(internalMap);
        intMap = new GenericTestMap<>(new ConcurrentHashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean map.
        internalMap.clear();
    }

    @Test
    void entrySetIteratesAllEntriesIncludingNulls() {
        // Arrange – put a regular entry and entries with null key/value.
        map.put("a", "alpha");
        map.put(null, "nullKey");
        map.put("b", null);
        // Act – obtain the entry set and collect entries into a list.
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        List<Map.Entry<String, String>> entries = new ArrayList<>(entrySet);
        // Assert – size matches and each entry reflects the correct (unmasked) key/value.
        assertEquals(3, entries.size(), "Entry set size must reflect all map entries");
        // Helper to find an entry by key.
        Map<String, String> asMap = new HashMap<>();
        for (Map.Entry<String, String> e : entries) {
            asMap.put(e.getKey(), e.getValue());
        }
        assertEquals("alpha", asMap.get("a"));
        assertEquals("nullKey", asMap.get(null));
        assertNull(asMap.get("b"));
    }

    @Test
    void entrySetSizeReflectsInternalMapSize() {
        // Arrange
        map.put("x", "1");
        map.put("y", "2");
        // Act
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Assert
        assertEquals(2, entrySet.size());
        assertEquals(map.size(), entrySet.size());
    }

    @Test
    void entrySetContainsDetectsExistingEntry() {
        // Arrange
        map.put("k1", "v1");
        map.put(null, null);
        // Act
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Assert – contains should be true for both entries.
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("k1", "v1")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(null, null)));
        // And false for a non‑present entry.
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>("missing", "value")));
    }

    @Test
    void entrySetRemoveDeletesEntryFromMap() {
        // Arrange
        map.put("toRemove", "value");
        map.put("stay", "value2");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Act
        boolean removed = entrySet.remove(new AbstractMap.SimpleEntry<>("toRemove", "value"));
        // Assert
        assertTrue(removed, "remove should report successful deletion");
        assertFalse(map.containsKey("toRemove"));
        assertEquals(1, entrySet.size());
    }

    @Test
    void entrySetClearEmptiesMap() {
        // Arrange
        map.put("k", "v");
        map.put(null, "nullKey");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Act
        entrySet.clear();
        // Assert
        assertTrue(map.isEmpty(), "Map should be empty after clear via entrySet");
        assertTrue(entrySet.isEmpty(), "Entry set should be empty after clear");
    }

    // ----- entrySet size and clear (additional verification) -------------
    @Test
    void entrySetSizeAfterPuttingThreeEntries() {
        map.put("a", "1");
        map.put("b", "2");
        map.put("c", "3");
        assertEquals(3, map.entrySet().size(), "size() must return 3 after three puts");
    }

    @Test
    void entrySetSizeZeroAfterClear() {
        map.put("a", "1");
        map.put("b", "2");
        map.put("c", "3");
        Set<Map.Entry<String, String>> es = map.entrySet();
        es.clear();
        assertEquals(0, es.size(), "size() must be 0 after clear");
        assertTrue(map.isEmpty(), "underlying map must be empty after clear");
    }

    // ----- iterator – normal entries ---------------------------------------
    @Test
    void iteratorHasNextAndNextReturnsCorrectEntry() {
        map.put("x", "10");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertTrue(it.hasNext(), "iterator should have next");
        Map.Entry<String, String> e = it.next();
        assertEquals("x", e.getKey());
        assertEquals("10", e.getValue());
    }

    @Test
    void iteratorHasNextFalseAfterConsumingOnlyElement() {
        map.put("x", "10");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        // consume
        it.next();
        assertFalse(it.hasNext(), "iterator should have no more elements");
    }

    // ----- iterator – null handling (mask/unmask) -------------------------
    @Test
    void iteratorReturnsEntryWithNullKeyAndValue() {
        map.put(null, null);
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> e = it.next();
        assertNull(e.getKey(), "key must be null after unmasking");
        assertNull(e.getValue(), "value must be null after unmasking");
    }

    @Test
    void iteratorEntrySetValueUpdatesUnderlyingMapAndReturnsPreviousNull() {
        map.put(null, null);
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> e = it.next();
        String previous = e.setValue("new");
        assertNull(previous, "previous value should be null");
        assertEquals("new", map.get(null), "underlying map must contain the new value");
    }

    // ----- entrySet contains – type check ----------------------------------
    @Test
    void entrySetContainsNonEntryReturnsFalse() {
        assertFalse(map.entrySet().contains("notAnEntry"));
    }

    // ----- entrySet contains – matching entry ------------------------------
    @Test
    void entrySetContainsMatchingEntry() {
        map.put("k", "5");
        assertTrue(map.entrySet().contains(new AbstractMap.SimpleEntry<>("k", "5")));
    }

    @Test
    void entrySetContainsMatchingNullEntry() {
        map.put(null, null);
        assertTrue(map.entrySet().contains(new AbstractMap.SimpleEntry<>(null, null)));
    }

    // ----- entrySet contains – non‑matching entry -------------------------
    @Test
    void entrySetContainsSameKeyDifferentValue() {
        map.put("k", "5");
        assertFalse(map.entrySet().contains(new AbstractMap.SimpleEntry<>("k", "99")));
    }

    @Test
    void entrySetContainsMissingKey() {
        map.put("k", "5");
        assertFalse(map.entrySet().contains(new AbstractMap.SimpleEntry<>("missing", "5")));
    }

    // ----- entrySet remove – type check ------------------------------------
    @Test
    void entrySetRemoveNonEntryReturnsFalse() {
        assertFalse(map.entrySet().remove(12345));
    }

    // ----- entrySet remove – successful removal ----------------------------
    @Test
    void entrySetRemoveSuccessful() {
        map.put("toRemove", "val");
        boolean removed = map.entrySet().remove(new AbstractMap.SimpleEntry<>("toRemove", "val"));
        assertTrue(removed);
        assertNull(map.get("toRemove"));
    }

    // ----- Entry equals and hashCode ---------------------------------------
    @Test
    void entryEqualsNonEntryReturnsFalse() {
        map.put("a", "1");
        Map.Entry<String, String> e = map.entrySet().iterator().next();
        assertFalse(e.equals("someString"));
    }

    @Test
    void entryEqualsAndHashCodeForIdenticalEntries() {
        map.put("a", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> e1 = it.next();
        // create a second entry via a new iterator (same underlying data)
        Map.Entry<String, String> e2 = map.entrySet().iterator().next();
        assertTrue(e1.equals(e2));
        assertEquals(e1.hashCode(), e2.hashCode());
    }

    @Test
    void entryEqualsDifferentValuesReturnsFalse() {
        map.put("a", "1");
        // overwrite with different value
        map.put("a", "2");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> e1 = it.next();
        // create a manual entry with same key but different value
        Map.Entry<String, String> e2 = new AbstractMap.SimpleEntry<>("a", "1");
        assertFalse(e1.equals(e2));
    }

    // ----- Entry toString --------------------------------------------------
    @Test
    void entryToStringProducesKeyEqualsValue() {
        map.put("foo", "bar");
        Map.Entry<String, String> e = map.entrySet().iterator().next();
        assertEquals("foo=bar", e.toString());
    }

    @Test
    void entryToStringHandlesNulls() {
        map.put(null, null);
        Map.Entry<String, String> e = map.entrySet().iterator().next();
        assertEquals("null=null", e.toString());
    }

    // ----- entrySet iterator remove behavior --------------------------------
    @Test
    void iteratorRemoveDeletesEntryFromMap() {
        map.put("r1", "100");
        map.put("r2", "200");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> first = it.next();
        assertEquals("r1", first.getKey());
        // remove first entry
        it.remove();
        assertFalse(map.containsKey("r1"));
        assertEquals(1, map.entrySet().size());
    }

    @Test
    void iteratorRemoveBeforeNextThrowsIllegalStateException() {
        map.put("x", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void iteratorSecondRemoveWithoutNextThrowsIllegalStateException() {
        map.put("x", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        it.next();
        // first removal ok
        it.remove();
        assertThrows(IllegalStateException.class, it::remove);
    }

    // ----- entrySet iterator edge cases ------------------------------------
    @Test
    void iteratorOnEmptyMapHasNextFalseAndNextThrows() {
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iteratorHasNextFalseAfterClear() {
        map.put("a", "1");
        map.put("b", "2");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        // clear via entrySet while iterator is still alive
        map.entrySet().clear();
        assertFalse(it.hasNext());
    }

    // ----- entrySet contains – value mismatch with null key ----------------
    @Test
    void entrySetContainsNullKeyDifferentValueReturnsFalse() {
        map.put(null, "value");
        assertFalse(map.entrySet().contains(new AbstractMap.SimpleEntry<>(null, "different")));
    }

    // ----- entrySet remove – value mismatch --------------------------------
    @Test
    void entrySetRemoveValueMismatchReturnsFalse() {
        map.put("k", "5");
        boolean removed = map.entrySet().remove(new AbstractMap.SimpleEntry<>("k", "6"));
        assertFalse(removed);
        assertEquals("5", map.get("k"));
    }

    @Test
    void entrySetRemoveNullKeyDifferentValueReturnsFalse() {
        map.put(null, null);
        boolean removed = map.entrySet().remove(new AbstractMap.SimpleEntry<>(null, "notnull"));
        assertFalse(removed);
        assertNull(map.get(null));
    }

    // ----- Entry setValue – previous non‑null value ------------------------
    @Test
    void entrySetValueReturnsPreviousAndUpdatesMap() {
        map.put("p", "42");
        Map.Entry<String, String> e = map.entrySet().iterator().next();
        String old = e.setValue("99");
        assertEquals("42", old);
        assertEquals("99", map.get("p"));
    }

    // ----- Entry setValue – null new value ---------------------------------
    @Test
    void entrySetValueNullNewValue() {
        map.put("q", "old");
        Map.Entry<String, String> e = map.entrySet().iterator().next();
        String old = e.setValue(null);
        assertEquals("old", old);
        assertNull(map.get("q"));
    }

    // ----- Entry equals – different key types --------------------------------
    @Test
    void entryEqualsDifferentKeyTypesReturnsFalse() {
        // Use a map with Object keys to store an Integer key.
        GenericTestMap<Object, String> objMap = new GenericTestMap<>(new ConcurrentHashMap<>());
        objMap.put(1, "v");
        Map.Entry<Object, String> e = objMap.entrySet().iterator().next();
        // Compare with a Long key having the same numeric value.
        assertFalse(e.equals(new AbstractMap.SimpleEntry<>(1L, "v")));
    }

    // ----- Entry hashCode – null key and null value -------------------------
    @Test
    void entryHashCodeWithBothNullsIsZero() {
        map.put(null, null);
        Map.Entry<String, String> e = map.entrySet().iterator().next();
        assertEquals(0, e.hashCode(), "hashCode should be 0 when both key and value are null");
    }

    // ----- entrySet contains – class cast exception -------------------------
    @Test
    void entrySetContainsClassCastExceptionForWrongKeyType() {
        map.put("a", "1");
        // The map expects String keys; passing Integer should cause ClassCastException.
        assertThrows(ClassCastException.class, () -> map.entrySet().contains(new AbstractMap.SimpleEntry<>(123, "val")));
    }

    @Test
    void entrySetContainsClassCastExceptionForWrongValueType() {
        GenericTestMap<String, Integer> stringIntMap = new GenericTestMap<>(new ConcurrentHashMap<>());
        stringIntMap.put("k", 10);
        // Passing a Date as value should trigger ClassCastException during cast to V.
        assertThrows(ClassCastException.class, () -> stringIntMap.entrySet().contains(new AbstractMap.SimpleEntry<>("k", new Date())));
    }

    // ----- entrySet remove – class cast exception ---------------------------
    @Test
    void entrySetRemoveClassCastExceptionForWrongKeyType() {
        map.put("a", "1");
        assertThrows(ClassCastException.class, () -> map.entrySet().remove(new AbstractMap.SimpleEntry<>(true, "1")));
    }

    @Test
    void entrySetRemoveClassCastExceptionForWrongValueType() {
        GenericTestMap<String, Integer> stringIntMap = new GenericTestMap<>(new ConcurrentHashMap<>());
        stringIntMap.put("k", 5);
        assertThrows(ClassCastException.class, () -> stringIntMap.entrySet().remove(new AbstractMap.SimpleEntry<>("k", new Object())));
    }

    // ----- Entry setValue – class cast exception ----------------------------
    @Test
    void entrySetValueClassCastException() {
        GenericTestMap<String, Integer> stringIntMap = new GenericTestMap<>(new ConcurrentHashMap<>());
        stringIntMap.put("num", 42);
        Map.Entry<String, Integer> e = stringIntMap.entrySet().iterator().next();
        // Attempt to set a String where Integer is expected.
        assertThrows(ClassCastException.class, () -> {
            // The raw type is used to bypass compile‑time checking.
            @SuppressWarnings("unchecked")
            Map.Entry raw = e;
            raw.setValue("notAnInteger");
        });
    }
}
