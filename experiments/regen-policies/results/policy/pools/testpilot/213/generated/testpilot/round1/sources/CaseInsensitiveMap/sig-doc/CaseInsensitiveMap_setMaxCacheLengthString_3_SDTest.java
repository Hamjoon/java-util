package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveString;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_setMaxCacheLengthString_3_SDTest {

    @Test
    public void testSetMaxCacheLengthString() {
        // 1. Verify that an illegal argument (<10) causes an exception.
        try {
            CaseInsensitiveMap.setMaxCacheLengthString(5);
            fail("Expected IllegalArgumentException for length < 10");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 2. Set a valid cache length (the minimum allowed, 10).
        CaseInsensitiveMap.setMaxCacheLengthString(10);

        // 3. Strings whose length is <= the cache limit should be cached
        //    i.e., two instances with the same content should be the same object.
        CaseInsensitiveString short1 = new CaseInsensitiveString("abc");
        CaseInsensitiveString short2 = new CaseInsensitiveString("abc");
        assertSame("Short strings should be cached and return the same instance", short1, short2);

        // 4. Strings whose length exceeds the cache limit should NOT be cached.
        //    Two instances with the same long content must be distinct objects.
        String longText = "abcdefghijk"; // length 11 > 10
        CaseInsensitiveString long1 = new CaseInsensitiveString(longText);
        CaseInsensitiveString long2 = new CaseInsensitiveString(longText);
        assertNotSame("Long strings should not be cached and must be distinct instances", long1, long2);
    }
}
