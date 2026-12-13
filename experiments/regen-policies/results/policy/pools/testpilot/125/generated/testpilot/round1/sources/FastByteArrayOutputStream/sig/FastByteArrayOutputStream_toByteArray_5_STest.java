package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class FastByteArrayOutputStream_toByteArray_5_STest {

    @Test
    public void testToByteArray() throws Exception {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Empty stream should return an empty (non‑null) array
        byte[] empty = baos.toByteArray();
        assertNotNull(empty);
        assertEquals(0, empty.length);

        // Write a known sequence of bytes
        byte[] data = "Hello, FastByteArrayOutputStream!".getBytes(StandardCharsets.UTF_8);
        baos.write(data, 0, data.length);

        // toByteArray must return a copy containing exactly the written bytes
        byte[] result = baos.toByteArray();
        assertNotNull(result);
        assertEquals(data.length, result.length);
        assertArrayEquals(data, result);

        // Modifying the returned array must not affect the stream's internal buffer
        result[0] = (byte) (result[0] ^ 0xFF);
        byte[] afterModification = baos.toByteArray();
        assertArrayEquals(
                "Stream content must remain unchanged after caller mutates the returned array",
                data,
                afterModification
        );
    }
}
