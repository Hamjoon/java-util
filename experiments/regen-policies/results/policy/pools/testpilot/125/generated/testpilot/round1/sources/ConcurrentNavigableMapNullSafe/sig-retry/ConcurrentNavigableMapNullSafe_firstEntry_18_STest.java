package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Fixed test for {@link ConcurrentNavigableMapNullSafe#firstEntry()}.
 * The original test failed because the {@code ConcurrentNavigableMapNullSafe}
 * class is not generic (or its constructor does not allow type inference),
 * causing the diamond operator (<> ) to be unusable.  The fix removes the
 * diamond operator and uses a raw‑type construction while keeping the
 * variable declarations generic.
 */
public class ConcurrentNavigableMapNullSafe_firstEntry_18_STest {

    @Test
    public void testFirstEntry() {
        // Populate a non‑empty map
        ConcurrentNavigableMap<String, Integer> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put("b", 2);
        backingMap.put("a", 1); // should be the first entry (natural ordering)
        backingMap.put("c", 3);

        // NOTE: the constructor of ConcurrentNavigableMapNullSafe cannot be used with the diamond operator,
        // so we instantiate it as a raw type and let the generic variable capture the type.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<String, Integer> safeMap =
                new ConcurrentNavigableMapNullSafe(backingMap);

        Map.Entry<String, Integer> first = safeMap.firstEntry();

        // Verify that the first entry is present and correct
        assertNotNull("firstEntry() should not return null for a non‑empty map", first);
        assertEquals("The key of the first entry should be the smallest according to natural ordering",
                     "a", first.getKey());
        assertEquals("The value of the first entry should match the inserted value",
                     Integer.valueOf(1), first.getValue());

        // Verify behavior on an empty map
        ConcurrentNavigableMap<String, Integer> emptyBacking = new ConcurrentSkipListMap<>();
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<String, Integer> emptySafe =
                new ConcurrentNavigableMapNullSafe(emptyBacking);

        assertNull("firstEntry() should return null for an empty map", emptySafe.firstEntry());
    }
}
