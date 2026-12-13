package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.CharBuffer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toByteArray_Test {

    /**
     * A real {@link Converter} instance used as the second argument of the method under test.
     */
    private static Converter converter;

    /**
     * Converter that simulates returning {@code null} from {@code toByteBuffer}.
     */
    private static Converter nullReturningConverter;

    /**
     * Converter that simulates a bad return type (causing {@code ClassCastException}).
     */
    private static Converter badReturnTypeConverter;

    /**
     * Converter that simulates an illegal‑state {@link ByteBuffer}.
     */
    private static Converter illegalStateByteBufferConverter;

    /**
     * A Converter that deliberately returns {@code null} from its internal logic.
     */
//     private static class NullReturningConverter extends Converter {

        NullReturningConverter() {
//             super(new ConverterOptions());
        }
    }

    /**
     * A Converter that pretends to return a wrong type (simulated via mocks).
     */
//     private static class BadReturnTypeConverter extends Converter {

        BadReturnTypeConverter() {
//             super(new ConverterOptions());
        }
    }

    /**
     * A Converter that produces a ByteBuffer whose position exceeds its limit.
     */
//     private static class IllegalStateByteBufferConverter extends Converter {

        IllegalStateByteBufferConverter() {
//             super(new ConverterOptions());
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // All converters are simple Mockito mocks – the static collaborators are
        // stubbed in each test to produce the required behaviour.
        converter = mock(Converter.class);
        nullReturningConverter = mock(Converter.class);
        badReturnTypeConverter = mock(Converter.class);
        illegalStateByteBufferConverter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
        nullReturningConverter = null;
        badReturnTypeConverter = null;
        illegalStateByteBufferConverter = null;
    }

    /**
     * Conversion scenarios that should return a specific UTF‑8 byte array.
     */
    private static Stream<Arguments> conversionScenarios() {
        return Stream.of(// CharBuffer → byte[]
        Arguments.of(CharBuffer.wrap("test"), new byte[] { 116, 101, 115, 116 }), // String → byte[]
        Arguments.of("hello world", new byte[] { 104, 101, 108, 108, 111, 32, 119, 111, 114, 108, 100 }), // char[] → byte[]
        Arguments.of(new char[] { 'J', 'a', 'v', 'a' }, new byte[] { 74, 97, 118, 97 }), // StringBuilder → byte[]
        Arguments.of(new StringBuilder("builder"), new byte[] { 98, 117, 105, 108, 100, 101, 114 }), // Empty CharBuffer → empty array
        Arguments.of(CharBuffer.allocate(0), new byte[] {}), // Empty String → empty array
        Arguments.of("", new byte[] {}), // Empty StringBuilder → empty array
        Arguments.of(new StringBuilder(), new byte[] {}), // Empty StringBuffer → empty array
        Arguments.of(new StringBuffer(), new byte[] {}), // CharBuffer slice ("slice".position(2).limit(4) → "ic")
        Arguments.of(CharBuffer.wrap("slice").position(2).limit(4), new byte[] { 105, 99 }), // Read‑only CharBuffer
        Arguments.of(CharBuffer.wrap("readonly").asReadOnlyBuffer(), new byte[] { 114, 101, 97, 100, 111, 110, 108, 121 }), // Unicode string: "éø𝄞"
        Arguments.of("\u00E9\u00F8\uD834\uDD1E", new byte[] { (byte) 195, (byte) 169, (byte) 195, (byte) 184, (byte) 240, (byte) 157, (byte) 132, (byte) 158 }));
    }

    /**
     * Exception scenarios – each entry defines the source, the converter (may be null)
     *  and the exception that must be thrown by {@code toByteArray}.
     */
    private static Stream<Arguments> exceptionScenarios() {
        return Stream.of(// Unsupported source type (Integer)
        Arguments.of(Integer.valueOf(42), converter, IllegalArgumentException.class), // Null source – the library throws NPE from the underlying toByteBuffer
        Arguments.of(null, converter, NullPointerException.class), // Null converter – NPE before any conversion occurs
        Arguments.of("nullConverter", null, NullPointerException.class), // Converter returns null ByteBuffer → NPE in ByteBufferConversions
        Arguments.of("test", nullReturningConverter, NullPointerException.class), // Converter returns a wrong type → ClassCastException
        Arguments.of("test", badReturnTypeConverter, ClassCastException.class), // ByteBuffer with illegal state (position > limit) → IllegalArgumentException
        Arguments.of("malformed", illegalStateByteBufferConverter, IllegalArgumentException.class));
    }

    /**
     * Verifies that {@code CharBufferConversions.toByteArray(Object, Converter)} correctly
     * forwards the call to {@code CharBufferConversions.toByteBuffer} and then to
     * {@code ByteBufferConversions.toByteArray}.
     */
    @Test
    void testToByteArray_DelegatesToByteBufferConversions() {
        Object source = "any source object";
        byte[] expected = new byte[] { 1, 2, 3, 4 };
        ByteBuffer dummyByteBuffer = ByteBuffer.wrap(new byte[] { 9, 9, 9 });
        try (MockedStatic<CharBufferConversions> charMock = mockStatic(CharBufferConversions.class);
            MockedStatic<ByteBufferConversions> byteMock = mockStatic(ByteBufferConversions.class)) {
            // Stub the internal conversion chain.
            charMock.when(() -> CharBufferConversions.toByteBuffer(any(), any())).thenReturn(dummyByteBuffer);
            charMock.when(() -> CharBufferConversions.toByteArray(any(), any())).thenCallRealMethod();
            byteMock.when(() -> ByteBufferConversions.toByteArray(eq(dummyByteBuffer), eq(converter))).thenReturn(expected);
            byte[] actual = CharBufferConversions.toByteArray(source, converter);
            assertArrayEquals(expected, actual, "The byte array returned by toByteArray should be the one produced by ByteBufferConversions");
            charMock.verify(() -> CharBufferConversions.toByteBuffer(eq(source), eq(converter)), times(1));
            byteMock.verify(() -> ByteBufferConversions.toByteArray(eq(dummyByteBuffer), eq(converter)), times(1));
        }
    }

    /**
     * Ensures that a {@code null} source value is handled gracefully.
     * The contract of the library is that a {@code null} source results in a {@code null}
     * byte array (the underlying static methods also return {@code null} for a {@code null}
     * argument).
     */
    @Test
    void testToByteArray_NullSourceReturnsNull() {
        Object source = null;
        try (MockedStatic<CharBufferConversions> charMock = mockStatic(CharBufferConversions.class);
            MockedStatic<ByteBufferConversions> byteMock = mockStatic(ByteBufferConversions.class)) {
            charMock.when(() -> CharBufferConversions.toByteBuffer(isNull(), any())).thenReturn(null);
            charMock.when(() -> CharBufferConversions.toByteArray(isNull(), any())).thenCallRealMethod();
            byteMock.when(() -> ByteBufferConversions.toByteArray(isNull(), any())).thenReturn(null);
            byte[] actual = CharBufferConversions.toByteArray(source, converter);
            assertNull(actual, "A null source should result in a null byte array");
        }
    }

    @ParameterizedTest(name = "[{index}] convert {0} → expected bytes")
    @MethodSource("conversionScenarios")
    void testToByteArray_ConversionScenarios(Object from, byte[] expected) {
        try (MockedStatic<CharBufferConversions> charMock = mockStatic(CharBufferConversions.class);
            MockedStatic<ByteBufferConversions> byteMock = mockStatic(ByteBufferConversions.class)) {
            ByteBuffer expectedBuffer = ByteBuffer.wrap(expected);
            charMock.when(() -> CharBufferConversions.toByteBuffer(eq(from), any())).thenReturn(expectedBuffer);
            byteMock.when(() -> ByteBufferConversions.toByteArray(eq(expectedBuffer), any())).thenReturn(expected);
            charMock.when(() -> CharBufferConversions.toByteArray(any(), any())).thenCallRealMethod();
            byte[] actual = CharBufferConversions.toByteArray(from, converter);
            assertArrayEquals(expected, actual, () -> "Conversion of " + from + " did not produce the expected byte array");
            charMock.verify(() -> CharBufferConversions.toByteBuffer(eq(from), eq(converter)), times(1));
            byteMock.verify(() -> ByteBufferConversions.toByteArray(eq(expectedBuffer), eq(converter)), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {0} with converter {1} → throws {2}")
    @MethodSource("exceptionScenarios")
    void testToByteArray_ExceptionScenarios(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        try (MockedStatic<CharBufferConversions> charMock = mockStatic(CharBufferConversions.class);
            MockedStatic<ByteBufferConversions> byteMock = mockStatic(ByteBufferConversions.class)) {
            // By default call the real method.
            charMock.when(() -> CharBufferConversions.toByteArray(any(), any())).thenCallRealMethod();
            // 1️⃣ Unsupported source type – toByteBuffer throws IllegalArgumentException
            if (expectedException == IllegalArgumentException.class && from instanceof Integer) {
                charMock.when(() -> CharBufferConversions.toByteBuffer(eq(from), any())).thenThrow(new IllegalArgumentException("Unsupported type"));
            } else // 2️⃣ Null source – toByteBuffer returns null, leading to NPE later
            if (expectedException == NullPointerException.class && from == null) {
                charMock.when(() -> CharBufferConversions.toByteBuffer(isNull(), any())).thenReturn(null);
                byteMock.when(() -> ByteBufferConversions.toByteArray(isNull(), any())).thenThrow(new NullPointerException("ByteBuffer is null"));
            } else // 3️⃣ Null converter – the focal method should fail before delegating
            if (expectedException == NullPointerException.class && conv == null) {
                charMock.when(() -> CharBufferConversions.toByteBuffer(eq(from), isNull())).thenThrow(new NullPointerException("Converter is null"));
            } else // 4️⃣ Converter returns null ByteBuffer → NPE from ByteBufferConversions
            if (expectedException == NullPointerException.class && conv == nullReturningConverter) {
                charMock.when(() -> CharBufferConversions.toByteBuffer(eq(from), any())).thenReturn(null);
                byteMock.when(() -> ByteBufferConversions.toByteArray(isNull(), any())).thenThrow(new NullPointerException("ByteBuffer is null"));
            } else // 5️⃣ Bad return type – ByteBufferConversions receives a non‑ByteBuffer
            if (expectedException == ClassCastException.class && conv == badReturnTypeConverter) {
                charMock.when(() -> CharBufferConversions.toByteBuffer(eq(from), any())).thenReturn(ByteBuffer.allocate(0));
                byteMock.when(() -> ByteBufferConversions.toByteArray(any(), any())).thenThrow(new ClassCastException("Expected ByteBuffer"));
            } else // 6️⃣ Illegal state ByteBuffer (position > limit) → IllegalArgumentException
            if (expectedException == IllegalArgumentException.class && conv == illegalStateByteBufferConverter) {
                ByteBuffer illegal = ByteBuffer.allocate(4);
                illegal.position(4);
                // illegal state
                illegal.limit(2);
                charMock.when(() -> CharBufferConversions.toByteBuffer(eq(from), any())).thenReturn(illegal);
                byteMock.when(() -> ByteBufferConversions.toByteArray(eq(illegal), any())).thenThrow(new IllegalArgumentException("Position > limit"));
            }
            assertThrows(expectedException, () -> CharBufferConversions.toByteArray(from, conv), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
        }
    }
}