package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

/**
 * Tests {@link IOUtilities#transfer(InputStream, File, TransferCallback)}.
 */
public class IOUtilities_transfer_4_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a deterministic byte array larger than the internal buffer size
        // (IOUtilities uses an 8 KB buffer, so 20 KB guarantees multiple callbacks)
        byte[] sourceData = new byte[20_000];
        for (int i = 0; i < sourceData.length; i++) {
            sourceData[i] = (byte) (i & 0xFF);
        }
        InputStream source = new ByteArrayInputStream(sourceData);

        // temporary destination file
        File dest = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        dest.deleteOnExit();

        // mock TransferCallback – always return true to let the transfer continue
        IOUtilities.TransferCallback callback = Mockito.mock(IOUtilities.TransferCallback.class);
        // The TransferCallback interface uses int parameters for progress.
        Mockito.when(callback.progress(Mockito.anyInt(), Mockito.anyInt())).thenReturn(true);

        // ----- act -----------------------------------------------------------
        IOUtilities.transfer(source, dest, callback);

        // ----- assert --------------------------------------------------------
        // 1. the file must contain exactly the same bytes as the source
        byte[] fileContent = new byte[sourceData.length];
        try (FileInputStream fis = new FileInputStream(dest)) {
            int read, offset = 0;
            while ((read = fis.read(fileContent, offset, fileContent.length - offset)) != -1 && offset < fileContent.length) {
                offset += read;
            }
            assertEquals("File size should match source size", sourceData.length, offset);
        }
        assertArrayEquals("File content must be identical to source data", sourceData, fileContent);

        // 2. the callback's progress method must have been invoked at least once
        Mockito.verify(callback, Mockito.atLeastOnce())
               .progress(Mockito.anyInt(), Mockito.anyInt());
    }
}
