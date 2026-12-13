package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, byte[])}.
 */
public class IOUtilities_transfer_6_STest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Normal transfer: stream longer than buffer -----
        byte[] buffer = new byte[5];
        byte[] source = new byte[]{10, 20, 30, 40, 50, 60, 70};
        InputStream longStream = new ByteArrayInputStream(source);
        IOUtilities.transfer(longStream, buffer);
        // Expect only the first 5 bytes to be copied
        assertArrayEquals(new byte[]{10, 20, 30, 40, 50}, buffer);

        // ----- Shorter stream than buffer: remaining bytes stay unchanged (default 0) -----
        byte[] shortBuffer = new byte[6];
        // pre‑fill with a sentinel value to detect unchanged positions
        for (int i = 0; i < shortBuffer.length; i++) shortBuffer[i] = (byte) 0x7F;
        byte[] shortSource = new byte[]{1, 2, 3};
        InputStream shortStream = new ByteArrayInputStream(shortSource);
        IOUtilities.transfer(shortStream, shortBuffer);
        // First three positions should be copied, the rest should retain the sentinel
        assertThat(shortBuffer[0], is((byte) 1));
        assertThat(shortBuffer[1], is((byte) 2));
        assertThat(shortBuffer[2], is((byte) 3));
        assertThat(shortBuffer[3], is((byte) 0x7F));
        assertThat(shortBuffer[4], is((byte) 0x7F));
        assertThat(shortBuffer[5], is((byte) 0x7F));

        // ----- Propagation of IOException from the InputStream -----
        InputStream badStream = Mockito.mock(InputStream.class);
        Mockito.when(badStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("simulated read failure"));
        byte[] dummy = new byte[4];
        try {
            IOUtilities.transfer(badStream, dummy);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("simulated read failure"));
        }
    }
}
