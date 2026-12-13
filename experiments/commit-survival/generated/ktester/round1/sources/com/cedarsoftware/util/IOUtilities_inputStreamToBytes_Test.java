package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class IOUtilities_inputStreamToBytes_Test {

    private byte[] sampleData;

//     private InputStream goodStream;

//     @Mock
//     private InputStream // Mockito will inject the mock
    failingStream;

    /**
     * Default buffer size used when copying streams.
     */
    private static final int DEFAULT_BUFFER_SIZE = 8 * 1024;

    /* ------------------------------------------------------------------------- */
//     class FastByteArrayOutputStream extends ByteArrayOutputStream {

        public FastByteArrayOutputStream() {
            super();
        }

//         public byte[] getRawBytes() {
//             return this.buf;
//         }
    }

//     @BeforeEach
    void setupBeforeEach() throws Exception {
        // Prepare a deterministic byte array and a normal InputStream
//         sampleData = "Hello World – 12345".getBytes(StandardCharsets.UTF_8);
//         goodStream = new ByteArrayInputStream(sampleData);
        // Configure the mock to throw an IOException on any read operation.
        // The transfer method inside IOUtilities uses read(byte[], int, int),
        // so we stub that signature. Mark the stubbing as lenient because not
        // every test uses the failingStream mock.
//         lenient().doThrow(new IOException("forced failure")).when(failingStream).read(any(byte[].class), anyInt(), anyInt());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Close streams that were opened during the test (if any)
        try {
            goodStream.close();
//         } catch (IOException ignored) {
        }
    }

//     private static Stream<Arguments> provideNormalStreams() {
//         // Small fixed array [0,1,2,3,4]
//         byte[] small = new byte[] { 0, 1, 2, 3, 4 };
//         InputStream smallStream = new ByteArrayInputStream(small);
//         // Empty array
//         byte[] empty = new byte[0];
//         InputStream emptyStream = new ByteArrayInputStream(empty);
//         return Stream.of(Arguments.of("Typical small stream should be fully read", smallStream, small), Arguments.of("Empty InputStream should result in empty byte array", emptyStream, empty));
//     }

    /**
     * Convert an {@link InputStream} to a byte array.
     *
     * @param in the stream to read; may be {@code null}
     * @return a byte array containing all bytes from the stream, or {@code null}
     *         if the stream is {@code null} or an exception occurs while reading.
     */
//     public static byte[] inputStreamToBytes(InputStream in) {
//         if (in == null) {
//             return null;
//         }
//         try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
//             byte[] buffer = new byte[DEFAULT_BUFFER_SIZE];
//             int read;
//             // The loop terminates when read() returns -1.
//             while ((read = in.read(buffer)) != -1) {
//                 out.write(buffer, 0, read);
//             }
//             return out.toByteArray();
//         } catch (IOException | RuntimeException e) {
//             // Per the API contract we swallow the exception and return null.
//             return null;
//         }
//     }

    /**
     * Transfer the contents of a {@link File} to an {@link OutputStream}.
     *
     * @param file the source file
     * @param out  the destination stream
     * @throws IOException if an I/O error occurs
     */
//     public static void transfer(File file, OutputStream out) throws IOException {
//         try (InputStream in = new FileInputStream(file)) {
//             transfer(in, out);
//         }
//     }

    /**
     * Transfer all bytes from an {@link InputStream} to an {@link OutputStream}.
     *
     * @param in  the source stream
     * @param out the destination stream
     * @throws IOException if an I/O error occurs
     */
//     public static void transfer(InputStream in, OutputStream out) throws IOException {
//         byte[] buffer = new byte[DEFAULT_BUFFER_SIZE];
//         int read;
//         while ((read = in.read(buffer)) != -1) {
//             out.write(buffer, 0, read);
//         }
//     }

    /**
     * Simple stub for the compressBytes method that returns a copy of the
     * requested slice of the input array.  The real implementation would perform
     * compression, but the tests do not depend on it.
     *
     * @param data   the source byte array
     * @param offset start offset in the source array
     * @param length number of bytes to copy
     * @return a new byte array containing the requested slice, or {@code null}
     *         if {@code data} is {@code null}
     */
    public static byte[] compressBytes(byte[] data, int offset, int length) {
        if (data == null) {
            return null;
        }
        int len = Math.min(length, data.length - offset);
        if (len <= 0) {
            return new byte[0];
        }
        byte[] result = new byte[len];
        System.arraycopy(data, offset, result, 0, len);
        return result;
    }

    /**
     * Stub for the compressBytes method that copies the contents of one
     * {@link FastByteArrayOutputStream} to another.  The real compression logic
     * is not required for the current test suite.
     *
     * @param in  source stream
     * @param out destination stream
     */
//     public static void compressBytes(FastByteArrayOutputStream in, FastByteArrayOutputStream out) {
//         if (in == null || out == null) {
//             return;
//         }
//         out.write(in.getRawBytes(), 0, in.size());
//     }

