import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_8_Test {

    /**
     * Temporary file used by the tests – created in {@link #setupBeforeEach()} and removed in {@link #teardownAfterEach()}.
     */
    private Path tempFile;

    /**
     * Sample data that will be written to the mocked connection.
     */
    private static final byte[] SAMPLE_DATA = "This is for an IO test!".getBytes();

    class MethodProgressRecorder implements InvocationHandler {

        int callCount = 0;

        long lastBytes = 0;

        long totalBytes = -1;

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (args != null && args.length == 2 && args[0] instanceof Long && args[1] instanceof Long) {
                callCount++;
                lastBytes = (Long) args[0];
                totalBytes = (Long) args[1];
            }
            return null;
        }
    }

    class LocalProgressRecorder implements InvocationHandler {

        int callCount = 0;

        long lastBytes = 0;

        long totalBytes = -1;

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (args != null && args.length == 2 && args[0] instanceof Long && args[1] instanceof Long) {
                callCount++;
                lastBytes = (Long) args[0];
                totalBytes = (Long) args[1];
            }
            return null;
        }
    }

//     class MethodProgressRecorder implements InvocationHandler {

        int callCount = 0;

        long lastBytes = 0;

        long totalBytes = -1;

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (args != null && args.length == 2 && args[0] instanceof Long && args[1] instanceof Long) {
                callCount++;
                lastBytes = (Long) args[0];
                totalBytes = (Long) args[1];
            }
            return null;
        }
    }

    /**
     * Simple {@link InvocationHandler} that records progress callback invocations.
     */
    class ProgressRecorder implements InvocationHandler {

        int callCount = 0;

        long lastBytes = 0;

        long totalBytes = -1;

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            // Heuristic: any method with two long parameters is assumed to be progress.
            if (args != null && args.length == 2 && args[0] instanceof Long && args[1] instanceof Long) {
                callCount++;
                lastBytes = (Long) args[0];
                totalBytes = (Long) args[1];
            }
            // void methods – return null
            return null;
        }
    }

//     class MethodProgressRecorder implements InvocationHandler {

        int callCount = 0;

        long lastBytes = 0;

        long totalBytes = -1;

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (args != null && args.length == 2 && args[0] instanceof Long && args[1] instanceof Long) {
                callCount++;
                lastBytes = (Long) args[0];
                totalBytes = (Long) args[1];
            }
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary file for each test.
        tempFile = Files.createTempFile("IOUtilities_transfer_8_Test", ".tmp");
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the temporary file is removed after the test finishes.
        Files.deleteIfExists(tempFile);
    }

    /**
     * Simple successful transfer – the mocked {@link URLConnection} returns an {@link InputStream}
     * that contains plain (uncompressed) data. After the call the file must contain exactly the same
     * bytes.
     */
//     @Test
//     void transferPlainData_success() throws Exception {
//         // ----- given ---------------------------------------------------------
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(SAMPLE_DATA));
//         // no compression
//         when(connection.getContentEncoding()).thenReturn(null);
//         // ----- when ----------------------------------------------------------
//         IOUtilities.transfer(connection, tempFile.toFile(), null);
//         // ----- then ----------------------------------------------------------
//         byte[] actual = Files.readAllBytes(tempFile);
//         assertArrayEquals(SAMPLE_DATA, actual, "File content should match the data supplied by the connection");
//     }

    /**
     * Transfer when the connection reports {@code gzip} encoding.
     * The {@link IOUtilities#transfer(URLConnection, File, TransferCallback)} method is expected
     * to automatically wrap the input stream with a {@link java.util.zip.GZIPInputStream}
     * and write the decompressed bytes to the target file.
     */
