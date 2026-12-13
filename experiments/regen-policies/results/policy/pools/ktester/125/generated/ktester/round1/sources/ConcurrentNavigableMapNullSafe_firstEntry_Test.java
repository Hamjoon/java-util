package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_firstEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test case
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid side‑effects, although a new instance is created each time
        map.clear();
    }

    /**
     * Uses reflection to replace the {@code internalMap} field defined in
     * {@link AbstractConcurrentNullSafeMap}. This is required for tests that need
     * to inject a null reference, a wrong type, or a mock.
     *
     * @param target the map whose internal field should be replaced
     * @param newMap the new map instance (or null)
     * @throws Exception if reflection fails
     */
    private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Object newMap) throws Exception {
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(target, newMap);
    }

    @Test
    void firstEntry_returnsSmallestKey_whenMapContainsNonNullKeys() {
        // given
        map.put("b", 2);
        map.put("c", 3);
        map.put("a", 1);
        // null key should be considered last
        map.put(null, 99);
        // when
        Map.Entry<String, Integer> entry = map.firstEntry();
        // then
        assertNotNull(entry, "firstEntry should not be null when map has entries");
        assertEquals("a", entry.getKey(), "The smallest non‑null key should be returned");
        assertEquals(1, entry.getValue());
    }

    @Test
    void firstEntry_returnsNull_whenMapIsEmpty() {
        // given: an empty map (no puts)
        // when
        Map.Entry<String, Integer> entry = map.firstEntry();
        // then
        assertNull(entry, "firstEntry should return null for an empty map");
    }

    @Test
    void firstEntry_returnsNullKeyEntry_whenOnlyNullKeyPresent() {
        // given
        map.put(null, 42);
        // when
        Map.Entry<String, Integer> entry = map.firstEntry();
        // then
        assertNotNull(entry, "firstEntry should return the entry for the null key when it is the only key");
        assertNull(entry.getKey(), "Key should be null");
        assertEquals(42, entry.getValue());
    }

    @Test
    void firstEntry_reflectsChangesAfterRemoval() {
        // given
        map.put("x", 10);
        map.put("y", 20);
        map.put("z", 30);
        map.put(null, 0);
        // when
        Map.Entry<String, Integer> first = map.firstEntry();
        assertEquals("x", first.getKey());
        // remove the current first entry
        map.remove("x");
        // then
        Map.Entry<String, Integer> newFirst = map.firstEntry();
        assertNotNull(newFirst);
        assertEquals("y", newFirst.getKey(), "After removing the previous first entry, the next smallest key should be returned");
    }

    @Test
    void firstEntry_worksWithCustomComparator() {
        // given a map with a reverse order comparator (largest key first)
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        // null considered last even in reverse order
        reverseMap.put(null, 99);
        // when
        Map.Entry<String, Integer> entry = reverseMap.firstEntry();
        // then
        // With reverse order, the “first” entry is the greatest key, i.e., "b"
        assertNotNull(entry);
        assertEquals("b", entry.getKey());
        assertEquals(2, entry.getValue());
    }

    @Test
    void firstEntry_returnsOnlyEntry_whenMapContainsExactlyOneElement() {
        // given
        map.put("single", 42);
        // when
        Map.Entry<String, Integer> entry = map.firstEntry();
        // then
        assertNotNull(entry);
        assertEquals("single", entry.getKey());
        assertEquals(42, entry.getValue());
    }

    @Test
    void firstEntry_returnsEntryWithNullValue_whenValueIsNull() {
        // given
        map.put("alpha", null);
        map.put("beta", 2);
        // when
        Map.Entry<String, Integer> entry = map.firstEntry();
        // then
        assertNotNull(entry);
        assertEquals("alpha", entry.getKey(), "Alpha is the smallest key");
        assertNull(entry.getValue(), "Value associated with the key should be null");
    }

    @Test
    void firstEntry_reflectsChangesAfterPollFirstEntry() {
        // given
        map.put("first", 10);
        map.put("mid", 30);
        map.put("last", 50);
        map.put(null, 0);
        // when: pollFirstEntry removes the smallest entry ("first")
        Map.Entry<String, Integer> polled = map.pollFirstEntry();
        assertNotNull(polled);
        assertEquals("first", polled.getKey());
        // then: firstEntry should now point to "mid"
        Map.Entry<String, Integer> newFirst = map.firstEntry();
        assertNotNull(newFirst);
        assertEquals("mid", newFirst.getKey());
        assertEquals(30, newFirst.getValue());
    }

    @Test
    void firstEntry_throwsNullPointerException_whenInternalMapIsNull() throws Exception {
        // given: force internalMap to null via reflection
        setInternalMap(map, null);
        // when / then
        assertThrows(NullPointerException.class, map::firstEntry, "Calling firstEntry() with a null internalMap should throw NPE");
    }

    @Test
    void firstEntry_throwsClassCastException_whenInternalMapIsNotConcurrentSkipListMap() throws Exception {
        // given: replace internalMap with a plain HashMap (invalid type)
        setInternalMap(map, new HashMap<>());
        // when / then
        assertThrows(ClassCastException.class, map::firstEntry, "A non‑ConcurrentSkipListMap internalMap must cause a ClassCastException");
    }

    @Test
    void firstEntry_propagatesRuntimeException_fromUnderlyingMap() throws Exception {
        // given: a mock ConcurrentSkipListMap that throws IllegalStateException on firstEntry()
        @SuppressWarnings("unchecked")
        ConcurrentSkipListMap<Object, Object> mockedSkipList = Mockito.mock(ConcurrentSkipListMap.class);
        Mockito.when(mockedSkipList.firstEntry()).thenThrow(new IllegalStateException("simulated failure"));
        setInternalMap(map, mockedSkipList);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, map::firstEntry, "The wrapper should propagate the underlying runtime exception unchanged");
        assertEquals("simulated failure", ex.getMessage());
    }
}
