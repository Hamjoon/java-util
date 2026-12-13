package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.*;
import java.nio.file.Files;
import java.util.Arrays;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, File, TransferCallback)}.
 */
public class IOUtilities_transfer_4_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // --- Arrange ---------------------------------------------------------
        // source data
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        InputStream source = new ByteArrayInputStream(data);

        // destination temporary file
        File dest = Files.createTempFile("ioUtilTest", ".tmp").toFile();
        dest.deleteOnExit();

        // mock TransferCallback – assume it has a method boolean progress(long bytesTransferred)
        TransferCallback callback = Mockito.mock(TransferCallback.class);
        // always continue the transfer
        Mockito.when(callback.progress(Mockito.anyLong())).thenReturn(true);

        // --- Act -------------------------------------------------------------
        IOUtilities.transfer(source, dest, callback);

        // --- Assert ----------------------------------------------------------
        // 1. File content must match the source data
        byte[] written = Files.readAllBytes(dest.toPath());
        assertThat("File content should be identical to source", written, is(equalTo(data)));

        // 2. Callback should have been invoked at least once and with the final byte count
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        Mockito.verify(callback, Mockito.atLeastOnce()).progress(captor.capture());

        // The last reported value should be the total number of bytes transferred
        Long lastReported = captor.getAllValues()
                                 .get(captor.getAllValues().size() - 1);
        assertEquals("Callback should report total bytes transferred", (Long) (long) data.length, lastReported);
    }
}
