package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_toByteArray_Test {

    private FastByteArrayOutputStream stream;

    /**
     * Simple holder for a parameterized test scenario.
     */
    private static class ExceptionScenario {

        final String description;

        final java.util.function.Consumer<FastByteArrayOutputStream> mutator;

        final Class<? extends Throwable> expectedException;

        ExceptionScenario(String description, java.util.function.Consumer<FastByteArrayOutputStream> mutator, Class<? extends Throwable> expectedException) {
            this.description = description;
            this.mutator = mutator;
            this.expectedException = expectedException;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to guarantee isolation.
        stream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        stream = null;
    }

    /**
     * Provides a pair of malformed internal states for {@code toByteArray()}.
     * Each entry contains a description, a lambda that mutates the stream,
     * and the expected exception class.
     */
    private static Stream<ExceptionScenario> exceptionScenarios() {
        return Stream.of(new ExceptionScenario("null internal buffer", s -> setPrivateField(s, "buf", null), NullPointerException.class), new ExceptionScenario("negative count", s -> setPrivateField(s, "count", -1), NegativeArraySizeException.class));
    }

    /**
     * Sets a private field on the given {@link FastByteArrayOutputStream} instance via reflection.
     *
     * @param target    the stream instance
     * @param fieldName the name of the private field
     * @param value     the value to set (may be {@code null})
     */
    private static void setPrivateField(FastByteArrayOutputStream target, String fieldName, Object value) {
        try {
            Field f = FastByteArrayOutputStream.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set field '" + fieldName + "' via reflection", e);
        }
    }

    @Test
    void toByteArrayOnEmptyStreamReturnsEmptyArray() {
        // Given: a newly created stream (already arranged in @BeforeEach)
        // When:
        byte[] result = stream.toByteArray();
        // Then:
        assertNotNull(result, "Resulting array must not be null");
        assertEquals(0, result.length, "Empty stream should yield an empty array");
        assertEquals(0, stream.size(), "Size of an empty stream must be zero");
    }

    @Test
    void toByteArrayReflectsWrittenDataAndMatchesSize() {
        // Given:
        byte[] data = "JUnit".getBytes();
        stream.write(data, 0, data.length);
        // When:
        byte[] result = stream.toByteArray();
        // Then:
        assertArrayEquals(data, result, "Returned array must contain the written bytes");
        assertEquals(data.length, result.length, "Returned array length must equal stream size");
        assertEquals(data.length, stream.size(), "Stream size must equal number of written bytes");
    }

    @Test
    void toByteArrayReturnsCopyNotReference()throws Exception {
        // Given:
        byte[] data = { 1, 2, 3, 4, 5 };
        stream.write(data);
        byte[] firstCopy = stream.toByteArray();
        // When: mutate the first copy
        firstCopy[0] = 99;
        // Then: a subsequent call must not reflect the mutation
        byte[] secondCopy = stream.toByteArray();
        assertEquals(1, secondCopy[0], "Internal buffer must not be affected by modifications to the returned array");
        // Also verify the original data is still intact
        assertArrayEquals(data, secondCopy, "Subsequent call should still return the original data");
    }

    @Test
    void toByteArrayAfterResetIsEmpty()throws Exception {
        // Given:
        stream.write("Some data".getBytes());
        assertTrue(stream.size() > 0, "Pre‑condition: stream must contain data");
        // When:
        stream.reset();
        byte[] result = stream.toByteArray();
        // Then:
        assertEquals(0, result.length, "After reset the returned array must be empty");
        assertEquals(0, stream.size(), "Stream size must be zero after reset");
    }

    @Test
    void toByteArrayHandlesPartialWritesCorrectly() {
        // Given:
        byte[] data = "PartialWrite".getBytes();
        // Write only a subset
        // "Partial"
        stream.write(data, 0, 7);
        // When:
        byte[] result = stream.toByteArray();
        // Then:
        assertArrayEquals(Arrays.copyOfRange(data, 0, 7), result, "Returned array must contain exactly the bytes that were written");
        assertEquals(7, result.length, "Returned array length must match the number of bytes written");
    }

    @Test
    void toByteArraySingleByteWrite() {
        // Given: write a single byte using write(int)
        // ASCII 'A'
        stream.write(65);
        // When:
        byte[] result = stream.toByteArray();
        // Then:
        assertArrayEquals(new byte[] { 65 }, result, "Array should contain the single written byte 65");
        assertEquals(1, result.length, "Array length must be 1");
        assertEquals(1, stream.size(), "Stream size must be 1 after a single byte write");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionScenarios")
    void toByteArrayExceptionScenarios(ExceptionScenario scenario) {
        // Given: manipulate internal state according to the scenario
        scenario.mutator.accept(stream);
        // When / Then: invoking toByteArray() must throw the expected exception
        assertThrows(scenario.expectedException, stream::toByteArray, "Expected " + scenario.expectedException.getSimpleName() + " when " + scenario.description);
    }
}