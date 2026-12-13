package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

public class FastByteArrayOutputStream_writeTo_9_SBTest {

    @Test
    public void testWriteTo() throws IOException {
        // Arrange: create a FastByteArrayOutputStream and write known data into it
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        fastOut.write(data);
        // Also write a few more bytes to ensure internal buffer handling works
        fastOut.write(new byte[] {0, 1, 2, 3, 4});

        // Act: write the contents to a regular ByteArrayOutputStream
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        fastOut.writeTo(target);

        // Assert: the target contains exactly the bytes that were written to fastOut
        byte[] expected = new byte[data.length + 5];
        System.arraycopy(data, 0, expected, 0, data.length);
        System.arraycopy(new byte[] {0, 1, 2, 3, 4}, 0, expected, data.length, 5);
        assertArrayEquals("The bytes written to the target stream must match the source data",
                expected, target.toByteArray());

        // Additionally, ensure that the FastByteArrayOutputStream's internal state has not been altered
        // (its size should still reflect all written bytes)
        assertEquals("FastByteArrayOutputStream size should remain unchanged after writeTo",
                expected.length, fastOut.size());

        // Verify that calling writeTo on an empty FastByteArrayOutputStream writes nothing
        FastByteArrayOutputStream emptyFastOut = new FastByteArrayOutputStream();
        ByteArrayOutputStream emptyTarget = new ByteArrayOutputStream();
        emptyFastOut.writeTo(emptyTarget);
        assertEquals("Writing an empty FastByteArrayOutputStream should produce no output",
                0, emptyTarget.size());
    }
}
