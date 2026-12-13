package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Tests the {@link FastWriter#write(char[], int, int)} method.
 */
public class FastWriter_write_2_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange – a StringWriter to capture the output of FastWriter
        StringWriter sink = new StringWriter();
        FastWriter writer = new FastWriter(sink);

        char[] source = "HelloWorld".toCharArray(); // length = 10

        // Act – write a middle slice (offset 2, length 5) => "lloWo"
        writer.write(source, 2, 5);
        writer.flush();

        // Assert – the sink contains exactly the slice
        assertEquals("lloWo", sink.toString());

        // Act – write another slice (offset 0, length 5) => "Hello"
        writer.write(source, 0, 5);
        writer.flush();

        // Assert – the two writes are concatenated in order
        assertEquals("lloWoHello", sink.toString());

        // ---- Edge‑case / error handling tests ----

        // Negative offset should cause an IndexOutOfBoundsException (as per Writer contract)
        try {
            writer.write(source, -1, 3);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException | IllegalArgumentException ignored) {
            // Expected – FastWriter may throw either of these depending on implementation
        }

        // Negative length should also cause an exception
        try {
            writer.write(source, 0, -2);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException | IllegalArgumentException ignored) {
            // Expected
        }

        // Offset + length beyond array bounds should cause an exception
        try {
            writer.write(source, 8, 5); // 8+5 = 13 > source.length (10)
            fail("Expected IndexOutOfBoundsException for offset+length exceeding array size");
        } catch (IndexOutOfBoundsException | IllegalArgumentException ignored) {
            // Expected
        }

        // Clean up
        writer.close();
    }
}
