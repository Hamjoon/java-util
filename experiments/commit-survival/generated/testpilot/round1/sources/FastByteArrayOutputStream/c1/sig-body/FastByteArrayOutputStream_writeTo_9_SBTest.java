package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class FastByteArrayOutputStream_writeTo_9_SBTest {

    @Test
    public void testWriteTo() throws IOException {
        // Arrange: create a FastByteArrayOutputStream and write known data
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        fastOut.write(data);
        // Also write a single byte to ensure mixed write methods work
        fastOut.write((byte) '!');
        
        // Act: write the contents to a regular ByteArrayOutputStream
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        fastOut.writeTo(target);
        
        // Assert: the target contains exactly the bytes that were written to fastOut
        byte[] expected = new byte[data.length + 1];
        System.arraycopy(data, 0, expected, 0, data.length);
        expected[expected.length - 1] = (byte) '!';
        assertArrayEquals("The bytes written by writeTo should match the source data",
                expected, target.toByteArray());
    }
}
