package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;

public class IOUtilities_transfer_6_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Normal operation -------------------------------------------------
        byte[] expected = "Hello, world!".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(expected);
        byte[] actual = new byte[expected.length];
        IOUtilities.transfer(in, actual);
        assertArrayEquals("The bytes read should match the source", expected, actual);

        // ----- Null InputStream -------------------------------------------------
        try {
            IOUtilities.transfer(null, new byte[1]);
            fail("Expected an exception when InputStream is null");
        } catch (RuntimeException | NullPointerException e) {
            // Convention.throwIfNull typically throws IllegalArgumentException or NullPointerException.
            // Accept either as a correct failure mode.
        }

        // ----- Null byte array --------------------------------------------------
        try {
            IOUtilities.transfer(new ByteArrayInputStream(new byte[0]), null);
            fail("Expected an exception when byte array is null");
        } catch (RuntimeException | NullPointerException e) {
            // Accept the same set of possible exceptions.
        }

        // ----- InputStream shorter than the target array ------------------------
        byte[] buffer = new byte[5];
        InputStream shortIn = new ByteArrayInputStream(new byte[2]); // only 2 bytes available
        try {
            IOUtilities.transfer(shortIn, buffer);
            fail("Expected EOFException when the stream does not contain enough bytes");
        } catch (EOFException e) {
            // Expected outcome
        }
    }
}
