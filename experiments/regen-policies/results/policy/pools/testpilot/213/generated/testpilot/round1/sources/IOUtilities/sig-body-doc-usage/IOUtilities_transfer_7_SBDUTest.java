package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

public class IOUtilities_transfer_7_SBDUTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare test data
        byte[] data = new byte[256];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;
        }

        // Spy on the streams to ensure they are not closed by the method
        InputStream in = Mockito.spy(new ByteArrayInputStream(data));
        OutputStream out = Mockito.spy(new ByteArrayOutputStream());

        // Perform the transfer
        IOUtilities.transfer(in, out);

        // Verify that all bytes were transferred correctly
        byte[] result = ((ByteArrayOutputStream) out).toByteArray();
        assertArrayEquals("The output bytes must match the input bytes", data, result);

        // Verify that the utility method did NOT close either stream
        Mockito.verify(in, Mockito.never()).close();
        Mockito.verify(out, Mockito.never()).close();

        // Additionally, ensure that the input stream is exhausted (read returns -1)
        assertEquals("Input stream should be exhausted after transfer", -1, in.read());
    }
}
