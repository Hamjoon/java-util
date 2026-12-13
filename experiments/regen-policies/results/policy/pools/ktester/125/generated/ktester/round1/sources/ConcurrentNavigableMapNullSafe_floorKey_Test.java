package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_floorKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test case.
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent.
        map = null;
    }

    /* -------------------------------------------------------------
     * Tests for normal (non‑null) keys
     * ------------------------------------------------------------- */
    @Test
    void floorKeyExactMatch() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // when / then
        assertEquals("b", map.floorKey("b"), "Exact match should return the same key");
    }

    @Test
    void floorKeyBetweenExistingKeys() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // when / then
        assertEquals("b", map.floorKey("bb"), "Key between 'b' and 'c' should return the lower key 'b'");
    }

    @Test
    void floorKeyBelowSmallestKey() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        // when / then
        assertNull(map.floorKey("0"), "Key lower than the smallest entry should return null");
    }

    @Test
    void floorKeyHigherThanHighestKey() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // when / then
        assertEquals("c", map.floorKey("z"), "Key greater than any entry should return the highest key");
    }

    /* -------------------------------------------------------------
     * Tests involving a null key
     * ------------------------------------------------------------- */
    @Test
    void floorKeyWhenNullKeyPresent() {
        // given
        map.put("a", 1);
        map.put(null, 99);
        map.put("b", 2);
        // when / then
        assertNull(map.floorKey(null), "When a null key exists, floorKey(null) should return null (the null key itself)");
    }

    @Test
    void floorKeyWhenNullKeyAbsent() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // No null key in the map
        // when / then
        assertEquals("c", map.floorKey(null), "When no null key exists, null is considered greater than any real key, " + "so floorKey(null) should return the greatest existing key");
    }

    @Test
    void floorKeyWithNullKeyAndOtherKeys() {
        // given
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put(null, 30);
        map.put("gamma", 40);
        // when / then
        // floorKey for a non‑null key that is less than null should behave normally
        assertEquals("beta", map.floorKey("beta"));
        // floorKey for null when null key is present
        assertNull(map.floorKey(null));
    }

    @Test
    void floorKeyOnEmptyMap() {
        // The map is freshly created and contains no entries.
        assertNull(map.floorKey("any"), "On an empty map floorKey must return null for any key");
    }

    @Test
    void floorKeyWhenInternalMapIsNull() throws Exception {
        // Force the protected internalMap field (declared in AbstractConcurrentNullSafeMap)
        // to be null via reflection.
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        // The method should now throw NPE because it tries to invoke floorKey on a null reference.
        assertThrows(NullPointerException.class, () -> map.floorKey("a"), "Calling floorKey when internalMap is null must throw NullPointerException");
    }

    @Test
    void floorKeyWhenInternalMapIsNotConcurrentSkipListMap() throws Exception {
        // Replace the internal map with a plain HashMap (which does not implement ConcurrentSkipListMap).
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new HashMap<>());
        // The cast inside floorKey should now fail with ClassCastException.
        assertThrows(ClassCastException.class, () -> map.floorKey("b"), "If internalMap is not a ConcurrentSkipListMap a ClassCastException is expected");
    }

    @Test
    void floorKeyWithKeyOfIncompatibleType() {
        // Populate the map with String keys.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // Pass an Integer as the key – the underlying SkipListMap will try to compare
        // Integer with String and throw ClassCastException.
        // cast to silence compiler warnings
        assertThrows(// cast to silence compiler warnings
        ClassCastException.class, () -> map.floorKey((String) (Object) 5), "Providing a key of incompatible type must result in ClassCastException");
    }

    @Test
    void floorKeyWhenComparatorThrowsRuntimeException() throws Exception {
        // Create a comparator that throws RuntimeException for any comparison.
        Comparator<Object> explodingComparator = (o1, o2) -> {
            throw new RuntimeException("Comparator explosion");
        };
        // Build a proper ConcurrentSkipListMap with the exploding comparator.
        ConcurrentSkipListMap<Object, Object> explodingMap = new ConcurrentSkipListMap<>(explodingComparator);
        // Inject this map into the instance via reflection.
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, explodingMap);
        // Populate using the public put (which will delegate to the injected map).
        // The put itself will trigger the comparator, so we need to catch that as well.
        assertThrows(RuntimeException.class, () -> map.put("a", 1), "Putting a value should already trigger the exploding comparator");
        // For completeness, we attempt a floorKey call directly.
        assertThrows(RuntimeException.class, () -> map.floorKey("x"), "Calling floorKey should propagate the RuntimeException from the comparator");
    }

    @Test
    void floorKeyExistingKeyGroup() {
        // Map contains keys a,b,c,d
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        assertEquals("c", map.floorKey("c"), "Exact match should return the same key");
    }

    @Test
    void floorKeyNonExistingKeyButLowerKeyPresentGroup() {
        // Map contains keys a,b,c,d
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        assertEquals("c", map.floorKey("c5"), "Non‑existing key 'c5' should return the greatest key ≤ 'c5', which is 'c'");
    }

    @Test
    void floorKeyKeySmallerThanAllEntriesGroup() {
        // Map contains keys a,b
        map.put("a", 1);
        map.put("b", 2);
        assertNull(map.floorKey("0"), "Key smaller than any entry should return null");
    }

    @Test
    void floorKeyNullKeyWhenNullKeyPresentGroup() {
        // Map contains a null key
        map.put(null, 99);
        map.put("a", 1);
        assertNull(map.floorKey(null), "When null key is present floorKey(null) should return null (the null key itself)");
    }

    @Test
    void floorKeyNullKeyWhenNullKeyAbsentGroup() {
        // Map without a null key
        map.put("a", 1);
        map.put("b", 2);
        // According to the library contract null is considered greater than any real key,
        // therefore floorKey(null) should return the greatest existing key.
        assertEquals("b", map.floorKey(null), "When null key is absent floorKey(null) should return the greatest existing key");
    }
}
