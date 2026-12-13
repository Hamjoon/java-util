package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;

public class IOUtilities_getInputStream_1_SBTest {

    @Test
    public void testGetInputStream() throws Exception {
        // Original payload
        final byte[] original = "Hello World – testing gzip & deflate".getBytes(StandardCharsets.UTF_8);

        // Helper to compress with GZIP
        byte[] gzipCompressed;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original);
            gos.finish();
            gzipCompressed = baos.toByteArray();
        }

        // Helper to compress with Deflate
        byte[] deflateCompressed;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DeflaterOutputStream dos = new DeflaterOutputStream(baos, new Deflater())) {
            dos.write(original);
            dos.finish();
            deflateCompressed = baos.toByteArray();
        }

        // Scenarios: encoding -> compressed bytes
        Object[][] scenarios = new Object[][]{
                {null, original},                     // no encoding, raw data
                {"gzip", gzipCompressed},             // gzip
                {"x-gzip", gzipCompressed},           // x-gzip (alias)
                {"deflate", deflateCompressed}        // deflate
        };

        for (Object[] scenario : scenarios) {
            String encoding = (String) scenario[0];
            byte[] payload = (byte[]) scenario[1];

            // Mock URLConnection
            URLConnection conn = Mockito.mock(URLConnection.class);
            Mockito.when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(payload));
            Mockito.when(conn.getContentEncoding()).thenReturn(encoding);

            // Call the method under test
            InputStream is = IOUtilities.getInputStream(conn);

            // Verify that the returned stream is buffered
            assertThat(is, instanceOf(BufferedInputStream.class));

            // Read all bytes from the returned stream
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            int read;
            while ((read = is.read()) != -1) {
                out.write(read);
            }
            byte[] result = out.toByteArray();

            // The result must equal the original uncompressed data
            assertArrayEquals("Failed for encoding: " + encoding, original, result);

            // Clean up
            is.close();
        }
    }
}
