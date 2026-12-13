package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_getBytes_25_STest {

    @Test
    public void testGetBytes() throws Exception {
        // Sample string containing a non‑ASCII character
        String sample = "café";

        // UTF‑8 encoding – compare with Java's own implementation
        byte[] actualUtf8 = StringUtilities.getBytes(sample, "UTF-8");
        byte[] expectedUtf8 = sample.getBytes("UTF-8");
        assertArrayEquals("UTF-8 bytes should match Java's getBytes", expectedUtf8, actualUtf8);

        // ISO‑8859‑1 encoding – also compare with Java's own implementation
        byte[] actualIso = StringUtilities.getBytes(sample, "ISO-8859-1");
        byte[] expectedIso = sample.getBytes("ISO-8859-1");
        assertArrayEquals("ISO-8859-1 bytes should match Java's getBytes", expectedIso, actualIso);

        // The two encodings must differ for the non‑ASCII character 'é'
        assertThat("UTF-8 and ISO-8859-1 byte arrays should differ for 'é'",
                actualUtf8, Matchers.not(Matchers.equalTo(actualIso)));
    }
}
