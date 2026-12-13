package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code getOrdering()} method of {@link CompactMap}.
 * The test accesses the method via reflection because it is not public.
 */
public class CompactMap_getOrdering_24_STest {

    @Test
    public void testGetOrdering() throws Exception {
        // Create a plain CompactMap instance using the default constructor.
        CompactMap map = new CompactMap();

        // Use reflection to make the protected method accessible.
        Method getOrderingMethod = CompactMap.class.getDeclaredMethod("getOrdering");
        getOrderingMethod.setAccessible(true);

        // Invoke the method and capture the result.
        String ordering = (String) getOrderingMethod.invoke(map);

        // According to CompactMap's current implementation the default ordering is "unordered".
        // Verify that the returned ordering matches this expectation.
        assertEquals("unordered", ordering);
    }
}
