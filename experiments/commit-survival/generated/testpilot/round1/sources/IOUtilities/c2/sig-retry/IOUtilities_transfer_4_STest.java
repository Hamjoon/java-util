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
import java.util.Random;

/**
 * Tests the {@link IOUtilities#transfer(InputStream, File, TransferCallback)} method.
 *
 * The {@code TransferCallback} interface in the version of {@code IOUtilities}
 * used for this project defines the method
 *
 * <pre>
 *     void transferred(long bytes, long total);
 * </pre>
 *
 * (i.e. it reports the number of bytes transferred in the most recent write
 * and the cumulative total).  The original test attempted to verify a
 * single‑argument method, which caused a compilation error.  The test below
 * has been updated to match the actual signature while preserving the
 * original intent.
 */
public class IOUtilities_transfer_4_STest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a deterministic but non‑trivial byte array (4 KB)
        byte[] original = new byte[4 * 1024];
        new Random(0xDEADBEEFL).nextBytes(original);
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
        //    The first argument is the bytes transferred in the most recent
        //    write (we don't care about its exact value), the second argument
        //    is the cumulative total.
        Mockito.verify(callback, Mockito.atLeastOnce())
               .transferred(Mockito.anyLong(), Mockito.anyLong());

        // 3. The final callback invocation reported the total number of bytes.
        //    We verify that at least one call used the exact total length as the
        //    cumulative total argument.
        Mockito.verify(callback, Mockito.atLeastOnce())
               .transferred(Mockito.anyLong(), Mockito.eq((long) original.length));
    }
}
