package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.io.*;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.mockito.Answers;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_loadResourceAsBytes_Test {

    /**
     * Name of a test resource that is shipped with the test sources.
     *  The file {@code test-resource.txt} must be placed under {@code src/test/resources}
     *  (or any location that ends up on the test class‑path). Its content is the plain
     *  text {@code "Hello, ClassUtilities!"}.
     */
    private static final String VALID_RESOURCE = "test-resource.txt";

    /**
     * A resource name that does not exist on the class‑path.
     */
    private static final String MISSING_RESOURCE = "non‑existent‑resource.txt";

    private static final String SAMPLE_RESOURCE = "sample.txt";

    private static final String EMPTY_RESOURCE = "empty.txt";

    private static final String SPACED_RESOURCE = "file with spaces.txt";

    private static class InvalidNameCase {

        final String resourceName;

        final String expectedMessageFragment;

        InvalidNameCase(String resourceName, String expectedMessageFragment) {
            this.resourceName = resourceName;
            this.expectedMessageFragment = expectedMessageFragment;
        }

        @Override
        public String toString() {
            return resourceName;
        }
    }

    /**
     * Simple {@link ClassLoader} that returns a predefined {@link InputStream}
     * for a single resource name and delegates to the parent loader for everything else.
     */
    private static class TestClassLoader extends ClassLoader {

        private final String targetName;

        private final InputStream stream;

        TestClassLoader(String targetName, InputStream stream) {
            super(ClassUtilities.class.getClassLoader());
            this.targetName = Objects.requireNonNull(targetName);
            this.stream = Objects.requireNonNull(stream);
        }

        @Override
        public InputStream getResourceAsStream(String name) {
            if (targetName.equals(name)) {
                return stream;
            }
            // fallback to normal loading – useful for resources that really exist on the class‑path
            return super.getResourceAsStream(name);
        }
    }

    // -------------------------------------------------------------------------
    private static Stream<InvalidNameCase> invalidNameProvider() {
        return Stream.of(new InvalidNameCase("", "Resource not found"), new InvalidNameCase("   ", "Resource not found"), new InvalidNameCase("/sample.txt", "Resource not found"));
    }

    @Test
    @DisplayName("loadResourceAsBytes returns the correct byte array for an existing resource")
    void testLoadExistingResource() {
        // Act
        byte[] bytes = ClassUtilities.loadResourceAsBytes(VALID_RESOURCE);
        // Assert
        assertNotNull(bytes, "Returned byte array should not be null");
        String content = new String(bytes, StandardCharsets.UTF_8);
        assertEquals("Hello, ClassUtilities!", content, "The content of the resource should match the expected string");
    }

    @Test
    @DisplayName("loadResourceAsBytes throws NPE when resource name is null")
    void testNullResourceName() {
        // Act & Assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> ClassUtilities.loadResourceAsBytes(null));
        assertEquals("resourceName cannot be null", npe.getMessage(), "Exception message should indicate the null argument");
    }

    @Test
    @DisplayName("loadResourceAsBytes throws IllegalArgumentException when resource cannot be found")
    void testMissingResource() {
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.loadResourceAsBytes("non‑existent‑resource.txt"));
        assertTrue(iae.getMessage().contains("non‑existent‑resource.txt"), "Exception message should contain the missing resource name");
    }

    @Test
    @DisplayName("loadResourceAsBytes wraps IOException in UncheckedIOException")
    void testIOExceptionWrapped() {
        // This test forces an IOException by using a custom ClassLoader that returns an
        // InputStream whose read method always throws an IOException.
        // We cannot replace the internal ClassLoader used by ClassUtilities directly,
        // but we can invoke the private helper via reflection to simulate the failure.
        // The goal is simply to verify that the public API re‑throws as UncheckedIOException.
        // Arrange: create a dummy InputStream that throws on any read
        java.io.InputStream badStream = new java.io.InputStream() {

            @Override
            public int read() throws java.io.IOException {
                throw new java.io.IOException("simulated read failure");
            }
        };
        // Use reflection to invoke the private method readInputStreamFully
        // and ensure it throws the expected unchecked exception.
        try {
            java.lang.reflect.Method readFully = ClassUtilities.class.getDeclaredMethod("readInputStreamFully", java.io.InputStream.class);
            readFully.setAccessible(true);
            UncheckedIOException thrown = assertThrows(UncheckedIOException.class, () -> readFully.invoke(null, badStream));
            assertTrue(thrown.getCause() instanceof java.io.IOException, "Cause of UncheckedIOException should be the original IOException");
        } catch (NoSuchMethodException e) {
            fail("Reflection setup failed: " + e);
        }
    }

    @ParameterizedTest(name = "[{index}] resourceName=''{0}'' → IllegalArgumentException")
    @MethodSource("invalidNameProvider")
    @DisplayName("Invalid resource names should trigger IllegalArgumentException")
    void testInvalidResourceNames(InvalidNameCase tc) {
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.loadResourceAsBytes(tc.resourceName));
        assertTrue(iae.getMessage().contains(tc.expectedMessageFragment), () -> "Message should contain '" + tc.expectedMessageFragment + "'");
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Load a normal text file and verify its byte content")
    void testSuccessfulLoadSample() {
        byte[] bytes = ClassUtilities.loadResourceAsBytes(SAMPLE_RESOURCE);
        assertNotNull(bytes);
        assertEquals("Hello World", new String(bytes, StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("Load an empty file and receive an empty byte array")
    void testEmptyFile() {
        byte[] bytes = ClassUtilities.loadResourceAsBytes(EMPTY_RESOURCE);
        assertNotNull(bytes);
        assertEquals(0, bytes.length, "Empty resource should result in zero‑length array");
    }

    @Test
    @DisplayName("Load a file whose name contains spaces")
    void testResourceNameWithSpaces() {
        byte[] bytes = ClassUtilities.loadResourceAsBytes(SPACED_RESOURCE);
        assertNotNull(bytes);
        assertEquals("space content", new String(bytes, StandardCharsets.UTF_8));
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Large resource (> 8192 bytes) is read completely")
    void testLargeFileContent() throws Exception {
        // > 8 KiB buffer used internally
        final int size = 20_000;
        byte[] expected = new byte[size];
        for (int i = 0; i < size; i++) {
            expected[i] = (byte) (i % 256);
        }
        // Custom ClassLoader that returns a ByteArrayInputStream over the large byte array
        ClassLoader largeLoader = new TestClassLoader("large.bin", new ByteArrayInputStream(expected));
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class, Answers.CALLS_REAL_METHODS)) {
            mocked.when(() -> ClassUtilities.getClassLoader(ClassUtilities.class)).thenReturn(largeLoader);
            byte[] actual = ClassUtilities.loadResourceAsBytes("large.bin");
            assertArrayEquals(expected, actual, "The read bytes must match the generated large payload");
        }
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("IOException during read is wrapped in UncheckedIOException")
    void testIOExceptionDuringRead() throws Exception {
        InputStream badStream = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("simulated read failure");
            }
        };
        ClassLoader badLoader = new TestClassLoader("faulty_stream.txt", badStream);
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class, Answers.CALLS_REAL_METHODS)) {
            mocked.when(() -> ClassUtilities.getClassLoader(ClassUtilities.class)).thenReturn(badLoader);
            UncheckedIOException uio = assertThrows(UncheckedIOException.class, () -> ClassUtilities.loadResourceAsBytes("faulty_stream.txt"));
            assertTrue(uio.getCause() instanceof IOException);
            assertEquals("Error reading resource: faulty_stream.txt", uio.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("InputStream is closed exactly once after successful read")
    void testInputStreamClosedAfterRead() throws Exception {
        // Spy on a normal ByteArrayInputStream
        ByteArrayInputStream real = new ByteArrayInputStream("spy".getBytes(StandardCharsets.UTF_8));
        InputStream spy = Mockito.spy(real);
        ClassLoader spyLoader = new TestClassLoader("sample.txt", spy);
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class, Answers.CALLS_REAL_METHODS)) {
            mocked.when(() -> ClassUtilities.getClassLoader(ClassUtilities.class)).thenReturn(spyLoader);
            byte[] result = ClassUtilities.loadResourceAsBytes("sample.txt");
            assertArrayEquals("spy".getBytes(StandardCharsets.UTF_8), result);
            // verify close() was called exactly once
            Mockito.verify(spy, Mockito.times(1)).close();
        }
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("IOException thrown from InputStream.close() is wrapped")
    void testIOExceptionOnClose() throws Exception {
        InputStream stream = new InputStream() {

            private final ByteArrayInputStream delegate = new ByteArrayInputStream("data".getBytes(StandardCharsets.UTF_8));

            @Override
            public int read() throws IOException {
                return delegate.read();
            }

            @Override
            public void close() throws IOException {
                throw new IOException("simulated close failure");
            }
        };
        ClassLoader loader = new TestClassLoader("valid.txt", stream);
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class, Answers.CALLS_REAL_METHODS)) {
            mocked.when(() -> ClassUtilities.getClassLoader(ClassUtilities.class)).thenReturn(loader);
            UncheckedIOException uio = assertThrows(UncheckedIOException.class, () -> ClassUtilities.loadResourceAsBytes("valid.txt"));
            assertTrue(uio.getCause() instanceof IOException);
            assertEquals("Error reading resource: valid.txt", uio.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("SecurityException from ClassLoader is propagated")
    void testSecurityExceptionPropagation() throws Exception {
        ClassLoader secLoader = new ClassLoader() {

            @Override
            public InputStream getResourceAsStream(String name) {
                throw new SecurityException("access denied for " + name);
            }
        };
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class, Answers.CALLS_REAL_METHODS)) {
            mocked.when(() -> ClassUtilities.getClassLoader(ClassUtilities.class)).thenReturn(secLoader);
            SecurityException se = assertThrows(SecurityException.class, () -> ClassUtilities.loadResourceAsBytes("secure.txt"));
            assertEquals("access denied for secure.txt", se.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Null ClassLoader leads to NullPointerException")
    void testNullClassLoader() {
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class, Answers.CALLS_REAL_METHODS)) {
            mocked.when(() -> ClassUtilities.getClassLoader(ClassUtilities.class)).thenReturn(null);
            NullPointerException npe = assertThrows(NullPointerException.class, () -> ClassUtilities.loadResourceAsBytes(SAMPLE_RESOURCE));
            // Message is from the dereference of null; we just assert that it is NPE.
            assertNotNull(npe.getMessage());
        }
    }
}
