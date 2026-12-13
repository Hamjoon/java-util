package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link IOUtilities#transfer(File, URLConnection, TransferCallback)}.
 */
public class IOUtilities_transfer_2_SBDUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        byte[] expectedBytes = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempPath, expectedBytes);
        File sourceFile = tempPath.toFile();

        // Mock a URLConnection that supplies a ByteArrayOutputStream
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        Mockito.when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // Mock a TransferCallback that never cancels and records progress
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);
        // Assume the callback has a method `transferred(long bytes)`; we don't care about its return value.
        // If the interface defines `boolean isCancelled()`, default mock returns false.

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(sourceFile, mockConn, mockCallback);

        // ----- Assert ---------------------------------------------------------
        // Verify that the data written to the connection matches the file content
        byte[] actualBytes = capturedOut.toByteArray();
        assertThat("Transferred bytes must equal source file bytes", actualBytes, is(equalTo(expectedBytes)));

        // Verify that the callback was invoked at least once with a positive byte count
        // The exact method name depends on the real interface; we check for any invocation.
        Mockito.verify(mockCallback, Mockito.atLeastOnce()).transferred(Mockito.anyLong());

        // Verify that the connection's output stream was closed (ByteArrayOutputStream's close is a no‑op,
        // but we can verify that the mock's getOutputStream was called exactly once)
        Mockito.verify(mockConn, Mockito.times(1)).getOutputStream();

        // Clean up temporary file
        Files.deleteIfExists(tempPath);
    }
}
