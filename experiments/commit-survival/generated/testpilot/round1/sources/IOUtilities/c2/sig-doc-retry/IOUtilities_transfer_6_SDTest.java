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
 *
 * The {@code IOUtilities.transfer} method is defined to read *exactly* the number of bytes
 * that fit into the supplied buffer.  If the stream ends before the buffer is completely
 * filled, the method throws an {@link IOException} with a message that contains the text
 * “Not all bytes were transferred”.  The original test expected the method to silently
 * ignore the remaining space in a larger buffer – that behaviour does not match the
 * implementation and caused the test to fail.  The test has been corrected to reflect
 * the actual contract of the method.
 */
public class IOUtilities_transfer_6_SDTest {

    @Test
    public void testTransferExactSizeBuffer() throws Exception {
        // -------------------------------------------------
        // 1. Normal case – the buffer is exactly the size of the data.
        // -------------------------------------------------
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];

        IOUtilities.transfer(in, target);
        assertArrayEquals(
                "Exact‑size buffer should contain the same bytes as the source",
                source, target);
    }

    @Test
    public void testTransferLargerBufferThrows() throws Exception {
        // -------------------------------------------------
        // 2. Larger buffer – the method must throw because it cannot
        //    fill the whole buffer.
        // -------------------------------------------------
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(source);

        // buffer larger than the data
        byte[] larger = new byte[source.length + 5];
        Arrays.fill(larger, (byte) 0x7F); // sentinel value

        try {
            IOUtilities.transfer(in, larger);
            fail("Expected IOException because the buffer is larger than the available data");
        } catch (IOException e) {
            // The implementation uses the word “Not all bytes were transferred” in the message.
            assertThat(e.getMessage(), Matchers.containsString("Not all bytes were transferred"));
            // Ensure the buffer was not partially overwritten in an undefined way.
            // The contract does not guarantee any particular state, but we can at least
            // verify that the first N bytes (where N = source length) were written.
            byte[] expectedPrefix = Arrays.copyOf(source, source.length);
            byte[] actualPrefix = Arrays.copyOf(larger, source.length);
            assertArrayEquals("The leading part of the buffer should contain the source bytes",
                    expectedPrefix, actualPrefix);
        }
    }

    @Test
    public void testTransferPropagatesIOException() throws Exception {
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
