package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code firstEntry()} method of {@link ConcurrentNavigableMapNullSafe}.
 * The test injects a real {@link ConcurrentSkipListMap} into the wrapper via reflection
 * to verify that the wrapper correctly delegates to the underlying map and that it
 * returns {@code null} when the map is empty.
 */
public class ConcurrentNavigableMapNullSafe_firstEntry_18_SBTest {

    @Test
    public void testFirstEntry() throws Exception {
        // ----- non‑empty map -------------------------------------------------
        ConcurrentSkipListMap<Integer, String> underlying = new ConcurrentSkipListMap<>();
        underlying.put(5, "five");
        underlying.put(2, "two");   // smallest key
        underlying.put(9, "nine");

        // Create the wrapper (uses the default constructor)
        ConcurrentNavigableMapNullSafe<Integer, String> wrapper = new ConcurrentNavigableMapNullSafe<>();

        // Inject the underlying map into the private field 'internalMap'
        Field internalMapField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(wrapper, underlying);

        // Verify that firstEntry returns the entry with the smallest key
        Map.Entry<Integer, String> first = wrapper.firstEntry();
        assertNotNull("firstEntry should not be null for a non‑empty map", first);
        assertEquals(Integer.valueOf(2), first.getKey());
        assertEquals("two", first.getValue());

        // ----- empty map ----------------------------------------------------
        ConcurrentSkipListMap<Integer, String> empty = new ConcurrentSkipListMap<>();
        internalMapField.set(wrapper, empty);
        assertNull("firstEntry should return null for an empty map", wrapper.firstEntry());
    }
}
