package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;

import static org.junit.Assert.*;

public class FastByteArrayOutputStream_writeTo_9_STest {

    @Test
    public void testWriteTo() throws Exception {
        // Prepare a FastByteArrayOutputStream with known content
        FastByteArrayOutputStream fbaos = new FastByteArrayOutputStream();
        byte[] data = "testData".getBytes("UTF-8");
        fbaos.write(data);

        // 1) Verify normal operation – the bytes are written to the supplied OutputStream
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        fbaos.writeTo(mockOut);

        // Capture the byte[] argument because FastByteArrayOutputStream may reuse a larger internal buffer
        ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
        Mockito.verify(mockOut).write(captor.capture(), Mockito.eq(0), Mockito.eq(data.length));

        // Ensure that the first 'data.length' bytes of the buffer equal the data we wrote
        assertArrayEquals(data, Arrays.copyOf(captor.getValue(), data.length));

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockOut);

        // 2) Verify that an IOException from the target stream is propagated
        OutputStream mockFail = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom"))
               .when(mockFail).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        try {
            fbaos.writeTo(mockFail);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
