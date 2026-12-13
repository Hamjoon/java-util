package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_markSupported_7_SBTest {

    @Test
    public void testMarkSupported() {
        // Arrange: create a stream with some sample data
        byte[] sample = new byte[] { 10, 20, 30, 40 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(sample);

        // Act & Assert: markSupported should always return true
        assertTrue("FastByteArrayInputStream should report that mark is supported", stream.markSupported());
    }
}
