package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class IOUtilities_transfer_7_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // 1. Normal transfer – verify that all bytes are copied correctly.
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(in, out);
        assertArrayEquals("The output bytes must match the input bytes", data, out.toByteArray());

        // 2. Verify that a small payload results in a single write call on the OutputStream.
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        byte[] small = new byte[]{10, 20, 30, 40, 50};
        InputStream smallIn = new ByteArrayInputStream(small);
        IOUtilities.transfer(smallIn, mockOut);
        Mockito.verify(mockOut, Mockito.times(1))
                .write(Mockito.any(byte[].class), Mockito.eq(0), Mockito.eq(small.length));

        // 3. Ensure that an IOException from the InputStream propagates out of the method.
        InputStream badIn = Mockito.mock(InputStream.class);
        Mockito.when(badIn.read(Mockito.any(byte[].class))).thenThrow(new IOException("read error"));
        try {
            IOUtilities.transfer(badIn, new ByteArrayOutputStream());
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertThat(e.getMessage(), Matchers.containsString("read error"));
        }
    }
}
