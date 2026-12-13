package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_transfer_6_SBDUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Successful transfer -------------------------------------------------
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream goodStream = new ByteArrayInputStream(original);
        byte[] buffer = new byte[original.length];

        // should copy all bytes without exception
        IOUtilities.transfer(goodStream, buffer);
        assertArrayEquals("The bytes read should match the original data", original, buffer);

        // ----- Transfer with insufficient data (expect EOFException) -----------------
        byte[] shortData = "short".getBytes(StandardCharsets.UTF_8);
        InputStream shortStream = new ByteArrayInputStream(shortData);
        byte[] tooLargeBuffer = new byte[shortData.length + 5]; // larger than available data

        try {
            IOUtilities.transfer(shortStream, tooLargeBuffer);
            fail("Expected EOFException because the input stream does not contain enough bytes");
        } catch (EOFException expected) {
            // Expected path – the method should propagate EOFException when the stream ends early
            assertEquals("EOFException message should be null or empty", null, expected.getMessage());
        }

        // ----- Null argument checks -------------------------------------------------
        try {
            // Cast null to InputStream to disambiguate between overloads
            IOUtilities.transfer((InputStream) null, new byte[1]);
            fail("Expected NullPointerException (or IllegalArgumentException) for null InputStream");
        } catch (Exception e) {
            // The exact exception type depends on Convention.throwIfNull implementation.
            // Accept any RuntimeException that indicates a null argument.
            assertTrue("Exception should be a RuntimeException for null InputStream",
                    e instanceof RuntimeException);
        }

        try {
            // Cast null to byte[] to disambiguate between overloads
            IOUtilities.transfer(new ByteArrayInputStream(new byte[1]), (byte[]) null);
            fail("Expected NullPointerException (or IllegalArgumentException) for null byte array");
        } catch (Exception e) {
            assertTrue("Exception should be a RuntimeException for null byte array",
                    e instanceof RuntimeException);
        }
    }
}
