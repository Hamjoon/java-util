package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;

/**
 * Tests the {@code IOUtilities.transfer(InputStream, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_4_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange – create a known byte array and a temporary file.
        byte[] sourceData = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        File targetFile = File.createTempFile("ioUtilTest", ".tmp");
        targetFile.deleteOnExit();

        // Mock a TransferCallback – we only need to verify that it is invoked.
        TransferCallback callback = Mockito.mock(TransferCallback.class);

        // Act – perform the transfer.
        try (ByteArrayInputStream in = new ByteArrayInputStream(sourceData)) {
            IOUtilities.transfer(in, targetFile, callback);
        }

        // Assert – the file now contains exactly the source data.
        byte[] writtenData = Files.readAllBytes(targetFile.toPath());
        assertArrayEquals("File content must match the source InputStream", sourceData, writtenData);

        // Verify that the callback was called at least once with the total number of bytes transferred.
        // The exact number of invocations is implementation‑dependent, so we only check that
        // a call with the correct total size occurred.
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred(sourceData.length);
    }
}
