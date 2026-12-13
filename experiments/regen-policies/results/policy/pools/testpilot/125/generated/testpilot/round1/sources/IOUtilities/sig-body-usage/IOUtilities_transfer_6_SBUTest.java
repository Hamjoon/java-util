package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class IOUtilities_transfer_6_SBUTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Successful transfer -------------------------------------------------
        // Prepare a source byte array with known content.
        byte[] source = new byte[256];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) i;
        }

        // InputStream that contains exactly the source bytes.
        InputStream fullStream = new ByteArrayInputStream(source);

        // Destination buffer of the same size.
        byte[] dest = new byte[source.length];

        // Perform the transfer.
        IOUtilities.transfer(fullStream, dest);

        // Verify that the destination now contains the same data as the source.
        assertArrayEquals("The transferred bytes should match the source", source, dest);

        // ----- Insufficient bytes should trigger an IOException --------------------
        // Source with fewer bytes than the destination buffer.
        byte[] shortSource = new byte[10]; // 10 bytes only
        InputStream shortStream = new ByteArrayInputStream(shortSource);

        // Destination buffer larger than the source.
        byte[] largerBuffer = new byte[20]; // expects 20 bytes

        try {
            IOUtilities.transfer(shortStream, largerBuffer);
            fail("Expected IOException because the InputStream does not contain enough bytes");
        } catch (IOException e) {
            // Verify that the exception message contains the expected text.
            assertThat(e.getMessage(),
                    Matchers.containsString("Not all bytes were transferred"));
        }
    }
}
