package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Map.Entry;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.concurrent.ConcurrentSkipListMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_firstEntry_Test {

    /**
     * The map under test.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Creates a fresh map before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    /**
     * Clears the reference after each test – helps GC in large suites.
     */
    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Verify that {@code firstEntry()} returns the entry with the smallest
     * non‑null key according to natural ordering, and that a {@code null}
     * key (which is considered last) is ignored for the “first” element.
     */
    @Test
    void testFirstEntryWithMixedKeys() {
        // Arrange – insert entries in non‑sorted order and a null key.
        map.put("b", 2);
        map.put("a", 1);
        // null is treated as the greatest key
        map.put(null, 100);
        // Act
        Entry<String, Integer> first = map.firstEntry();
        // Assert – the entry with key "a" should be returned.
        assertNotNull(first, "firstEntry() should not be null when map has entries");
        assertEquals("a", first.getKey(), "The smallest key should be 'a'");
        assertEquals(1, first.getValue(), "Value associated with key 'a' should be 1");
    }

    /**
     * When the map contains only a {@code null} key, {@code firstEntry()}
     * should return that entry because it is the sole element.
     */
    @Test
    void testFirstEntryOnlyNullKey() {
        // Arrange
        map.put(null, 42);
        // Act
        Entry<String, Integer> first = map.firstEntry();
        // Assert
        assertNotNull(first, "firstEntry() should return the null‑key entry when it is the only entry");
        assertNull(first.getKey(), "Key of the entry should be null");
        assertEquals(42, first.getValue(), "Value associated with null key should be 42");
    }

    /**
     * An empty map must return {@code null} from {@code firstEntry()}.
     */
    @Test
    void testFirstEntryEmptyMap() {
        // Act
        Entry<String, Integer> first = map.firstEntry();
        // Assert
        assertNull(first, "firstEntry() must return null for an empty map");
    }

    /**
     * Verify that the returned entry reflects the current mapping.
     * Changing the map after retrieving the entry should not affect the
     * previously obtained {@code Entry} instance (the entry is a snapshot
     * of the internal map at the time of the call).
     */
    @Test
    void testFirstEntrySnapshotBehaviour() {
        // Arrange
        map.put("x", 10);
        map.put("y", 20);
        // should be "x"
        Entry<String, Integer> first = map.firstEntry();
        // Act – modify the map after obtaining the entry
        // now "a" becomes the new first key
        map.put("a", 1);
        // Assert – the previously obtained entry still reflects the old state
        assertEquals("x", first.getKey(), "Snapshot entry should still have key 'x'");
        assertEquals(10, first.getValue(), "Snapshot entry should still have value 10");
    }

    /**
     * When the map contains keys 2 and 1, the entry with key 1 (the smallest)
     * must be returned.
     */
    @Test
    void testFirstEntryReturnsSmallestKey() {
        // Arrange – use integer keys to test natural ordering
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "b");
        intMap.put(1, "a");
        // Act
        Entry<Integer, String> first = intMap.firstEntry();
        // Assert
        assertNotNull(first, "firstEntry() should not be null when entries exist");
        assertEquals(1, first.getKey(), "The smallest key should be 1");
        assertEquals("a", first.getValue(), "Value associated with key 1 should be \"a\"");
    }

    /**
     * The entry returned by {@code firstEntry()} must be a mutable wrapper.
     * Updating its value via {@code setValue} should affect the underlying map.
     */
    @Test
    void testFirstEntryReturnedEntryIsMutable() {
        // Arrange
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "original");
        intMap.put(2, "second");
        // Act – obtain the first entry and mutate its value
        Entry<Integer, String> first = intMap.firstEntry();
        assertNotNull(first, "firstEntry() must return a non‑null entry");
        String previous = first.setValue("updated");
        // Assert – the map reflects the new value and the old value is returned by setValue
        assertEquals("original", previous, "setValue should return the previous value");
        assertEquals("updated", intMap.get(1), "Underlying map must contain the updated value");
        assertEquals("updated", first.getValue(), "The entry instance should now hold the updated value");
    }

    /**
     * If the internal map reference is {@code null}, {@code firstEntry()}
     * should throw a {@link NullPointerException}.
     */
    @Test
    void testFirstEntryWhenInternalMapIsNull() throws Exception {
        // Use reflection to set the protected field 'internalMap' to null.
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> map.firstEntry(), "firstEntry() should throw NPE when internalMap is null");
    }

    /**
     * If the internal map is not a {@link ConcurrentSkipListMap} (e.g. a plain
     * {@link HashMap}), the cast performed inside {@code firstEntry()} will fail
     * with a {@link ClassCastException}.
     */
    @Test
    void testFirstEntryWhenInternalMapHasWrongType() throws Exception {
        // Replace the internal map with a HashMap (which does not implement ConcurrentSkipListMap)
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new HashMap<>());
        // Act & Assert
        assertThrows(ClassCastException.class, () -> map.firstEntry(), "firstEntry() should throw CCE when internalMap is not a ConcurrentSkipListMap");
    }
}
