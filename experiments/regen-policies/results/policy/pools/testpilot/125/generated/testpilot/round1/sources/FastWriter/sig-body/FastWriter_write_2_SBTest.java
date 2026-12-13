package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.StringWriter;
import java.lang.reflect.Field;

public class FastWriter_write_2_SBTest {

    @Test
    public void testWrite() throws Exception {
        // ---------- Helper to create char arrays ----------
        java.util.function.IntFunction<char[]> repeat = (len) -> {
            char[] arr = new char[len];
            java.util.Arrays.fill(arr, 'x');
            return arr;
        };

        // ---------- 1. Normal write that fits into the internal buffer ----------
        StringWriter sw1 = new StringWriter();
        FastWriter fw1 = new FastWriter(sw1);               // default buffer size
        char[] hello = "hello".toCharArray();
        fw1.write(hello, 0, hello.length);                // should be buffered
        fw1.flush();                                       // force buffer to underlying writer
        assertEquals("hello", sw1.toString());

        // ---------- 2. Write whose length >= internal buffer size ----------
        // Use reflection to discover the buffer size
        FastWriter probe = new FastWriter(new StringWriter());
        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        char[] internalBuf = (char[]) cbField.get(probe);
        int bufSize = internalBuf.length;

        // Create a char array larger than the buffer
        char[] large = repeat.apply(bufSize + 5);
        StringWriter sw2 = new StringWriter();
        FastWriter fw2 = new FastWriter(sw2);
        fw2.write(large, 0, large.length);                // should bypass the buffer
        fw2.flush();
        assertEquals(new String(large), sw2.toString());

        // ---------- 3. Write that overflows the remaining space in the buffer ----------
        // First fill part of the buffer, then write a chunk that does not fit in the remaining space
        StringWriter sw3 = new StringWriter();
        FastWriter fw3 = new FastWriter(sw3);
        int firstLen = bufSize / 2;
        int secondLen = bufSize - firstLen + 1; // forces overflow
        char[] first = repeat.apply(firstLen);
        char[] second = repeat.apply(secondLen);
        fw3.write(first, 0, firstLen);                    // fills half the buffer
        fw3.write(second, 0, secondLen);                  // should flush then copy
        fw3.flush();
        assertEquals(new String(first) + new String(second), sw3.toString());

        // ---------- 4. IndexOutOfBoundsException for illegal arguments ----------
        StringWriter sw4 = new StringWriter();
        FastWriter fw4 = new FastWriter(sw4);
        char[] data = "data".toCharArray();
        try {
            fw4.write(data, -1, 2);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) { }
        try {
            fw4.write(data, 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) { }
        try {
            fw4.write(data, 3, 2); // off+len exceeds array length
            fail("Expected IndexOutOfBoundsException for offset+length beyond array");
        } catch (IndexOutOfBoundsException ignored) { }

        // ---------- 5. IOException when the FastWriter is closed ----------
        StringWriter sw5 = new StringWriter();
        FastWriter fw5 = new FastWriter(sw5);
        fw5.close();
        try {
            fw5.write(data, 0, data.length);
            fail("Expected IOException after writer is closed");
        } catch (IOException ignored) { }
    }
}