//     @Test
//     void transferGzipEncodedData_success() throws Exception {
//         // ----- given ---------------------------------------------------------
//         // Compress the sample data using GZIP.
//         ByteArrayOutputStream gzipBytes = new ByteArrayOutputStream();
//         try (GZIPOutputStream gos = new GZIPOutputStream(gzipBytes)) {
//             gos.write(SAMPLE_DATA);
//         }
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(gzipBytes.toByteArray()));
//         when(connection.getContentEncoding()).thenReturn("gzip");
//         // ----- when ----------------------------------------------------------
//         IOUtilities.transfer(connection, tempFile.toFile(), null);
//         // ----- then ----------------------------------------------------------
//         byte[] actual = Files.readAllBytes(tempFile);
//         assertArrayEquals(SAMPLE_DATA, actual, "Decompressed file content should match the original data");
//     }

    /**
     * Verify that passing {@code null} for the {@link URLConnection} argument results in an exception.
     * The implementation uses {@code Convention.throwIfNull}, which throws an {@link IllegalArgumentException}.
     */
//     @Test
//     void transfer_nullConnection_throwsException() {
//         // ----- given ---------------------------------------------------------
//         File dummyFile = new File("dummy");
//         // ----- when ----------------------------------------------------------
//         Exception ex = assertThrows(Exception.class, () -> IOUtilities.transfer(null, dummyFile, null));
//         // ----- then ----------------------------------------------------------
//         assertTrue(ex instanceof IllegalArgumentException || ex instanceof NullPointerException, "Expected an IllegalArgumentException (or NullPointerException) when the connection is null");
//     }

    /**
     * Verify that a {@link IOUtilities.TransferCallback} implementation is invoked.
     * The concrete contract of the callback is not part of the public API, therefore we only
     * ensure that the method can be called without error and that the mock receives at least one
     * interaction.
     */
//     @Test
//     void transfer_withCallback_invokesCallback() throws Exception {
//         // ----- given ---------------------------------------------------------
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(SAMPLE_DATA));
//         when(connection.getContentEncoding()).thenReturn(null);
//         // Create a mock callback – the actual interface methods are not public,
//         // so we use a generic mock and verify that some method was called.
//         IOUtilities.TransferCallback callback = mock(IOUtilities.TransferCallback.class);
//         // ----- when ----------------------------------------------------------
//         IOUtilities.transfer(connection, tempFile.toFile(), callback);
//         // ----- then ----------------------------------------------------------
//         // At least one interaction with the callback should have occurred.
//         verify(callback, atLeastOnce()).getClass();
//         // The file must still contain the expected data.
//         assertArrayEquals(SAMPLE_DATA, Files.readAllBytes(tempFile));
//     }

//     @Test
//     void transfer_nullFile_throwsException() {
//         // ----- given ---------------------------------------------------------
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(SAMPLE_DATA));
//         // ----- when ----------------------------------------------------------
//         Exception ex = assertThrows(Exception.class, () -> IOUtilities.transfer(connection, null, null));
//         // ----- then ----------------------------------------------------------
//         assertTrue(ex instanceof IllegalArgumentException || ex instanceof NullPointerException, "Expected an IllegalArgumentException (or NullPointerException) when the file argument is null");
//     }

//     @Test
//     void transferEmptyContent_success() throws Exception {
//         // ----- given ---------------------------------------------------------
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
//         when(connection.getContentEncoding()).thenReturn(null);
//         // ----- when ----------------------------------------------------------
//         IOUtilities.transfer(connection, tempFile.toFile(), null);
//         // ----- then ----------------------------------------------------------
//         assertEquals(0, Files.size(tempFile), "File should be empty when source stream is empty");
//     }

//     @Test
//     void transfer_overwritesExistingFile_success() throws Exception {
//         // ----- given ---------------------------------------------------------
//         // Write old content to the file first.
//         Files.write(tempFile, "old content".getBytes());
//         byte[] newContent = "new content".getBytes();
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(newContent));
//         when(connection.getContentEncoding()).thenReturn(null);
//         // ----- when ----------------------------------------------------------
//         IOUtilities.transfer(connection, tempFile.toFile(), null);
//         // ----- then ----------------------------------------------------------
//         byte[] actual = Files.readAllBytes(tempFile);
//         assertArrayEquals(newContent, actual, "File should be overwritten with new content");
//     }

