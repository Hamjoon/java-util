package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, File, TransferCallback)}.
 */
public class IOUtilities_transfer_3_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Sample data to be transferred
        final byte[] payload = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Mock a URLConnection that returns the payload via its InputStream
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        InputStream payloadStream = new ByteArrayInputStream(payload);
        Mockito.when(mockConn.getInputStream()).thenReturn(payloadStream);
        // No compression – return null for content‑encoding
        Mockito.when(mockConn.getContentEncoding()).thenReturn(null);

        // Mock a TransferCallback that never cancels the operation
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);
        Mockito.when(mockCallback.isCancelled()).thenReturn(false);

        // Temporary file that will receive the transferred data
        File targetFile = File.createTempFile("ioUtilTransferTest", ".tmp");
        targetFile.deleteOnExit();

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, targetFile, mockCallback);

        // ----- Assert --------------------------------------------------------
        // Verify the file now contains exactly the payload
        byte[] fileBytes = Files.readAllBytes(targetFile.toPath());
        assertArrayEquals("File content must match the source payload", payload, fileBytes);

        // Capture all progress callbacks – they should sum to the total length
        ArgumentCaptor<Long> progressCaptor = ArgumentCaptor.forClass(Long.class);
        Mockito.verify(mockCallback, Mockito.atLeastOnce()).progress(progressCaptor.capture());

        // The last reported progress value should equal the total number of bytes transferred
        List<Long> allProgressValues = progressCaptor.getAllValues();
        long lastReported = allProgressValues.get(allProgressValues.size() - 1);
        assertThat("Callback must report total bytes transferred", lastReported, Matchers.equalTo((long) payload.length));

        // Ensure the callback was never asked to cancel
        Mockito.verify(mockCallback, Mockito.never()).cancel(); // if a cancel method exists; safe no‑op
    }
}
