package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_setMaxCacheLengthString_3_SDTest {

    @Test
    public void testSetMaxCacheLengthString() {
        // A valid length (>=10) must not throw an exception.
        try {
            CaseInsensitiveMap.setMaxCacheLengthString(15);
        } catch (Exception e) {
            fail("setMaxCacheLengthString(15) should not have thrown, but threw: " + e);
        }

        // Lengths below the minimum (10) must cause IllegalArgumentException.
        try {
            CaseInsensitiveMap.setMaxCacheLengthString(5);
            fail("Expected IllegalArgumentException for length < 10");
        } catch (IllegalArgumentException expected) {
            // expected path – optionally verify the message contains the lower bound.
            assertTrue("Exception message should mention minimum length",
                    expected.getMessage() != null && expected.getMessage().contains("10"));
        }

        // Also verify that the exact lower bound (10) is accepted.
        try {
            CaseInsensitiveMap.setMaxCacheLengthString(10);
        } catch (Exception e) {
            fail("setMaxCacheLengthString(10) should not have thrown, but threw: " + e);
        }
    }
}
