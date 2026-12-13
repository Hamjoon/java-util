package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class TrackingMap_values_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use a plain HashMap as the backing map – it is sufficient for exercising values()
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector; not strictly required
        trackingMap = null;
        backingMap = null;
    }

    @Test
    void valuesReflectCurrentMapContents() {
        // given
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        trackingMap.put("three", 3);
        // when
        Collection<Integer> values = trackingMap.values();
        // then
        assertEquals(3, values.size(), "values() should contain three elements");
        assertTrue(values.contains(1));
        assertTrue(values.contains(2));
        assertTrue(values.contains(3));
    }

    @Test
    void valuesAreLiveViewsOfTheBackingMap() {
        // given
        trackingMap.put("a", 10);
        trackingMap.put("b", 20);
        Collection<Integer> values = trackingMap.values();
        // when – add a new entry via the TrackingMap
        trackingMap.put("c", 30);
        // then – the values collection should see the new element
        assertEquals(3, values.size());
        assertTrue(values.contains(30));
        // when – remove an entry via the values view
        // removes the entry with value 20
        boolean removed = values.remove(20);
        // then – the underlying map must reflect the removal
        assertTrue(removed, "Removal via values() should succeed");
        assertEquals(2, trackingMap.size());
        assertFalse(trackingMap.containsKey("b"));
        assertFalse(values.contains(20));
    }

    @Test
    void valuesDoNotAffectKeyUsageTracking() {
        // given
        trackingMap.put("x", 100);
        trackingMap.put("y", 200);
        // when – call values() but do not access any keys via get/containsKey
        Collection<Integer> values = trackingMap.values();
        // just iterate to ensure the collection is usable
        int sum = values.stream().mapToInt(Integer::intValue).sum();
        assertEquals(300, sum);
        // then – expungeUnused should remove everything because no key was "used"
        trackingMap.expungeUnused();
        assertTrue(trackingMap.isEmpty(), "All entries should be removed after expungeUnused when no keys were accessed");
    }

    @Test
    void valuesReflectRemovalViaMapPutNull() {
        // given
        trackingMap.put("k1", 1);
        trackingMap.put("k2", 2);
        Collection<Integer> values = trackingMap.values();
        // when – replace a value with null using put()
        trackingMap.put("k1", null);
        // then – the values collection must contain null and no longer contain the old value
        assertEquals(2, values.size());
        assertTrue(values.contains(null));
        assertFalse(values.contains(1));
    }

    // ---------- Group: TrackingMap.values() ----------
    @Test
    @DisplayName("values() on empty map returns empty collection")
    void valuesEmptyMapReturnsEmptyCollection() {
        Collection<Integer> values = trackingMap.values();
        assertNotNull(values, "values() should never return null");
        assertTrue(values.isEmpty(), "Newly constructed TrackingMap should have empty values collection");
        assertEquals(0, values.size());
    }

    @Test
    @DisplayName("values() contains all values after populating map")
    void valuesContainAllInsertedValues() {
        trackingMap.put("1", 10);
        trackingMap.put("2", 20);
        trackingMap.put("3", 30);
        Collection<Integer> values = trackingMap.values();
        // order is not guaranteed – just check presence and size
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList(10, 20, 30)));
    }

    @Test
    @DisplayName("values view updates after adding a new entry")
    void valuesViewUpdatesAfterPut() {
        trackingMap.put("1", 10);
        trackingMap.put("2", 20);
        trackingMap.put("3", 30);
        Collection<Integer> values = trackingMap.values();
        // add a new entry after obtaining the view
        trackingMap.put("4", 40);
        assertEquals(4, values.size(), "Values view should reflect the newly added entry");
        assertTrue(values.contains(40));
    }

    @Test
    @DisplayName("removing a value via iterator removes the corresponding map entry")
    void iteratorRemovalAffectsUnderlyingMap() {
        trackingMap.put("1", 10);
        trackingMap.put("2", 20);
        trackingMap.put("3", 30);
        Collection<Integer> values = trackingMap.values();
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(20)) {
                // should delete the entry with value 20 (key "2")
                it.remove();
                break;
            }
        }
        assertEquals(2, values.size());
        assertFalse(values.contains(20));
        assertFalse(trackingMap.containsKey("2"));
        assertEquals(2, trackingMap.size());
    }

    @Test
    @DisplayName("consecutive calls to values() return the same collection instance")
    void valuesReturnsSameInstanceOnRepeatedCalls() {
        Collection<Integer> first = trackingMap.values();
        Collection<Integer> second = trackingMap.values();
        assertSame(first, second, "values() should return the same live view instance on each call");
    }

    // ---------- Group: TrackingMap.values() - additional scenarios ----------
    @Test
    @DisplayName("values view reflects map.clear()")
    void valuesReflectClear() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        Collection<Integer> values = trackingMap.values();
        trackingMap.clear();
        assertTrue(values.isEmpty(), "Values collection should be empty after map.clear()");
        assertEquals(0, values.size());
    }

    @Test
    @DisplayName("values view updates after map.remove(key)")
    void valuesReflectDirectRemove() {
        trackingMap.put("x", 100);
        trackingMap.put("y", 200);
        Collection<Integer> values = trackingMap.values();
        trackingMap.remove("x");
        assertEquals(1, values.size());
        assertFalse(values.contains(100));
        assertFalse(trackingMap.containsKey("x"));
    }

    @Test
    @DisplayName("add operation on values collection is unsupported")
    void valuesAddUnsupported() {
        trackingMap.put("k", 1);
        Collection<Integer> values = trackingMap.values();
        assertThrows(UnsupportedOperationException.class, () -> values.add(99), "Adding directly to values() collection must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("remove(value) on values collection deletes the corresponding map entry")
    void valuesRemoveDeletesEntry() {
        trackingMap.put("1", 10);
        trackingMap.put("2", 20);
        trackingMap.put("3", 30);
        Collection<Integer> values = trackingMap.values();
        boolean removed = values.remove(20);
        assertTrue(removed, "remove(value) should return true when the value existed");
        assertFalse(values.contains(20));
        assertFalse(trackingMap.containsKey("2"));
        assertEquals(2, trackingMap.size());
    }

    @Test
    @DisplayName("iterator.remove() before next() throws IllegalStateException")
    void iteratorRemoveBeforeNextThrows() {
        trackingMap.put("a", 1);
        Collection<Integer> values = trackingMap.values();
        Iterator<Integer> it = values.iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling iterator.remove() before iterator.next() must throw IllegalStateException");
    }

    @Test
    @DisplayName("modifying map during iteration causes ConcurrentModificationException")
    void iteratorDetectsConcurrentModification() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        Collection<Integer> values = trackingMap.values();
        Iterator<Integer> it = values.iterator();
        // advance to first element
        assertTrue(it.hasNext());
        it.next();
        // modify the map directly
        trackingMap.put("c", 3);
        // next() should now detect the structural change
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw ConcurrentModificationException after map is structurally modified");
    }

    // ---------- Group: TrackingMap.values() - internal map null ----------
    @Test
    @DisplayName("values() throws NullPointerException when internalMap is null")
    void valuesThrowsWhenInternalMapNull() throws Exception {
        // Use reflection to set the private internalMap field to null
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, null);
        assertThrows(NullPointerException.class, () -> trackingMap.values(), "Calling values() with a null internalMap should throw NullPointerException");
    }

    // ---------- Group: TrackingMap.values() - iterator edge cases ----------
    @Test
    @DisplayName("iterator.next() on empty collection throws NoSuchElementException")
    void iteratorNextOnEmptyThrows() {
        // empty map
        Collection<Integer> values = trackingMap.values();
        Iterator<Integer> it = values.iterator();
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    @Test
    @DisplayName("iterator.remove() called twice after a single next() throws IllegalStateException")
    void iteratorRemoveTwiceThrows() {
        trackingMap.put("k1", 1);
        Collection<Integer> values = trackingMap.values();
        Iterator<Integer> it = values.iterator();
        assertTrue(it.hasNext());
        // advance to first element
        it.next();
        // first removal is fine
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() twice without an intervening next() must throw IllegalStateException");
    }

    // ---------- Group: TrackingMap.values() - collection method edge cases ----------
    @Test
    @DisplayName("removeAll(null) throws NullPointerException")
    void removeAllNullThrows() {
        trackingMap.put("a", 1);
        Collection<Integer> values = trackingMap.values();
        assertThrows(NullPointerException.class, () -> values.removeAll(null), "removeAll(null) must throw NullPointerException");
    }

    @Test
    @DisplayName("retainAll(null) throws NullPointerException")
    void retainAllNullThrows() {
        trackingMap.put("a", 1);
        Collection<Integer> values = trackingMap.values();
        assertThrows(NullPointerException.class, () -> values.retainAll(null), "retainAll(null) must throw NullPointerException");
    }

    @Test
    @DisplayName("toArray(null) throws NullPointerException")
    void toArrayNullThrows() {
        trackingMap.put("a", 1);
        Collection<Integer> values = trackingMap.values();
        assertThrows(NullPointerException.class, () -> values.toArray((Object[]) null), "toArray((Object[])null) must throw NullPointerException");
    }
}