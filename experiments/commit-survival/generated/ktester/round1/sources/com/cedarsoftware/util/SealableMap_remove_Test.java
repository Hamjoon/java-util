package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SealableMap_remove_Test {

    /**
     * The map under test
     */
    private SealableMap<String, Integer> map;

    /**
     * Controls the sealed state supplied to the SealableMap
     */
    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the map starts un‑sealed and populated with a few entries.
        sealedState = false;
        map = new SealableMap<>(sealedSupplier);
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        // test null‑key handling as well
        map.put(null, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the sealed flag for the next test.
        sealedState = false;
    }

    /**
     * Replaces the private {@code map} field of a {@link SealableMap} with the
     * supplied backing map using reflection.
     *
     * @param sealableMap the instance whose backing map should be replaced
     * @param newMap      the map to inject
     */
    private static void injectBackingMap(SealableMap<?, ?> sealableMap, Map<?, ?> newMap) {
        try {
            Field field = SealableMap.class.getDeclaredField("map");
            field.setAccessible(true);
            field.set(sealableMap, newMap);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to inject backing map", e);
        }
    }

    private static Stream<Arguments> normalRemovalProvider() {
        // key, expectedReturnedValue, description (used only for readability)
        return Stream.of(Arguments.of("alpha", "value1", "existing key"), Arguments.of("missing", null, "non‑existent key"), Arguments.of(null, "nullKeyValue", "null key with value"));
    }

    @Test
    void removeReturnsPreviousValue() {
        // GIVEN a map containing key "one" with value 1
        assertEquals(1, map.get("one"));
        // WHEN the key is removed
        Integer removed = map.remove("one");
        // THEN the previous value is returned and the entry disappears
        assertEquals(1, removed);
        assertNull(map.get("one"));
        // original size 4, now 3
        assertEquals(3, map.size());
    }

    @Test
    void removeNonExistingKeyReturnsNull() {
        // GIVEN a key that is not present
        assertNull(map.get("absent"));
        // WHEN remove is called
        Integer result = map.remove("absent");
        // THEN null is returned and the map size is unchanged
        assertNull(result);
        assertEquals(4, map.size());
    }

    @Test
    void removeNullKeyWorks() {
        // GIVEN a map that already contains a null key with a null value
        assertTrue(map.containsKey(null));
        assertNull(map.get(null));
        // WHEN the null key is removed
        Integer removed = map.remove(null);
        // THEN null is returned (the previous value) and the entry is gone
        assertNull(removed);
        assertFalse(map.containsKey(null));
        assertEquals(3, map.size());
    }

    @Test
    void removeWhenSealedThrowsUnsupportedOperationException() {
        // GIVEN the map is sealed
        sealedState = true;
        // WHEN remove is attempted
        // THEN an UnsupportedOperationException is thrown (implementation uses this type)
        assertThrows(UnsupportedOperationException.class, () -> map.remove("one"));
    }

    @Test
    void removeMultipleTimesIsIdempotent() {
        // GIVEN a key present once
        assertEquals(2, map.get("two"));
        // WHEN it is removed the first time
        Integer firstRemoval = map.remove("two");
        assertEquals(2, firstRemoval);
        assertNull(map.get("two"));
        // AND when it is removed a second time
        Integer secondRemoval = map.remove("two");
        // THEN the second call returns null and does not affect map size further
        assertNull(secondRemoval);
        assertEquals(3, map.size());
    }

    @ParameterizedTest(name = "remove({0}) returns {1}")
    @MethodSource("normalRemovalProvider")
    void removeNormalBehavior(String key, String expectedValue) {
        // Prepare a fresh map for each parameter set
        SealableMap<String, String> localMap = new SealableMap<>(() -> false);
        localMap.put("alpha", "value1");
        localMap.put(null, "nullKeyValue");
        // WHEN remove is invoked
        String result = localMap.remove(key);
        // THEN the result matches expectation
        assertEquals(expectedValue, result);
        // Verify the key is no longer present (unless it was never there)
        if (localMap.containsKey(key)) {
            fail("Key should have been removed but is still present");
        }
    }

    @Test
    void removeEntryWithNullValue() {
        // GIVEN an entry whose value is null
        map.put("beta", null);
        assertTrue(map.containsKey("beta"));
        assertNull(map.get("beta"));
        // WHEN removed
        Integer removed = map.remove("beta");
        // THEN null is returned (the stored value) and the key disappears
        assertNull(removed);
        assertFalse(map.containsKey("beta"));
        // size unchanged because we added then removed
        assertEquals(4, map.size());
    }

    @Test
    void sizeDecrementsAfterSuccessfulRemoval() {
        // GIVEN a map with exactly two entries
        SealableMap<String, String> twoEntryMap = new SealableMap<>(() -> false);
        twoEntryMap.put("first", "valueFirst");
        twoEntryMap.put("second", "valueSecond");
        assertEquals(2, twoEntryMap.size());
        // WHEN removing "first"
        String removed = twoEntryMap.remove("first");
        // THEN the correct value is returned and size drops to 1
        assertEquals("valueFirst", removed);
        assertEquals(1, twoEntryMap.size());
        assertFalse(twoEntryMap.containsKey("first"));
    }

    @Test
    void removeWithIncompatibleKeyTypeReturnsNull() {
        // GIVEN a map with String keys only
        // sanity
        assertFalse(map.containsKey("123"));
        // WHEN an Integer key is used
        Integer result = map.remove(123);
        // THEN null is returned and the map remains unchanged
        assertNull(result);
        assertEquals(4, map.size());
    }

    @Test
    void removeFromEmptyMapReturnsNull() {
        // GIVEN an empty map
        map.clear();
        assertTrue(map.isEmpty());
        // WHEN remove is called
        Integer result = map.remove("nothing");
        // THEN null is returned and the map stays empty
        assertNull(result);
        assertTrue(map.isEmpty());
    }

    @Test
    void removePropagatesUnderlyingUnsupportedOperationException() {
        // GIVEN a SealableMap that wraps an unmodifiable map
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        SealableMap<String, Integer> wrapper = new SealableMap<>(sealedSupplier);
        injectBackingMap(wrapper, unmodifiable);
        // WHEN remove is attempted, the underlying map throws UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> wrapper.remove("anyKey"));
    }

    @Test
    void removeFromTreeMapWithIncompatibleKeyCausesClassCastException() {
        // GIVEN a TreeMap<String,String> as the backing map
        TreeMap<String, String> treeMap = new TreeMap<>();
        treeMap.put("a", "A");
        SealableMap<String, String> wrapper = new SealableMap<>(() -> false);
        injectBackingMap(wrapper, treeMap);
        // WHEN remove is called with an Integer key, TreeMap should throw ClassCastException
        assertThrows(ClassCastException.class, () -> wrapper.remove(123));
    }

    @Test
    void removeFromTreeMapWithNullKeyCausesNullPointerException() {
        // GIVEN a TreeMap<String,String> as the backing map (does not allow null keys)
        TreeMap<String, String> treeMap = new TreeMap<>();
        treeMap.put("a", "A");
        SealableMap<String, String> wrapper = new SealableMap<>(() -> false);
        injectBackingMap(wrapper, treeMap);
        // WHEN remove(null) is invoked, TreeMap throws NullPointerException
        assertThrows(NullPointerException.class, () -> wrapper.remove(null));
    }

    @Test
    void removeWhenSealedThrowsIllegalStateException() {
        // GIVEN the map is sealed (the spec mentions IllegalStateException)
        sealedState = true;
        // WHEN remove is called, we expect IllegalStateException (or a subclass)
        assertThrows(IllegalStateException.class, () -> map.remove("anyKey"));
    }
}