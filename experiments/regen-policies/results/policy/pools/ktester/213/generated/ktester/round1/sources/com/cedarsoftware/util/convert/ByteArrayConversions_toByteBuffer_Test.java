package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toByteBuffer_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us via the @Mock annotation
        // Resetting ensures a clean state for each test
        reset(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify no unexpected interactions with the mock
        verifyNoMoreInteractions(mockConverter);
    }

    private static Stream<Arguments> validInputProvider() {
        return Stream.of(Arguments.of("Standard case: non‑empty array [0,1,2,3]", new byte[] { 0, 1, 2, 3 }), Arguments.of("Edge case: empty array []", new byte[0]), Arguments.of("Array with signed extremes [127, -128, 0, 1]", new byte[] { 127, -128, 0, 1 }), Arguments.of("Array with duplicate values [9,9,9]", new byte[] { 9, 9, 9 }));
    }

    @Test
    @DisplayName("toByteBuffer wraps a non‑empty byte array")
    void toByteBuffer_wrapsNonEmptyArray() {
        // GIVEN
        byte[] source = new byte[] { 10, 20, 30, 40 };
        // WHEN
        ByteBuffer result = ByteArrayConversions.toByteBuffer(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting ByteBuffer should not be null");
        assertEquals(source.length, result.remaining(), "ByteBuffer should have the same remaining bytes as the source array length");
        assertSame(source, result.array(), "ByteBuffer should be backed by the original byte array");
        // Spot‑check a few values
        assertEquals(source[0], result.get(0));
        assertEquals(source[3], result.get(3));
        // Verify that the converter was not used
        verifyNoInteractions(mockConverter);
    }

    @Test
    @DisplayName("toByteBuffer wraps an empty byte array")
    void toByteBuffer_wrapsEmptyArray() {
        // GIVEN
        byte[] source = new byte[0];
        // WHEN
        ByteBuffer result = ByteArrayConversions.toByteBuffer(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(0, result.remaining());
        assertSame(source, result.array());
        verifyNoInteractions(mockConverter);
    }

    @Test
    @DisplayName("toByteBuffer throws NullPointerException when source is null")
    void toByteBuffer_nullSource_throwsNPE() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toByteBuffer(source, mockConverter), "Calling toByteBuffer with a null source should throw NullPointerException");
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validInputProvider")
    @DisplayName("Valid inputs – ByteBuffer correctly wraps the supplied byte array")
    void toByteBuffer_validInputs(String description, byte[] source) {
        // WHEN
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, mockConverter);
        // THEN
        assertNotNull(buffer, "Buffer must not be null");
        assertSame(source, buffer.array(), "Buffer must be backed by the original array");
        assertEquals(0, buffer.position(), "Initial position must be 0");
        assertEquals(source.length, buffer.limit(), "Limit must equal array length");
        assertEquals(source.length, buffer.remaining(), "Remaining must equal array length");
        // Verify that the converter was never used
        verifyNoInteractions(mockConverter);
    }

    @Test
    @DisplayName("ClassCastException when source is a String")
    void toByteBuffer_stringInput_throwsClassCastException() {
        // GIVEN
        Object source = "not a byte array";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ByteArrayConversions.toByteBuffer(source, mockConverter), "A non‑byte[] source should cause a ClassCastException");
        verifyNoInteractions(mockConverter);
    }

    @Test
    @DisplayName("ClassCastException when source is an int[]")
    void toByteBuffer_intArrayInput_throwsClassCastException() {
        // GIVEN
        Object source = new int[] { 1, 2, 3 };
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ByteArrayConversions.toByteBuffer(source, mockConverter), "An int[] source should cause a ClassCastException");
        verifyNoInteractions(mockConverter);
    }

    @Test
    @DisplayName("Non‑null converter argument does not affect the result")
    void toByteBuffer_nonNullConverter_isIgnored() {
        // GIVEN
        byte[] source = new byte[] { 42, -5, 0 };
        // The mockConverter is already a non‑null mock
        // WHEN
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, mockConverter);
        // THEN
        assertNotNull(buffer);
        assertSame(source, buffer.array());
        assertEquals(0, buffer.position());
        assertEquals(source.length, buffer.limit());
        // Ensure the converter mock was never called
        verifyNoInteractions(mockConverter);
    }

    @Test
    @DisplayName("Mutating the returned ByteBuffer updates the original array")
    void toByteBuffer_mutationReflectsOriginalArray() {
        // GIVEN
        byte[] original = new byte[] { 9, 9, 9 };
        // WHEN
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(original, mockConverter);
        // mutate through the buffer
        buffer.put(0, (byte) 7);
        // THEN
        assertEquals(7, original[0], "Changing the buffer should modify the backing array");
        assertEquals(7, buffer.get(0), "Buffer should reflect the new value");
        verifyNoInteractions(mockConverter);
    }

    @Test
    @DisplayName("Changing the original array is visible through the ByteBuffer")
    void toByteBuffer_originalArrayChangeVisibleInBuffer() {
        // GIVEN
        byte[] original = new byte[] { 5, 6, 7 };
        // WHEN
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(original, mockConverter);
        // direct array mutation
        original[1] = (byte) 99;
        // THEN
        assertEquals(99, buffer.get(1), "Buffer must reflect modifications made directly to the array");
        verifyNoInteractions(mockConverter);
    }

    @Test
    @DisplayName("ByteBuffer reports correct structural properties")
    void toByteBuffer_structuralProperties() {
        // GIVEN
        byte[] source = new byte[] { 1, 2, 3, 4, 5 };
        // WHEN
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, mockConverter);
        // THEN
        assertEquals(5, buffer.capacity(), "Capacity must equal the length of the source array");
        assertEquals(0, buffer.position(), "Initial position must be 0");
        assertEquals(5, buffer.limit(), "Limit must equal the length of the source array");
        assertTrue(buffer.hasArray(), "Buffer should expose its backing array");
        assertEquals(0, buffer.arrayOffset(), "Array offset should be zero for a wrapped array");
        verifyNoInteractions(mockConverter);
    }
}
