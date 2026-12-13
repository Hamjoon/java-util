package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map.Entry;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_firstEntry_Test {

    /**
     * The map under test.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Creates a fresh map before each test case.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    /**
     * Clears the reference after each test – helps the GC in long test suites.
     */
    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /* ---------------------------------------------------------------------- */
    private void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Object newMap) throws Exception {
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(target, newMap);
    }

    /**
     * Verifies that {@code firstEntry()} returns the entry with the smallest
     * (natural) key when the map contains several non‑null keys.
     */
    @Test
    void firstEntryReturnsLowestKey() {
        map.put("b", 2);
        map.put("a", 1);
        map.put("c", 3);
        // null is considered *last* in the ordering
        map.put(null, 100);
        Entry<String, Integer> entry = map.firstEntry();
        assertNotNull(entry, "firstEntry() should not be null when map has entries");
        assertEquals("a", entry.getKey(), "The smallest key should be returned");
        assertEquals(1, entry.getValue(), "Value must correspond to the smallest key");
    }

    /**
     * Verifies that {@code firstEntry()} returns {@code null} when the map is empty.
     */
    @Test
    void firstEntryOnEmptyMapReturnsNull() {
        assertNull(map.firstEntry(), "firstEntry() must return null for an empty map");
    }

    /**
     * Verifies the behaviour when the map only contains a {@code null} key.
     * According to the class contract, null keys are ordered *last*.
     * When they are the sole element they are also the first element, so the
     * returned entry should have a {@code null} key.
     */
    @Test
    void firstEntryWithOnlyNullKey() {
        map.put(null, 42);
        Entry<String, Integer> entry = map.firstEntry();
        assertNotNull(entry, "firstEntry() should return the sole entry even if the key is null");
        assertNull(entry.getKey(), "Key of the entry must be null");
        assertEquals(42, entry.getValue(), "Value must match the stored null‑key entry");
    }

    /**
     * Verifies that {@code firstEntry()} does not expose the internal sentinel
     * object used for null‑key handling. The returned entry's key should be
     * the *logical* key (null) and not the sentinel string.
     */
    @Test
    void firstEntryDoesNotExposeSentinelForNullKey() {
        map.put(null, 7);
        map.put("x", 9);
        Entry<String, Integer> entry = map.firstEntry();
        // Because "x" is a normal key and null is ordered last, the first entry must be "x"
        assertEquals("x", entry.getKey());
        assertEquals(9, entry.getValue());
    }

    /**
     * Group: firstEntry behavior – empty underlying map returns null.
     */
    @Test
    void firstEntryEmptyUnderlyingMapReturnsNull() {
        // map is already empty
        assertNull(map.firstEntry(), "Empty map should yield null from firstEntry()");
    }

    /**
     * Group: firstEntry behavior – single entry.
     */
    @Test
    void firstEntrySingleEntry() {
        map.put("apple", 1);
        Entry<String, Integer> entry = map.firstEntry();
        assertNotNull(entry);
        assertEquals("apple", entry.getKey());
        assertEquals(1, entry.getValue());
    }

    /**
     * Group: firstEntry behavior – multiple entries, lowest natural key.
     */
    @Test
    void firstEntryMultipleEntriesLowestKey() {
        map.put("gamma", 3);
        map.put("alpha", 1);
        map.put("beta", 2);
        Entry<String, Integer> entry = map.firstEntry();
        assertNotNull(entry);
        assertEquals("alpha", entry.getKey());
        assertEquals(1, entry.getValue());
    }

    /**
     * Group: firstEntry behavior – underlying map returns null entry (e.g., cleared after call).
     * We simulate this by mocking the internal {@link ConcurrentSkipListMap}.
     */
    @Test
    void firstEntryUnderlyingMapReturnsNullEntry() throws Exception {
        // Mock a ConcurrentSkipListMap that returns null from firstEntry()
        @SuppressWarnings("unchecked")
        ConcurrentSkipListMap mocked = Mockito.mock(ConcurrentSkipListMap.class);
        Mockito.when(mocked.firstEntry()).thenReturn(null);
        // Inject the mock via reflection
        setInternalMap(map, mocked);
        assertNull(map.firstEntry(), "firstEntry() should propagate a null entry from the internal map");
    }

    /**
     * Group: firstEntry with null key handling – only a null key present.
     */
    @Test
    void firstEntryOnlyNullKey() {
        map.put(null, 99);
        Entry<String, Integer> entry = map.firstEntry();
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertEquals(99, entry.getValue());
    }

    /**
     * Group: firstEntry with null key handling – null key considered lowest
     * using a custom comparator that treats {@code null} as the smallest element.
     */
    @Test
    void firstEntryNullKeyLowestWithCustomComparator() throws Exception {
        Comparator<String> nullFirst = (a, b) -> {
            if (a == null && b == null)
                return 0;
            if (a == null)
                return -1;
            if (b == null)
                return 1;
            return a.compareTo(b);
        };
        // Replace internal map with a ConcurrentSkipListMap that uses the custom comparator
        @SuppressWarnings("unchecked")
        ConcurrentSkipListMap customMap = new ConcurrentSkipListMap(nullFirst);
        setInternalMap(map, customMap);
        map.put(null, 123);
        map.put("a", 1);
        map.put("b", 2);
        Entry<String, Integer> entry = map.firstEntry();
        assertNotNull(entry);
        assertNull(entry.getKey(), "With null‑first comparator, null key should be first");
        assertEquals(123, entry.getValue());
    }

    /**
     * Group: firstEntry with null value – verify that null values are preserved.
     */
    @Test
    void firstEntryNullValuePreserved() {
        map.put("beta", null);
        Entry<String, Integer> entry = map.firstEntry();
        assertNotNull(entry);
        assertEquals("beta", entry.getKey());
        assertNull(entry.getValue(), "The value associated with the key should be null");
    }

    /**
     * Group: firstEntry with custom comparator – reverse order (descending).
     */
    @Test
    void firstEntryWithReverseComparator() throws Exception {
        // Reverse order comparator (greatest key becomes first)
        Comparator<String> reverse = Comparator.reverseOrder();
        @SuppressWarnings("unchecked")
        ConcurrentSkipListMap revMap = new ConcurrentSkipListMap(reverse);
        setInternalMap(map, revMap);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Entry<String, Integer> entry = map.firstEntry();
        assertNotNull(entry);
        assertEquals("c", entry.getKey(), "With reverse comparator, the greatest key should be first");
        assertEquals(3, entry.getValue());
    }

    /**
     * Group: firstEntry entry mutability – calling {@code setValue} on the returned entry
     * must update the underlying map.
     */
    @Test
    void firstEntryReturnedEntryIsMutable() {
        map.put("delta", 4);
        Entry<String, Integer> entry = map.firstEntry();
        assertNotNull(entry);
        assertEquals("delta", entry.getKey());
        assertEquals(4, entry.getValue());
        // Mutate via the entry
        entry.setValue(5);
        assertEquals(5, entry.getValue(), "Entry should reflect the new value");
        assertEquals(5, map.get("delta"), "Underlying map must be updated after setValue");
    }

    /**
     * Group: firstEntry null internalMap – forcing a {@link NullPointerException}.
     */
    @Test
    void firstEntryNullInternalMapThrowsNPE() throws Exception {
        setInternalMap(map, null);
        assertThrows(NullPointerException.class, map::firstEntry, "Calling firstEntry() when internalMap is null should throw NPE");
    }

    /**
     * Group: firstEntry invalid internalMap type – forcing a {@link ClassCastException}.
     */
    @Test
    void firstEntryInvalidInternalMapTypeThrowsCCE() throws Exception {
        // Use a plain HashMap which is *not* a ConcurrentSkipListMap
        Map<Object, Object> wrongMap = new HashMap<>();
        setInternalMap(map, wrongMap);
        assertThrows(ClassCastException.class, map::firstEntry, "Casting a non‑ConcurrentSkipListMap internalMap should cause ClassCastException");
    }

    /**
     * Group: firstEntry comparator throws {@link ClassCastException} during internal lookup.
     */
    @Test
    void firstEntryComparatorThrowsClassCastException() throws Exception {
        @SuppressWarnings("unchecked")
        ConcurrentSkipListMap mocked = Mockito.mock(ConcurrentSkipListMap.class);
        Mockito.when(mocked.firstEntry()).thenThrow(new ClassCastException("Comparator failure"));
        setInternalMap(map, mocked);
        assertThrows(ClassCastException.class, map::firstEntry, "Exception from comparator (via firstEntry) must propagate");
    }

    /**
     * Group: firstEntry comparator throws {@link IllegalArgumentException}.
     */
    @Test
    void firstEntryComparatorThrowsIllegalArgumentException() throws Exception {
        @SuppressWarnings("unchecked")
        ConcurrentSkipListMap mocked = Mockito.mock(ConcurrentSkipListMap.class);
        Mockito.when(mocked.firstEntry()).thenThrow(new IllegalArgumentException("Bad comparison"));
        setInternalMap(map, mocked);
        assertThrows(IllegalArgumentException.class, map::firstEntry, "IllegalArgumentException from comparator must propagate");
    }
}
