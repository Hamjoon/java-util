package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream)}.
 */
public class IOUtilities_transfer_7_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare test data
        byte[] data = "Hello World – こんにちは".getBytes(StandardCharsets.UTF_8);

        // Spy on real streams to verify that close() is NOT invoked by the method under test
        InputStream inSpy = Mockito.spy(new ByteArrayInputStream(data));
        OutputStream outSpy = Mockito.spy(new ByteArrayOutputStream());

        // Perform the transfer
        IOUtilities.transfer(inSpy, outSpy);

        // Verify that the output contains exactly the same bytes as the input
        byte[] result = ((ByteArrayOutputStream) outSpy).toByteArray();
        assertArrayEquals("The transferred bytes should match the source bytes", data, result);

        // Verify that the method did NOT close either stream (callers are responsible for closing)
        Mockito.verify(inSpy, Mockito.never()).close();
        Mockito.verify(outSpy, Mockito.never()).close();

        // Additionally, ensure that the input stream is now at EOF but still usable (read returns -1)
        assertEquals("After transfer the input stream should be at EOF", -1, inSpy.read());

        // The output stream should still be writable after the transfer
        outSpy.write('X');
        assertEquals('X', ((ByteArrayOutputStream) outSpy).toByteArray()[result.length]);
    }
}
