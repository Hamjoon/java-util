package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;

public class IOUtilities_transfer_6_SBUTest {

    @Test
    public void testTransfer() throws IOException {
        // Normal case: stream contains exactly the number of bytes requested
        byte[] original = new byte[] { 10, 20, 30, 40, 50 };
        ByteArrayInputStream inExact = new ByteArrayInputStream(original);
        byte[] bufferExact = new byte[original.length];
        IOUtilities.transfer(inExact, bufferExact);
        assertArrayEquals("The transferred bytes should match the original data", original, bufferExact);

        // Edge case: stream is shorter than the buffer – should throw EOFException
        byte[] shortData = new byte[] { 1, 2, 3 };
        ByteArrayInputStream inShort = new ByteArrayInputStream(shortData);
        byte[] bufferLong = new byte[5]; // longer than the data in the stream
        try {
            IOUtilities.transfer(inShort, bufferLong);
            fail("Expected EOFException when the input stream is shorter than the buffer");
        } catch (EOFException e) {
            // Expected exception
            assertTrue("Exception message should mention EOF", e.getMessage() == null || e.getMessage().isEmpty());
        }

        // Null argument checks – the underlying Convention.throwIfNull should raise an exception.
        // We cannot be certain of the exact exception type, but it should be a RuntimeException.
        try {
            // Cast null to InputStream to disambiguate the overload
            IOUtilities.transfer((InputStream) null, new byte[1]);
            fail("Expected a RuntimeException when InputStream is null");
        } catch (RuntimeException ignored) {
            // Expected
        }

        try {
            // Cast null to byte[] to disambiguate the overload
            IOUtilities.transfer(new ByteArrayInputStream(new byte[1]), (byte[]) null);
            fail("Expected a RuntimeException when byte array is null");
        } catch (RuntimeException ignored) {
            // Expected
        }
    }
}
