package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class IOUtilities_transfer_6_SBDUTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Successful transfer -------------------------------------------------
        byte[] source = new byte[] {10, 20, 30, 40, 50};
        InputStream fullStream = new ByteArrayInputStream(source);
        byte[] dest = new byte[5];

        // should copy all bytes without exception
        IOUtilities.transfer(fullStream, dest);
        assertArrayEquals("The destination array should contain the exact bytes from the source",
                source, dest);

        // ----- Transfer with insufficient data ------------------------------------
        byte[] shortData = new byte[] {1, 2};
        InputStream shortStream = new ByteArrayInputStream(shortData);
        byte[] destTooLarge = new byte[5];

        try {
            IOUtilities.transfer(shortStream, destTooLarge);
            fail("Expected IOException because the input stream does not contain enough bytes");
        } catch (IOException e) {
            // Verify that the exception message matches the implementation's contract
            assertThat(e.getMessage(),
                    Matchers.containsString("Not all bytes were transferred"));
        }
    }
}
