package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.util.Arrays;

/**
 * Tests for {@link FastWriter#write(char[], int, int)}.
 */
public class FastWriter_write_2_SBTest {

    @Test
    public void testWrite() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal buffered write and flush
        // -----------------------------------------------------------------
        StringWriter sink = new StringWriter();
        FastWriter writer = new FastWriter(sink);

        char[] hello = "Hello".toCharArray();
        writer.write(hello, 0, hello.length);   // normal write
        writer.write(hello, 0, 0);                // zero‑length write – should be a no‑op
        writer.flush();                           // force buffer to be emitted

        assertEquals("Hello", sink.toString());

        // -----------------------------------------------------------------
        // 2. Verify that illegal arguments throw IndexOutOfBoundsException
        // -----------------------------------------------------------------
        try {
            writer.write(hello, -1, 2);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            writer.write(hello, 0, hello.length + 1);
            fail("Expected IndexOutOfBoundsException for length past array end");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // -----------------------------------------------------------------
        // 3. Write a large char array that exceeds the internal buffer size.
        //    According to FastWriter's implementation this should cause the
        //    buffer to be flushed and the data written directly.
        // -----------------------------------------------------------------
        char[] large = new char[5000];
        Arrays.fill(large, 'A');

        writer.write(large, 0, large.length);
        writer.flush();

        String expected = "Hello" + new String(large);
        assertEquals(expected, sink.toString());
    }
}
