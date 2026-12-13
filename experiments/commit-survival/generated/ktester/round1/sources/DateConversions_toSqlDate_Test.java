package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DateConversions_toSqlDate_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The real Converter constructor requires a concrete ConverterOptions instance,
        // which is abstract in this library. For the purposes of these tests we only need
        // a Converter that can be used as a placeholder – the conversion logic in
        // DateConversions handles the supported types itself and only falls back to the
        // Converter for custom types. A Mockito mock therefore suffices.
        converter = mock(Converter.class);
    }

    private static Stream<Arguments> validConversionProvider() {
        // 2021‑06‑01T00:00:00.000Z
        long epoch = 1622505600000L;
        return Stream.of(Arguments.of("java.util.Date instance", new Date(epoch), epoch), Arguments.of("java.sql.Timestamp instance", Timestamp.valueOf("2021-06-01 12:34:56.789"), Timestamp.valueOf("2021-06-01 12:34:56.789").getTime()), Arguments.of("Long epoch millis", epoch, epoch), Arguments.of("Numeric String", Long.toString(epoch), epoch), Arguments.of("Calendar (UTC) instance", calendarWithMillis(epoch), epoch), Arguments.of("LocalDate (midnight system default zone)", LocalDate.of(2021, 6, 1), epoch), Arguments.of("LocalDateTime (system default zone)", LocalDateTime.of(2021, 6, 1, 12, 34, 56, 123_000_000), LocalDateTime.of(2021, 6, 1, 12, 34, 56, 123_000_000).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()), Arguments.of("Instant", Instant.ofEpochMilli(epoch), epoch), Arguments.of("ZonedDateTime UTC", ZonedDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneId.of("UTC")), ZonedDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneId.of("UTC")).toInstant().toEpochMilli()), Arguments.of("OffsetDateTime -05:00", OffsetDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneOffset.ofHours(-5)), OffsetDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneOffset.ofHours(-5)).toInstant().toEpochMilli()), Arguments.of("BigInteger", new BigInteger("1622505600000"), epoch), Arguments.of("BigDecimal (whole number)", new BigDecimal("1622505600000"), epoch), Arguments.of("AtomicLong", new AtomicLong(epoch), epoch), Arguments.of("Negative epoch millis", -86_400_000L, -86_400_000L), Arguments.of("Long.MAX_VALUE (boundary)", Long.MAX_VALUE, Long.MAX_VALUE));
    }

    private static Calendar calendarWithMillis(long millis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(millis);
        return cal;
    }

    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of("Boolean.TRUE", Boolean.TRUE), Arguments.of("Character 'A'", 'A'), Arguments.of("List<Integer>", Arrays.asList(1, 2, 3)));
    }

    private static Stream<Arguments> malformedStringProvider() {
        return Stream.of(Arguments.of("non‑numeric", "notANumber"), Arguments.of("empty string", ""), Arguments.of("whitespace only", "   "), Arguments.of("fractional numeric string", "123.45"));
    }

    @Test
    void toSqlDate_fromJavaUtilDate_returnsSameInstant() {
        // given
        Date now = new Date();
        // when
        Date result = DateConversions.toSqlDate(now, converter);
        // then
        assertNotNull(result);
        assertEquals(now.getTime(), result.getTime(), "SQL Date created from java.util.Date should have the same epoch milliseconds");
    }

    @Test
    void toSqlDate_fromSqlTimestamp_returnsSameInstant() {
        // given
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        // when
        Date result = DateConversions.toSqlDate(ts, converter);
        // then
        assertNotNull(result);
        assertEquals(ts.getTime(), result.getTime(), "SQL Date created from java.sql.Timestamp should have the same epoch milliseconds");
    }

    @Test
    void toSqlDate_fromLong_returnsCorrespondingDate() {
        // given
        long epochMillis = 1_600_000_000_000L;
        // when
        Date result = DateConversions.toSqlDate(epochMillis, converter);
        // then
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "SQL Date created from a Long should represent the same epoch milliseconds");
    }

    @Test
    void toSqlDate_fromStringNumeric_returnsCorrespondingDate() {
        // given
        long epochMillis = 1_600_000_000_000L;
        String numericString = Long.toString(epochMillis);
        // when
        Date result = DateConversions.toSqlDate(numericString, converter);
        // then
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "SQL Date created from a numeric String should represent the same epoch milliseconds");
    }

    @Test
    void toSqlDate_fromUnsupportedType_throwsException() {
        // given
        Object unsupported = new Object();
        // when / then
        assertThrows(RuntimeException.class, () -> DateConversions.toSqlDate(unsupported, converter), "Conversion of an unsupported type should result in a RuntimeException (or a subclass)");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the "Valid conversions – primitive and
     *  common date types" group.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void toSqlDate_validConversions(String description, Object input, long expectedEpochMillis) {
        // when
        Date result = DateConversions.toSqlDate(input, null);
        // then
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(expectedEpochMillis, result.getTime(), () -> "Expected epoch millis " + expectedEpochMillis + " for case: " + description);
    }

    /* -------------------------------------------------------------
     *  Null input handling – should return epoch 0.
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_nullInput_returnsEpochZero() {
        Date result = DateConversions.toSqlDate(null, null);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Null source should be converted to a Date at the Unix epoch (0 ms).");
    }

    /* -------------------------------------------------------------
     *  Unsupported type conversion – expect a RuntimeException (or subclass).
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unsupportedTypeProvider")
    void toSqlDate_unsupportedTypes_throwException(String description, Object input) {
        assertThrows(RuntimeException.class, () -> DateConversions.toSqlDate(input, null), () -> "Unsupported type [" + description + "] should cause RuntimeException");
    }

    /* -------------------------------------------------------------
     *  Non‑numeric / malformed String handling – expect NumberFormatException.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("malformedStringProvider")
    void toSqlDate_malformedStrings_throwNumberFormatException(String description, String input) {
        assertThrows(NumberFormatException.class, () -> DateConversions.toSqlDate(input, null), () -> "Malformed string [" + description + "] should cause NumberFormatException");
    }

    /* -------------------------------------------------------------
     *  BigDecimal with fractional part – expect ArithmeticException (or similar).
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_bigDecimalFractional_throwsException() {
        BigDecimal fractional = new BigDecimal("1622505600.123");
        assertThrows(ArithmeticException.class, () -> DateConversions.toSqlDate(fractional, null), "BigDecimal with fractional part should cause ArithmeticException");
    }

    /* -------------------------------------------------------------
     *  BigInteger overflow – expect ArithmeticException.
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_bigIntegerOverflow_throwsException() {
        // Long.MAX_VALUE + 1
        BigInteger tooBig = new BigInteger("9223372036854775808");
        assertThrows(ArithmeticException.class, () -> DateConversions.toSqlDate(tooBig, null), "BigInteger exceeding Long.MAX_VALUE should cause ArithmeticException");
    }

    /* -------------------------------------------------------------
     *  Custom Converter usage – the converter returns a Long epoch value.
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_customConverter_usedForConversion() {
        // Arrange: a dummy source object that the default conversion cannot handle
        Object customSource = new Object();
        // Mock a Converter that returns the expected epoch millis
        Converter mockConverter = mock(Converter.class);
        // 2022‑01‑15T00:00:00Z
        long expectedEpoch = 1642204800000L;
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(expectedEpoch);
        // Act
        Date result = DateConversions.toSqlDate(customSource, mockConverter);
        // Assert
        assertNotNull(result);
        assertEquals(expectedEpoch, result.getTime(), "Date should be created from the epoch returned by the custom Converter");
        // Verify that the converter was indeed invoked
        verify(mockConverter, atLeastOnce()).convert(eq(customSource), eq(Long.class));
    }

    /* -------------------------------------------------------------
     *  Converter throws exception – ensure propagation.
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_converterThrowsException_propagates() {
        Object source = new Object();
        Converter failingConverter = mock(Converter.class);
        RuntimeException cause = new RuntimeException("Conversion failed");
        when(failingConverter.convert(any(), eq(Long.class))).thenThrow(cause);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> DateConversions.toSqlDate(source, failingConverter), "Exception from Converter should propagate");
        assertSame(cause, thrown, "Propagated exception should be the original one from the Converter");
    }
}
