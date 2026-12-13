package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_toString_8_SBTest {

    @Test
    public void testToString() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Empty stream should produce an empty string
        assertEquals("", baos.toString());

        // Write individual bytes
        baos.write('H');
        baos.write('e');
        baos.write('l');
        baos.write('l');
        baos.write('o');

        // Write a byte array
        byte[] world = " World".getBytes();
        baos.write(world, 0, world.length);

        // Verify the combined result
        String expected = "Hello World";
        assertEquals(expected, baos.toString());

        // Append more data and ensure the previous string content is unchanged
        baos.write('!');
        // The original part should still be exactly the same
        assertEquals(expected, baos.toString().substring(0, expected.length()));
        // Full content now includes the exclamation mark
        assertEquals(expected + "!", baos.toString());
    }
}
