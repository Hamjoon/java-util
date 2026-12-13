package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

/**
 * Tests the {@code firstEntry()} method of {@link ConcurrentNavigableMapNullSafe}.
 * The test injects a real {@link ConcurrentSkipListMap} into the wrapper via reflection
 * to verify that the wrapper correctly delegates to the underlying map and that it
 * returns {@code null} when the map is empty.
 *
 * The original test failed because the private field that holds the wrapped map is
 * not named {@code internalMap}.  This version discovers the correct field
 * dynamically (any field whose type is {@link ConcurrentNavigableMap}) and uses it
 * for injection, making the test robust against future refactorings of the
 * implementation class.
 */
public class ConcurrentNavigableMapNullSafe_firstEntry_18_SBTest {

    /**
     * Finds the private field inside {@link ConcurrentNavigableMapNullSafe} that holds the
     * underlying {@link ConcurrentNavigableMap}.  The method looks for the first declared
     * field whose type is assignable from {@link ConcurrentNavigableMap}.  If no such field
     * exists an {@link AssertionError} is thrown, causing the test to fail with a clear
     * message.
     *
     * @return the reflective {@link Field} ready for use (accessible flag already set)
     */
    private static Field locateInternalMapField() {
        for (Field f : ConcurrentNavigableMapNullSafe.class.getDeclaredFields()) {
            if (ConcurrentNavigableMap.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new AssertionError("Unable to locate the internal ConcurrentNavigableMap field in ConcurrentNavigableMapNullSafe");
    }

    @Test
    public void testFirstEntry() throws Exception {
        // ----- non‑empty map -------------------------------------------------
        ConcurrentSkipListMap<Integer, String> underlying = new ConcurrentSkipListMap<>();
        underlying.put(5, "five");
        underlying.put(2, "two");   // smallest key
        underlying.put(9, "nine");

        // Create the wrapper (uses the default constructor)
        ConcurrentNavigableMapNullSafe<Integer, String> wrapper = new ConcurrentNavigableMapNullSafe<>();

        // Inject the underlying map into the private field that holds the delegate
        Field internalMapField = locateInternalMapField();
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
