package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastReader_getLastSnippet_8_SBTest {

    @Test
    public void testGetLastSnippet() throws Exception {
        // Initialise FastReader with a known string.
        FastReader fr = new FastReader("Hello World");

        // Read the first five characters ("Hello").
        for (int i = 0; i < 5; i++) {
            fr.read();               // advance the internal position
        }

        // The snippet should now contain exactly the characters read so far.
        String snippet = fr.getLastSnippet();
        assertEquals("Hello", snippet);

        // Read the remaining characters (space + "World").
        for (int i = 0; i < 6; i++) {
            fr.read();
        }

        // The snippet should now reflect the whole input string.
        snippet = fr.getLastSnippet();
        assertEquals("Hello World", snippet);
    }
}
