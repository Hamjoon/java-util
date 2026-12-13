package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_markSupported_7_SBTest {

    @Test
    public void testMarkSupported() {
        // Arrange: create a stream with some data
        byte[] data = new byte[] {10, 20, 30, 40, 50};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act & Assert: markSupported should always return true
        assertTrue("markSupported() should return true initially", stream.markSupported());

        // Consume a couple of bytes and verify again
        stream.read();
        stream.read();
        assertTrue("markSupported() should still return true after reads", stream.markSupported());

        // Verify that mark/reset work, which depends on markSupported() being true
        stream.mark(10);
        int firstRead = stream.read();   // read a byte after marking
        stream.reset();                  // reset to the mark
        int secondRead = stream.read();  // should read the same byte again
        assertEquals("After reset, the byte read should be identical to the one read before reset",
                     firstRead, secondRead);
    }
}
