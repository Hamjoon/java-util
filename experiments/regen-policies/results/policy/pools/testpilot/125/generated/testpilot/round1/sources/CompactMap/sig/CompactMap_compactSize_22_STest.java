package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for the protected {@code compactSize()} method of {@link CompactMap}.
 * The test accesses the method via reflection and verifies that it reports the
 * same number of entries as the public {@code size()} method under various
 * map mutations.
 */
public class CompactMap_compactSize_22_STest {

    /**
     * Verifies that {@code compactSize()} returns the correct count for an empty
     * map, after insertions, after removals and after inserting a null value.
     */
    @Test
    public void testCompactSize() throws Exception {
        // Create a CompactMap instance
        CompactMap<String, Integer> map = new CompactMap<>();

        // Obtain the protected method via reflection
        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);

        // 1. Empty map – both sizes should be zero
        assertEquals(0, map.size());
        assertEquals(0, (int) compactSizeMethod.invoke(map));

        // 2. Add two entries
        map.put("one", 1);
        map.put("two", 2);
        assertEquals(2, map.size());
        assertEquals(2, (int) compactSizeMethod.invoke(map));

        // 3. Remove one entry
        map.remove("one");
        assertEquals(1, map.size());
        assertEquals(1, (int) compactSizeMethod.invoke(map));

        // 4. Add an entry with a null value (CompactMap allows null values)
        map.put("nullValue", null);
        assertEquals(2, map.size());
        assertEquals(2, (int) compactSizeMethod.invoke(map));

        // 5. Clear the map – both sizes should return to zero again
        map.clear();
        assertEquals(0, map.size());
        assertEquals(0, (int) compactSizeMethod.invoke(map));
    }
}
