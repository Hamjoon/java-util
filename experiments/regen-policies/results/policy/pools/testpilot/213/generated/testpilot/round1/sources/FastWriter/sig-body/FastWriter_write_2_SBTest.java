package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.StringWriter;

public class FastWriter_write_2_SBTest {

    @Test
    public void testWrite() throws IOException {
        // 1. Normal write that fits into the internal buffer
        StringWriter sink1 = new StringWriter();
        FastWriter fw1 = new FastWriter(sink1);
        char[] hello = "HelloWorld".toCharArray();
        fw1.write(hello, 0, hello.length);
        fw1.flush(); // ensure buffer is flushed to the underlying writer
        assertEquals("HelloWorld", sink1.toString());

        // 2. Write that exceeds the internal buffer size (forces direct write after flush)
        // FastWriter's default buffer size is 8192 (as in the original source). Use a larger array.
        StringWriter sink2 = new StringWriter();
        FastWriter fw2 = new FastWriter(sink2);
        char[] large = new char[10000];
        for (int i = 0; i < large.length; i++) {
            large[i] = 'a';
        }
        fw2.write(large, 0, large.length);
        fw2.flush();
        assertEquals(10000, sink2.toString().length());
        assertTrue(sink2.toString().chars().allMatch(ch -> ch == 'a'));

        // 3. Verify that illegal arguments throw IndexOutOfBoundsException
        StringWriter sink3 = new StringWriter();
        FastWriter fw3 = new FastWriter(sink3);
        try {
            fw3.write(hello, -1, 5);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
        try {
            fw3.write(hello, 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
        try {
            fw3.write(hello, 5, hello.length); // off+len exceeds array length
            fail("Expected IndexOutOfBoundsException for offset+length beyond array");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // 4. Verify that writing after the writer is closed throws IOException
        StringWriter sink4 = new StringWriter();
        FastWriter fw4 = new FastWriter(sink4);
        fw4.close();
        try {
            fw4.write(hello, 0, 1);
            fail("Expected IOException after writer is closed");
        } catch (IOException expected) {
            // expected
        }
    }
}
