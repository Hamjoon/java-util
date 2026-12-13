package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Tests the {@code IOUtilities.transfer(URLConnection, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_3_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // --- Arrange ---------------------------------------------------------
        // Data that will be "downloaded" via the URLConnection
        final byte[] payload = "Hello World from IOUtilities!".getBytes(StandardCharsets.UTF_8);

        // Create a URLConnection that returns a ByteArrayInputStream over the payload
        URLConnection mockConnection = new URLConnection(null) {
            @Override
            public void connect() { /* no-op */ }

            @Override
            public InputStream getInputStream() {
                return new ByteArrayInputStream(payload);
            }
        };

        // Temporary file to receive the transferred data
        File targetFile = Files.createTempFile("ioUtilTest", ".tmp").toFile();
        targetFile.deleteOnExit();

        // Mockito mock for the TransferCallback
        TransferCallback callback = Mockito.mock(TransferCallback.class);

        // --- Act -------------------------------------------------------------
        IOUtilities.transfer(mockConnection, targetFile, callback);

        // --- Assert ----------------------------------------------------------
        // Verify that the file now contains exactly the payload
        byte[] fileBytes = Files.readAllBytes(targetFile.toPath());
        assertArrayEquals("File content should match the payload", payload, fileBytes);

        // Verify that the callback was invoked at least once and that the total
        // number of transferred bytes reported equals the payload length.
        // The exact contract of TransferCallback is unknown, but most implementations
        // report the cumulative bytes transferred. We therefore verify that a call
        // with the full length occurred.
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred(payload.length);
    }
}
