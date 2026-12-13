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
public class IOUtilities_transfer_6_STest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Part 1: normal transfer -----
        byte[] source = "hello".getBytes("UTF-8");
        InputStream goodStream = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];
        // should fill target with the same bytes as source
        IOUtilities.transfer(goodStream, target);
        assertArrayEquals("The transferred bytes must match the source", source, target);

        // ----- Part 2: exception propagation -----
        InputStream badStream = Mockito.mock(InputStream.class);
        // Simulate an IOException on the first read call
        Mockito.when(badStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("simulated read failure"));

        byte[] dummy = new byte[10];
        try {
            IOUtilities.transfer(badStream, dummy);
            fail("Expected IOException to be thrown from transfer when the InputStream fails");
        } catch (IOException e) {
            // Verify that the exception message is the one we simulated
            assertThat(e.getMessage(), Matchers.containsString("simulated read failure"));
        }
    }
}
