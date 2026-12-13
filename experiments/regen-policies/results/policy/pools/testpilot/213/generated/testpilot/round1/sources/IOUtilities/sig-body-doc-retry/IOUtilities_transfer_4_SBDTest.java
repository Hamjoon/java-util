package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, File, TransferCallback)}.
 */
public class IOUtilities_transfer_4_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a deterministic byte array (1 KiB) to be transferred.
        byte[] sourceData = new byte[1024];
        for (int i = 0; i < sourceData.length; i++) {
            sourceData[i] = (byte) (i % 256);
        }
        InputStream sourceStream = new ByteArrayInputStream(sourceData);

        // Create a temporary file that will receive the data.
        Path tempPath = Files.createTempFile("ioUtilitiesTransferTest", ".bin");
        File destinationFile = tempPath.toFile();
        destinationFile.deleteOnExit();

        // Mock the TransferCallback – it always returns true (i.e., never cancels).
        // The current version of {@code TransferCallback} defines a method
        // {@code boolean progress(long bytesTransferred, long totalBytes)}.
        TransferCallback callback = Mockito.mock(TransferCallback.class);
        Mockito.when(callback.progress(Mockito.anyLong(), Mockito.anyLong()))
               .thenReturn(true);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(sourceStream, destinationFile, callback);

        // ----- Assert --------------------------------------------------------
        // Verify that the file now contains exactly the source data.
        byte[] writtenData = Files.readAllBytes(tempPath);
        assertThat("File size should match source size", writtenData.length, is(sourceData.length));
        assertArrayEquals("File contents must be identical to source", sourceData, writtenData);

        // Verify that the callback was invoked at least once.
        Mockito.verify(callback, Mockito.atLeastOnce())
               .progress(Mockito.anyLong(), Mockito.anyLong());
    }
}
