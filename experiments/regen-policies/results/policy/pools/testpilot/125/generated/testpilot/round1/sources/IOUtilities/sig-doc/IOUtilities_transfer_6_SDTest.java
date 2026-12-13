package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class IOUtilities_transfer_6_SDTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Successful transfer -------------------------------------------------
        byte[] source = new byte[] {10, 20, 30, 40, 50};
        InputStream goodStream = new ByteArrayInputStream(source);
        byte[] dest = new byte[5];

        // should fill the destination array completely without exception
        IOUtilities.transfer(goodStream, dest);
        assertArrayEquals("The destination array should contain the exact bytes read from the stream",
                source, dest);

        // ----- Transfer with insufficient data ------------------------------------
        byte[] shortSource = new byte[] {1, 2, 3};
        InputStream shortStream = new ByteArrayInputStream(shortSource);
        byte[] tooBig = new byte[5];

        try {
            IOUtilities.transfer(shortStream, tooBig);
            fail("Expected IOException because the stream ended before the byte array was filled");
        } catch (IOException e) {
            // Expected path – verify the message mentions end‑of‑stream or similar
            String msg = e.getMessage();
            assertTrue("Exception message should indicate premature end of stream",
                    msg == null || msg.toLowerCase().contains("end"));
        }
    }
}
