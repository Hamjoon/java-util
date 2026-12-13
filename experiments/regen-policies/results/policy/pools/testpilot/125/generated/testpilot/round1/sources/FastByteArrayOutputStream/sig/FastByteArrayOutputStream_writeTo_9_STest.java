package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;

public class FastByteArrayOutputStream_writeTo_9_STest {

    @Test
    public void testWriteTo() throws IOException {
        // ----- Normal operation -------------------------------------------------
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] data = new byte[]{10, 20, 30, 40, 50};
        baos.write(data);                     // fill the stream

        OutputStream mockOut = Mockito.mock(OutputStream.class);
        baos.writeTo(mockOut);                // invoke the method under test

        // Capture the arguments passed to OutputStream.write(byte[],int,int)
        ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
        Mockito.verify(mockOut).write(captor.capture(), Mockito.eq(0), Mockito.eq(data.length));

        // Verify that the bytes written are exactly the ones we stored
        byte[] capturedArray = captor.getValue();
        assertArrayEquals("Written bytes must match source data",
                data, Arrays.copyOf(capturedArray, data.length));

        // ----- Exception propagation -------------------------------------------
        OutputStream badOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(badOut)
                .write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        try {
            baos.writeTo(badOut);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            // Ensure the exception message is the one we forced
            assertThat(e.getMessage(), Matchers.containsString("boom"));
        }
    }
}
