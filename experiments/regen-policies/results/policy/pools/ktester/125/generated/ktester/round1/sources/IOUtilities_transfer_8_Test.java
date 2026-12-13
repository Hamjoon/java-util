package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.zip.GZIPOutputStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.io.TempDir;
// <-- added for mock() and when()
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_8_Test {

    /**
     * Temporary folder supplied by JUnit5
     */
    @TempDir
    Path tempDir;

    /**
     * Helper to create a temporary file inside the JUnit‑provided temporary directory.
     */
    private File createTempFile(String prefix, String suffix) throws IOException {
        return Files.createTempFile(tempDir, prefix, suffix).toFile();
    }

    /**
     * Verify that a plain (no content‑encoding) {@link URLConnection} is transferred correctly
     * to a file.
     */
    @Test
    void testTransferPlainInputStream() throws Exception {
        // GIVEN
        byte[] expected = "This is a plain transfer test".getBytes(StandardCharsets.UTF_8);
        InputStream input = new ByteArrayInputStream(expected);
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenReturn(input);
        // No encoding – the method should use the raw stream.
        when(conn.getContentEncoding()).thenReturn(null);
        File target = createTempFile("plain", ".tmp");
        // WHEN
        IOUtilities.transfer(conn, target, null);
        // THEN
        byte[] actual = Files.readAllBytes(target.toPath());
        assertArrayEquals(expected, actual, "File content should match the original input bytes");
    }

    /**
     * Verify that a {@code gzip} encoded {@link URLConnection} is automatically
     * decompressed by {@link IOUtilities#getInputStream(URLConnection)} before being written.
     */
    @Test
    void testTransferGzipEncodedInputStream() throws Exception {
        // GIVEN
        byte[] original = "Data that will be gzip‑compressed".getBytes(StandardCharsets.UTF_8);
        byte[] gzipped;
        // Create gzip‑compressed representation of {@code original}
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
            GZIPOutputStream gzipOut = new GZIPOutputStream(baos)) {
            gzipOut.write(original);
            gzipOut.finish();
            gzipped = baos.toByteArray();
        }
        InputStream gzipInput = new ByteArrayInputStream(gzipped);
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenReturn(gzipInput);
        when(conn.getContentEncoding()).thenReturn("gzip");
        File target = createTempFile("gzip", ".tmp");
        // WHEN
        IOUtilities.transfer(conn, target, null);
        // THEN
        byte[] actual = Files.readAllBytes(target.toPath());
        assertArrayEquals(original, actual, "Decompressed file content should equal the original data");
    }

    /**
     * Verify that a {@link IOUtilities.TransferCallback} can be supplied without causing
     * any unexpected exceptions. The concrete contract of the callback is not exercised
     * here – we only ensure that the method accepts it and still writes the correct data.
     */
//     @Test
//     void testTransferWithCallback() throws Exception {
//         // GIVEN
//         byte[] payload = "Callback test payload".getBytes(StandardCharsets.UTF_8);
//         InputStream input = new ByteArrayInputStream(payload);
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(input);
//         when(conn.getContentEncoding()).thenReturn(null);
//         File target = createTempFile("callback", ".tmp");
//         // WHEN – pass a real (non‑null) callback instance that does nothing.
//         // Using an anonymous implementation that simply ignores all calls.
//         IOUtilities.TransferCallback callback = new IOUtilities.TransferCallback() {
// 
//             @Override
//             public boolean isCancelled() {
//                 return false;
//             }
//         };
//         IOUtilities.transfer(conn, target, callback);
//         // THEN
//         byte[] actual = Files.readAllBytes(target.toPath());
//         assertArrayEquals(payload, actual, "File content must match the supplied input");
//     }
}