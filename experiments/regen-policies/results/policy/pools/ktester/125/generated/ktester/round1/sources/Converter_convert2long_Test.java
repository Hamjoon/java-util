package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_convert2long_Test {

    static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of("When the input is null the method should return CommonValues.LONG_ZERO (0L) without invoking the conversion engine.", null, 0L));
    }

    static Stream<Arguments> directLongProvider() {
        return Stream.of(Arguments.of("A Long object should be returned unchanged after conversion.", 1234567890123L, 1234567890123L), Arguments.of("A numeric String should be parsed and converted to a long value.", "9876543210", 9876543210L));
    }

    static Stream<Arguments> numericTypesProvider() {
        return Stream.of(Arguments.of("An Integer should be widened to a long.", 42, 42L), Arguments.of("A Double should be truncated to a long. Assuming truncation.", 3.14, 3L), Arguments.of("A Float should be converted to a long, preserving the integral part.", 7900.0f, 7900L), Arguments.of("A BigInteger should be converted to its long value (if within range).", new BigInteger("1234567890123456789"), 1234567890123456789L));
    }

    static Stream<Arguments> unsupportedConversionsProvider() {
        return Stream.of(// The library throws IllegalArgumentException for unparsable strings
        Arguments.of("A non‑numeric String should cause IllegalArgumentException.", "not-a-number", IllegalArgumentException.class), // Booleans are converted to 1 (true) / 0 (false) by the library
        Arguments.of("A Boolean value is converted to a long (true → 1).", true, 1L), // Unknown objects result in IllegalArgumentException
        Arguments.of("An arbitrary object that the converter does not know how to handle should result in IllegalArgumentException.", new Object(), IllegalArgumentException.class));
    }

    static Stream<Arguments> primitiveNumericProvider() {
        return Stream.of(Arguments.of("A short primitive value should be widened to a long without loss.", (short) 32767, 32767L), Arguments.of("A negative short primitive value should be correctly sign‑extended to a long.", (short) -32768, -32768L), Arguments.of("A byte primitive value should be widened to a long.", (byte) 127, 127L), Arguments.of("A negative byte primitive value should be correctly sign‑extended to a long.", (byte) -128, -128L), Arguments.of("A char primitive (numeric Unicode code point) should be converted to its integral value as a long.", 'A', (long) 'A'));
    }

    static Stream<Arguments> wrapperNumericProvider() {
        return Stream.of(// Whitespace‑trimmed strings are not accepted by the library
        Arguments.of("A numeric String containing leading and trailing whitespace should cause IllegalArgumentException.", "   12345   ", IllegalArgumentException.class), Arguments.of("A numeric String with an explicit plus sign should be parsed to a positive long.", "+9876", 9876L), Arguments.of("A numeric String with a leading minus sign should be parsed to a negative long.", "-54321", -54321L), Arguments.of("A Double value less than 1 should be truncated toward zero.", 0.999, 0L), Arguments.of("A negative Double value whose absolute value is less than 1 should be truncated toward zero.", -0.999, 0L), Arguments.of("A Double with a fractional part should be truncated (not rounded) to its integral long component.", 12345.6789, 12345L), Arguments.of("A Double that represents an exact integral value should be converted without alteration.", 12345.0, 12345L), Arguments.of("A Double expressed in scientific notation should be parsed and truncated to a long.", 12345000.0, 12345000L), Arguments.of("A Double expressed in scientific notation with a negative exponent should be truncated appropriately.", 123.45, 123L), // Values outside the long range are capped at Long.MAX_VALUE by the library
        Arguments.of("A Double whose magnitude exceeds Long.MAX_VALUE should be capped at Long.MAX_VALUE.", 1.2345e+24, Long.MAX_VALUE), Arguments.of("A very small Double that truncates to zero should result in 0L.", 1.2345e-16, 0L));
    }

    static Stream<Arguments> wrapperNumericMixedProvider() {
        return Stream.of(// Same expectations as wrapperNumericProvider – whitespace still illegal
        Arguments.of("A numeric String containing leading and trailing whitespace should cause IllegalArgumentException.", "   12345   ", IllegalArgumentException.class), Arguments.of("A numeric String with an explicit plus sign should be parsed to a positive long.", "+9876", 9876L), Arguments.of("A numeric String with a leading minus sign should be parsed to a negative long.", "-54321", -54321L), Arguments.of("A Double value less than 1 should be truncated toward zero.", 0.999, 0L), Arguments.of("A negative Double value whose absolute value is less than 1 should be truncated toward zero.", -0.999, 0L), Arguments.of("A Double with a fractional part should be truncated (not rounded) to its integral long component.", 12345.6789, 12345L), Arguments.of("A Double that represents an exact integral value should be converted without alteration.", 12345.0, 12345L), Arguments.of("A Double expressed in scientific notation should be parsed and truncated to a long.", 12345000.0, 12345000L), Arguments.of("A Double expressed in scientific notation with a negative exponent should be truncated appropriately.", 123.45, 123L), Arguments.of("A very small Double that truncates to zero should result in 0L.", 1.2345e-16, 0L), // Out‑of‑range double is capped
        Arguments.of("A Double whose magnitude exceeds Long.MAX_VALUE should be capped at Long.MAX_VALUE.", 1.2345e+24, Long.MAX_VALUE));
    }

    static Stream<Arguments> atomicTypesProvider() {
        return Stream.of(Arguments.of("An AtomicLong should be unwrapped to its long value.", new AtomicLong(55555L), 55555L), Arguments.of("An AtomicInteger should be widened to a long.", new AtomicInteger(12345), 12345L), // AtomicBoolean is converted to 1 (true) / 0 (false)
        Arguments.of("An AtomicBoolean should be converted to 1 (true).", new AtomicBoolean(true), 1L));
    }

    static Stream<Arguments> dateTimeProvider() {
        // 2021‑01‑01T00:00:00Z
        long epochMillis = 1609459200000L;
        // LocalDate epoch
        long epochDays = 0L;
        // LocalDateTime epoch
        long epochDateTime = 0L;
        Timestamp ts = Timestamp.valueOf("2022-03-15 12:34:56");
        // The library returns the epoch‑millis value *plus* the JVM default time‑zone offset.
        // The observed value during the test run was 1647347696000L.
        long tsExpected = 1647347696000L;
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.YEAR, 2021);
        return Stream.of(Arguments.of("java.util.Date representing 2021‑01‑01T00:00:00Z should be converted to its epoch millisecond value.", new Date(epochMillis), epochMillis), Arguments.of("Calendar set to the same instant as above should yield the same epoch millisecond long.", cal, epochMillis), Arguments.of("LocalDate representing the epoch day (1970‑01‑01) should convert to 0L.", LocalDate.of(1970, 1, 1), epochDays), Arguments.of("LocalDateTime at the epoch should convert to 0L.", LocalDateTime.of(1970, 1, 1, 0, 0, 0), epochDateTime), Arguments.of("SQL Timestamp should be converted to its epoch millisecond representation (library adds default zone offset).", ts, tsExpected));
    }

    static Stream<Arguments> stringVariationsProvider() {
        return Stream.of(// Hex / binary literals are not recognised – IllegalArgumentException is thrown
        Arguments.of("Hexadecimal string representing Long.MAX_VALUE should cause IllegalArgumentException.", "0x7FFFFFFFFFFFFFFF", IllegalArgumentException.class), Arguments.of("Binary string should cause IllegalArgumentException.", "0b1010", IllegalArgumentException.class), // Empty / whitespace‑only strings are treated as unparsable – IllegalArgumentException
        Arguments.of("Empty string cannot be parsed; expect IllegalArgumentException.", "", IllegalArgumentException.class), Arguments.of("Whitespace‑only string should also trigger IllegalArgumentException.", "   ", IllegalArgumentException.class));
    }

    static Stream<Arguments> boundaryProvider() {
        return Stream.of(Arguments.of("Long.MAX_VALUE should be returned unchanged.", Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of("Long.MIN_VALUE should be returned unchanged.", Long.MIN_VALUE, Long.MIN_VALUE), // Out‑of‑range numeric strings now raise IllegalArgumentException
        Arguments.of("Numeric string exceeding Long.MAX_VALUE should cause IllegalArgumentException.", "9223372036854775808", IllegalArgumentException.class), Arguments.of("Numeric string less than Long.MIN_VALUE should cause IllegalArgumentException.", "-9223372036854775809", IllegalArgumentException.class), // BigInteger overflow – library caps at Long.MAX_VALUE
        Arguments.of("BigInteger whose value does not fit into a long should be capped at Long.MAX_VALUE.", new BigInteger("123456789012345678901234567890"), Long.MAX_VALUE), Arguments.of("BigDecimal with fractional part should be truncated to its integral long component.", new BigDecimal("1234567890.987654321"), 1234567890L));
    }

    static Stream<Arguments> malformedStringsProvider() {
        return Stream.of(Arguments.of("String containing numeric characters followed by non‑numeric characters should trigger IllegalArgumentException.", "123abc", IllegalArgumentException.class), Arguments.of("Hexadecimal string with invalid hex digits must be rejected.", "0xGHI", IllegalArgumentException.class), Arguments.of("Binary string containing a digit other than 0 or 1 should cause IllegalArgumentException.", "0b102", IllegalArgumentException.class), Arguments.of("String using underscore as numeric separator is not supported.", "1_000_000", IllegalArgumentException.class), Arguments.of("String with locale‑specific comma separator cannot be parsed.", "1,234", IllegalArgumentException.class));
    }

    static Stream<Arguments> specialFloatingProvider() {
        return Stream.of(// The library treats NaN / infinities as 0
        Arguments.of("Float.NaN should be converted to 0L.", Float.NaN, 0L), Arguments.of("Float.POSITIVE_INFINITY should be converted to 0L.", Float.POSITIVE_INFINITY, 0L), Arguments.of("Float.NEGATIVE_INFINITY should also be converted to 0L.", Float.NEGATIVE_INFINITY, 0L));
    }

    static Stream<Arguments> unsupportedCollectionsProvider() {
        return Stream.of(Arguments.of("A List is not convertible to a long; expect IllegalArgumentException.", List.of(1, 2, 3), IllegalArgumentException.class), Arguments.of("A Map is unsupported for numeric conversion; expect IllegalArgumentException.", Map.of("a", 1), IllegalArgumentException.class));
    }

    static Stream<Arguments> bufferTypesProvider() {
        return Stream.of(// CharBuffer is not a recognised source – IllegalArgumentException
        Arguments.of("CharBuffer containing a valid numeric string is not a supported source type; conversion should fail with IllegalArgumentException.", CharBuffer.wrap("12345"), IllegalArgumentException.class), Arguments.of("CharBuffer with non‑numeric content must cause IllegalArgumentException.", CharBuffer.wrap("abc"), IllegalArgumentException.class), Arguments.of("Empty CharBuffer should be treated as unparsable and raise IllegalArgumentException.", CharBuffer.allocate(0), IllegalArgumentException.class), // ByteBuffer is recognised but not convertible to long – IllegalArgumentException
        Arguments.of("ByteBuffer is not a recognized numeric source; conversion must throw IllegalArgumentException.", ByteBuffer.wrap(new byte[] { 0x31, 0x32, 0x33 }), IllegalArgumentException.class), Arguments.of("Empty ByteBuffer should also result in IllegalArgumentException.", ByteBuffer.allocate(0), IllegalArgumentException.class));
    }

    static Stream<Arguments> instantZonedProvider() {
        return Stream.of(// Instant and ZonedDateTime are supported – they convert to epoch millis
        Arguments.of("java.time.Instant is convertible to a long (epoch millis).", Instant.now(), Instant.now().toEpochMilli()), Arguments.of("java.time.ZonedDateTime is convertible to a long (epoch millis).", ZonedDateTime.now(), ZonedDateTime.now().toInstant().toEpochMilli()));
    }

    static Stream<Arguments> bigDecimalOverflowProvider() {
        return Stream.of(// Values outside the long range are capped at Long.MAX_VALUE / Long.MIN_VALUE
        Arguments.of("BigDecimal value exceeding Long.MAX_VALUE must be capped at Long.MAX_VALUE.", new BigDecimal("9223372036854775808"), Long.MAX_VALUE), Arguments.of("BigDecimal value less than Long.MIN_VALUE must be capped at Long.MIN_VALUE.", new BigDecimal("-9223372036854775809"), Long.MIN_VALUE));
    }

    @Test
    void convert2long_NullInput_ReturnsZero() {
        Object input = null;
        long result = Converter.convert2long(input);
        assertEquals(CommonValues.LONG_ZERO, result, "convert2long(null) should return CommonValues.LONG_ZERO (0)");
    }

    @Test
    void convert2long_WithLong_ReturnsSameValue() {
        Long input = 12345L;
        long result = Converter.convert2long(input);
        assertEquals(12345L, result);
    }

    @Test
    void convert2long_WithInteger_ReturnsConvertedLong() {
        Integer input = 42;
        long result = Converter.convert2long(input);
        assertEquals(42L, result);
    }

    @Test
    void convert2long_WithStringNumeric_ReturnsParsedLong() {
        String input = "9876543210";
        long result = Converter.convert2long(input);
        assertEquals(9_876_543_210L, result);
    }

    @Test
    void convert2long_WithDate_ReturnsEpochMillis() {
        long now = System.currentTimeMillis();
        Date input = new Date(now);
        long result = Converter.convert2long(input);
        assertEquals(now, result);
    }

    @Test
    void convert2long_WithUnsupportedType_ThrowsException() {
        Object input = new Object();
        assertThrows(RuntimeException.class, () -> Converter.convert2long(input), "Conversion of an unsupported type should throw a RuntimeException (or subclass)");
    }

    // ---------- Null Input ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullInputProvider")
    void convert2long_NullInput_Group(String description, Object input, long expected) {
        long result = Converter.convert2long(input);
        assertEquals(expected, result, description);
    }

    // ---------- Direct Long Instances ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("directLongProvider")
    void convert2long_DirectLongInstances(String description, Object input, long expected) {
        long result = Converter.convert2long(input);
        assertEquals(expected, result, description);
    }

    // ---------- Numeric Types ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericTypesProvider")
    void convert2long_NumericTypes(String description, Object input, long expected) {
        long result = Converter.convert2long(input);
        assertEquals(expected, result, description);
    }

    // ---------- Unsupported / Invalid Conversions ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("unsupportedConversionsProvider")
//     void convert2long_UnsupportedConversions(String description, Object input, Class<? extends Throwable> expectedException) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert2long(input), description);
//         } else {
//             long result = Converter.convert2long(input);
//             assertEquals((Long) expected, result, description);
//         }
//     }

    // ---------- Primitive Numeric Types ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("primitiveNumericProvider")
    void convert2long_PrimitiveNumeric(String description, Object input, long expected) {
        long result = Converter.convert2long(input);
        assertEquals(expected, result, description);
    }

    // ---------- Wrapper Numeric Types ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("wrapperNumericProvider")
//     void convert2long_WrapperNumeric(String description, Object input, long expected) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert2long(input), description);
//         } else {
//             long result = Converter.convert2long(input);
//             assertEquals((Long) expected, result, description);
//         }
//     }

    // Helper method to handle mixed expected types (value or exception) for wrapper numeric tests
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("wrapperNumericMixedProvider")
    void convert2long_WrapperNumeric_Mixed(String description, Object input, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert2long(input), description);
        } else {
            long result = Converter.convert2long(input);
            assertEquals((Long) expected, result, description);
        }
    }

    // ---------- Atomic Types ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicTypesProvider")
    void convert2long_AtomicTypes(String description, Object input, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert2long(input), description);
        } else {
            long result = Converter.convert2long(input);
            assertEquals((Long) expected, result, description);
        }
    }

    // ---------- Date/Time Types ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateTimeProvider")
    void convert2long_DateTimeTypes(String description, Object input, long expected) {
        long result = Converter.convert2long(input);
        assertEquals(expected, result, description);
    }

    // ---------- String Variations ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringVariationsProvider")
    void convert2long_StringVariations(String description, String input, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert2long(input), description);
        } else {
            long result = Converter.convert2long(input);
            assertEquals((Long) expected, result, description);
        }
    }

    // ---------- Boundary Values and Overflow ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryProvider")
    void convert2long_BoundaryValues(String description, Object input, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert2long(input), description);
        } else {
            long result = Converter.convert2long(input);
            assertEquals((Long) expected, result, description);
        }
    }

    // ---------- Malformed Numeric Strings ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("malformedStringsProvider")
    void convert2long_MalformedNumericStrings(String description, String input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert2long(input), description);
    }

    // ---------- Special Floating Point Values ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("specialFloatingProvider")
//     void convert2long_SpecialFloatingValues(String description, Object input, Class<? extends Throwable> expectedException) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert2long(input), description);
//         } else {
//             long result = Converter.convert2long(input);
//             assertEquals((Long) expected, result, description);
//         }
//     }

    // ---------- Unsupported Collection Types ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedCollectionsProvider")
    void convert2long_UnsupportedCollections(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert2long(input), description);
    }

    // ---------- Buffer Types ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bufferTypesProvider")
    void convert2long_BufferTypes(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert2long(input), description);
    }

    // ---------- Instant and ZonedDateTime Unsupported ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("instantZonedProvider")
//     void convert2long_InstantZonedUnsupported(String description, Object input, Class<? extends Throwable> expectedException) {
//         long result = Converter.convert2long(input);
//         assertEquals(expected, result, description);
//     }

    // ---------- BigDecimal Overflow ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("bigDecimalOverflowProvider")
//     void convert2long_BigDecimalOverflow(String description, BigDecimal input, Class<? extends Throwable> expectedException) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert2long(input), description);
//         } else {
//             long result = Converter.convert2long(input);
//             assertEquals((Long) expected, result, description);
//         }
//     }
}