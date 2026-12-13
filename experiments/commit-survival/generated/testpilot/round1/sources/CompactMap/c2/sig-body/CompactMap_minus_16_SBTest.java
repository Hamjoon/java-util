package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_minus_16_SBTest {

    @Test
    public void testMinus() {
        // Arrange: create a CompactMap with a couple of entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);

        // Act & Assert: calling minus(Object) must throw the expected exception
        try {
            map.minus("one");
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Verify that the exception message contains the expected text
            assertThat(e.getMessage(),
                Matchers.containsString("Unsupported operation [minus] or [-] between Maps"));
        }
    }
}
