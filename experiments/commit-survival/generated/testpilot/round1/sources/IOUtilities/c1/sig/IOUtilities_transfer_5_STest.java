package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)} method.
 */
public class IOUtilities_transfer_5_STest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange: known input data
        byte[] source = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(source);
        OutputStream out = new ByteArrayOutputStream();

        // Mock the TransferCallback to capture the bytes‑transferred notifications
        TransferCallback callback = Mockito.mock(TransferCallback.class);

        // Act: perform the transfer
        IOUtilities.transfer(in, out, callback);

        // Assert: the output stream now contains exactly the source bytes
        assertArrayEquals("Output stream should contain the same bytes as the input stream",
                source, out.toString().getBytes(StandardCharsets.UTF_8));

        // Verify that the callback was invoked at least once and that the sum of the reported
        // byte counts equals the total number of bytes transferred.
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred(captor.capture());

        int totalReported = captor.getAllValues().stream().mapToInt(Integer::intValue).sum();
        assertThat("Callback should report the total number of transferred bytes",
                totalReported, Matchers.equalTo(source.length));
    }
}
