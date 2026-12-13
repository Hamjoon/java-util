package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream)}.
 */
public class IOUtilities_transfer_7_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare a payload larger than the internal buffer to force multiple reads/writes.
        byte[] payload = new byte[20_000];
        for (int i = 0; i < payload.length; i++) {
            payload[i] = (byte) (i % 256);
        }

        // Use real streams for functional verification.
        ByteArrayInputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Execute the method under test.
        IOUtilities.transfer(in, out);

        // Verify that the data was transferred exactly.
        assertArrayEquals(
                "The output stream should contain exactly the bytes read from the input stream",
                payload,
                out.toByteArray()
        );

        // Additional sanity check: the input stream should now be at EOF.
        assertEquals(
                "After transfer the input stream should be exhausted",
                -1,
                in.read()
        );
    }
}
