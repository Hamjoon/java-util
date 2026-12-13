package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_6_Test {

    /**
     * Temporary directory used for creating test files.
     */
    private static Path tempDir;

    /**
     * A small payload used for the transfer tests.
     */
    private static final byte[] PAYLOAD = "IOUtilities transfer test payload".getBytes();

    /**
     * Mocked callback – the real {@code TransferCallback} interface is not shown, but we only need a mock.
     */
    @Mock
//     private TransferCallback callbackMock;

    /**
     * A custom InputStream that returns a few bytes and then throws an {@link IOException}.
     */
    private static class FaultyInputStream extends InputStream {

        private final byte[] data;

        private int pos = 0;

        // number of successful reads before failure
        private final int failAfter;

        FaultyInputStream(byte[] data, int failAfter) {
            this.data = data;
            this.failAfter = failAfter;
        }

        @Override
        public int read() throws IOException {
            if (pos >= data.length) {
                return -1;
            }
            if (pos == failAfter) {
                throw new IOException("Simulated read failure");
            }
            return data[pos++] & 0xFF;
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary directory that will be automatically removed after the JVM exits.
        tempDir = Files.createTempDirectory("ioUtilitiesTest");
        tempDir.toFile().deleteOnExit();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test so that previous interactions do not affect the current one.
        reset(callbackMock);
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Clean up any files that might have been left behind.
        if (tempDir != null && Files.isDirectory(tempDir)) {
            try (var stream = Files.list(tempDir)) {
                stream.forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
            }
            Files.deleteIfExists(tempDir);
        }
    }

    @Test
    void transfer_nullFile_throwsException() {
        InputStream source = new ByteArrayInputStream(PAYLOAD);
        // Cast null to File to disambiguate the overloaded method call.
        Exception ex = assertThrows(Exception.class, () -> IOUtilities.transfer(source, (File) null, callbackMock));
        assertTrue(ex.getMessage().contains("File cannot be null"), "Exception message should mention the missing File");
    }

    @Test
    void transfer_successfulCopy_withoutCallback() throws Exception {
        // GIVEN – an InputStream containing known data and a fresh temporary file.
        InputStream source = new ByteArrayInputStream(PAYLOAD);
        File target = Files.createTempFile(tempDir, "copy", ".tmp").toFile();
        // WHEN – the transfer method is invoked (no callback supplied).
        IOUtilities.transfer(source, target, null);
        // THEN – the file must contain exactly the bytes that were read from the InputStream.
        byte[] actual = Files.readAllBytes(target.toPath());
        assertArrayEquals(PAYLOAD, actual, "The content of the target file should match the source payload");
    }

    @Test
    void transfer_successfulCopy_withCallback() throws Exception {
        // GIVEN – an InputStream, a temporary file and a mocked callback.
        InputStream source = new ByteArrayInputStream(PAYLOAD);
        File target = Files.createTempFile(tempDir, "copyCb", ".tmp").toFile();
        // WHEN – perform the transfer.
        IOUtilities.transfer(source, target, callbackMock);
        // THEN – the file content must be correct.
        byte[] actual = Files.readAllBytes(target.toPath());
        assertArrayEquals(PAYLOAD, actual, "File content must be identical to the source payload");
        // AND – the callback should have been invoked at least once.
        // Since we do not know the exact method name, we simply verify that the mock was interacted with.
        assertTrue(mockingDetails(callbackMock).getInvocations().size() > 0, "Callback mock should have been interacted with during the transfer.");
    }

    @Test
    void transfer_sourceThrowsIOException_propagatesException() throws IOException {
        // GIVEN – an InputStream that will fail after reading 5 bytes.
        int bytesBeforeFailure = 5;
        InputStream faulty = new FaultyInputStream(PAYLOAD, bytesBeforeFailure);
        File target = Files.createTempFile(tempDir, "faulty", ".tmp").toFile();
        // WHEN – the transfer is attempted.
        Exception ex = assertThrows(IOException.class, () -> IOUtilities.transfer(faulty, target, null));
        // THEN – the exception message should contain our simulated text.
        assertTrue(ex.getMessage().contains("Simulated read failure"));
        // AND – the file should contain only the bytes that were successfully read before the failure.
        byte[] written = Files.readAllBytes(target.toPath());
        byte[] expected = new byte[bytesBeforeFailure];
        System.arraycopy(PAYLOAD, 0, expected, 0, bytesBeforeFailure);
        assertArrayEquals(expected, written, "File should contain only the bytes transferred before the IOException");
    }

    @Test
    void transfer_callsCallbackDuringTransfer() throws Exception {
        // GIVEN – a source that yields data in small chunks so the callback can be hit multiple times.
        InputStream source = new ByteArrayInputStream(PAYLOAD);
        File target = Files.createTempFile(tempDir, "cbCancel", ".tmp").toFile();
        // WHEN – perform the transfer.
        IOUtilities.transfer(source, target, callbackMock);
        // THEN – verify that the callback was indeed consulted during the transfer.
        assertTrue(mockingDetails(callbackMock).getInvocations().size() > 0, "Callback should have been consulted during the transfer.");
    }
}