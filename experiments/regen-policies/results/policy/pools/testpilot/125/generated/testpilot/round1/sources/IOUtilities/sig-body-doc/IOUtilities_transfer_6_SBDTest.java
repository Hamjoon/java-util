package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class IOUtilities_transfer_6_SBDTest {

    @Test
    public void testTransfer() {
        // ---- Successful transfer -------------------------------------------------
        byte[] expected = new byte[] { 10, 20, 30, 40, 50 };
        InputStream goodStream = new ByteArrayInputStream(new byte[] { 10, 20, 30, 40, 50, 60, 70 });
        byte[] actual = new byte[expected.length];
        try {
            IOUtilities.transfer(goodStream, actual);
        } catch (IOException e) {
            fail("Unexpected IOException on successful transfer: " + e.getMessage());
        }
        assertArrayEquals("The transferred bytes should match the expected prefix", expected, actual);

        // ---- Insufficient bytes should cause IOException -------------------------
        InputStream shortStream = new ByteArrayInputStream(new byte[] { 1, 2, 3 });
        byte[] target = new byte[5];
        try {
            IOUtilities.transfer(shortStream, target);
            fail("Expected IOException because the stream ended before the buffer was filled");
        } catch (IOException e) {
            // Expected path – verify the message contains the known text
            assertTrue("Exception message should indicate incomplete transfer",
                    e.getMessage().contains("Not all bytes were transferred"));
        }
    }
}
