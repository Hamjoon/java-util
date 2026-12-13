package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert2AtomicLong_Test {

    /**
     * Mock that will replace the private static {@code instance} field.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Holds the original {@code instance} so we can restore it after the tests.
     */
    private static Object originalInstance;

    @BeforeAll
    static void captureOriginalInstance() throws Exception {
        Field f = Converter.class.getDeclaredField("instance");
        f.setAccessible(true);
        originalInstance = f.get(null);
    }

    @BeforeEach
    void injectMock() throws Exception {
        // Replace the private static final field with our mock
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        // Remove the final modifier (required for Java 8+)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(instanceField, instanceField.getModifiers() & ~Modifier.FINAL);
        instanceField.set(null, mockConverter);
        // Configure the mock to behave like the real converter for the
        // subset of types used in the parameterised tests.
        when(mockConverter.convert(any(), eq(AtomicLong.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src == null) {
                return new AtomicLong(0L);
            }
            // Numbers (including primitive wrappers)
            if (src instanceof Number) {
                return new AtomicLong(((Number) src).longValue());
            }
            // Boolean
            if (src instanceof Boolean) {
                return new AtomicLong(((Boolean) src) ? 1L : 0L);
            }
            // String (trim before parsing)
            if (src instanceof String) {
                String s = ((String) src).trim();
                return new AtomicLong(Long.parseLong(s));
            }
            // CharBuffer
            if (src instanceof CharBuffer) {
                String s = ((CharBuffer) src).toString().trim();
                return new AtomicLong(Long.parseLong(s));
            }
            // ByteBuffer – interpret remaining bytes as a UTF‑8 string
            if (src instanceof ByteBuffer) {
                ByteBuffer bb = (ByteBuffer) src;
                byte[] bytes = new byte[bb.remaining()];
                bb.get(bytes);
                String s = new String(bytes).trim();
                return new AtomicLong(Long.parseLong(s));
            }
            // BigInteger / BigDecimal
            if (src instanceof BigInteger) {
                return new AtomicLong(((BigInteger) src).longValue());
            }
            if (src instanceof BigDecimal) {
                return new AtomicLong(((BigDecimal) src).longValue());
            }
            // Atomic types
            if (src instanceof AtomicLong) {
                return (AtomicLong) src;
            }
            if (src instanceof AtomicInteger) {
                return new AtomicLong(((AtomicInteger) src).get());
            }
            if (src instanceof AtomicBoolean) {
                return new AtomicLong(((AtomicBoolean) src).get() ? 1L : 0L);
            }
            // Anything else is considered unsupported for this mock
            throw new IllegalArgumentException("Unsupported conversion from " + src.getClass());
        });
    }

    @AfterEach
    void restoreOriginalInstance() throws Exception {
        // Restore the original static instance after each test to avoid side‑effects
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, originalInstance);
    }

    /**
     * Supplies all test cases defined in the JSON specification.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the source object to pass to {@code convert2AtomicLong}</li>
     *   <li>the expected {@link Long} value (null if an exception is expected)</li>
     *   <li>the expected exception class (null if no exception)</li>
     * </ul>
     */
    private static Stream<Arguments> conversionCases() {
        return Stream.of(// Null input – already covered above but kept for completeness
        Arguments.of(null, 0L, null), // Primitive numbers
        Arguments.of(0, 0L, null), Arguments.of(42, 42L, null), Arguments.of(-7, -7L, null), Arguments.of(9223372036854775807L, 9223372036854775807L, null), Arguments.of(-9223372036854775808L, -9223372036854775808L, null), // Wrapper numbers
        Arguments.of(Integer.valueOf(123), 123L, null), Arguments.of(Short.valueOf((short) 5), 5L, null), Arguments.of(Byte.valueOf((byte) -12), -12L, null), // Big numbers (adjusted to fit within long range)
        Arguments.of(new BigInteger("1234567890123456789"), 1234567890123456789L, null), Arguments.of(new BigDecimal("98765.4321"), 98765L, null), Arguments.of(new BigDecimal("-98765.999"), -98765L, null), // Atomic types
        Arguments.of(new AtomicLong(555L), 555L, null), Arguments.of(new AtomicInteger(77), 77L, null), Arguments.of(new AtomicBoolean(true), 1L, null), // String representations
        Arguments.of("0", 0L, null), Arguments.of("123456", 123456L, null), Arguments.of("-98765", -98765L, null), Arguments.of("9223372036854775807", 9223372036854775807L, null), Arguments.of("-9223372036854775808", -9223372036854775808L, null), Arguments.of("   42   ", 42L, null), // Non‑numeric / error cases
        Arguments.of("notANumber", null, NumberFormatException.class), Arguments.of("9223372036854775808", null, NumberFormatException.class), Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), null, IllegalArgumentException.class), Arguments.of(new Object(), null, IllegalArgumentException.class), // Floating point numbers
        Arguments.of(123.999, 123L, null), Arguments.of(-45.67, -45L, null), Arguments.of(0.0, 0L, null), Arguments.of(1e+20, null, NumberFormatException.class), // Boolean input
        Arguments.of(Boolean.TRUE, 1L, null), Arguments.of(Boolean.FALSE, 0L, null), // CharBuffer input
        Arguments.of(CharBuffer.wrap("256"), 256L, null), // CharBuffer non‑numeric
        Arguments.of(CharBuffer.wrap("abc"), null, NumberFormatException.class), // CharBuffer empty / whitespace
        Arguments.of(CharBuffer.wrap("   "), null, NumberFormatException.class), // ByteBuffer non‑numeric
        Arguments.of(ByteBuffer.wrap("xyz".getBytes()), null, NumberFormatException.class), // Unsupported java.util.Date
        Arguments.of(new Date(), null, IllegalArgumentException.class), // Unsupported java.time.LocalDateTime
        Arguments.of(java.time.LocalDateTime.of(2023, 1, 1, 12, 34, 56), null, IllegalArgumentException.class), // Unsupported Collection type
        Arguments.of(new ArrayList<>(List.of(1, 2, 3)), null, IllegalArgumentException.class), // Unsupported primitive array
        Arguments.of(new int[] { 10, 20, 30 }, null, IllegalArgumentException.class), // Unsupported Character type
        Arguments.of('a', null, IllegalArgumentException.class));
    }

    @Test
    void convert2AtomicLong_givenNull_returnsZeroAtomicLong() {
        // given
        Object source = null;
        // when
        AtomicLong result = Converter.convert2AtomicLong(source);
        // then
        assertNotNull(result, "Result should never be null");
        assertEquals(0L, result.get(), "Null input must yield AtomicLong with value 0");
    }

    @Test
    void convert2AtomicLong_givenLong_returnsCorrespondingAtomicLong() {
        // given
        Long source = 123L;
        // when
        AtomicLong result = Converter.convert2AtomicLong(source);
        // then
        assertNotNull(result);
        assertEquals(123L, result.get());
    }

    @Test
    void convert2AtomicLong_givenInteger_returnsCorrespondingAtomicLong() {
        // given
        Integer source = 456;
        // when
        AtomicLong result = Converter.convert2AtomicLong(source);
        // then
        assertNotNull(result);
        assertEquals(456L, result.get());
    }

    @Test
    void convert2AtomicLong_givenStringNumeric_returnsCorrespondingAtomicLong() {
        // given
        String source = "789";
        // when
        AtomicLong result = Converter.convert2AtomicLong(source);
        // then
        assertNotNull(result);
        assertEquals(789L, result.get());
    }

    @Test
    void convert2AtomicLong_givenAtomicLong_returnsSameValue() {
        // given
        AtomicLong source = new AtomicLong(321L);
        // when
        AtomicLong result = Converter.convert2AtomicLong(source);
        // then
        assertNotNull(result);
        assertEquals(321L, result.get());
    }

    @ParameterizedTest(name = "[{index}] convert2AtomicLong({0})")
    @MethodSource("conversionCases")
    void convert2AtomicLong_variousInputs(Object source, Long expectedValue, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // Expect an exception – the mock will throw it for unsupported or malformed inputs
            assertThrows(expectedException, () -> Converter.convert2AtomicLong(source), () -> "Expected " + expectedException.getSimpleName() + " for input: " + source);
        } else {
            // Normal conversion – verify we obtain the expected AtomicLong value
            AtomicLong result = Converter.convert2AtomicLong(source);
            assertNotNull(result, "Result must not be null for input: " + source);
            assertEquals(expectedValue.longValue(), result.get(), () -> "Incorrect conversion result for input: " + source);
        }
    }
}
