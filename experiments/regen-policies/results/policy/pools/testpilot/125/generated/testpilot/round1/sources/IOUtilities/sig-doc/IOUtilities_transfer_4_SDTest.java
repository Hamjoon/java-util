package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests {@link IOUtilities#transfer(InputStream, File, TransferCallback)}.
 */
public class IOUtilities_transfer_4_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare source data
        byte[] source = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(source);

        // Create a temporary destination file
        File dest = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        dest.deleteOnExit();

        // Mock the TransferCallback – it should allow the transfer to continue
        IOUtilities.TransferCallback callback = Mockito.mock(IOUtilities.TransferCallback.class);
        // Assume the callback returns true to continue the transfer
        Mockito.when(callback.progress(Mockito.anyLong(), Mockito.eq((long) source.length)))
               .thenReturn(true);

        // Perform the transfer
        IOUtilities.transfer(in, dest, callback);

        // Verify the file now contains exactly the source bytes
        byte[] result = Files.readAllBytes(dest.toPath());
        assertArrayEquals("File content must match source data", source, result);

        // Verify that the callback was invoked at least once with the correct total size
        Mockito.verify(callback, Mockito.atLeastOnce())
               .progress(Mockito.anyLong(), Mockito.eq((long) source.length));
    }
}
