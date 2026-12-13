package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_firstKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        map = null;
    }

    /**
     * Uses reflection to set the {@code internalMap} field declared in
     * {@link AbstractConcurrentNullSafeMap} to the supplied value.
     *
     * @param target the map instance whose field is to be modified
     * @param newMap the new value for {@code internalMap} (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Object newMap) throws Exception {
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(target, newMap);
    }

    @Test
    void firstKey_EmptyMap_ThrowsNoSuchElementException() {
        // Given: an empty map (setup already performed)
        // When / Then
        assertThrows(NoSuchElementException.class, map::firstKey, "firstKey() should throw NoSuchElementException when the map is empty");
    }

    @Test
    void firstKey_NonNullKeys_ReturnsLowestKey() {
        // Given
        map.put("c", 3);
        map.put("a", 1);
        map.put("b", 2);
        // When
        String first = map.firstKey();
        // Then
        assertEquals("a", first, "firstKey() should return the smallest key according to natural ordering");
    }

    @Test
    void firstKey_WithNullKey_ReturnsLowestNonNullKey() {
        // Given
        // null is considered greater than any non‑null key
        map.put(null, 0);
        map.put("b", 2);
        map.put("a", 1);
        // When
        String first = map.firstKey();
        // Then
        assertEquals("a", first, "When a null key is present, firstKey() must ignore it and return the smallest non‑null key");
    }

    @Test
    void firstKey_OnlyNullKey_ReturnsNull() {
        // Given
        map.put(null, 42);
        // When
        String first = map.firstKey();
        // Then
        assertNull(first, "If the map contains only a null key, firstKey() should return null");
    }

    @Test
    void firstKey_SingleNonNullKey_ReturnsThatKey() {
        // Group: firstKey() with single non‑null key
        // Given
        map.put("singleton", 99);
        // When
        String first = map.firstKey();
        // Then
        assertEquals("singleton", first, "When the map contains a single non‑null key, firstKey() must return that key");
    }

    @Test
    void firstKey_CustomReverseComparator_ReturnsAccordingToComparator() throws Exception {
        // Group: firstKey() with custom reverse comparator
        // The map is re‑initialised with a ConcurrentSkipListMap that uses a reverse order comparator.
        // Because ConcurrentNavigableMapNullSafe does not expose a constructor that accepts a comparator,
        // we replace its internal map via reflection.
        // Prepare a reverse‑order ConcurrentSkipListMap
        // raw cast to satisfy generics
        Comparator<Object> reverse = (Comparator) Comparator.reverseOrder();
        ConcurrentSkipListMap<Object, Object> reverseMap = new ConcurrentSkipListMap<>(reverse);
        // Populate it
        reverseMap.put(maskNullKey("alpha"), 1);
        reverseMap.put(maskNullKey("beta"), 2);
        reverseMap.put(maskNullKey("zeta"), 3);
        // Inject the custom map
        setInternalMap(map, reverseMap);
        // When
        String first = map.firstKey();
        // Then
        assertEquals("zeta", first, "With a reverse comparator, the 'smallest' key according to that order should be returned");
    }

    @Test
    void firstKey_AfterRemovalOfSmallestKey_ReturnsNextKey() {
        // Group: firstKey() after removal of smallest key
        // Given
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        // Remove the current first key
        map.remove("apple");
        // When
        String first = map.firstKey();
        // Then
        assertEquals("banana", first, "After removing the smallest key, firstKey() should return the next smallest key");
    }

    @Test
    void firstKey_AfterClearingMap_ThrowsNoSuchElementException() {
        // Group: firstKey() after clearing a previously populated map
        // Given
        map.put("x", 10);
        map.put("y", 20);
        map.clear();
        // When / Then
        assertThrows(NoSuchElementException.class, map::firstKey, "firstKey() must throw NoSuchElementException after the map has been cleared");
    }

    @Test
    void firstKey_NullInternalMap_ThrowsNullPointerException() throws Exception {
        // Group: firstKey() with null internal map
        // Force the private field 'internalMap' to null via reflection.
        setInternalMap(map, null);
        // When / Then
        assertThrows(NullPointerException.class, map::firstKey, "If internalMap is null, firstKey() should throw NullPointerException");
    }

    @Test
    void firstKey_IncompatibleInternalMap_ThrowsClassCastException() throws Exception {
        // Group: firstKey() with incorrect internal map type
        // Replace internalMap with a plain HashMap (which cannot be cast to ConcurrentSkipListMap).
        Map<Object, Object> hashMap = new HashMap<>();
        // Populate it with a simple entry so that firstKey() attempts to access it.
        hashMap.put(maskNullKey("key"), 1);
        setInternalMap(map, hashMap);
        // When / Then
        assertThrows(ClassCastException.class, map::firstKey, "A ClassCastException should be thrown when internalMap is not a ConcurrentSkipListMap");
    }

    /**
     * Helper that delegates to the protected {@code maskNullKey} method via reflection.
     * This is required when we manually populate a {@link ConcurrentSkipListMap}
     * that backs {@link ConcurrentNavigableMapNullSafe}.
     *
     * @param key the key to mask (may be {@code null})
     * @return the masked key object used internally by the map
     */
    @SuppressWarnings("unchecked")
    private static Object maskNullKey(Object key) {
        try {
            // The method is defined in the concrete class; we obtain it via reflection.
            java.lang.reflect.Method method = ConcurrentNavigableMapNullSafe.class.getDeclaredMethod("maskNullKey", Object.class);
            method.setAccessible(true);
            // We can invoke it on a temporary instance – the masking logic is static‑like.
            ConcurrentNavigableMapNullSafe<Object, Object> tmp = new ConcurrentNavigableMapNullSafe<>();
            return method.invoke(tmp, key);
        } catch (Exception e) {
            throw new RuntimeException("Unable to invoke maskNullKey via reflection", e);
        }
    }
}
