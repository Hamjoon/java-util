package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Tests for {@link IOUtilities#transfer(File, java.io.OutputStream)}.
 */
public class IOUtilities_transfer_8_SDTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content.
        File tempFile = File.createTempFile("ioUtilitiesTransferTest", ".txt");
        tempFile.deleteOnExit();
        byte[] expected = "Test data for IOUtilities.transfer".getBytes(StandardCharsets.UTF_8);
        Files.write(tempFile.toPath(), expected);

        // Spy on a ByteArrayOutputStream so we can verify flush/close interactions.
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        ByteArrayOutputStream out = Mockito.spy(realOut);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(tempFile, out);

        // ----- Assert ---------------------------------------------------------
        // The output stream should contain exactly the file's bytes.
        assertArrayEquals("The transferred bytes must match the source file",
                expected, out.toByteArray());

        // The method must flush the stream once...
        Mockito.verify(out, Mockito.times(1)).flush();
        // ...but must not close it.
        Mockito.verify(out, Mockito.never()).close();

        // The stream must still be usable after the call (i.e., not closed).
        out.write('X'); // should not throw
        assertEquals("Stream must remain open after transfer", expected.length + 1,
                out.size());
    }
}
