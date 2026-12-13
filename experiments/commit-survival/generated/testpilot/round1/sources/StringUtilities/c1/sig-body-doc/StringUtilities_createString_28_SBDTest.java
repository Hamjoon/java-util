package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_createString_28_SBDTest {

    @Test
    public void testCreateString() throws Exception {
        // 1. Null byte array should return null
        assertNull(StringUtilities.createString(null, "UTF-8"));

        // 2. Valid conversion using a supported encoding (UTF-8)
        String original = "café";
        byte[] bytes = original.getBytes("UTF-8");
        String result = StringUtilities.createString(bytes, "UTF-8");
        assertEquals(original, result);

        // 3. Unsupported encoding should result in IllegalArgumentException
        try {
            StringUtilities.createString(bytes, "FAKE-ENCODING-XYZ");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("FAKE-ENCODING-XYZ"));
        }
    }
}
