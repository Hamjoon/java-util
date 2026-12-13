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
        // ----- Successful transfer -------------------------------------------------
        byte[] source = new byte[] {10, 20, 30, 40, 50};
        InputStream fullStream = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];

        // should copy all bytes without exception
        IOUtilities.transfer(fullStream, target);
        assertArrayEquals("The target array should contain the same bytes as the source",
                source, target);

        // ----- Unsuccessful transfer (not enough bytes) ---------------------------
        byte[] shortTarget = new byte[10]; // larger than the source
        InputStream shortStream = new ByteArrayInputStream(source);

        try {
            IOUtilities.transfer(shortStream, shortTarget);
            fail("Expected IOException because not all bytes could be transferred");
        } catch (IOException e) {
            // Verify the exception message matches the implementation detail
            assertEquals("Retry:  Not all bytes were transferred correctly.", e.getMessage());
        }
    }
}
