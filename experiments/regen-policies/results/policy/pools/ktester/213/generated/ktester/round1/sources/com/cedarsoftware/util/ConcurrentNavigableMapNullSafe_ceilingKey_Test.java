package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_ceilingKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (no custom comparator).
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and avoid accidental cross‑test contamination.
        map.clear();
        map = null;
    }

    @Test
    void ceilingKey_WithOnlyNonNullKeys() {
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        // Exact match – the ceiling of an existing key is the key itself.
        assertEquals("a", map.ceilingKey("a"), "Ceiling of an existing key should be the key itself.");
        // Between two keys – should return the next greater key.
        assertEquals("c", map.ceilingKey("b"), "Ceiling of 'b' should be the next greater key 'c'.");
        // Greater than the greatest key – no ceiling exists.
        assertNull(map.ceilingKey("f"), "Ceiling of a key greater than any present key should be null.");
        // Smaller than the smallest key – should return the first key.
        assertEquals("a", map.ceilingKey(""), "Ceiling of a key smaller than the smallest should be the first key.");
    }

    @Test
    void ceilingKey_WithNullKeyPresent() {
        map.put("a", 1);
        // null is considered the greatest key
        map.put(null, 99);
        // Ceiling of null is null itself (the greatest key).
        assertNull(map.ceilingKey(null), "Ceiling of null key should be null (the key itself).");
        // Any key that would be greater than the greatest non‑null key resolves to null.
        assertNull(map.ceilingKey("b"), "Ceiling of 'b' should be null because null is the greatest key.");
        // Normal behaviour for keys that exist before null.
        assertEquals("a", map.ceilingKey("a"), "Ceiling of existing non‑null key should be that key.");
        assertEquals("a", map.ceilingKey(""), "Ceiling of a key smaller than the first should be the first key.");
    }

    @Test
    void ceilingKey_WithOnlyNullKey() {
        map.put(null, 42);
        // The only key is null; ceiling of any key (including null) is null.
        assertNull(map.ceilingKey("any"), "When only null key exists, ceiling of any key should be null.");
        assertNull(map.ceilingKey(null), "Ceiling of null when null is the sole key should be null.");
    }

    @Test
    void ceilingKey_WithCustomComparator() {
        // Comparator that orders strings **only by length** (null is still considered greatest).
        Comparator<String> lengthOnly = (s1, s2) -> {
            if (s1 == null && s2 == null)
                return 0;
            // null considered greatest (consistent with class contract)
            if (s1 == null)
                return 1;
            if (s2 == null)
                return -1;
            // Compare solely by length.
            return Integer.compare(s1.length(), s2.length());
        };
        // Re‑instantiate the map with the custom comparator.
        map = new ConcurrentNavigableMapNullSafe<>(lengthOnly);
        // length 1
        map.put("a", 1);
        // length 2
        map.put("bb", 2);
        // length 3
        map.put("ccc", 3);
        // null is greatest
        map.put(null, 99);
        // Empty string (length 0) – ceiling should be the shortest key.
        assertEquals("a", map.ceilingKey(""), "Empty string (length 0) ceiling should be the shortest key 'a'.");
        // Key of length 1 – ceiling should be the first key of length >=1.
        assertEquals("a", map.ceilingKey("b"), "Key 'b' (length 1) ceiling should be the first key of length >=1, which is 'a'.");
        // Exact match on length 2 – should return that key.
        assertEquals("bb", map.ceilingKey("bb"), "Exact match on length 2 should return 'bb'.");
        // Key longer than any non‑null key – ceiling resolves to null (null is greatest).
        assertNull(map.ceilingKey("dddd"), "Key longer than any non‑null key should resolve to null (null is greatest).");
    }
}
