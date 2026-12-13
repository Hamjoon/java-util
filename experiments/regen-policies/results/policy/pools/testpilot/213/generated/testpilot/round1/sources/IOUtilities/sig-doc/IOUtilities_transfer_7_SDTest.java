package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

public class IOUtilities_transfer_7_SDTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Arrange -------------------------------------------------------
        // Sample data to transfer
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");

        // Spy on real streams so we can verify interactions without affecting behaviour
        InputStream inSpy = Mockito.spy(new ByteArrayInputStream(data));
        OutputStream outSpy = Mockito.spy(new ByteArrayOutputStream());

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(inSpy, outSpy);

        // ----- Assert --------------------------------------------------------
        // 1. All bytes must have been copied correctly
        ByteArrayOutputStream realOut = (ByteArrayOutputStream) outSpy;
        assertArrayEquals("Output stream should contain exactly the input bytes",
                data, realOut.toByteArray());

        // 2. The method must NOT close either stream
        Mockito.verify(inSpy, Mockito.never()).close();
        Mockito.verify(outSpy, Mockito.never()).close();

        // 3. The input stream should be at EOF after transfer (read returns -1)
        assertEquals("Input stream should be exhausted after transfer", -1, inSpy.read());

        // 4. Verify that read(byte[],int,int) was invoked at least once (buffer usage)
        Mockito.verify(inSpy, Mockito.atLeastOnce()).read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        // 5. Verify that write(byte[],int,int) was invoked at least once on the output
        Mockito.verify(outSpy, Mockito.atLeastOnce()).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());
    }
}
