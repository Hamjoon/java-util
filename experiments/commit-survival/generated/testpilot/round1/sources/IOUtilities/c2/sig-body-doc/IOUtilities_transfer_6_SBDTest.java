package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;

public class IOUtilities_transfer_6_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Successful transfer -------------------------------------------------
        byte[] expected = new byte[] {1, 2, 3, 4, 5};
        InputStream goodStream = new ByteArrayInputStream(expected);
        byte[] buffer = new byte[5];

        // should copy all bytes without exception
        IOUtilities.transfer(goodStream, buffer);
        assertArrayEquals("The bytes read should match the source", expected, buffer);

        // ----- Insufficient data should raise IOException ---------------------------
        InputStream badStream = Mockito.mock(InputStream.class);

        // First read returns only 2 bytes
        Mockito.when(badStream.read(Mockito.any(byte[].class), Mockito.eq(0), Mockito.eq(5)))
               .thenAnswer(invocation -> {
                   byte[] dest = invocation.getArgument(0);
                   dest[0] = 9;
                   dest[1] = 8;
                   return 2; // two bytes read
               });

        // Subsequent read returns -1 (end of stream) indicating no more data
        Mockito.when(badStream.read(Mockito.any(byte[].class), Mockito.eq(2), Mockito.eq(3)))
               .thenReturn(-1);

        byte[] smallBuf = new byte[5];
        try {
            IOUtilities.transfer(badStream, smallBuf);
            fail("Expected IOException because not all bytes could be transferred");
        } catch (IOException e) {
            // Verify that the exception message contains the expected text
            assertThat(e.getMessage(), Matchers.containsString("Not all bytes were transferred"));
        }
    }
}
