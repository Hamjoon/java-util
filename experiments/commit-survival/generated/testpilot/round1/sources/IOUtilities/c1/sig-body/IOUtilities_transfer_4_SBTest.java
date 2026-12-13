package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link IOUtilities#transfer(java.io.InputStream, java.io.File, TransferCallback)} method.
 */
public class IOUtilities_transfer_4_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange – create a known byte sequence and a temporary file.
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        ByteArrayInputStream source = new ByteArrayInputStream(expected);
        File target = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        target.deleteOnExit();

        // Mock a TransferCallback to capture the transferred byte counts.
        TransferCallback callback = Mockito.mock(TransferCallback.class);

        // Act – invoke the method under test.
        IOUtilities.transfer(source, target, callback);

        // Assert – the file now contains exactly the bytes we supplied.
        byte[] actual = Files.readAllBytes(target.toPath());
        assertArrayEquals("File content should match the source data", expected, actual);

        // Verify that the callback was invoked at least once and that the final reported
        // byte count equals the total number of bytes transferred.
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred(captor.capture());

        // The last captured value should be the total length.
        Long lastReported = captor.getAllValues()
                                 .get(captor.getAllValues().size() - 1);
        assertThat("Callback should report the total number of transferred bytes",
                   lastReported, Matchers.equalTo((long) expected.length));
    }
}
