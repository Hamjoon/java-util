package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.IOException;
import java.io.StringWriter;

public class FastWriter_write_3_SBTest {

    @Test
    public void testWrite() throws Exception {
        // 1. Write a substring and verify the output.
        StringWriter sw = new StringWriter();
        FastWriter fw = new FastWriter(sw);
        String src = "HelloWorld";
        fw.write(src, 2, 5);               // expects "lloWo"
        fw.flush();
        assertEquals("lloWo", sw.toString());

        // 2. Write a large string that exceeds the internal buffer size to force a flush.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        String large = sb.toString();
        fw.write(large, 0, large.length());
        fw.flush();
        assertEquals("lloWo" + large, sw.toString());

        // 3. After closing the FastWriter, any further write should throw IOException.
        fw.close();
        try {
            fw.write("test", 0, 4);
            fail("Expected IOException when writing to a closed FastWriter");
        } catch (IOException e) {
            assertThat(e.getMessage(), Matchers.containsString("FastWriter stream is closed"));
        }
    }
}
