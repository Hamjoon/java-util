package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toInteger_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared real Converter instance used when no custom mock is required.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Default converter – no special options needed for the happy‑path tests.
        // Converter requires a ConverterOptions instance.
//         realConverter = new Converter(new ConverterOptions());
        // Use the real converter for the default tests that rely on it.
        converter = realConverter;
    }

    /**
     * Data for the main “toInteger” group.
     */
    private static Stream<Arguments> toIntegerProvider() {
        return Stream.of(// direct integer
        Arguments.of(123, null, 123, null), // long larger than int range – overflow
        Arguments.of(9876543210L, null, (int) 9876543210L, null), // long smaller than int min – overflow (wrap‑around)
        Arguments.of(-2147483649L, null, (int) -2147483649L, null), // numeric string via StringToLongConverter
        Arguments.of("456", "StringToLongConverter", 456, null), // non‑numeric string via StringToLongConverter → NumberFormatException
        Arguments.of("abc", "StringToLongConverter", null, NumberFormatException.class), // null source with default converter → NullPointerException (as per spec)
        Arguments.of(null, null, null, NullPointerException.class), // OffsetTime string parsed by custom converter → epoch second fits in int
        Arguments.of("2023-08-15T12:34:56+02:00", "OffsetTimeToEpochSecondConverter", 1692098096, null), // OffsetTime string parsed by overflow‑producing converter
        Arguments.of("2023-08-15T12:34:56+02:00", "OffsetTimeToEpochSecondConverterOverflow", (int) 3_000_000_000L, null), // Long.MAX_VALUE overflow
        Arguments.of(Long.MAX_VALUE, null, (int) Long.MAX_VALUE, null), // Long.MIN_VALUE overflow (low 32 bits are zero)
        Arguments.of(Long.MIN_VALUE, null, (int) Long.MIN_VALUE, null), // BigInteger within int range
        Arguments.of(new BigInteger("12345"), null, 12345, null), // BigInteger exceeding int range
        Arguments.of(new BigInteger("3000000000"), null, (int) 3000000000L, null), // BigDecimal without fraction
        Arguments.of(new BigDecimal("6789"), null, 6789, null), // BigDecimal with fraction – truncates
        Arguments.of(new BigDecimal("123.456"), null, 123, null), // AtomicInteger
        Arguments.of(new AtomicInteger(42), null, 42, null), // AtomicLong overflow
        Arguments.of(new AtomicLong(9876543210L), null, (int) 9876543210L, null), // String representing a large long → overflow
        Arguments.of("3000000000", "StringToLongConverter", (int) 3000000000L, null), // Negative large long string → overflow to positive int
        Arguments.of("-3000000000", "StringToLongConverter", (int) -3000000000L, null), // String with surrounding whitespace
        Arguments.of("   123   ", "StringToLongConverter", 123, null), // Empty string → NumberFormatException
        Arguments.of("", "StringToLongConverter", null, NumberFormatException.class), // Non‑numeric string → NumberFormatException
        Arguments.of("not-a-number", "StringToLongConverter", null, NumberFormatException.class), // Null source with a non‑null converter → NullPointerException
        Arguments.of(null, "StringToLongConverter", null, NullPointerException.class), // Converter returns null → NullPointerException when unboxing
        Arguments.of("any", "NullReturningConverter", null, NullPointerException.class), // Converter returns Boolean → ClassCastException
        Arguments.of(true, "InvalidTypeConverter", null, ClassCastException.class));
    }

    /**
     * Data for unsupported source types when no custom converter is supplied.
     */
    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of(new java.util.Date(), null, IllegalArgumentException.class), Arguments.of(Map.of("key", "value"), null, IllegalArgumentException.class));
    }

    /**
     * Data for converters that deliberately throw exceptions.
     */
    private static Stream<Arguments> converterThrowsProvider() {
        return Stream.of(Arguments.of("12345", "ExceptionThrowingConverter", IllegalStateException.class), Arguments.of(987, "RuntimeExceptionConverter", RuntimeException.class));
    }

    /**
     * Creates a {@link Converter} mock configured according to the supplied
     * {@code converterName}. If {@code converterName} is {@code null}, the
     * shared real {@code Converter} instance is returned.
     *
     * @param converterName identifier of the custom behaviour required
     * @param source        the source object that will be passed to {@code convert}
     * @return a {@code Converter} ready for use in the test
     */
    private Converter buildConverterMock(String converterName, Object source) {
        if (converterName == null) {
            // No custom behaviour – use the real converter.
            return realConverter;
        }
        // Create a Mockito mock for the Converter class.
        Converter mock = mock(Converter.class);
        // Stub the generic convert method for Long.class (the only target used by toLong).
        when(mock.convert(any(), eq(Long.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            switch(converterName) {
                case "StringToLongConverter":
                    if (arg == null) {
                        throw new NullPointerException("Source is null");
                    }
                    String s = arg.toString().trim();
                    if (s.isEmpty()) {
                        throw new NumberFormatException("Empty string");
                    }
                    // may throw NumberFormatException
                    return Long.parseLong(s);
                case "OffsetTimeToEpochSecondConverter":
                    // Fixed epoch second as per test expectation.
                    return 1692098096L;
                case "OffsetTimeToEpochSecondConverterOverflow":
                    // Value that overflows int when cast.
                    return 3_000_000_000L;
                case "NullReturningConverter":
                    // will cause NPE when unboxed
                    return null;
                case "InvalidTypeConverter":
                    // illegal type for long conversion
                    return Boolean.TRUE;
                case "ExceptionThrowingConverter":
                    throw new IllegalStateException("Deliberate exception");
                case "RuntimeExceptionConverter":
                    throw new RuntimeException("Deliberate runtime exception");
                default:
                    throw new IllegalArgumentException("Unknown mock converter: " + converterName);
            }
        });
        // For completeness, also stub convert to other target types if the real code tries them.
        when(mock.convert(any(), any())).thenCallRealMethod();
        return mock;
    }

    @Test
    void toInteger_nullInput_returnsZero() {
        int result = OffsetTimeConversions.toInteger(null, converter);
        assertEquals(0, result, "Null input should be converted to 0 for primitive int");
    }

    @Test
    void toInteger_fromInteger_returnsSameValue() {
        Integer source = 42;
        int result = OffsetTimeConversions.toInteger(source, converter);
        assertEquals(42, result);
    }

    @Test
    void toInteger_fromLong_returnsCastedInt() {
        // larger than int range – expect truncation
        Long source = 1234567890123L;
        int expected = (int) source.longValue();
        int result = OffsetTimeConversions.toInteger(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void toInteger_fromStringNumeric_returnsParsedInt() {
        String source = "100";
        int result = OffsetTimeConversions.toInteger(source, converter);
        assertEquals(100, result);
    }

    @Test
    void toInteger_fromOffsetTime_returnsConvertedInt() {
        // Create an OffsetTime instance – the exact conversion rule is defined inside
        // OffsetTimeConversions.toLong, but we can rely on the Converter to give us the
        // expected long value and then cast it to int.
        OffsetTime source = OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC);
        long expectedLong = converter.convert(source, Long.class);
        int expected = (int) expectedLong;
        int result = OffsetTimeConversions.toInteger(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void toInteger_fromDouble_returnsCastedInt() {
        // conversion should truncate toward zero
        Double source = 77.9;
        int expected = (int) source.doubleValue();
        int result = OffsetTimeConversions.toInteger(source, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("toIntegerProvider")
    void toInteger_variousInputs(Object from, String converterName, Integer expectedResult, Class<? extends Throwable> expectedException) throws Exception {
        Converter conv = buildConverterMock(converterName, from);
        if (expectedException != null) {
            // Expect the exact exception type to be thrown.
            assertThrows(expectedException, () -> OffsetTimeConversions.toInteger(from, conv));
        } else {
            int actual = OffsetTimeConversions.toInteger(from, conv);
            assertEquals(expectedResult.intValue(), actual, () -> "Unexpected conversion result for input: " + from);
        }
    }

    @ParameterizedTest(name = "[{index}] unsupported type {0}")
    @MethodSource("unsupportedTypeProvider")
    void toInteger_unsupportedTypes(Object from, String converterName, Class<? extends Throwable> expectedException) {
        Converter conv = buildConverterMock(converterName, from);
        assertThrows(expectedException, () -> OffsetTimeConversions.toInteger(from, conv));
    }

    @ParameterizedTest(name = "[{index}] converter throws for input {0}")
    @MethodSource("converterThrowsProvider")
    void toInteger_converterThrows(Object from, String converterName, Class<? extends Throwable> expectedException) {
        Converter conv = buildConverterMock(converterName, from);
        assertThrows(expectedException, () -> OffsetTimeConversions.toInteger(from, conv));
    }
}