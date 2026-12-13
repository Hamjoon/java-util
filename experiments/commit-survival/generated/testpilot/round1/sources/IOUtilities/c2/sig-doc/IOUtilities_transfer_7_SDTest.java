package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.util.Random;

public class IOUtilities_transfer_7_SDTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare deterministic random data
        byte[] data = new byte[4096];
        new Random(12345L).nextBytes(data);

        // Use a spy on ByteArrayInputStream to ensure close() is NOT called by transfer()
        InputStream inSpy = Mockito.spy(new ByteArrayInputStream(data));
        // Use a spy on ByteArrayOutputStream for the same reason
        OutputStream outSpy = Mockito.spy(new ByteArrayOutputStream());

        // Perform the transfer
        IOUtilities.transfer(inSpy, outSpy);

        // Verify that the output contains exactly the same bytes as the input
        assertArrayEquals("Transferred bytes must match source bytes", data, ((ByteArrayOutputStream) outSpy).toByteArray());

        // Verify that transfer() never closes either stream (the contract says callers close them)
        Mockito.verify(inSpy, Mockito.never()).close();
        Mockito.verify(outSpy, Mockito.never()).close();

        // Additionally, ensure that after transfer the input stream is at EOF
        assertEquals("Input stream should be at EOF after transfer", -1, inSpy.read());
    }
}
