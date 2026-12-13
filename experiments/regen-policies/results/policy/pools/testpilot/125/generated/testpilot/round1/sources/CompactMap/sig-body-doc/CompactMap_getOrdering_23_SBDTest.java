package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests for the protected {@code getOrdering()} method of {@link CompactMap}.
 */
public class CompactMap_getOrdering_23_SBDTest {

    @Test
    public void testGetOrdering() throws Exception {
        // Create a fresh CompactMap instance using the default constructor.
        CompactMap<String, Integer> map = new CompactMap<>();

        // Access the protected getOrdering() method via reflection.
        Method getOrderingMethod = CompactMap.class.getDeclaredMethod("getOrdering");
        getOrderingMethod.setAccessible(true);

        // Invoke the method and capture the result.
        Object ordering = getOrderingMethod.invoke(map);

        // The default ordering for a newly created CompactMap should be UNORDERED.
        // Prefer using the public constant if it exists; otherwise fall back to the literal.
        String expected = null;
        try {
            // Attempt to read the public constant UNORDERED via reflection.
            expected = (String) CompactMap.class.getField("UNORDERED").get(null);
        } catch (NoSuchFieldException ignored) {
            // If the constant is not public, use the literal value.
            expected = "UNORDERED";
        }

        assertEquals("CompactMap should report its default ordering as UNORDERED", expected, ordering);
    }
}
