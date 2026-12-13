package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map.Entry;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_floorEntry_Test {

    /**
     * The map under test.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test case.
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering.
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        // Null key is allowed and is considered *greater* than any non‑null key.
        map.put(null, 0);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        map.clear();
        map = null;
    }

    /* --------------------------------------------------------------------- */
    private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, ConcurrentSkipListMap<Object, Object> newMap) throws Exception {
        // AbstractConcurrentNullSafeMap defines the field `internalMap`.
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        // The field type is ConcurrentMap<Object,Object>, so we need an unchecked cast.
        field.set(target, newMap);
    }

    @Test
    void floorEntry_keyExists_returnsExactEntry() {
        // GIVEN – map already contains "c" → 3 (set up in @BeforeEach)
        // WHEN
        Entry<String, Integer> entry = map.floorEntry("c");
        // THEN
        assertNotNull(entry, "floorEntry should never return null when the key exists");
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void floorEntry_keyBetweenExistingKeys_returnsLowerEntry() {
        // GIVEN – map contains keys "a", "c", "e"
        // WHEN
        // between "c" and "e"
        Entry<String, Integer> entry = map.floorEntry("d");
        // THEN
        assertNotNull(entry);
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void floorEntry_keySmallerThanAll_returnsNull() {
        // GIVEN – smallest key is "a"
        // WHEN
        // lexicographically before "a"
        Entry<String, Integer> entry = map.floorEntry("0");
        // THEN
        assertNull(entry, "There is no entry less than or equal to the smallest key");
    }

    @Test
    void floorEntry_nullKeyWhenNullPresent_returnsNullKeyEntry() {
        // GIVEN – map already contains a null key (value 0)
        // WHEN
        Entry<String, Integer> entry = map.floorEntry(null);
        // THEN
        assertNotNull(entry);
        assertNull(entry.getKey(), "The key of the returned entry must be null");
        assertEquals(0, entry.getValue());
    }

    @Test
    void floorEntry_nullKeyWhenNullAbsent_returnsHighestNonNullKey() {
        // GIVEN – remove the null key to test the fallback behaviour
        map.remove(null);
        // Highest non‑null key currently is "e"
        // WHEN
        Entry<String, Integer> entry = map.floorEntry(null);
        // THEN
        assertNotNull(entry);
        assertEquals("e", entry.getKey());
        assertEquals(5, entry.getValue());
    }

    @Test
    void floorEntry_keyExactlyMatchesHighestKey_returnsThatEntry() {
        // GIVEN – highest non‑null key is "e"
        // WHEN
        Entry<String, Integer> entry = map.floorEntry("e");
        // THEN
        assertNotNull(entry);
        assertEquals("e", entry.getKey());
        assertEquals(5, entry.getValue());
    }

    // --------------------------------------------------------------------- //
    @Test
    void floorEntry_basicExactMatch() {
        // Setup a map with keys a,b,c
        map.clear();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Entry<String, Integer> entry = map.floorEntry("b");
        assertNotNull(entry);
        assertEquals("b", entry.getKey());
        assertEquals(2, entry.getValue());
    }

    // --------------------------------------------------------------------- //
    @Test
    void floorEntry_basicBetweenKeys() {
        map.clear();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // between b and c
        Entry<String, Integer> entry = map.floorEntry("bb");
        assertNotNull(entry);
        assertEquals("b", entry.getKey());
        assertEquals(2, entry.getValue());
    }

    // --------------------------------------------------------------------- //
    @Test
    void floorEntry_keySmallerThanAll() {
        map.clear();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Entry<String, Integer> entry = map.floorEntry("0");
        assertNull(entry);
    }

    // --------------------------------------------------------------------- //
    @Test
    void floorEntry_nullKeyPresent() {
        map.clear();
        // using null as the value to mimic "nullValue"
        map.put(null, null);
        map.put("a", 1);
        map.put("b", 2);
        Entry<String, Integer> entry = map.floorEntry(null);
        assertNotNull(entry);
        assertNull(entry.getKey());
        // matches the expected "nullValue"
        assertNull(entry.getValue());
    }

    // --------------------------------------------------------------------- //
    @Test
    void floorEntry_nullKeyAbsent() {
        map.clear();
        map.put("a", 1);
        map.put("b", 2);
        Entry<String, Integer> entry = map.floorEntry(null);
        assertNull(entry);
    }

    // --------------------------------------------------------------------- //
    @Test
    void floorEntry_emptyMap() {
        map.clear();
        Entry<String, Integer> entry = map.floorEntry("any");
        assertNull(entry);
    }

    // --------------------------------------------------------------------- //
    @Test
    void floorEntry_customComparatorByLength() throws Exception {
        // Build a map that uses a length‑based comparator.
        Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
        // The internal map must accept Object keys, but the comparator works on Strings.
        // We therefore create a raw ConcurrentSkipListMap and cast it.
        @SuppressWarnings({ "rawtypes", "unchecked" })
        ConcurrentSkipListMap<Object, Object> internal = new ConcurrentSkipListMap((Comparator) lengthComparator);
        // Use reflection to replace the internal map of the instance.
        setInternalMap(map, internal);
        // Populate with keys of different lengths.
        // length 1
        map.put("a", 1);
        // length 2
        map.put("bb", 2);
        // length 3
        map.put("ccc", 3);
        // Request a key whose length (4) is greater than any existing key.
        // length 4
        Entry<String, Integer> entry = map.floorEntry("bbbb");
        assertNotNull(entry);
        assertEquals("ccc", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    // --------------------------------------------------------------------- //
    @Test
    void floorEntry_keyEqualDifferentInstance() {
        map.clear();
        map.put("c", 3);
        map.put("a", 1);
        map.put("b", 2);
        String newInstance = new String("c");
        Entry<String, Integer> entry = map.floorEntry(newInstance);
        assertNotNull(entry);
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    // --------------------------------------------------------------------- //
    @Test
    void floorEntry_incompatibleKeyType() {
        map.clear();
        map.put("a", 1);
        map.put("b", 2);
        assertThrows(ClassCastException.class, () -> map.floorEntry((String) (Object) Integer.valueOf(123)));
    }

    // --------------------------------------------------------------------- //
    @Test
    void floorEntry_comparatorThrowsException() throws Exception {
        Comparator<String> explodingComparator = (s1, s2) -> {
            if ("bad".equals(s1) || "bad".equals(s2)) {
                throw new IllegalArgumentException("Bad key not allowed");
            }
            return s1.compareTo(s2);
        };
        @SuppressWarnings({ "rawtypes", "unchecked" })
        ConcurrentSkipListMap<Object, Object> internal = new ConcurrentSkipListMap((Comparator) explodingComparator);
        setInternalMap(map, internal);
        map.put("good", 1);
        map.put("better", 2);
        assertThrows(IllegalArgumentException.class, () -> map.floorEntry("bad"));
    }
}
