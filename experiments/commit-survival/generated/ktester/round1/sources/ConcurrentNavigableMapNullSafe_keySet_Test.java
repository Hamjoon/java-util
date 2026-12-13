package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_keySet_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; the map itself does not hold external resources
        map = null;
    }

    @Test
    void keySetContainsAllKeysAndPreservesOrderIncludingNull() {
        // Arrange – insert keys in a non‑sorted order and include a null key
        map.put("b", 2);
        map.put("a", 1);
        map.put(null, 99);
        // Act – obtain the key set view
        NavigableSet<String> keySet = map.keySet();
        // Assert – size and containment
        assertEquals(3, keySet.size(), "Key set should contain three elements");
        assertTrue(keySet.contains("a"));
        assertTrue(keySet.contains("b"));
        assertTrue(keySet.contains(null));
        // Assert – natural ordering with null considered last
        List<String> iterationOrder = new ArrayList<>(keySet);
        List<String> expectedOrder = Arrays.asList("a", "b", null);
        assertEquals(expectedOrder, iterationOrder, "Iteration order should be natural order with null last");
    }

    @Test
    void keySetRemovalIsReflectedInMap() {
        // Arrange
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 30);
        NavigableSet<String> keySet = map.keySet();
        // Act – remove a key via the set view
        boolean removed = keySet.remove("x");
        // Assert – removal succeeded and map is updated
        assertTrue(removed, "Removing an existing key via the set should return true");
        assertNull(map.get("x"), "Map should no longer contain the removed key");
        assertEquals(2, map.size(), "Map size should decrease after removal");
        assertFalse(keySet.contains("x"), "Key set should no longer contain the removed key");
    }

    @Test
    void keySetProvidesNavigableOperations() {
        // Arrange
        map.put("c", 3);
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 99);
        NavigableSet<String> keySet = map.keySet();
        // Act & Assert – navigational queries
        assertEquals("a", keySet.first(), "First (lowest) key should be 'a'");
        assertEquals(null, keySet.last(), "Last (highest) key should be null");
        assertEquals("b", keySet.higher("a"), "Key higher than 'a' should be 'b'");
        assertEquals("a", keySet.lower("b"), "Key lower than 'b' should be 'a'");
        // lower(null) should be the greatest non‑null key
        assertEquals("c", keySet.lower(null), "Key lower than null should be the greatest non‑null key");
        // higher(null) should be null because null is the greatest element
        assertNull(keySet.higher(null), "There is no key higher than null");
    }

    @Test
    void keySetIsLiveViewReflectingSubsequentMapChanges() {
        // Arrange
        map.put("m", 100);
        map.put(null, 200);
        NavigableSet<String> keySet = map.keySet();
        // Act – modify the map after obtaining the set
        map.put("n", 300);
        map.remove(null);
        // Assert – the set view reflects those changes
        assertTrue(keySet.contains("n"), "Key set should reflect newly added key");
        assertFalse(keySet.contains(null), "Key set should reflect removal of null key");
        assertEquals(2, keySet.size(), "Key set size should match current map size");
    }

    @Test
    void emptyMapKeySetIsEmpty() {
        // No entries added – map is empty
        NavigableSet<String> keySet = map.keySet();
        assertEquals(0, keySet.size(), "keySet() on an empty map should be empty");
        assertTrue(keySet.isEmpty(), "keySet() should report empty");
        assertFalse(keySet.iterator().hasNext(), "Iterator should have no elements");
    }

    @Test
    void populatedMapKeySetContainsAllKeys() {
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        NavigableSet<String> keySet = map.keySet();
        assertEquals(3, keySet.size(), "Size should match number of inserted keys");
        assertTrue(keySet.containsAll(Arrays.asList("apple", "banana", "cherry")), "keySet() must contain all inserted keys");
        assertEquals("apple", keySet.first(), "First key should be the smallest (apple)");
        assertEquals("cherry", keySet.last(), "Last key should be the greatest (cherry)");
    }

    @Test
    void dynamicViewReflectsAdditionsAndRemovals() {
        // Initial population
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        NavigableSet<String> keySet = map.keySet();
        // Add a new entry after obtaining the view
        map.put("date", 4);
        assertEquals(4, keySet.size(), "After adding 'date', keySet size should be 4");
        assertTrue(keySet.contains("date"), "keySet should contain newly added key 'date'");
        // Remove an existing entry
        map.remove("apple");
        assertEquals(3, keySet.size(), "After removing 'apple', keySet size should be 3");
        assertFalse(keySet.contains("apple"), "keySet should no longer contain 'apple'");
    }

    @Test
    void nullKeyIsHandledCorrectly() {
        map.put(null, 99);
        NavigableSet<String> keySet = map.keySet();
        assertEquals(1, keySet.size(), "Map with only a null key should have size 1");
        assertTrue(keySet.contains(null), "keySet must contain null");
        assertNull(keySet.first(), "first() should return null when it is the only key");
        assertNull(keySet.last(), "last() should return null when it is the only key");
    }

    @Test
    void removalViaViewUpdatesBothMapAndSet() {
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        NavigableSet<String> keySet = map.keySet();
        boolean removed = keySet.remove("banana");
        assertTrue(removed, "Removal via set should return true");
        assertEquals(2, map.size(), "Map size should be 2 after removal");
        assertEquals(2, keySet.size(), "Set size should be 2 after removal");
        assertFalse(map.containsKey("banana"), "Map must no longer contain the removed key");
        assertTrue(keySet.containsAll(Arrays.asList("apple", "cherry")), "Set should contain the remaining keys");
    }

    @Test
    void keySetDoesNotSupportAddition() {
        NavigableSet<String> keySet = map.keySet();
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("date"), "Adding to the keySet view must throw UnsupportedOperationException");
    }

    @Test
    void clearOperationEmptiesMapAndSet() {
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        NavigableSet<String> keySet = map.keySet();
        keySet.clear();
        assertEquals(0, map.size(), "Map should be empty after set.clear()");
        assertEquals(0, keySet.size(), "Set should be empty after clear()");
        assertTrue(map.isEmpty(), "Map should report empty");
        assertTrue(keySet.isEmpty(), "Set should report empty");
    }

    @Test
    void customComparatorOrdersByLength() {
        Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
        // Assume a constructor that accepts a Comparator exists
        ConcurrentNavigableMapNullSafe<String, Integer> lengthMap = new ConcurrentNavigableMapNullSafe<>(lengthComparator);
        lengthMap.put("a", 1);
        lengthMap.put("bb", 2);
        lengthMap.put("ccc", 3);
        NavigableSet<String> keySet = lengthMap.keySet();
        assertEquals("a", keySet.first(), "First key should be the shortest string");
        assertEquals("ccc", keySet.last(), "Last key should be the longest string");
        List<String> iteration = new ArrayList<>(keySet);
        assertEquals(Arrays.asList("a", "bb", "ccc"), iteration, "Iteration order must follow length‑based ordering");
    }

    @Test
    void subsetViewIsLive() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("d", 4);
        NavigableSet<String> fullSet = map.keySet();
        // Create subset (b, true) to (d, false) => should include only "b" initially
        NavigableSet<String> subSet = fullSet.subSet("b", true, "d", false);
        assertTrue(subSet.isEmpty(), "Initial subset should be empty (no key between b and d exclusive)");
        // Add a key that falls inside the bounds
        map.put("c", 3);
        assertEquals(1, subSet.size(), "Subset should contain the newly added key 'c'");
        assertTrue(subSet.contains("c"), "Subset must contain 'c' after insertion");
        // Remove the key and verify the subset updates
        map.remove("c");
        assertTrue(subSet.isEmpty(), "Subset should be empty after removing 'c'");
    }

    @Test
    void containsNonExistingKeyReturnsFalse() {
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        NavigableSet<String> keySet = map.keySet();
        assertFalse(keySet.contains("durian"), "contains() must return false for absent key");
    }

    @Test
    void keySetThrowsWhenInternalMapIsNull() throws Exception {
        // Use reflection to nullify the internalMap field defined in the superclass
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        assertThrows(NullPointerException.class, () -> map.keySet(), "Calling keySet() when internalMap is null should throw NullPointerException");
    }

    @Test
    void mixedNonComparableKeysCauseClassCastExceptionOnOrderedOperation() {
        // Insert an Integer and a String – natural ordering cannot compare them
        ConcurrentNavigableMapNullSafe<Object, Integer> mixedMap = new ConcurrentNavigableMapNullSafe<>();
        mixedMap.put(1, 10);
        mixedMap.put("a", 20);
        NavigableSet<Object> keySet = mixedMap.keySet();
        // Any ordered operation (e.g., first()) should trigger ClassCastException
        assertThrows(ClassCastException.class, keySet::first, "first() should fail when keys are not mutually comparable");
    }

    @Test
    void comparatorRejectsNullKeyThrowsNullPointerException() {
        // Comparator that does not handle null (calls length())
        Comparator<String> noNullComparator = (s1, s2) -> Integer.compare(s1.length(), s2.length());
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithBadComparator = new ConcurrentNavigableMapNullSafe<>(noNullComparator);
        // null key is allowed by the wrapper
        mapWithBadComparator.put(null, 1);
        NavigableSet<String> keySet = mapWithBadComparator.keySet();
        // Accessing ordered operations should cause the comparator to receive null
        assertThrows(NullPointerException.class, keySet::first, "Comparator that cannot handle null should cause NPE on first()");
        assertThrows(NullPointerException.class, () -> keySet.contains(null), "contains(null) should also trigger the comparator and throw NPE");
    }
}
