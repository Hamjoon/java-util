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
        byte[] payload = "testData".getBytes("UTF-8");
        fbaos.write(payload);

        // 1) Verify that writeTo correctly forwards the bytes to the target OutputStream
        OutputStream goodOut = Mockito.mock(OutputStream.class);
        fbaos.writeTo(goodOut);
        Mockito.verify(goodOut).write(Mockito.eq(payload), Mockito.eq(0), Mockito.eq(payload.length));
        Mockito.verifyNoMoreInteractions(goodOut);

        // 2) Verify that an IOException thrown by the target OutputStream propagates out of writeTo
        OutputStream badOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(badOut).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        try {
            fbaos.writeTo(badOut);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
