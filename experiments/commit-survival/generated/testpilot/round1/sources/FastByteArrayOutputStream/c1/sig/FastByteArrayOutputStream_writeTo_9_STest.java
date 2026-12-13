package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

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
        Mockito.verify(mockOut).write(Mockito.eq(data), Mockito.eq(0), Mockito.eq(data.length));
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
