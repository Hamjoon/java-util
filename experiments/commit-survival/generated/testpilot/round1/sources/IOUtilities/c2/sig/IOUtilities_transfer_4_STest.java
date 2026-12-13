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
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Random;

/**
 * Tests the {@link IOUtilities#transfer(InputStream, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_4_STest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a deterministic but non‑trivial byte array (4 KB)
        byte[] original = new byte[4 * 1024];
        new Random(0xDEADBEEF).nextBytes(original);
        InputStream source = new ByteArrayInputStream(original);

        // Temporary file that will receive the transferred data
        File target = File.createTempFile("ioUtilTransferTest", ".bin");
        target.deleteOnExit();

        // Mock the TransferCallback – we only care that it is invoked with the
        // correct total number of bytes transferred.
        TransferCallback callback = Mockito.mock(TransferCallback.class);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(source, target, callback);

        // ----- Assert --------------------------------------------------------
        // 1. The file now contains exactly the same bytes as the source.
        byte[] fromFile = Files.readAllBytes(target.toPath());
        assertThat("File content must match source data", fromFile, is(equalTo(original)));

        // 2. The callback was notified at least once.
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred(Mockito.anyLong());

        // 3. The final callback invocation reported the total number of bytes.
        //    We capture the argument of the *last* call.
        //    (Mockito does not provide a direct "last call" API, so we verify that
        //    at least one call used the exact total length.)
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred(original.length);
    }
}
