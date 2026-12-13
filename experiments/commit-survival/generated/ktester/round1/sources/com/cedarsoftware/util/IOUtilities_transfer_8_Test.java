import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.file.Files;
import java.security.Permission;
import java.util.Random;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_8_Test {

    /**
     * Temporary directory used for the file created by the test.
     */
    private static File tempDir;

    /**
     * Simple callback interface used by the tests. The real library provides its own
     * TransferCallback, but a minimal definition is sufficient for compilation.
     */
    interface TransferCallback {

        void onProgress(long bytes);
    }

    class SpyInputStream extends ByteArrayInputStream {

        boolean closed = false;

        SpyInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    class FaultyInputStream extends InputStream {

        private final byte[] data = new byte[] { 9, 8, 7 };

        private int pos = 0;

        boolean closed = false;

        @Override
        public int read() throws IOException {
            if (pos < 2) {
                return data[pos++];
            }
            throw new IOException("simulated read failure after two bytes");
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

    class FaultyCloseInputStream extends ByteArrayInputStream {

        FaultyCloseInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            super.close();
            throw new IOException("close failed");
        }
    }

    class LocalFaultyCloseInputStream extends ByteArrayInputStream {

        LocalFaultyCloseInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            super.close();
            throw new IOException("close failed");
        }
    }

    class LocalSpyInputStream extends ByteArrayInputStream {

        boolean closed = false;

        LocalSpyInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    class LocalFaultyInputStream extends InputStream {

        private final byte[] data = new byte[] { 9, 8, 7 };

        private int pos = 0;

        boolean closed = false;

        @Override
        public int read() throws IOException {
            if (pos < 2) {
                return data[pos++];
            }
            throw new IOException("simulated read failure after two bytes");
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

//     class LocalFaultyCloseInputStream extends ByteArrayInputStream {

        LocalFaultyCloseInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            super.close();
            throw new IOException("close failed");
        }
    }

//     class LocalFaultyCloseInputStream extends ByteArrayInputStream {

        LocalFaultyCloseInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            super.close();
            throw new IOException("close failed");
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        tempDir = Files.createTempDirectory("ioUtilitiesTest").toFile();
        tempDir.deleteOnExit();
    }

    @AfterAll
    static void teardownAfterAll() {
        File[] files = tempDir.listFiles();
        if (files != null) {
            for (File f : files) {
                f.delete();
            }
        }
        tempDir.delete();
    }

    /**
     * Verifies that the method copies all bytes from the connection's input stream
     * to the destination file and that the provided {@link TransferCallback} is passed
     * to the inner {@code transfer} implementation.
     */
//     @Test
//     void testTransferCopiesDataAndClosesStream(@Mock TransferCallback callback) throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         byte[] payload = "Hello, IOUtilities!".getBytes();
//         LocalSpyInputStream spyIn = new LocalSpyInputStream(payload);
//         URLConnection mockConn = mock(URLConnection.class);
//         when(mockConn.getInputStream()).thenReturn(spyIn);
//         File dest = new File(tempDir, "output.dat");
//         assertTrue(dest.createNewFile());
//         // ----- WHEN ----------------------------------------------------------
//         IOUtilities.transfer(mockConn, dest, callback);
//         // ----- THEN ----------------------------------------------------------
//         byte[] fileBytes = Files.readAllBytes(dest.toPath());
//         assertArrayEquals(payload, fileBytes, "The destination file should contain the exact data from the InputStream");
//         verifyNoMoreInteractions(callback);
//         assertTrue(spyIn.closed, "The InputStream obtained from the URLConnection must be closed");
//     }

    /**
     * Ensures that the input stream is closed even when the inner transfer throws an exception.
     */
//     @Test
//     void testTransferClosesStreamWhenExceptionOccurs(@Mock TransferCallback callback) throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         final boolean[] closed = new boolean[] { false };
//         InputStream failingIn = new InputStream() {
// 
//             @Override
//             public int read() throws IOException {
//                 throw new IOException("simulated read failure");
//             }
// 
//             @Override
//             public void close() throws IOException {
//                 closed[0] = true;
//             }
//         };
//         URLConnection mockConn = mock(URLConnection.class);
//         when(mockConn.getInputStream()).thenReturn(failingIn);
//         File dest = new File(tempDir, "shouldNotExist.dat");
//         dest.delete();
//         // ----- WHEN ----------------------------------------------------------
//         Exception ex = assertThrows(IOException.class, () -> IOUtilities.transfer(mockConn, dest, callback));
//         // ----- THEN ----------------------------------------------------------
//         assertEquals("simulated read failure", ex.getMessage());
//         assertFalse(dest.exists(), "The destination file should not exist when the transfer fails");
//         assertTrue(closed[0], "The InputStream must be closed even after an exception");
//     }

    /**
     * Verifies that data is copied from the connection's stream to the file,
     * that the callback receives progress updates, and that the stream is closed.
     */
//     @Test
//     void testNormalFlowCopiesDataAndInvokesCallback(@Mock TransferCallback callback) throws Exception {
//         // GIVEN
//         byte[] payload = new byte[] { 1, 2, 3, 4 };
//         LocalSpyInputStream spyIn = new LocalSpyInputStream(payload);
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(spyIn);
//         File dest = new File(tempDir, "normalFlow.dat");
//         assertTrue(dest.createNewFile());
//         // WHEN
//         IOUtilities.transfer(conn, dest, callback);
//         // THEN
//         assertArrayEquals(payload, Files.readAllBytes(dest.toPath()), "Destination file must contain exactly the bytes from the InputStream");
//         assertTrue(spyIn.closed, "InputStream must be closed in finally block");
//         verify(callback, atLeastOnce()).onProgress(anyLong());
//     }

//     @Test
//     void testNullURLConnectionThrowsNPE(@Mock TransferCallback callback) {
//         File dest = new File(tempDir, "nullConn.dat");
//         assertThrows(NullPointerException.class, () -> IOUtilities.transfer(null, dest, callback), "Passing a null URLConnection should result in NPE");
//     }

//     @Test
//     void testNullDestinationFileThrowsNPE(@Mock TransferCallback callback) throws Exception {
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 1 }));
//         assertThrows(NullPointerException.class, () -> IOUtilities.transfer(conn, null, callback), "Passing a null destination File should result in NPE");
//     }

