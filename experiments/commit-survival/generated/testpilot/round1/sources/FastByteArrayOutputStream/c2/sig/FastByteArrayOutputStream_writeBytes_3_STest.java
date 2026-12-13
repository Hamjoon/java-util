package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class FastByteArrayOutputStream_writeBytes_3_STest {

    @Test
    public void testWriteBytes() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // First write
        byte[] first = new byte[] { 10, 20, 30, 40, 50 };
        baos.writeBytes(first);
        assertEquals("Size after first write", first.length, baos.size());
        assertArrayEquals("Content after first write", first, baos.toByteArray());

        // Second write (append)
        byte[] second = new byte[] { 60, 70 };
        baos.writeBytes(second);
        assertEquals("Size after second write", first.length + second.length, baos.size());

        byte[] expected = new byte[first.length + second.length];
        System.arraycopy(first, 0, expected, 0, first.length);
        System.arraycopy(second, 0, expected, first.length, second.length);
        assertArrayEquals("Content after second write (appended)", expected, baos.toByteArray());
    }
}
