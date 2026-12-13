package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.InputStream;
import java.io.IOException;

public class IOUtilities_transfer_6_SBDTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Successful transfer -------------------------------------------------
        byte[] source = "hello world".getBytes("UTF-8");
        InputStream goodStream = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];

        // should read the whole array without exception
        IOUtilities.transfer(goodStream, target);
        assertArrayEquals("The bytes read should match the source", source, target);

        // ----- Transfer with insufficient data (expect EOFException) ---------------
        byte[] shortSource = "abc".getBytes("UTF-8");
        InputStream shortStream = new ByteArrayInputStream(shortSource);
        byte[] tooLarge = new byte[10]; // request more bytes than are available

        try {
            IOUtilities.transfer(shortStream, tooLarge);
            fail("Expected EOFException because the stream does not contain enough bytes");
        } catch (EOFException expected) {
            // Expected path – the method should propagate the EOFException.
            // No need to assert on the exception message because it may be null.
            assertTrue("EOFException was thrown as expected", true);
        }
    }
}