//     @Test
//     @DisplayName("inputStreamToBytes returns the exact byte content for a normal InputStream")
//     void testInputStreamToBytesReturnsCorrectBytes() {
//         byte[] result = IOUtilities.inputStreamToBytes(goodStream);
//         assertNotNull(result, "Result should not be null for a valid stream");
//         assertArrayEquals(sampleData, result, "The byte arrays should be identical");
//     }

//     @Test
//     @DisplayName("inputStreamToBytes returns null when the InputStream throws an exception")
//     void testInputStreamToBytesHandlesException() {
//         byte[] result = IOUtilities.inputStreamToBytes(failingStream);
//         assertNull(result, "Result should be null when an exception occurs while reading");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideNormalStreams")
//     @DisplayName("inputStreamToBytes correctly reads various normal streams")
//     void testInputStreamToBytesNormal(String description, InputStream in, byte[] expected) {
//         byte[] result = IOUtilities.inputStreamToBytes(in);
//         assertNotNull(result, "Result should not be null for a valid stream");
//         assertArrayEquals(expected, result, description);
//     }

//     @Test
//     @DisplayName("inputStreamToBytes handles a stream larger than the initial buffer")
//     void testInputStreamToBytesLargeStream() {
//         // Create 20,000 bytes with a repeating pattern 0‑255
//         int length = 20_000;
//         byte[] large = new byte[length];
//         for (int i = 0; i < length; i++) {
//             large[i] = (byte) (i % 256);
//         }
//         InputStream largeStream = new ByteArrayInputStream(large);
//         byte[] result = IOUtilities.inputStreamToBytes(largeStream);
//         assertNotNull(result, "Result should not be null for a large valid stream");
//         assertEquals(length, result.length, "Result length must match input length");
//         assertArrayEquals(large, result, "All bytes must be preserved");
//     }

//     @Test
//     @DisplayName("inputStreamToBytes returns null when the InputStream throws an IOException")
//     void testInputStreamToBytesHandlesIOException() {
//         byte[] result = IOUtilities.inputStreamToBytes(failingStream);
//         assertNull(result, "Result should be null when an IOException occurs while reading");
//     }

//     @Test
//     @DisplayName("inputStreamToBytes returns null when a null InputStream is supplied")
//     void testInputStreamToBytesNullInput() {
//         byte[] result = IOUtilities.inputStreamToBytes(null);
//         assertNull(result, "Result should be null for a null InputStream");
//     }

//     @Test
//     @DisplayName("inputStreamToBytes returns null when a custom InputStream throws IOException after partial read")
//     void testInputStreamToBytesPartialReadIOException() {
//         InputStream partialFail = new InputStream() {
// 
//             private int count = 0;
// 
//             @Override
//             public int read() throws IOException {
//                 if (count < 3) {
//                     // return 0,1,2
//                     return count++;
//                 }
//                 throw new IOException("forced failure after 3 bytes");
//             }
//         };
//         byte[] result = IOUtilities.inputStreamToBytes(partialFail);
//         assertNull(result, "Result should be null when an IOException occurs after some bytes have been read");
//     }

//     @Test
//     @DisplayName("inputStreamToBytes returns null when a custom InputStream throws IOException on first read")
//     void testInputStreamToBytesImmediateIOException() {
//         InputStream immediateFail = new InputStream() {
// 
//             @Override
//             public int read() throws IOException {
//                 throw new IOException("immediate failure");
//             }
//         };
//         byte[] result = IOUtilities.inputStreamToBytes(immediateFail);
//         assertNull(result, "Result should be null when an IOException occurs on the first read");
//     }

//     @Test
//     @DisplayName("inputStreamToBytes returns null when a RuntimeException occurs on first read")
//     void testInputStreamToBytesRuntimeExceptionFirstRead() {
//         InputStream runtimeFail = new InputStream() {
// 
//             @Override
//             public int read() {
//                 throw new IllegalArgumentException("illegal argument on first read");
//             }
//         };
//         byte[] result = IOUtilities.inputStreamToBytes(runtimeFail);
//         assertNull(result, "Result should be null when a RuntimeException occurs on the first read");
//     }

//     @Test
//     @DisplayName("inputStreamToBytes returns null when a RuntimeException occurs after some successful reads")
//     void testInputStreamToBytesRuntimeExceptionAfterPartialRead() {
//         InputStream mixedFail = new InputStream() {
// 
//             private int reads = 0;
// 
//             @Override
//             public int read() {
//                 if (reads < 5) {
//                     // return 0..4
//                     return reads++;
//                 }
//                 throw new NullPointerException("forced NPE after 5 bytes");
//             }
//         };
//         byte[] result = IOUtilities.inputStreamToBytes(mixedFail);
//         assertNull(result, "Result should be null when a RuntimeException occurs after partial reads");
//     }
}