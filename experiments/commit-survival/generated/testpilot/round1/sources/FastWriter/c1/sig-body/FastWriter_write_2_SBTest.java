package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FastWriter_write_2_SBTest {

    @Test
    public void testWrite() throws Exception {
        // --------------------------------------------------------------------
        // Setup a FastWriter that writes into a StringWriter so we can inspect
        // the result.  Use reflection to discover the internal buffer size.
        // --------------------------------------------------------------------
        StringWriter sink = new StringWriter();
        FastWriter fw = new FastWriter(sink);

        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        char[] internalBuf = (char[]) cbField.get(fw);
        int bufSize = internalBuf.length;               // the size of FastWriter's buffer

        // --------------------------------------------------------------------
        // 1) Simple write that fits entirely inside the buffer.
        // --------------------------------------------------------------------
        char[] hello = "hello".toCharArray();
        fw.write(hello, 0, hello.length);
        fw.flush();                                      // force buffer to be written out
        assertEquals("hello", sink.toString());

        // --------------------------------------------------------------------
        // 2) Write that is larger than the internal buffer – should bypass the
        //    buffer after flushing any pending data.
        // --------------------------------------------------------------------
        char[] large = new char[bufSize + 10];
        for (int i = 0; i < large.length; i++) {
            large[i] = 'x';
        }
        fw.write(large, 0, large.length);
        fw.flush();
        String expectedAfterLarge = "hello" + new String(large);
        assertEquals(expectedAfterLarge, sink.toString());

        // --------------------------------------------------------------------
        // 3) Write that overflows the remaining space in the buffer but is
        //    smaller than the buffer size – should cause a flush before the
        //    copy.
        // --------------------------------------------------------------------
        // Reset the writer to a clean state.
        sink.getBuffer().setLength(0);
        fw = new FastWriter(sink);
        // Fill the buffer almost completely (bufSize - 2 chars)
        char[] almostFull = new char[bufSize - 2];
        for (int i = 0; i < almostFull.length; i++) {
            almostFull[i] = 'a';
        }
        fw.write(almostFull, 0, almostFull.length);
        // Now write two more chars – this should trigger a flush of the
        // existing buffer before copying the two chars.
        char[] tail = "BC".toCharArray();
        fw.write(tail, 0, tail.length);
        fw.flush();
        StringBuilder sb = new StringBuilder();
        for (char c : almostFull) sb.append(c);
        sb.append("BC");
        assertEquals(sb.toString(), sink.toString());

        // --------------------------------------------------------------------
        // 4) Verify that writing after the writer is closed throws IOException.
        // --------------------------------------------------------------------
        fw.close();
        try {
            fw.write(hello, 0, hello.length);
            fail("Expected IOException when writing to a closed FastWriter");
        } catch (IOException expected) {
            // expected exception
        }
    }
}
