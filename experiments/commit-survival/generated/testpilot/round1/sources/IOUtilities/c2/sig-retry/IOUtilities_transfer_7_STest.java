package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream)}.
 */
public class IOUtilities_transfer_7_STest {

    /**
     * InputStream that always throws an {@link IOException} when any read method is invoked.
     */
    private static final class BadInputStream extends InputStream {
        private final IOException exception;

        BadInputStream(IOException exception) {
            this.exception = exception;
        }

        @Override
        public int read() throws IOException {
            throw exception;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            throw exception;
        }
    }

    /**
     * OutputStream that always throws an {@link IOException} when any write method is invoked.
     */
    private static final class BadOutputStream extends OutputStream {
        private final IOException exception;

        BadOutputStream(IOException exception) {
            this.exception = exception;
        }

        @Override
        public void write(int b) throws IOException {
            throw exception;
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            throw exception;
        }
    }

    @Test
    public void testTransfer() throws Exception {
        // ------------------------------------------------------------
        // 1) Normal transfer – all bytes are copied unchanged.
        // ------------------------------------------------------------
        byte[] source = new byte[256];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) i;
        }

        InputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // method under test
        IOUtilities.transfer(in, out);

        // verify that the output matches the input exactly
        assertArrayEquals("The transferred bytes must be identical to the source bytes",
                source, out.toByteArray());

        // ------------------------------------------------------------
        // 2) Propagation of IOException from the InputStream.
        // ------------------------------------------------------------
        InputStream badIn = new BadInputStream(new IOException("simulated read failure"));
        OutputStream dummyOut = new ByteArrayOutputStream();

        try {
            IOUtilities.transfer(badIn, dummyOut);
            fail("Expected IOException to be thrown from transfer when the InputStream fails");
        } catch (IOException e) {
            assertThat(e.getMessage(), Matchers.containsString("simulated read failure"));
        }

        // ------------------------------------------------------------
        // 3) Propagation of IOException from the OutputStream.
        // ------------------------------------------------------------
        InputStream goodIn = new ByteArrayInputStream(new byte[]{1, 2, 3});
        OutputStream badOut = new BadOutputStream(new IOException("simulated write failure"));

        try {
            IOUtilities.transfer(goodIn, badOut);
            fail("Expected IOException to be thrown from transfer when the OutputStream fails");
        } catch (IOException e) {
            assertThat(e.getMessage(), Matchers.containsString("simulated write failure"));
        }
    }
}