//     @Test
//     void testNullCallbackThrowsNPE() throws Exception {
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 1, 2 }));
//         File dest = new File(tempDir, "nullCallback.dat");
//         assertTrue(dest.createNewFile());
//         assertThrows(NullPointerException.class, () -> IOUtilities.transfer(conn, dest, null), "Passing a null TransferCallback should result in NPE");
//     }

//     @Test
//     void testGetInputStreamThrowsIOException(@Mock TransferCallback callback) throws Exception {
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenThrow(new IOException("connection failed"));
//         File dest = new File(tempDir, "ioExc.dat");
//         assertThrows(IOException.class, () -> IOUtilities.transfer(conn, dest, callback), "IOException from getInputStream must propagate");
//         assertFalse(dest.exists(), "Destination file must not be created when getInputStream fails");
//     }

//     @Test
//     void testFaultyInputStreamThrowsAfterTwoBytes(@Mock TransferCallback callback) throws Exception {
//         // GIVEN
//         LocalFaultyInputStream in = new LocalFaultyInputStream();
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(in);
//         File dest = new File(tempDir, "faultyIn.dat");
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(conn, dest, callback));
//         assertEquals("simulated read failure after two bytes", ex.getMessage());
//         byte[] written = Files.readAllBytes(dest.toPath());
//         assertArrayEquals(new byte[] { 9, 8 }, written, "Only the bytes before the failure should be written");
//         assertTrue(in.isClosed(), "InputStream must be closed even after failure");
//     }

//     @Test
//     void testDestinationIsDirectory(@Mock TransferCallback callback) throws Exception {
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 1, 2, 3 }));
//         // a directory
//         File dest = tempDir;
//         assertTrue(dest.isDirectory());
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(conn, dest, callback));
//         assertTrue(ex.getMessage().toLowerCase().contains("directory"), "Exception message should indicate that a directory cannot be used as a file");
//     }

//     @Test
//     void testReadOnlyDestinationFile(@Mock TransferCallback callback) throws Exception {
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 5, 6, 7 }));
//         File dest = new File(tempDir, "readonly.dat");
//         assertTrue(dest.createNewFile());
//         assertTrue(dest.setWritable(false, false));
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(conn, dest, callback));
//         assertTrue(ex.getMessage().toLowerCase().contains("write"), "Exception should be related to write permission");
//         assertEquals(0, dest.length(), "Read‑only file should remain unchanged");
//     }

//     @Test
//     void testEmptyStreamCreatesEmptyFile(@Mock TransferCallback callback) throws Exception {
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
//         File dest = new File(tempDir, "empty.dat");
//         assertTrue(dest.createNewFile());
//         IOUtilities.transfer(conn, dest, callback);
//         assertEquals(0, dest.length(), "File should be empty when source stream has zero bytes");
//         verify(callback, never()).onProgress(anyLong());
//     }

