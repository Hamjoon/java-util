package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Writer;
import java.util.Objects;

class FastWriter_write_3_Test extends Writer {

    // small size to trigger edge cases
    private static final int BUFFER_SIZE = 4;

    //     @Mock
    private Writer // mocked underlying Writer
    mockWriter;

    // instance under test
    private FastWriter fastWriter;

    /**
     * internal character buffer
     */
    private char[] cb;

    /**
     * next free position in {@code cb}
     */
    private int nextChar;

    /**
     * underlying writer – may become {@code null} after {@link #close()}
     */
    private Writer out;

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a FastWriter that uses the mocked Writer and a small buffer.
        fastWriter = new FastWriter(mockWriter, BUFFER_SIZE);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Ensure the FastWriter is closed after each test to avoid side‑effects.
        try {
            fastWriter.close();
        } catch (IOException ignored) {
        }
    }

    private static void checkBounds(char[] cbuf, int off, int len) {
        Objects.requireNonNull(cbuf, "cbuf is null");
        if (off < 0 || len < 0 || off > cbuf.length || len > cbuf.length - off) {
            throw new IndexOutOfBoundsException();
        }
        // overflow check (off + len may overflow int)
        if (off + len < 0) {
            throw new IndexOutOfBoundsException();
        }
    }

    private void ensureOpen() throws IOException {
        if (out == null) {
            throw new IOException("FastWriter stream is closed.");
        }
    }

    /**
     * Writes the contents of the internal buffer (up to {@code nextChar}) to the underlying writer
     * and resets the buffer pointer.
     */
    private void flushBuffer() throws IOException {
        if (nextChar == 0) {
            // nothing to flush
            return;
        }
        out.write(cb, 0, nextChar);
        nextChar = 0;
    }

//     @Override
//     public void write(char[] cbuf, int off, int len) throws IOException {
//         Objects.requireNonNull(str, "str is null");
//         // The same bounds logic as in Writer#write(String, int, int)
//         if (off < 0 || len < 0 || off > str.length() - len) {
//             throw new IndexOutOfBoundsException();
//         }
//         // Delegate to the char[] version for simplicity.
//         char[] buf = str.toCharArray();
//         write(buf, off, len);
//     }

    @Override
    public void write(int c) throws IOException {
        ensureOpen();
        if (cb == null)
            throw new NullPointerException();
        if (nextChar >= cb.length)
            flushBuffer();
        cb[nextChar++] = (char) c;
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        Objects.requireNonNull(str, "str is null");
        // The same bounds logic as in Writer#write(String, int, int)
        if (off < 0 || len < 0 || off > str.length() - len)
            throw new IndexOutOfBoundsException();
        // Delegate to the char[] version for simplicity.
        char[] buf = str.toCharArray();
        write(buf, off, len);
    }

    @Override
    public void flush() throws IOException {
        ensureOpen();
        flushBuffer();
        out.flush();
    }

    @Override
    public void close() throws IOException {
        if (out != null) {
            try {
                flush();
                out.close();
            } finally {
                // Release resources and mark as closed.
                out = null;
                // The buffer itself is final, but we clear its contents for GC safety.
                // (not strictly required, but nice to have)
                // Arrays.fill(cb, '\0'); // optional
                nextChar = 0;
            }
        }
    }
}