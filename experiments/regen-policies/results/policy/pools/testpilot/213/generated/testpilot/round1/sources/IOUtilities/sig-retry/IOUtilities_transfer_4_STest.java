package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link IOUtilities#transfer(InputStream, File, TransferCallback)}.
 */
public class IOUtilities_transfer_4_STest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Sample data to be transferred
        byte[] data = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream source = new ByteArrayInputStream(data);

        // Destination file (temporary, will be deleted on JVM exit)
        File destFile = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        destFile.deleteOnExit();

        // Mock TransferCallback – assumed to be a static nested interface of IOUtilities
        IOUtilities.TransferCallback callback = Mockito.mock(IOUtilities.TransferCallback.class);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(source, destFile, callback);

        // ----- Assert --------------------------------------------------------
        // 1. The file now contains exactly the bytes we supplied.
        byte[] written = Files.readAllBytes(destFile.toPath());
        assertArrayEquals("File content must match the source InputStream", data, written);

        // 2. The callback was invoked and reported the total number of bytes transferred.
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        // Use .longValue() to match the primitive long parameter of transferred(...)
        Mockito.verify(callback, Mockito.atLeastOnce())
               .transferred(captor.capture().longValue());

        // The last captured value should be the total bytes transferred.
        long reported = captor.getAllValues()
                             .get(captor.getAllValues().size() - 1);
        assertEquals("Callback should report the total number of bytes transferred",
                     data.length, reported);
    }
}
