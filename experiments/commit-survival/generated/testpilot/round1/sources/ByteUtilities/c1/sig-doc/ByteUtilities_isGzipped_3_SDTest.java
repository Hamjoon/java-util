package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;

public class ByteUtilities_isGzipped_3_SDTest {

    @Test
    public void testIsGzipped() throws Exception {
        // Plain (non‑gzipped) data
        byte[] plain = "Hello World".getBytes("UTF-8");
        assertFalse("Plain bytes should not be reported as gzipped", ByteUtilities.isGzipped(plain));

        // Gzipped data
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(plain);
        }
        byte[] gzipped = baos.toByteArray();
        assertTrue("Gzipped bytes should be reported as gzipped", ByteUtilities.isGzipped(gzipped));

        // Empty array (edge case)
        assertFalse("Empty array should not be reported as gzipped", ByteUtilities.isGzipped(new byte[0]));
    }
}
