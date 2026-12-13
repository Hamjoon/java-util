// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getOrdering_23_STest {

    @Test
    public void testGetOrdering() {
        // Create a concrete subclass that exposes the protected getOrdering() method.
        class ExposedCompactMap extends CompactMap<Object, Object> {
            // expose the protected method as public for testing
            public String ordering() {
                return getOrdering();
            }
        }

        // Default CompactMap should use unordered ordering.
        ExposedCompactMap map = new ExposedCompactMap();
        String ordering = map.ordering();

        // Verify that the ordering string is not null and matches the expected default.
        assertNotNull("Ordering string should not be null", ordering);
        assertEquals("Default ordering should be 'unordered'", "unordered", ordering);
    }
}
