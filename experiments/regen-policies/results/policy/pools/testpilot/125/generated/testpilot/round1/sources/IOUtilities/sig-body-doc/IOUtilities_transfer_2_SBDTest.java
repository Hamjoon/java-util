package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.net.URLConnection;
import java.nio.file.Files;
import java.util.UUID;

/**
 * Tests for {@link IOUtilities#transfer(File, URLConnection, TransferCallback)}.
 */
public class IOUtilities_transfer_2_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with deterministic content.
        File sourceFile = File.createTempFile("ioUtilTest", ".tmp");
        sourceFile.deleteOnExit();
        byte[] expected = ("Test payload " + UUID.randomUUID()).getBytes("UTF-8");
        Files.write(sourceFile.toPath(), expected);

        // Mock a URLConnection that supplies a ByteArrayOutputStream as its output.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getOutputStream()).thenReturn(baos);

        // No callback (null) – we are only interested in the data transfer itself.
        IOUtilities.TransferCallback callback = null;

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(sourceFile, mockConn, callback);

        // ----- Assert --------------------------------------------------------
        // The bytes written to the mocked connection must match the source file.
        byte[] actual = baos.toByteArray();
        assertArrayEquals("The transferred bytes must be identical to the source file bytes",
                expected, actual);
    }
}
