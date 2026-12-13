package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

public class IOUtilities_compressBytes_16_SDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data – repetitive content to ensure compression reduces size
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        for (int i = 0```java
package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

public class IOUtilities_compressBytes_16_SDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data – repetitive content to ensure compression reduces size
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        for (int i = 0; i < 1024; i++) {
            original.write("The quick brown fox jumps over the lazy dog. ".getBytes());
        }
        byte[] originalBytes = original.toByteArray();

        // Destination stream for compressed data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        // Invoke the method under test
        IOUtilities.compressBytes(original, compressed);

        // Verify that something was written
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull("Compressed byte array should not be null", compressedBytes);
        assertTrue("Compressed byte array should have length > 0", compressedBytes.length > 0);

        // The compressed data should be smaller than the original for repetitive input
        assertTrue("Compressed data should be smaller than original data",
                compressedBytes.length < originalBytes.length);

        // Decompress and verify the content matches the original
        ByteArrayInputStream bais = new ByteArrayInputStream(compressedBytes);
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        ByteArrayOutputStream decompressed = new ByteArrayOutputStream();

        byte[] buffer = new byte[512];
        int read;
        while ((read = gzipIn.read(buffer)) != -1) {
            decompressed.write(buffer, 0, read);
        }
        gzipIn.close();

        byte[] decompressedBytes = decompressed.toByteArray();
        assertArrayEquals("Decompressed bytes must match the original bytes", originalBytes, decompressedBytes);
    }
}
