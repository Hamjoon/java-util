package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * Tests for {@link IOUtilities#inputStreamToBytes(java.io.InputStream)}.
 */
public class IOUtilities_inputStreamToBytes_14_STest {

    @Test
    public void testInputStreamToBytes() throws Exception {
        // 1. Simple non‑empty stream
        byte[] hello = "Hello, World!".getBytes(StandardCharsets.UTF_8);
        InputStream helloStream = new ByteArrayInputStream(hello);
        byte[] helloResult = IOUtilities.inputStreamToBytes(helloStream);
        assertArrayEquals("The bytes read from a simple stream must match the source", hello, helloResult);

        // 2. Empty stream
        InputStream emptyStream = new ByteArrayInputStream(new byte[0]);
        byte[] emptyResult = IOUtilities.inputStreamToBytes(emptyStream);
        assertEquals("Empty stream should produce a zero‑length array", 0, emptyResult.length);

        // 3. Large random data (greater than typical internal buffer sizes)
        int largeSize = 25_000; // larger than 8 KB default buffer used by many implementations
        byte[] largeData = new byte[largeSize];
        new Random(0xDEADBEEF).nextBytes(largeData);
        InputStream largeStream = new ByteArrayInputStream(largeData);
        byte[] largeResult = IOUtilities.inputStreamToBytes(largeStream);
        assertEquals("Large stream should return an array of the same length", largeSize, largeResult.length);
        assertArrayEquals("All bytes from a large stream must be preserved", largeData, largeResult);
    }
}
