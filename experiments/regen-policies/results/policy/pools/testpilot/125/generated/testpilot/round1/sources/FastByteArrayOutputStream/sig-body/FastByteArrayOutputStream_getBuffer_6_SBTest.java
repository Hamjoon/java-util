package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_getBuffer_6_SBTest {

    @Test
    public void testGetBuffer() throws Exception {
        // 1. Verify that an empty stream returns an empty buffer
        FastByteArrayOutputStream emptyStream = new FastByteArrayOutputStream();
        byte[] emptyBuffer = emptyStream.getBuffer();
        assertNotNull("Buffer should never be null", emptyBuffer);
        assertEquals("Empty stream should return zero‑length buffer", 0, emptyBuffer.length);

        // 2. Write known data and verify the returned buffer matches exactly
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[] { 10, 20, 30, 40, 50 };
        stream.write(data);
        byte[] buffer = stream.getBuffer();

        // The buffer should contain a copy of the written data
        assertArrayEquals("Buffer content must match written data", data, buffer);
        assertEquals("Buffer length must equal number of written bytes", data.length, buffer.length);

        // 3. Ensure the returned buffer is a copy, not the internal array
        // Modify the returned array and verify the stream's internal state is unchanged
        buffer[0] = (byte) 99;
        byte[] bufferAfterModification = stream.getBuffer();
        assertEquals("Internal buffer should remain unchanged after external modification",
                     data[0], bufferAfterModification[0]);

        // 4. Write additional data and verify getBuffer reflects the new state, still independent of previous copies
        byte[] moreData = new byte[] { 60, 70 };
        stream.write(moreData);
        byte[] combined = new byte[data.length + moreData.length];
        System.arraycopy(data, 0, combined, 0, data.length);
        System.arraycopy(moreData, 0, combined, data.length, moreData.length);

        byte[] newBuffer = stream.getBuffer();
        assertArrayEquals("Buffer must reflect all data written so far", combined, newBuffer);
        // Ensure the earlier buffer copy is still unchanged
        assertEquals("Earlier buffer copy must stay unchanged", (byte) 99, buffer[0]);
    }
}
