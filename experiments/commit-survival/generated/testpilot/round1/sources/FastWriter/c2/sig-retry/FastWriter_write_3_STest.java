package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Tests for {@link FastWriter#write(String, int, int)}.
 */
public class FastWriter_write_3_STest {

    @Test
    public void testWrite() throws IOException {
        // Normal case: write a substring of the source string.
        StringWriter sink = new StringWriter();
        FastWriter writer = new FastWriter(sink);
        writer.write("HelloWorld", 5, 5); // should write "World"
        writer.flush();
        assertEquals("World", sink.toString());

        // Edge case: write with zero length – should produce no output.
        sink.getBuffer().setLength(0); // clear the buffer
        writer.write("Anything", 3, 0);
        writer.flush();
        assertEquals("", sink.toString());

        // Error case: offset + length exceeds the source string length.
        // FastWriter is expected to throw an IndexOutOfBoundsException (as per Writer contract).
        try {
            writer.write("abc", 2, 5);
            fail("Expected IndexOutOfBoundsException when offset+len exceeds string length");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Error case: negative offset or length should also result in an exception.
        try {
            writer.write("abc", -1, 2);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        try {
            writer.write("abc", 0, -2);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Null string should cause a NullPointerException.
        try {
            writer.write((String) null, 0, 1); // cast to String to avoid overload ambiguity
            fail("Expected NullPointerException when string argument is null");
        } catch (NullPointerException expected) {
            // expected exception
        }

        writer.close();
    }
}