//     @Test
//     void transfer_targetIsDirectory_throwsIOException() throws IOException {
//         // ----- given ---------------------------------------------------------
//         Path dir = Files.createTempDirectory("IOUtilitiesDir");
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(SAMPLE_DATA));
//         when(connection.getContentEncoding()).thenReturn(null);
//         // ----- when ----------------------------------------------------------
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(connection, dir.toFile(), null));
//         // ----- then ----------------------------------------------------------
//         assertNotNull(ex, "Transferring to a directory should throw IOException");
//         // Cleanup
//         Files.deleteIfExists(dir);
//     }

//     @Test
//     void transfer_targetReadOnly_throwsIOException() throws IOException {
//         // ----- given ---------------------------------------------------------
//         Files.write(tempFile, "initial".getBytes());
//         // Make the file read‑only.
//         boolean madeReadOnly = tempFile.toFile().setReadOnly();
//         Assumptions.assumeTrue(madeReadOnly, "Could not make temporary file read‑only on this platform");
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(SAMPLE_DATA));
//         when(connection.getContentEncoding()).thenReturn(null);
//         // ----- when ----------------------------------------------------------
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(connection, tempFile.toFile(), null));
//         // ----- then ----------------------------------------------------------
//         assertNotNull(ex, "Writing to a read‑only file should result in IOException");
//     }

//     @Test
//     void transfer_inputStreamThrowsIOException_propagates() throws Exception {
//         // ----- given ---------------------------------------------------------
//         byte[] data = "123456789".getBytes();
//         InputStream faulty = new InputStream() {
// 
//             private int pos = 0;
// 
//             @Override
//             public int read() throws IOException {
//                 if (pos == 3) {
//                     throw new IOException("forced failure after 3 bytes");
//                 }
//                 if (pos >= data.length) {
//                     return -1;
//                 }
//                 return data[pos++] & 0xff;
//             }
//         };
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(faulty);
//         when(connection.getContentEncoding()).thenReturn(null);
//         // ----- when ----------------------------------------------------------
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(connection, tempFile.toFile(), null));
//         // ----- then ----------------------------------------------------------
//         assertEquals("forced failure after 3 bytes", ex.getMessage(), "The IOException from the InputStream should be propagated");
//     }

//     @Test
//     void transfer_callbackThrowsRuntimeException_propagates() throws Exception {
//         // ----- given ---------------------------------------------------------
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[10]));
//         when(connection.getContentEncoding()).thenReturn(null);
//         // Create a proxy that throws IllegalStateException on any method call.
//         IOUtilities.TransferCallback explodingCallback = (IOUtilities.TransferCallback) Proxy.newProxyInstance(IOUtilities.TransferCallback.class.getClassLoader(), new Class[] { IOUtilities.TransferCallback.class }, (proxy, method, args) -> {
//             throw new IllegalStateException("callback failure");
//         });
//         // ----- when ----------------------------------------------------------
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> IOUtilities.transfer(connection, tempFile.toFile(), explodingCallback));
//         // ----- then ----------------------------------------------------------
//         assertEquals("callback failure", ex.getMessage(), "Exception thrown by the callback should propagate unchanged");
//     }

//     @Test
//     void transfer_connectionGetInputStreamThrowsIOException_propagates() throws Exception {
//         // ----- given ---------------------------------------------------------
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenThrow(new IOException("connection failed"));
//         // ----- when ----------------------------------------------------------
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(connection, tempFile.toFile(), null));
//         // ----- then ----------------------------------------------------------
//         assertEquals("connection failed", ex.getMessage(), "IOException from getInputStream should be propagated");
//     }

