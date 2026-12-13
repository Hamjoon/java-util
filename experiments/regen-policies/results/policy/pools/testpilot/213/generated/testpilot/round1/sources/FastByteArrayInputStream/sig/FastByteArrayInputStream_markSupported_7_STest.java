package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_markSupported_7_STest {

    @Test
    public void testMarkSupported() {
        // Arrange: create a FastByteArrayInputStream with a non‑empty byte array
        byte[] data = new byte[] { 1, 2, 3, 4, 5 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act: query the markSupported flag
        boolean supported = stream.markSupported();

        // Assert: FastByteArrayInputStream should support marking
        assertTrue("FastByteArrayInputStream should report markSupported() as true", supported);

        // Additional sanity check: calling the method again yields the same result
        assertTrue("Subsequent calls to markSupported() should be consistent", stream.markSupported());
    }
}
