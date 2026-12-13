package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_setMaxCacheLengthString_3_SDTest {

    @Test
    public void testSetMaxCacheLengthString() throws Exception {
        // 1. Verify that an illegal argument (<10) causes an exception.
        try {
            CaseInsensitiveMap.setMaxCacheLengthString(5);
            fail("Expected IllegalArgumentException for length < 10");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 2. Set a valid cache length (the minimum allowed, 10).
        CaseInsensitiveMap.setMaxCacheLengthString(10);

        // 3. Use reflection to reach the (package‑private) caching routine.
        //    The method name in the current library version is "cacheString".
        Method cacheMethod = CaseInsensitiveMap.class.getDeclaredMethod("cacheString", String.class);
        cacheMethod.setAccessible(true);

        // 4. Strings whose length is <= the cache limit should be cached
        //    i.e., two calls with the same content should return the same object.
        String short1 = (String) cacheMethod.invoke(null, "abc");
        String short2 = (String) cacheMethod.invoke(null, "abc");
        assertSame("Short strings should be cached and return the same instance", short1, short2);

        // 5. Strings whose length exceeds the cache limit should NOT be cached.
        //    Two calls with the same long content must be distinct objects.
        String longText = "abcdefghijk"; // length 11 > 10
        String long1 = (String) cacheMethod.invoke(null, longText);
        String long2 = (String) cacheMethod.invoke(null, longText);
        assertNotSame("Long strings should not be cached and must be distinct instances", long1, long2);
    }
}
