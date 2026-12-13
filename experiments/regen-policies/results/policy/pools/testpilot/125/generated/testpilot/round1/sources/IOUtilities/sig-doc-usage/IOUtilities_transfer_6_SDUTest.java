package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class IOUtilities_transfer_6_SDUTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Normal case: stream has exactly the required number of bytes -----
        byte[] expected = new byte[] {10, 20, 30, 40, 50};
        InputStream fullStream = new ByteArrayInputStream(expected);
        byte[] buffer = new byte[expected.length];

        // should fill the buffer without exception
        IOUtilities.transfer(fullStream, buffer);
        assertArrayEquals("Buffer should contain the exact bytes read from the stream", expected, buffer);

        // ----- Edge case: stream ends before the buffer is filled -----
        byte[] shortData = new byte[] {1, 2, 3};
        InputStream shortStream = new ByteArrayInputStream(shortData);
        byte[] largeBuffer = new byte[5]; // larger than available data

        try {
            IOUtilities.transfer(shortStream, largeBuffer);
            fail("Expected IOException because the stream ended before the buffer could be completely filled");
        } catch (IOException e) {
            // Expected exception – verify the message mentions end‑of‑stream or similar
            String msg = e.getMessage();
            assertTrue("Exception message should indicate premature end of stream",
                    msg == null || msg.toLowerCase().contains("end"));
        }
    }
}
