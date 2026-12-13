package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link FastReader#getLine()}.
 */
public class FastReader_getLine_6_SBTest {

    @Test
    public void testGetLine() throws Exception {
        // Input contains three logical lines: "a", "b", "c"
        // The second line ends with a Windows style CRLF sequence.
        String data = "a\nb\r\nc";
        // FastReader requires a Reader, a buffer size and an initial line number.
        // Use a reasonable buffer size (e.g., 1024) and start counting at line 1.
        FastReader reader = new FastReader(new StringReader(data), 1024, 1);

        // At construction the line counter should start at 1 (the first line)
        assertEquals("Initial line number should be 1", 1, reader.getLine());

        // Read first character 'a' – still on line 1
        int ch = reader.read();
        assertEquals('a', ch);
        assertEquals("After reading a non‑newline character line should stay 1", 1, reader.getLine());

        // Read the Unix newline '\n' – line should advance to 2
        ch = reader.read();
        assertEquals('\n', ch);
        assertEquals("After reading '\\n' line should be 2", 2, reader.getLine());

        // Read character 'b' – still on line 2
        ch = reader.read();
        assertEquals('b', ch);
        assertEquals("After reading a non‑newline character line should stay 2", 2, reader.getLine());

        // Read the carriage return '\r' – line should advance to 3
        ch = reader.read();
        assertEquals('\r', ch);
        assertEquals("After reading '\\r' line should be 3", 3, reader.getLine());

        // Read the line‑feed that follows the CR – line should remain 3 (CRLF counts as a single line break)
        ch = reader.read();
        assertEquals('\n', ch);
        assertEquals("After reading '\\n' that follows '\\r' line should still be 3", 3, reader.getLine());

        // Read the final character 'c' – still on line 3
        ch = reader.read();
        assertEquals('c', ch);
        assertEquals("After reading a non‑newline character line should stay 3", 3, reader.getLine());

        // End of stream – line number should stay unchanged
        ch = reader.read();
        assertEquals(-1, ch);
        assertEquals("After EOF line number should remain 3", 3, reader.getLine());
    }
}
