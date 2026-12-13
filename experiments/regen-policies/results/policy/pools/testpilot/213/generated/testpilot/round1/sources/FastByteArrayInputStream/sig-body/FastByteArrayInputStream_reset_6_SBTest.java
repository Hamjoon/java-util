package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class FastByteArrayInputStream_reset_6_SBTest {

    @Test
    public void testReset() throws IOException {
        // Prepare a known byte sequence
        byte[] data = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // 1) Verify that reset without an explicit mark returns to the beginning (default mark = 0)
        stream.read();                     // consume 'H'
        stream.reset();                    // should go back to position 0
        assertEquals('H', stream.read());  // first byte again must be 'H'

        // 2) Verify that reset returns to the last marked position
        stream.read();                     // consume 'e' (now at position 1)
        stream.mark(0);                    // mark after 'e' (position = 2)
        byte[] firstRead = new byte[5];
        int cnt1 = stream.read(firstRead); // read "lloWo"
        assertEquals(5, cnt1);
        assertArrayEquals("lloWo".getBytes(StandardCharsets.UTF_8), firstRead);

        stream.reset();                    // back to the mark (position = 2)
        byte[] secondRead = new byte[5];
        int cnt2 = stream.read(secondRead); // should read the same 5 bytes again
        assertEquals(5, cnt2);
        assertArrayEquals(firstRead, secondRead);
    }
}
