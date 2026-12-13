package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, byte[])}.
 */
public class IOUtilities_transfer_6_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Successful transfer -------------------------------------------------
        byte[] expected = new byte[] {10, 20, 30, 40, 50};
        InputStream goodIn = new ByteArrayInputStream(expected.clone());
        byte[] actual = new byte[expected.length];

        // should complete without exception
        IOUtilities.transfer(goodIn, actual);
        assertArrayEquals("The bytes read should match the source array", expected, actual);

        // ----- Failure when not enough bytes are available -------------------------
        // Mock an InputStream that pretends to read only part of the data then signals EOF.
        InputStream badIn = Mockito.mock(InputStream.class);
        // First call reads 3 bytes, second call returns -1 (EOF)
        Mockito.when(badIn.read(Mockito.any(byte[].class), Mockito.eq(0), Mockito.eq(5)))
               .thenAnswer(invocation -> {
                   byte[] buf = invocation.getArgument(0);
                   System.arraycopy(new byte[]{1, 2, 3}, 0, buf, 0, 3);
                   return 3; // 3 bytes read
               });
        Mockito.when(badIn.read(Mockito.any(byte[].class), Mockito.eq(3), Mockito.eq(2)))
               .thenReturn(-1); // EOF before the remaining 2 bytes

        byte[] insufficient = new byte[5];
        try {
            IOUtilities.transfer(badIn, insufficient);
            fail("Expected IOException because not all bytes could be transferred");
        } catch (IOException e) {
            // Expected path – verify the message contains the expected hint.
            assertThat(e.getMessage(), Matchers.containsString("Not all bytes were transferred"));
        }
    }
}
