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
 * Tests for {@link IOUtilities#transfer(java.io.InputStream, java.io.File, TransferCallback)}.
 */
public class IOUtilities_transfer_4_SBDUTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare test data
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        ByteArrayInputStream source = new ByteArrayInputStream(data);

        // Create a temporary file that will be the destination
        File dest = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        dest.deleteOnExit();

        // Mock a TransferCallback – we simply return false to indicate “do not cancel”
        TransferCallback callback = Mockito.mock(TransferCallback.class);
        // The real signature of progress may vary; we accept any two long arguments and return false.
        Mockito.when(callback.progress(Mockito.anyLong(), Mockito.anyLong())).thenReturn(false);

        // Perform the transfer
        IOUtilities.transfer(source, dest, callback);

        // Verify that the file now contains exactly the original bytes
        byte[] written = Files.readAllBytes(dest.toPath());
        assertArrayEquals("File content must match the source InputStream", data, written);

        // Verify that the callback was invoked at least once during the transfer
        Mockito.verify(callback, Mockito.atLeastOnce())
               .progress(Mockito.anyLong(), Mockito.anyLong());
    }
}
