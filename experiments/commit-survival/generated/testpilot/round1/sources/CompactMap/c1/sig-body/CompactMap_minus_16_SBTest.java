package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_minus_16_SBTest {

    @Test
    public void testMinus() {
        // Arrange: create a CompactMap with a single entry
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("key", 42);

        // Act & Assert: invoking minus(Object) must throw the expected exception with the correct message
        try {
            map.minus("key");
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals(
                "Unsupported operation [minus] or [-] between Maps.  Use removeAll() or retainAll() instead.",
                e.getMessage()
            );
        }
    }
}
