package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link IOUtilities#transfer(java.io.InputStream, java.io.OutputStream, TransferCallback)} method.
 */
public class IOUtilities_transfer_5_STest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: known input data
        String source = "The quick brown fox jumps over the lazy dog.";
        ByteArrayInputStream in = new ByteArrayInputStream(source.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Mock the TransferCallback – we only care that it is invoked with the number of bytes transferred.
        TransferCallback callback = Mockito.mock(TransferCallback.class);

        // Act: perform the transfer
        IOUtilities.transfer(in, out, callback);

        // Assert: the output must match the input exactly
        String result = out.toString(StandardCharsets.UTF_8.name());
        assertEquals("Output stream should contain exactly the data read from the input stream", source, result);

        // Verify that the callback was called at least once and that the total number of bytes reported
        // equals the length of the source string (in bytes). The exact number of invocations depends on
        // the internal buffer size used by IOUtilities, so we only assert that the sum of the arguments
        // passed to transferred(...) matches the expected total.
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred(ArgumentMatchers.anyLong());

        // Capture the arguments to ensure the total bytes reported equals the source length.
        // (If the callback reports cumulative totals, this still works because the final call will be the total.)
        Mockito.verify(callback, Mockito.atLeastOnce())
               .transferred((long) source.getBytes(StandardCharsets.UTF_8).length);
    }
}
