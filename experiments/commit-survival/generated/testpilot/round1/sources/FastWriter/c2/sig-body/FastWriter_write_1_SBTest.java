package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.StringWriter;

public class FastWriter_write_1_SBTest {

    @Test
    public void testWrite() throws Exception {
        // -------------------------------------------------
        // 1. Simple write and flush – verify output string
        // -------------------------------------------------
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        fw.write('A');
        fw.write('B');
        fw.write('C');
        fw.flush();                     // force buffer to underlying writer
        assertEquals("ABC", sw.toString());

        // -------------------------------------------------
        // 2. Write enough characters to force an internal
        //    buffer overflow (the writer should flush
        //    automatically when the buffer is full)
        // -------------------------------------------------
        StringWriter swLarge = new StringWriter();
        FastWriter fwLarge = new FastWriter(swLarge);
        final int COUNT = 10_000;       // far larger than any reasonable internal buffer
        for (int i = 0; i < COUNT; i++) {
            fwLarge.write('x');
        }
        fwLarge.flush();                // ensure any remaining chars are written
        assertEquals(COUNT, swLarge.toString().length());
        assertTrue(swLarge.toString().chars().allMatch(ch -> ch == 'x'));

        // -------------------------------------------------
        // 3. After the writer is closed, write(int) must throw
        //    an IOException with the expected message.
        // -------------------------------------------------
        FastWriter fwClosed = new FastWriter(new StringWriter());
        fwClosed.close();               // sets internal 'out' to null
        try {
            fwClosed.write('Z');
            fail("Expected IOException because the FastWriter stream is closed.");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }
}
