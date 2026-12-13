package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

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

        // Capture the arguments passed to OutputStream.write(byte[], int, int)
        ArgumentCaptor<byte[]> dataCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> offCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> lenCaptor = ArgumentCaptor.forClass(Integer.class);

        Mockito.verify(goodOut).write(dataCaptor.capture(), offCaptor.capture(), lenCaptor.capture());
        Mockito.verifyNoMoreInteractions(goodOut);

        // Verify offset and length are as expected
        assertEquals(Integer.valueOf(0), offCaptor.getValue());
        assertEquals(Integer.valueOf(payload.length), lenCaptor.getValue());

        // Verify that the written bytes start with the payload (the buffer may be larger,
        // but only the first 'len' bytes should match)
        byte[] written = dataCaptor.getValue();
        assertNotNull(written);
        assertTrue("Written buffer must be at least as long as payload", written.length >= payload.length);
        for (int i = 0; i < payload.length; i++) {
            assertEquals("Byte at position " + i + " differs", payload[i], written[i]);
        }

        // 2) Verify that an IOException thrown by the target OutputStream propagates out of writeTo
        OutputStream badOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom"))
               .when(badOut).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        try {
            fbaos.writeTo(badOut);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
