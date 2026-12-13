package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;

public class FastWriter_write_1_SBTest {

    @Test
    public void testWrite() throws Exception {
        // ------------------------------------------------------------
        // 1. Set‑up a FastWriter that writes to a mocked Writer.
        // ------------------------------------------------------------
        Writer mockOut = Mockito.mock(Writer.class);
        FastWriter fw = new FastWriter(mockOut);

        // ------------------------------------------------------------
        // 2. Shrink the internal buffer to force a flush on the 3rd write.
        // ------------------------------------------------------------
        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        char[] tinyBuf = new char[2];               // buffer size = 2
        cbField.set(fw, tinyBuf);

        Field nextCharField = FastWriter.class.getDeclaredField("nextChar");
        nextCharField.setAccessible(true);
        nextCharField.setInt(fw, 0);

        // ------------------------------------------------------------
        // 3. Write three characters. The third write must trigger a flush.
        // ------------------------------------------------------------
        fw.write('a');
        fw.write('b');
        fw.write('c');   // this call should cause a flush of "ab"

        // ------------------------------------------------------------
        // 4. Verify that the underlying Writer received exactly the first two chars.
        // ------------------------------------------------------------
        Mockito.verify(mockOut, Mockito.times(1))
               .write(Mockito.eq(tinyBuf), Mockito.eq(0), Mockito.eq(2));

        // ------------------------------------------------------------
        // 5. Verify the internal state after the flush (buffer now contains only 'c').
        // ------------------------------------------------------------
        assertEquals(1, nextCharField.getInt(fw));
        char[] currentBuf = (char[]) cbField.get(fw);
        assertEquals('c', currentBuf[0]);

        // ------------------------------------------------------------
        // 6. Close the FastWriter – this should null‑out the underlying stream.
        // ------------------------------------------------------------
        fw.close();

        // ------------------------------------------------------------
        // 7. Attempt to write after close and expect an IOException.
        // ------------------------------------------------------------
        try {
            fw.write('x');
            fail("Expected IOException because the FastWriter stream is closed.");
        } catch (IOException ex) {
            assertEquals("FastWriter stream is closed.", ex.getMessage());
        }
    }
}
