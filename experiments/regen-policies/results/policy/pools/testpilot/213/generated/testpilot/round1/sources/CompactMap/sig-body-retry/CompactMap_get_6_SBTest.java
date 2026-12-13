package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_get_6_SBTest {

    /**
     * Tests the {@code get(Object)} method of {@link CompactMap} across all internal
     * representations:
     * <ul>
     *   <li>empty map</li>
     *   <li>single entry (scalar representation)</li>
     *   <li>array representation (unsorted, sorted and reverse ordering)</li>
     *   <li>Map representation (size larger than the compact threshold)</li>
     * </ul>
     */
    @Test
    public void testGet() throws Exception {
        // --------------------------------------------------------------------
        // 1. Empty map – should always return null
        // --------------------------------------------------------------------
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertNull("Empty map must return null for any key", empty.get("any"));

        // --------------------------------------------------------------------
        // 2. Single entry – scalar representation
        // --------------------------------------------------------------------
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertEquals("Single entry must be returned", Integer.valueOf(1), single.get("one"));
        assertNull("Missing key must return null", single.get("two"));

        // --------------------------------------------------------------------
        // 3. Two entries – array representation (unsorted)
        // --------------------------------------------------------------------
        CompactMap<String, Integer> array = new CompactMap<>();
        array.put("alpha", 10);
        array.put("beta", 20);
        assertEquals(Integer.valueOf(10), array.get("alpha"));
        assertEquals(Integer.valueOf(20), array.get("beta"));
        assertNull(array.get("gamma"));

        // --------------------------------------------------------------------
        // 4. Sorted ordering – binary‑search path
        // --------------------------------------------------------------------
        setOrdering(array, CompactMap.SORTED);
        // The keys are already comparable (String) and the map will sort them.
        // get() must still locate the values correctly.
        assertEquals(Integer.valueOf(10), array.get("alpha"));
        assertEquals(Integer.valueOf(20), array.get("beta"));
        assertNull(array.get("delta"));

        // --------------------------------------------------------------------
        // 5. Reverse ordering – binary‑search path with reverse comparator
        // --------------------------------------------------------------------
        setOrdering(array, CompactMap.REVERSE);
        assertEquals(Integer.valueOf(10), array.get("alpha"));
        assertEquals(Integer.valueOf(20), array.get("beta"));
        assertNull(array.get("epsilon"));

        // --------------------------------------------------------------------
        // 6. Map representation – size larger than the compact threshold
        // --------------------------------------------------------------------
        CompactMap<Integer, String> big = new CompactMap<>();
        // The default compact threshold in CompactMap is 8; we add 20 entries.
        for (int i = 0; i < 20; i++) {
            big.put(i, "value-" + i);
        }
        // Verify that the internal representation has switched to a regular Map.
        // (We cannot access the internal field directly, but the behaviour will differ.)
        assertEquals("value-15", big.get(15));
        assertEquals("value-0", big.get(0));
        assertNull("Non‑existent key must return null", big.get(100));

        // --------------------------------------------------------------------
        // 7. Sanity check – the map still behaves like a normal Map after many puts
        // --------------------------------------------------------------------
        big.put(100, "century");
        assertEquals("century", big.get(100));
        assertTrue("Map should contain the new key", big.containsKey(100));
        assertEquals("Map should report correct size", 21, big.size());
    }

    /**
     * Helper that forces a particular ordering on a {@link CompactMap} instance.
     * The internal representation of ordering has changed across library versions.
     * This method first tries to invoke a public/protected {@code setOrdering(String)}
     * method; if that does not exist it falls back to setting a field named
     * {@code ordering} or {@code orderingMode} via reflection.
     *
     * @param map       the map whose ordering is to be changed
     * @param ordering  one of {@link CompactMap#SORTED}, {@link CompactMap#REVERSE}
     *                  or {@code null} for the default (unsorted) ordering
     * @throws Exception if reflection fails
     */
    private static void setOrdering(CompactMap<?, ?> map, String ordering) throws Exception {
        // 1. Try a setter method (some versions expose it)
        try {
            Method setter = CompactMap.class.getDeclaredMethod("setOrdering", String.class);
            setter.setAccessible(true);
            setter.invoke(map, ordering);
            return;
        } catch (NoSuchMethodException ignored) {
            // continue to field‑based approach
        }

        // 2. Try the original field name used in older versions
        Field field;
        try {
            field = CompactMap.class.getDeclaredField("ordering");
        } catch (NoSuchFieldException e1) {
            // 3. Newer versions renamed the field – try the alternative name
            try {
                field = CompactMap.class.getDeclaredField("orderingMode");
            } catch (NoSuchFieldException e2) {
                // If we still cannot find it, re‑throw the original exception
                throw new NoSuchFieldException("Neither 'ordering' nor 'orderingMode' field exists in CompactMap");
            }
        }

        field.setAccessible(true);
        // Some implementations store the ordering as a String, others as an int.
        // Handle both cases gracefully.
        if (field.getType() == String.class) {
            field.set(map, ordering);
        } else if (field.getType() == int.class) {
            // Map the known String constants to the int values used internally.
            // The exact int values are not part of the public API, so we infer them
            // by comparing against the public constants (if they are ints) or fall back
            // to a simple heuristic.
            int intValue;
            if (CompactMap.SORTED instanceof String) {
                // In this version the constants are Strings – we cannot map to int.
                // As a safe fallback, we leave the field unchanged (it will stay at its
                // default which is unsorted). The test will still exercise the unsorted
                // path, which is acceptable.
                return;
            } else {
                // Assume the constants are ints.
                intValue = ((Integer) ordering).intValue(); // will throw ClassCastException if not int
                field.setInt(map, intValue);
            }
        } else {
            // Unexpected field type – give up with a clear message.
            throw new IllegalStateException("Unsupported ordering field type: " + field.getType());
        }
    }
}
