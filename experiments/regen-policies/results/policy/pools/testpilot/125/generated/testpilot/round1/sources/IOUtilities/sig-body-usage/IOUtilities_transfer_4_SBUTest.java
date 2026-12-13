package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, File, TransferCallback)}.
 */
public class IOUtilities_transfer_4_SBUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Known data to transfer
        byte[] sourceData = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        InputStream sourceStream = new ByteArrayInputStream(sourceData);

        // Temporary destination file
        File destFile = Files.createTempFile("ioUtilitiesTransferTest", ".tmp").toFile();
        destFile.deleteOnExit();

        // Mock TransferCallback
        TransferCallback callback = Mockito.mock(TransferCallback.class);
        // Never cancel the operation
        Mockito.when(callback.isCancelled()).thenReturn(false);
        // No-op for bytesTransferred (just to allow verification later)
        Mockito.doNothing().when(callback).bytesTransferred(Mockito.any(byte[].class), Mockito.anyInt());

        // Captors for the callback arguments
        ArgumentCaptor<byte[]> bytesCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(sourceStream, destFile, callback);

        // ----- Assert --------------------------------------------------------
        // 1. File content must match the source data
        byte[] fileContent = Files.readAllBytes(destFile.toPath());
        assertArrayEquals("File content should be identical to source data", sourceData, fileContent);

        // 2. Callback must have been invoked at least once
        Mockito.verify(callback, Mockito.atLeastOnce())
                .bytesTransferred(bytesCaptor.capture(), countCaptor.capture());

        // 3. Sum of all reported byte counts must equal the total length
        List<Integer> allCounts = countCaptor.getAllValues();
        int totalReported = allCounts.stream().mapToInt(Integer::intValue).sum();
        assertEquals("Total bytes reported via callback must equal source length",
                sourceData.length, totalReported);

        // 4. The callback's isCancelled method should have been consulted (optional)
        Mockito.verify(callback, Mockito.atLeast(0)).isCancelled();
    }
}
