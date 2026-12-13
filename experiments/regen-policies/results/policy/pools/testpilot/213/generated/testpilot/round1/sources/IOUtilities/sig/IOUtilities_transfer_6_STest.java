package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;

public class IOUtilities_transfer_6_STest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare a source stream with known content.
        byte[] source = "HelloWorld".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(source);

        // Destination buffer is smaller than the source to verify that only the
        // requested number of bytes are transferred.
        byte[] dest = new byte[5];

        // Call the method under test.
        IOUtilities.transfer(in, dest);

        // Verify that the destination buffer now contains the first 5 bytes.
        assertArrayEquals("Hello".getBytes("UTF-8"), dest);

        // Verify that the InputStream has been advanced exactly 5 bytes.
        byte[] remaining = new byte[5];
        int read = in.read(remaining);
        assertEquals("The stream should have exactly 5 bytes left", 5, read);
        assertArrayEquals("World".getBytes("UTF-8"), remaining);
    }
}
