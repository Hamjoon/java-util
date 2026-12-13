package com.cedarsoftware.util;

import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.Assert.*;

/**
 * Tests for {@link FastReader#getLine()}.
 */
public class FastReader_getLine_6_SBTest {

    /**
     * Helper that mimics {@code BufferedReader.readLine()} using the {@link FastReader}
     * API that is available in this project (character‑by‑character reading).
     *
     * @param r the FastReader to read from
     * @return the next line without line‑termination characters, or {@code null} if EOF is reached
     * @throws IOException if an I/O error occurs
     */
    private static String readLine(FastReader r) throws IOException {
        StringBuilder sb = new StringBuilder();
        int ch;

        while ((ch = r.read()) != -1) {
            // Handle LF
            if (ch == '\n') {
                break;
            }
            // Handle CR (and optional following LF)
            if (ch == '\r') {
                // Peek the next character – FastReader does not expose a peek method,
                // but we can safely read it; if it is not LF we simply treat it as the start
                // of the next line (the FastReader will have already counted the line break).
                r.mark(1);
                int next = r.read();
                if (next != '\n' && next != -1) {
                    r.reset(); // put the non‑LF character back for the next read
                }
                break;
            }
            sb.append((char) ch);
        }

        // If we reached EOF without reading any characters, return null
        if (ch == -1 && sb.length() == 0) {
            return null;
        }
        return sb.toString();
    }

    @Test
    public void testGetLine() throws Exception {
        // Prepare a multi‑line input source.
        String data = "first line\nsecond line\r\nthird line";
        // FastReader constructor requires: Reader, buffer size, initial line number.
        FastReader reader = new FastReader(new StringReader(data), 1024, 0);

        // Before any read the line counter should be 0.
        assertEquals("Line counter before reading any data", 0, reader.getLine());

        // Read the first line and verify the line counter increments to 1.
        String line1 = readLine(reader);
        assertEquals("first line", line1);
        assertEquals("Line counter after first read", 1, reader.getLine());

        // Read the second line and verify the line counter increments to 2.
        String line2 = readLine(reader);
        assertEquals("second line", line2);
        assertEquals("Line counter after second read", 2, reader.getLine());

        // Read the third line and verify the line counter increments to 3.
        String line3 = readLine(reader);
        assertEquals("third line", line3);
        assertEquals("Line counter after third read", 3, reader.getLine());

        // After EOF the line counter should stay unchanged.
        assertNull("readLine() should return null at EOF", readLine(reader));
        assertEquals("Line counter after EOF", 3, reader.getLine());
    }
}
