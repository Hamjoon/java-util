package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class IOUtilities_transfer_6_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Successful transfer -------------------------------------------------
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        ByteArrayInputStream goodIn = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];

        // should read all bytes without exception
        IOUtilities.transfer(goodIn, target);
        assertArrayEquals("The bytes read should match the source", source, target);

        // ----- Transfer with insufficient data (expect IOException) -----------------
        byte[] shortSource = "Hi".getBytes(StandardCharsets.UTF_8);
        ByteArrayInputStream shortIn = new ByteArrayInputStream(shortSource);
        byte[] tooBig = new byte[5]; // request more bytes than are available

        try {
            IOUtilities.transfer(shortIn, tooBig);
            fail("Expected an IOException (EOFException) because the stream ends before the buffer is filled");
        } catch (IOException e) {
            // The implementation uses DataInputStream.readFully, which throws EOFException
            assertThat("Exception should be an EOFException", e, Matchers.instanceOf(EOFException.class));
        }
    }
}
