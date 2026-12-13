package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, byte[])}.
 */
public class IOUtilities_transfer_6_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // -------------------------------------------------
        // 1. Normal case – the buffer is exactly the size of the data.
        // -------------------------------------------------
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];

        IOUtilities.transfer(in, target);
        assertArrayEquals("Exact‑size buffer should contain the same bytes as the source",
                source, target);

        // -------------------------------------------------
        // 2. Larger buffer – only the first N bytes (where N = source length)
        //    should be overwritten; the remainder must stay unchanged.
        // -------------------------------------------------
        byte[] larger = new byte[source.length + 5];
        Arrays.fill(larger, (byte) 0x7F);               // sentinel value
        in = new ByteArrayInputStream(source);
        IOUtilities.transfer(in, larger);

        // Build the expected array: source bytes followed by the original sentinel bytes.
        byte[] expected = Arrays.copyOf(larger, larger.length);
        System.arraycopy(source, 0, expected, 0, source.length);
        assertArrayEquals("Larger buffer should have source bytes in the leading positions",
                expected, larger);

        // -------------------------------------------------
        // 3. Propagation of IOException – a stream that throws on read
        //    must cause transfer to throw the same exception.
        // -------------------------------------------------
        InputStream badStream = Mockito.mock(InputStream.class);
        Mockito.when(badStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("boom"));

        try {
            IOUtilities.transfer(badStream, new byte[10]);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertThat(e.getMessage(), Matchers.containsString("boom"));
        }
    }
}
