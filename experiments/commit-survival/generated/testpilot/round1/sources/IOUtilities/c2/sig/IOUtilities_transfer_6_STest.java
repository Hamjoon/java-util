package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_transfer_6_STest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange: known data and a matching destination buffer
        byte[] source = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(source);
        byte[] dest = new byte[source.length];

        // Act: transfer the bytes from the InputStream into the destination array
        IOUtilities.transfer(in, dest);

        // Assert: the destination array now contains exactly the same bytes as the source
        assertArrayEquals("The transferred bytes should match the original source bytes", source, dest);
    }
}
