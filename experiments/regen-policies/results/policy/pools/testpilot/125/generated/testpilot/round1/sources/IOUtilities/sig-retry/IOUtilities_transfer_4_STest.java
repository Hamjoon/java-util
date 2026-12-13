package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#transfer(java.io.InputStream, java.io.File, TransferCallback)}.
 */
public class IOUtilities_transfer_4_STest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange – create a known byte sequence and a temporary destination file.
        byte[] expected = "Hello, Cedar!".getBytes(StandardCharsets.UTF_8);
        ByteArrayInputStream source = new ByteArrayInputStream(expected);
        File dest = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        dest.deleteOnExit();

        // Mock a TransferCallback to verify that it receives the correct byte count.
        TransferCallback callback = Mockito.mock(TransferCallback.class);

        // Act – invoke the method under test.
        IOUtilities.transfer(source, dest, callback);

        // Assert – the file now contains exactly the bytes we supplied.
        byte[] actual = Files.readAllBytes(dest.toPath());
        assertArrayEquals("File content should match the source bytes", expected, actual);

        // Verify that the callback was notified once with the total number of transferred bytes.
        // The TransferCallback method expects a long, so cast the int length to long.
        Mockito.verify(callback, Mockito.times(1)).transferred((long) expected.length);
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(callback);
    }
}
