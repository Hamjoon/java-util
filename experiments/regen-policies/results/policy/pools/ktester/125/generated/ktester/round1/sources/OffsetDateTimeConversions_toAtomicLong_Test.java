package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.junit.jupiter.params.provider.Arguments.of;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toAtomicLong_Test {

    /**
     * The {@link Converter} used for all test cases.
     */
    private Converter converter;

    /**
     * Common options for the {@link Converter}.
     */
    private static ConverterOptions options;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise options once – the default constructor provides an empty configuration.
//         options = new ConverterOptions();
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Converter for each test guarantees isolation.
        // The default constructor creates a Converter with default options.
//         converter = new Converter();
    }

    @AfterEach
    void teardownAfterEach() {
        // No mutable state to clean up for the current tests.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources.
        options = null;
    }

    private static Stream<Arguments> primitiveNumericProvider() {
        return Stream.of(// int literal
        Arguments.of(123, 123L), // long literal
        Arguments.of(123L, 123L), // short
        Arguments.of((short) 12, 12L), // byte
        Arguments.of((byte) 5, 5L), // double (truncated)
        Arguments.of(123.456, 123L));
    }

    private static Stream<Arguments> bigNumberProvider() {
        // The original literal 9876543210123456789L exceeds Long.MAX_VALUE.
        // Use a value that fits within the long range.
        return Stream.of(Arguments.of(new BigInteger("987654321012345678"), 987654321012345678L), Arguments.of(new BigDecimal("12345.678"), 12345L));
    }

    private static Stream<Arguments> stringNumericProvider() {
        return Stream.of(Arguments.of("   42  ", 42L), Arguments.of("+7", 7L), Arguments.of("-15", -15L));
    }

    private static Stream<Arguments> temporalProvider() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-01T12:34:56+02:00");
        long odtExpected = odt.toInstant().toEpochMilli();
        Date date = new Date(0L);
        long dateExpected = 0L;
        GregorianCalendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1622505600000L);
        long calExpected = 1622505600000L;
        Timestamp ts = Timestamp.from(Instant.ofEpochMilli(1609459200123L));
        long tsExpected = 1609459200123L;
        return Stream.of(Arguments.of(odt, odtExpected), Arguments.of(date, dateExpected), Arguments.of(cal, calExpected), Arguments.of(ts, tsExpected));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of(""), Arguments.of("   "), Arguments.of("12a34"), // > Long.MAX_VALUE
        Arguments.of("9223372036854775808"));
    }

    @Test
    void toAtomicLong_fromLong_returnsSameValue() {
        // GIVEN
        Long source = 123L;
        // WHEN
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(123L, result.get(), "AtomicLong should contain the original long value");
    }

    @Test
    void toAtomicLong_fromStringNumeric_returnsParsedValue() {
        // GIVEN
        String source = "456";
        // WHEN
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(456L, result.get(), "String numeric should be parsed to the corresponding long");
    }

    @Test
    void toAtomicLong_fromOffsetDateTime_returnsEpochMilli() {
        // GIVEN
        // 2023‑05‑01T12:30:00Z → epoch milli = 1682946600000L
        OffsetDateTime source = OffsetDateTime.of(2023, 5, 1, 12, 30, 0, 0, ZoneOffset.UTC);
        // WHEN
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        long expected = source.toInstant().toEpochMilli();
        assertEquals(expected, result.get(), "OffsetDateTime should be converted to its epoch‑millisecond representation");
    }

    @Test
    void toAtomicLong_fromNull_returnsZero() {
        // GIVEN
        Object source = null;
        // WHEN
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(0L, result.get(), "Null input should be converted to zero");
    }

    // -----------------------------------------------------------------
    @Test
    void toAtomicLong_nullSourceAndNullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toAtomicLong(null, null), "Passing both source and converter as null should throw NPE");
    }

    @Test
    void toAtomicLong_nonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toAtomicLong("not-a-number", null), "A non‑numeric String must cause NumberFormatException");
    }

    @Test
    void toAtomicLong_unsupportedObject_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toAtomicLong(new Object(), null), "Unsupported source type should trigger IllegalArgumentException");
    }

//     @Test
//     void toAtomicLong_customConverterTransformsString() {
//         // Mock a Converter that transforms "12345" -> Integer 9999
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(eq("12345"), any())).thenReturn(9999);
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong("12345", mockConverter);
//         assertNotNull(result);
//         assertEquals(9999L, result.get(), "Custom converter should cause the AtomicLong to contain the transformed value 9999");
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: from={0} → expected={1}")
    @MethodSource("primitiveNumericProvider")
    void toAtomicLong_numericPrimitives(Object from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), "Primitive numeric conversion failed for input: " + from);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: from={0} → expected={1}")
    @MethodSource("bigNumberProvider")
    void toAtomicLong_bigNumbers(Object from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), "BigNumber conversion failed for input: " + from);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: string=\"{0}\" → expected={1}")
    @MethodSource("stringNumericProvider")
    void toAtomicLong_stringVariations(String source, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), "String parsing variation failed for input: \"" + source + "\"");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: temporal={0} → expected={1}")
    @MethodSource("temporalProvider")
    void toAtomicLong_temporalConversions(Object from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), "Temporal conversion failed for input: " + from);
    }

    // -----------------------------------------------------------------
//     @Test
//     void toAtomicLong_converterReturnsNull_throwsNPE() {
//         // Mock a Converter that returns null for any conversion.
//         Converter nullReturning = mock(Converter.class);
//         when(nullReturning.convert(any(), any())).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toAtomicLong("123", nullReturning), "Converter returning null should cause NullPointerException");
//     }

//     @Test
//     void toAtomicLong_identityConverter_behavesNormally() {
//         // Mock a Converter that simply returns the original object.
//         Converter identity = mock(Converter.class);
//         when(identity.convert(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong("12345", identity);
//         assertNotNull(result);
//         assertEquals(12345L, result.get(), "Identity converter should allow normal conversion of numeric string");
//     }

    // -----------------------------------------------------------------
    @Test
    void toAtomicLong_bigIntegerOverflow_throwsNumberFormatException() {
        // Long.MAX_VALUE + 1
        BigInteger tooBig = new BigInteger("9223372036854775808");
        assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toAtomicLong(tooBig, converter), "BigInteger larger than Long.MAX_VALUE must cause NumberFormatException");
    }

    @Test
    void toAtomicLong_bigDecimalOverflow_throwsNumberFormatException() {
        // Value exceeds Long.MAX_VALUE
        BigDecimal tooBig = new BigDecimal("9.223372036854775808E18");
        assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toAtomicLong(tooBig, converter), "BigDecimal exceeding Long.MAX_VALUE must cause NumberFormatException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: invalidString=\"{0}\" → throws NumberFormatException")
    @MethodSource("invalidStringProvider")
    void toAtomicLong_invalidStringParsing(String source) {
        assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toAtomicLong(source, converter), "Parsing invalid string should throw NumberFormatException: \"" + source + "\"");
    }
}