package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Tests {@link IOUtilities#transfer(InputStream, File, TransferCallback)}.
 */
public class IOUtilities_transfer_4_SUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Sample data to be transferred
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream source = new ByteArrayInputStream(data);

        // Mock TransferCallback to verify interaction
        TransferCallback callback = Mockito.mock(TransferCallback.class);

        // Temporary file that will receive the data
        File target = File.createTempFile("io_util_test", ".tmp");
        target.deleteOnExit();

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(source, target, callback);

        // ----- Assert --------------------------------------------------------
        // Verify that the file was created and contains the exact data
        assertTrue("Target file should exist after transfer", target.exists());
        byte[] written = Files.readAllBytes(target.toPath());
        assertArrayEquals("File content must match the source data", data, written);

        // Verify that the callback was notified correctly
        // At least one call reporting the total number of bytes transferred
        Mockito.verify(callback, Mockito.atLeastOnce())
               .transferred(Mockito.eq((long) data.length));

        // Exactly one completion notification
        Mockito.verify(callback, Mockito.times(1)).completed();

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(callback);
    }
}
