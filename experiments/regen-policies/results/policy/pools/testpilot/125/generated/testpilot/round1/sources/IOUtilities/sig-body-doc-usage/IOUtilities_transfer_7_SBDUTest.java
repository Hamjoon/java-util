package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream)}.
 */
public class IOUtilities_transfer_7_SBDUTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare a small, known byte array (smaller than the internal buffer size)
        byte[] sourceData = new byte[] { 10, 20, 30, 40, 50, 60, 70, 80, 90, 100 };

        // Real input stream that we can inspect after the call
        InputStream in = new ByteArrayInputStream(sourceData);

        // Mocked output stream so we can verify interactions without depending on its implementation
        OutputStream out = Mockito.mock(OutputStream.class);

        // Perform the transfer
        IOUtilities.transfer(in, out);

        // --------------------------------------------------------------------
        // Verify that the output stream received exactly one write call with the
        // full content of the source array.
        // --------------------------------------------------------------------
        ArgumentCaptor<byte[]> bufferCaptor = ArgumentCaptor.forClass(byte[].class);
        Mockito.verify(out, Mockito.times(1)).write(bufferCaptor.capture(), Mockito.eq(0), Mockito.eq(sourceData.length));

        // The buffer passed to write must contain the same bytes as sourceData in the
        // range [0, sourceData.length). Because the internal buffer may be larger,
        // we only compare the relevant slice.
        byte[] capturedBuffer = bufferCaptor.getValue();
        assertNotNull("Captured buffer should not be null", capturedBuffer);
        for (int i = 0; i < sourceData.length; i++) {
            assertEquals("Byte at position " + i + " differs", sourceData[i], capturedBuffer[i]);
        }

        // --------------------------------------------------------------------
        // Verify that the transfer method does NOT close either stream.
        // --------------------------------------------------------------------
        Mockito.verify(out, Mockito.never()).close();
        // ByteArrayInputStream does not have a close method that we can verify,
        // but we can check that it is still readable (should return -1).
        assertEquals("InputStream should be exhausted after transfer", -1, in.read());

        // --------------------------------------------------------------------
        // Additional sanity check: after transfer we can still write to the
        // mocked OutputStream (no exception should be thrown).
        // --------------------------------------------------------------------
        out.write(new byte[] { 1, 2, 3 }, 0, 3);
        Mockito.verify(out, Mockito.times(2)).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());
    }
}
