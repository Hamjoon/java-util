package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_transfer_6_SDUTest {

    @Test
    public void testTransfer() {
        // ----- Successful transfer -------------------------------------------------
        byte[] source = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream goodIn = new ByteArrayInputStream(source);
        byte[] dest = new byte[source.length];

        try {
            IOUtilities.transfer(goodIn, dest);
        } catch (IOException e) {
            fail("Unexpected IOException during successful transfer: " + e.getMessage());
        }

        assertArrayEquals("The destination array should contain exactly the source bytes",
                source, dest);

        // ----- Transfer that ends early (should throw IOException) -----------------
        byte[] shortData = new byte[] { 10, 20, 30 };
        InputStream shortIn = new ByteArrayInputStream(shortData);
        byte[] tooBigBuffer = new byte[5]; // request more bytes than are available

        try {
            IOUtilities.transfer(shortIn, tooBigBuffer);
            fail("Expected an IOException because the stream ends before the buffer is filled");
        } catch (IOException expected) {
            // Expected path – verify it is indeed an EOFException (a subclass of IOException)
            assertTrue("Expected EOFException (or subclass) when stream ends early",
                    expected.getClass().getSimpleName().endsWith("EOFException"));
        }
    }
}