//     @Test
//     void testLargeDataTransfer(@Mock TransferCallback callback) throws Exception {
//         byte[] largePayload = new byte[1_048_576];
//         new Random(0).nextBytes(largePayload);
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(largePayload));
//         File dest = new File(tempDir, "large.dat");
//         assertTrue(dest.createNewFile());
//         IOUtilities.transfer(conn, dest, callback);
//         byte[] written = Files.readAllBytes(dest.toPath());
//         assertArrayEquals(largePayload, written, "All bytes must be transferred unchanged");
//         verify(callback, atLeastOnce()).onProgress(argThat(l -> l == largePayload.length));
//     }

//     @Test
//     void testCallbackThrowsRuntimeException(@Mock TransferCallback callback) throws Exception {
//         doAnswer(invocation -> {
//             long bytes = invocation.getArgument(0);
//             if (bytes > 0) {
//                 throw new RuntimeException("callback failure");
//             }
//             return null;
//         }).when(callback).onProgress(anyLong());
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 5, 6, 7, 8 }));
//         File dest = new File(tempDir, "callbackExc.dat");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(conn, dest, callback));
//         assertEquals("callback failure", ex.getMessage());
//         assertTrue(dest.exists(), "Destination file should exist even if callback fails");
//     }

//     @Test
//     void testGetInputStreamReturnsNull(@Mock TransferCallback callback) throws Exception {
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(null);
//         File dest = new File(tempDir, "nullStream.dat");
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.transfer(conn, dest, callback));
//         assertNotNull(ex.getMessage());
//         assertFalse(dest.exists(), "No file should be created when InputStream is null");
//     }

//     @Test
//     void testMissingParentDirectory(@Mock TransferCallback callback) throws Exception {
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 9, 9, 9 }));
//         File dest = new File(tempDir, "nonexistentDir/subdir/out.bin");
//         assertFalse(dest.getParentFile().exists(), "Parent directories must not exist before the test");
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(conn, dest, callback));
//         String msg = ex.getMessage().toLowerCase();
//         assertTrue(msg.contains("no such file") || msg.contains("cannot find"), "Exception should indicate missing parent directory");
//     }

//     @Test
//     void testCloseThrowsIOException(@Mock TransferCallback callback) throws Exception {
//         class LocalFaultyCloseInputStream extends ByteArrayInputStream {
// 
//             LocalFaultyCloseInputStream(byte[] buf) {
//                 super(buf);
//             }
// 
//             @Override
//             public void close() throws IOException {
//                 super.close();
//                 throw new IOException("close failed");
//             }
//         }
//         byte[] data = new byte[] { 1, 2, 3, 4 };
//         LocalFaultyCloseInputStream in = new LocalFaultyCloseInputStream(data);
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenReturn(in);
//         File dest = new File(tempDir, "closeFail.dat");
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(conn, dest, callback));
//         assertEquals("close failed", ex.getMessage());
//         assertArrayEquals(data, Files.readAllBytes(dest.toPath()));
//     }

//     @Test
//     void testGetInputStreamThrowsRuntimeException(@Mock TransferCallback callback) throws Exception {
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getInputStream()).thenThrow(new RuntimeException("unexpected failure"));
//         File dest = new File(tempDir, "runtimeExc.dat");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(conn, dest, callback));
//         assertEquals("unexpected failure", ex.getMessage());
//         assertFalse(dest.exists(), "No file should be created when getInputStream throws RuntimeException");
//     }

//     @Test
//     void testSecurityManagerDeniesWrite(@Mock TransferCallback callback) throws Exception {
//         SecurityManager original = System.getSecurityManager();
//         SecurityManager restrictive = new SecurityManager() {
// 
//             @Override
//             public void checkWrite(String file) {
//                 if (file != null && file.startsWith(tempDir.getAbsolutePath())) {
//                     throw new SecurityException("write denied by test SecurityManager");
//                 }
//             }
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // allow everything else
//             }
//         };
//         System.setSecurityManager(restrictive);
//         try {
//             URLConnection conn = mock(URLConnection.class);
//             when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 1, 2, 3, 4 }));
//             File dest = new File(tempDir, "securityFail.dat");
//             SecurityException ex = assertThrows(SecurityException.class, () -> IOUtilities.transfer(conn, dest, callback));
//             assertEquals("write denied by test SecurityManager", ex.getMessage());
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }
}