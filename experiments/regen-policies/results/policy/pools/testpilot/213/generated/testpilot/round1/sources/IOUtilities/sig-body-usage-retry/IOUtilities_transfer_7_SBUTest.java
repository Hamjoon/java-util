package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_transfer_7_SBUTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare test data
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(expected);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Exercise the method under test
        IOUtilities.transfer(in, out);

        // Verify that all bytes were transferred correctly
        byte[] actual = out.toByteArray();
        assertArrayEquals("Transferred bytes should match the source bytes", expected, actual);

        // Verify that the method validates null arguments
        try {
            IOUtilities.transfer((InputStream) null, out);
            fail("Expected an exception when InputStream is null");
        } catch (Exception e) {
            // Convention.throwIfNull typically throws IllegalArgumentException or NullPointerException
            assertTrue("Exception should be IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }

        try {
            IOUtilities.transfer(in, (OutputStream) null);
            fail("Expected an exception when OutputStream is null");
        } catch (Exception e) {
            assertTrue("Exception should be IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}
