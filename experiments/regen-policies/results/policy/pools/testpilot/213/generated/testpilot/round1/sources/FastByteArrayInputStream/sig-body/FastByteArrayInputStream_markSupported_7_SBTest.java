package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_markSupported_7_SBTest {

    @Test
    public void testMarkSupported() {
        // Arrange: create a FastByteArrayInputStream with a simple byte array
        byte[] data = new byte[] { 10, 20, 30 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act: query the markSupported flag
        boolean supported = stream.markSupported();

        // Assert: the method must always return true as per its contract
        assertTrue("FastByteArrayInputStream should support mark/reset", supported);
    }
}
