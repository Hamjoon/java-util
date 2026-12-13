package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;

/**
 * Tests the protected {@code getOrdering()} method of {@link CompactMap}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactMap_getOrdering_23_SDTest {

    @Test
    public void testGetOrdering() throws Exception {
        // Create a default CompactMap instance (no explicit ordering supplied)
        CompactMap<Object, Object> map = new CompactMap<>();

        // Use reflection to make the protected method accessible
        Method getOrderingMethod = CompactMap.class.getDeclaredMethod("getOrdering");
        getOrderingMethod.setAccessible(true);

        // Invoke the method and capture the result
        String ordering = (String) getOrderingMethod.invoke(map);

        // Verify that the result is not null
        assertNotNull("Ordering string should not be null", ordering);

        // Verify that the ordering is one of the documented constants
        assertThat("Ordering should be a known strategy",
                ordering,
                Matchers.isOneOf(
                        CompactMap.INSERTION,
                        CompactMap.SORTED,
                        CompactMap.REVERSE,
                        CompactMap.UNORDERED));
    }
}
