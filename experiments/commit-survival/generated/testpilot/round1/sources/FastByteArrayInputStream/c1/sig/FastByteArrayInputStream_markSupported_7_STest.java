package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.FastByteArrayInputStream
// public boolean markSupported()
public class FastByteArrayInputStream_markSupported_7_STest {

    @Test
    public void testMarkSupported() {
        // Arrange: create a stream with known content
        byte[] data = new byte[] {10, 20, 30, 40, 50};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act & Assert: the stream must report that it supports mark/reset
        assertTrue("FastByteArrayInputStream should support mark/reset", stream.markSupported());

        // Additional sanity check: verify that mark/reset actually work as expected
        stream.mark(10);               // mark at the beginning
        assertEquals(10, stream.read()); // read first byte
        assertEquals(20, stream.read()); // read second byte
        stream.reset();                // return to the marked position
        assertEquals(10, stream.read()); // should read the first byte again
    }
}
