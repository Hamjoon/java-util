package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

/**
 * Tests for {@link FastReader#read()}.
 */
public class FastReader_read_3_STest {

    @Test
    public void testRead() throws IOException {
        // ----- Normal reading scenario -----
        // FastReader now requires a Reader plus two int parameters (buffer size and a
        // secondary configuration value). The exact values are not important for the
        // semantics of this test, so we use reasonable defaults.
        FastReader fr = new FastReader(new StringReader("ABC"), 1024, 0);
        // read first character
        int c1 = fr.read();
        assertThat(c1, Matchers.equalTo((int) 'A'));
        // read second character
        int c2 = fr.read();
        assertThat(c2, Matchers.equalTo((int) 'B'));
        // read third character
        int c3 = fr.read();
        assertThat(c3, Matchers.equalTo((int) 'C'));
        // end‑of‑stream should return -1
        int eof = fr.read();
        assertThat(eof, Matchers.equalTo(-1));

        // ----- Exceptional scenario (underlying Reader throws IOException) -----
        Reader badReader = Mockito.mock(Reader.class);
        Mockito.when(badReader.read()).thenThrow(new IOException("forced"));
        FastReader frBad = new FastReader(badReader, 1024, 0);
        try {
            frBad.read();
            fail("Expected IOException to be thrown");
        } catch (IOException ex) {
            assertThat(ex.getMessage(), Matchers.containsString("forced"));
        }
    }
}
