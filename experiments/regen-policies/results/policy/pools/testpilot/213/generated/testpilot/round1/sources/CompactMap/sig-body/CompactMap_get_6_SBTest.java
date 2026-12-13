package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Field;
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
        assertTrue("Map should report correct size", big.size() == 21);
    }

    /**
     * Helper that forces a particular ordering on a {@link CompactMap} instance.
     * The {@code ordering} field is package‑private in the library, so we set it
     * via reflection.
     *
     * @param map       the map whose ordering is to be changed
     * @param ordering  one of {@link CompactMap#SORTED}, {@link CompactMap#REVERSE}
     *                  or {@code null} for the default (unsorted) ordering
     * @throws Exception if reflection fails
     */
    private static void setOrdering(CompactMap<?, ?> map, String ordering) throws Exception {
        Field orderingField = CompactMap.class.getDeclaredField("ordering");
        orderingField.setAccessible(true);
        orderingField.set(map, ordering);
    }
}