//     @Test
//     void transfer_targetInNonExistentDirectory_throwsIOException() throws IOException {
//         // ----- given ---------------------------------------------------------
//         Path parent = Files.createTempDirectory("parentDir");
//         Path nonExistent = parent.resolve("doesNotExist/subdir/file.txt");
//         // Ensure the parent directories are removed.
//         Files.deleteIfExists(parent);
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(SAMPLE_DATA));
//         when(connection.getContentEncoding()).thenReturn(null);
//         // ----- when ----------------------------------------------------------
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(connection, nonExistent.toFile(), null));
//         // ----- then ----------------------------------------------------------
//         assertNotNull(ex, "Expected IOException when parent directories are missing");
//     }

//     @Test
//     void transfer_corruptedGzipStream_throwsIOException() throws Exception {
//         // ----- given ---------------------------------------------------------
//         // Create some bytes that are *not* a valid GZIP stream.
//         byte[] corrupted = "not a gzip".getBytes();
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(corrupted));
//         when(connection.getContentEncoding()).thenReturn("gzip");
//         // ----- when ----------------------------------------------------------
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(connection, tempFile.toFile(), null));
//         // ----- then ----------------------------------------------------------
//         assertTrue(ex instanceof ZipException || ex.getMessage().contains("gzip"), "A malformed GZIP stream should result in a ZipException or related IOException");
//     }

//     @Test
//     void transfer_connectionReturnsNullInputStream_throwsException() throws Exception {
//         // ----- given ---------------------------------------------------------
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(null);
//         when(connection.getContentEncoding()).thenReturn(null);
//         // ----- when ----------------------------------------------------------
//         Exception ex = assertThrows(Exception.class, () -> IOUtilities.transfer(connection, tempFile.toFile(), null));
//         // ----- then ----------------------------------------------------------
//         assertTrue(ex instanceof NullPointerException || ex instanceof IllegalArgumentException, "A null InputStream from the connection should result in a predictable exception");
//     }

//     @Test
//     void transfer_withNonNullCallback_progressInvoked() throws Exception {
//         // ----- given ---------------------------------------------------------
//         byte[] data = new byte[1024];
//         for (int i = 0; i < data.length; i++) {
//             data[i] = (byte) (i % 256);
//         }
//         URLConnection connection = mock(URLConnection.class);
//         when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(data));
//         when(connection.getContentEncoding()).thenReturn(null);
//         // Proxy that records progress calls.
//         class MethodProgressRecorder implements InvocationHandler {
// 
//             int callCount = 0;
// 
//             long lastBytes = 0;
// 
//             long totalBytes = -1;
// 
//             @Override
//             public Object invoke(Object proxy, Method method, Object[] args) {
//                 if (args != null && args.length == 2 && args[0] instanceof Long && args[1] instanceof Long) {
//                     callCount++;
//                     lastBytes = (Long) args[0];
//                     totalBytes = (Long) args[1];
//                 }
//                 return null;
//             }
//         }
//         MethodProgressRecorder recorder = new MethodProgressRecorder();
//         IOUtilities.TransferCallback callback = (IOUtilities.TransferCallback) Proxy.newProxyInstance(IOUtilities.TransferCallback.class.getClassLoader(), new Class[] { IOUtilities.TransferCallback.class }, recorder);
//         // ----- when ----------------------------------------------------------
//         IOUtilities.transfer(connection, tempFile.toFile(), callback);
//         // ----- then ----------------------------------------------------------
//         assertTrue(recorder.callCount > 0, "Callback should have been invoked at least once");
//         assertEquals(data.length, recorder.lastBytes, "Final bytesTransferred reported by callback should equal total data length");
//         assertEquals(data.length, recorder.totalBytes, "Total bytes reported by callback should equal total data length");
//         // Verify file content as a sanity check.
//         assertArrayEquals(data, Files.readAllBytes(tempFile));
//     }
}