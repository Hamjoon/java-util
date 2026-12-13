package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class IOUtilities_transfer_6_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Successful transfer -----
        byte[] source = new byte[] {10, 20, 30, 40, 50};
        InputStream fullStream = new ByteArrayInputStream(source);
        byte[] dest = new byte[source.length];

        IOUtilities.transfer(fullStream, dest);
        assertArrayEquals("The bytes should be transferred unchanged.", source, dest);

        // ----- Transfer with insufficient data -----
        byte[] shortData = new byte[] {1, 2};
        InputStream shortStream = new ByteArrayInputStream(shortData);
        byte[] destTooBig = new byte[5];

        try {
            IOUtilities.transfer(shortStream, destTooBig);
            fail("Expected IOException because not all bytes could be transferred.");
        } catch (IOException e) {
            assertEquals("Retry:  Not all bytes were transferred correctly.", e.getMessage());
        }
    }
}
