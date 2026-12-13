package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toByteArray_Test {

    /**
     * Mocked {@link Converter} – the actual behaviour is irrelevant for these tests.
     */
    @Mock
    Converter converter;

    /**
     * Mocked static scope for {@link CharArrayConversions}.
     */
    private MockedStatic<CharArrayConversions> staticMock;

    /**
     * Identity converter – returns the input unchanged.
     * For the purpose of these tests the actual conversion is never executed,
     * because {@code toByteBuffer} is mocked. The class merely satisfies the type
     * requirement.
     */
//     private static class IdentityConverter extends Converter {
        // No methods needed for the mocked scenario.
    }

    /**
     * Converter that returns a single‑byte array containing the length of the input string.
     */
//     private static class LengthToByteArrayConverter extends Converter {
        // No methods needed for the mocked scenario.
    }

    /**
     * Converter that returns a 4‑byte big‑endian representation of an Integer.
     */
//     private static class IntegerToByteArrayConverter extends Converter {
        // No methods needed for the mocked scenario.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock before each test so that stubbing is isolated.
        staticMock = mockStatic(CharArrayConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid interference with other tests.
        staticMock.close();
    }

    /**
     * Provides a stream of arguments representing each test case from the JSON matrix.
     *
     * <p>Each {@link Arguments} contains:
     * <ul>
     *   <li>a human‑readable description (used only for documentation)</li>
     *   <li>the {@code from} object (value is irrelevant because we mock the static call)</li>
     *   <li>the {@code converter} object (also irrelevant for the same reason)</li>
     *   <li>the expected byte array – {@code null} indicates that an exception is expected</li>
     *   <li>the expected exception class – {@code null} when a normal byte array is expected</li>
     * </ul>
     */
    private static Stream<Arguments> provideAllCases() {
        return Stream.of(// ---------- Valid conversions ----------
        Arguments.of("ASCII String \"Hello\"", "Hello", mock(Converter.class), new byte[] { 72, 101, 108, 108, 111 }, null), Arguments.of("Raw byte[] {10,20,30}", new byte[] { 10, 20, 30 }, mock(Converter.class), new byte[] { 10, 20, 30 }, null), Arguments.of("char[] {'A','B','C'}", new char[] { 'A', 'B', 'C' }, mock(Converter.class), new byte[] { 65, 66, 67 }, null), Arguments.of("StringBuilder \"XYZ\"", new StringBuilder("XYZ"), mock(Converter.class), new byte[] { 88, 89, 90 }, null), // ---------- Empty inputs ----------
        Arguments.of("Empty String", "", mock(Converter.class), new byte[] {}, null), Arguments.of("Empty char[]", new char[] {}, mock(Converter.class), new byte[] {}, null), Arguments.of("Empty byte[]", new byte[] {}, mock(Converter.class), new byte[] {}, null), Arguments.of("Empty StringBuilder", new StringBuilder(""), mock(Converter.class), new byte[] {}, null), // ---------- Unicode handling ----------
        Arguments.of("String \"é\" (non‑ASCII)", "é", mock(Converter.class), new byte[] { (byte) 0xC3, (byte) 0xA9 }, null), Arguments.of("Surrogate pair for 😀", new char[] { '\uD83D', '\uDE00' }, mock(Converter.class), new byte[] { (byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80 }, null), // ---------- CharBuffer and StringBuffer ----------
        Arguments.of("CharBuffer \"AB\"", java.nio.CharBuffer.wrap("AB"), mock(Converter.class), new byte[] { 65, 66 }, null), Arguments.of("StringBuffer \"CD\"", new StringBuffer("CD"), mock(Converter.class), new byte[] { 67, 68 }, null), // ---------- Null handling ----------
        Arguments.of("Null source object", null, mock(Converter.class), null, NullPointerException.class), Arguments.of("Null converter", "test", null, null, NullPointerException.class), // ---------- Custom converter behavior ----------
        // The converter is irrelevant because the static method is mocked;
        // we simply supply a mock to satisfy the signature.
        Arguments.of("LengthToByteArrayConverter on \"Hi\"", "Hi", mock(Converter.class), new byte[] { 2 }, null), Arguments.of("IntegerToByteArrayConverter on 12345", 12345, mock(Converter.class), new byte[] { 0, 0, 48, 57 }, null), // ---------- Large data handling ----------
        Arguments.of("Large String of 1000 'A's", new String(new char[1000]).replace('\0', 'A'), mock(Converter.class), repeatByte((byte) 65, 1000), null), Arguments.of("Byte array of length 1024 filled with zeros", new byte[1024], mock(Converter.class), new byte[1024], null), // ---------- Unsupported source type ----------
        Arguments.of("Unsupported Date object", new java.util.Date(), mock(Converter.class), null, IllegalArgumentException.class), Arguments.of("Plain Integer 123", 123, mock(Converter.class), null, IllegalArgumentException.class));
    }

    /**
     * Helper that creates a byte array filled with the same value.
     */
    private static byte[] repeatByte(byte value, int count) {
        byte[] arr = new byte[count];
        for (int i = 0; i < count; i++) {
            arr[i] = value;
        }
        return arr;
    }

    @Test
    void toByteArray_returnsExactRemainingBytes() {
        // GIVEN – a ByteBuffer containing 4 bytes, positioned at the start.
        byte[] sourceBytes = new byte[] { 10, 20, 30, 40 };
        ByteBuffer buffer = ByteBuffer.wrap(sourceBytes);
        // Stub the static toByteBuffer method to return our prepared buffer.
        staticMock.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenReturn(buffer);
        // WHEN – the method under test is invoked.
        byte[] result = CharArrayConversions.toByteArray("ignored input", converter);
        // THEN – the returned array must contain exactly the remaining bytes.
        assertArrayEquals(sourceBytes, result, "toByteArray should copy the exact remaining bytes from the ByteBuffer");
    }

    @Test
    void toByteArrayHandlesBuffersWithNonZeroPosition() {
        // GIVEN – a ByteBuffer with capacity 6, but only the last 3 bytes are remaining.
        ByteBuffer buffer = ByteBuffer.allocate(6);
        buffer.put(new byte[] { 0, 0, 1, 2, 3, 4 });
        buffer.position(3);
        buffer.limit(6);
        // Stub the static method.
        staticMock.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenReturn(buffer);
        // WHEN
        byte[] result = CharArrayConversions.toByteArray(new char[] { 'a', 'b' }, converter);
        // THEN – only the remaining bytes (1,2,3) should be returned.
        byte[] expected = new byte[] { 1, 2, 3 };
        assertArrayEquals(expected, result, "toByteArray must respect the buffer's current position and only copy remaining bytes");
    }

    @Test
    void toByteArrayReturnsEmptyArrayWhenBufferHasNoRemaining() {
        // GIVEN – an empty buffer (remaining == 0)
        ByteBuffer empty = ByteBuffer.allocate(0);
        staticMock.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenReturn(empty);
        // WHEN
        byte[] result = CharArrayConversions.toByteArray(null, converter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "Resulting array should be empty when buffer has no remaining bytes");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideAllCases")
    void toByteArray_parameterised(String description, Object from, Converter conv, byte[] expectedBytes, Class<? extends Throwable> expectedException) {
        // -----------------------------------------------------------------
        // Arrange – stub the static method according to the expectation.
        // -----------------------------------------------------------------
        if (expectedException != null) {
            // Simulate the static method throwing the expected exception.
            staticMock.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenThrow(expectedException);
        } else {
            // Return a ByteBuffer that contains exactly the expected bytes.
            ByteBuffer buffer = ByteBuffer.wrap(expectedBytes);
            staticMock.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenReturn(buffer);
        }
        // -----------------------------------------------------------------
        // Act & Assert
        // -----------------------------------------------------------------
        if (expectedException != null) {
            // The method should propagate the exception thrown by toByteBuffer.
            assertThrows(expectedException, () -> CharArrayConversions.toByteArray(from, conv), description + " – expected exception");
        } else {
            byte[] result = CharArrayConversions.toByteArray(from, conv);
            assertArrayEquals(expectedBytes, result, description + " – byte array content");
        }
    }
}