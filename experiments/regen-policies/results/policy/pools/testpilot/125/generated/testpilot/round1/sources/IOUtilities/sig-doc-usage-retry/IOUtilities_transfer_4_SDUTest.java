package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, File, TransferCallback)}.
 */
public class IOUtilities_transfer_4_SDUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Known data to transfer
        byte[] sourceData = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream source = new ByteArrayInputStream(sourceData);

        // Temporary destination file
        File destFile = File.createTempFile("ioUtilTransferTest", ".tmp");
        destFile.deleteOnExit();

        // Mock TransferCallback
        TransferCallback callback = Mockito.mock(TransferCallback.class);
        // Never cancel the transfer
        Mockito.when(callback.isCancelled()).thenReturn(false);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(source, destFile, callback);

        // ----- Assert --------------------------------------------------------
        // 1. Destination file exists and has the same length as source data
        assertTrue("Destination file should exist", destFile.exists());
        assertEquals("File length must match source data length",
                sourceData.length, destFile.length());

        // 2. File content matches the source data
        byte[] fileBytes = Files.readAllBytes(destFile.toPath());
        assertArrayEquals("File content must be identical to source data", sourceData, fileBytes);

        // 3. Callback was invoked and reported the correct total byte count
        ArgumentCaptor<byte[]> bytesCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(callback, Mockito.atLeastOnce())
                .bytesTransferred(bytesCaptor.capture(), countCaptor.capture());

        // Sum all counts reported by the callback
        int totalReported = 0;
        for (Integer cnt : countCaptor.getAllValues()) {
            assertThat("Each reported count must be positive", cnt, greaterThan(0));
            totalReported += cnt;
        }
        assertEquals("Callback must report the total number of transferred bytes",
                sourceData.length, totalReported);

        // 4. Ensure the callback's isCancelled method was consulted at least once
        Mockito.verify(callback, Mockito.atLeastOnce()).isCancelled();
    }
}
