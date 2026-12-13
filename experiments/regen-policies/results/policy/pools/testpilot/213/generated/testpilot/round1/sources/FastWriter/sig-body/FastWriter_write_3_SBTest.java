package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class FastWriter_write_3_SBTest {

    @Test
    public void testWrite() throws IOException {
        // ----- Offset handling test -----
        StringWriter swOffset = new StringWriter();
        FastWriter fwOffset = new FastWriter(swOffset, 5);
        // Write a substring "2345" from "0123456789"
        fwOffset.write("0123456789", 2, 4);
        fwOffset.flush();
        assertEquals("2345", swOffset.toString());

        // ----- Comprehensive buffer‑path test -----
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw, 5); // small buffer to force all branches

        // 1. Empty write (len == 0) – should be a no‑op
        fw.write("ignored", 0, 0);

        // 2. Write that exactly fills the buffer – triggers automatic flush
        fw.write("ABCDE", 0, 5);
        assertEquals("ABCDE", sw.toString()); // flushed immediately

        // 3. Write a short string that leaves data in the buffer
        fw.write("FGH", 0, 3); // buffer now contains "FGH" (nextChar = 3)

        // 4. Write a longer string that exceeds the remaining buffer space
        //    This will exercise the medium path, the full‑buffer direct write loop,
        //    and the final fragment handling.
        fw.write("IJKLMNOPQR", 0, 10);
        // Flush any remaining characters in the internal buffer
        fw.flush();

        // Expected composition:
        // "ABCDE"            – from step 2 (already flushed)
        // "FGHIJ"            – buffer filled (FGH + IJ) and flushed
        // "KLMNO"            – written directly in a full‑buffer chunk
        // "PQR"              – final fragment left in buffer and flushed at the end
        String expected = "ABCDEFGHIJKLMNOPQR";
        assertEquals(expected, sw.toString());
    }
}
