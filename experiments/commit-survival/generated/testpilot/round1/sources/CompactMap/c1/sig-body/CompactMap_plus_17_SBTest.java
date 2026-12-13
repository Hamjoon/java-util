package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CompactMap_plus_17_SBTest {

    @Test
    public void testPlus() {
        // Arrange: create a CompactMap with a single entry
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("key1", 100);

        // Create another map to use as the argument for plus()
        Map<String, Integer> other = new CompactMap<>();
        other.put("key2", 200);

        // Act & Assert: invoking plus() must throw the expected exception with the correct message
        try {
            map.plus(other);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals(
                "Unsupported operation [plus] or [+] between Maps.  Use putAll() instead.",
                e.getMessage()
            );
        }
    }
}
