package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_firstEntry_18_SBTest {

    /**
     * Helper that locates the internal map field of {@link ConcurrentNavigableMapNullSafe}.
     * The original test relied on a field named {@code internalMap}, but the actual
     * implementation uses a different name (e.g., {@code map} or {@code delegate}).
     * This method searches for the first declared field whose type is assignable from
     * {@link Map} and makes it accessible.
     */
    private static Field findInternalMapField() {
        for (Field f : ConcurrentNavigableMapNullSafe.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new AssertionError("Unable to locate internal map field in ConcurrentNavigableMapNullSafe");
    }

    @Test
    public void testFirstEntry() throws Exception {
        // ----- scenario 1: map with entries -----
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(2, "two");
        backingMap.put(1, "one");
        backingMap.put(3, "three");

        // create the null‑safe wrapper and inject the backing map via reflection
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap = new ConcurrentNavigableMapNullSafe<>();
        Field internalMapField = findInternalMapField();
        internalMapField.set(safeMap, backingMap);

        // firstEntry should return the smallest key (1) wrapped in a Map.Entry
        Map.Entry<Integer, String> first = safeMap.firstEntry();
        assertNotNull("firstEntry() must not return null when map is non‑empty", first);
        assertEquals("The key of the first entry should be 1", Integer.valueOf(1), first.getKey());
        assertEquals("The value of the first entry should be \"one\"", "one", first.getValue());

        // Changing the value through the returned entry must affect the underlying map
        first.setValue("ONE");
        assertEquals("The underlying map must reflect the updated value", "ONE", backingMap.get(1));
        assertEquals("The wrapper must also reflect the updated value", "ONE", safeMap.get(1));

        // ----- scenario 2: empty map -----
        ConcurrentSkipListMap<Integer, String> emptyBacking = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> emptySafe = new ConcurrentNavigableMapNullSafe<>();
        internalMapField.set(emptySafe, emptyBacking);

        assertNull("firstEntry() must return null for an empty map", emptySafe.firstEntry());
    }
}
