package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.Date;
import java.sql.Timestamp;
import java.sql.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.DateTimeException;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class DateConversions_toInstant_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions provides the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        converter = null;
    }

    static Stream<Arguments> outOfRangeUtilDateProvider() {
        return Stream.of(// far future
        arguments(Long.MAX_VALUE), // far past
        arguments(Long.MIN_VALUE));
    }

    static Stream<Arguments> outOfRangeSqlDateProvider() {
        return Stream.of(arguments(Long.MAX_VALUE), arguments(Long.MIN_VALUE));
    }

    @Test
    void toInstant_withUtilDate_returnsCorrectInstant() {
        // GIVEN
        // 2022-01-01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        Date utilDate = new Date(epochMilli);
        // WHEN
        Instant result = DateConversions.toInstant(utilDate, converter);
        // THEN
        assertEquals(Instant.ofEpochMilli(epochMilli), result, "Instant produced from java.util.Date should match the epoch milliseconds");
    }

    @Test
    void toInstant_withSqlDate_returnsCorrectInstant() {
        // GIVEN
        // 2022-01-01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        java.sql.Date sqlDate = new java.sql.Date(epochMilli);
        // WHEN
        Instant result = DateConversions.toInstant(sqlDate, converter);
        // THEN
        assertEquals(Instant.ofEpochMilli(epochMilli), result, "Instant produced from java.sql.Date should match the epoch milliseconds");
    }

    @Test
    void toInstant_withNull_throwsNullPointerException() {
        // GIVEN
        Date nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toInstant(nullDate, converter), "Passing null should result in NullPointerException");
    }

    /**
     * Verify that passing an object that is not a {@link Date} results in a
     * {@link ClassCastException}. The method casts the argument to {@code Date}
     * before any other operation, so the exception is thrown immediately.
     */
    @Test
    void toInstant_withInvalidType_throwsClassCastException() {
        // GIVEN
        String notADate = "2020-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.toInstant(notADate, converter), "A non‑Date input should cause ClassCastException");
    }

    /**
     * Parameterized test for out‑of‑range epoch values on {@link java.util.Date}.
     * The JDK throws {@link DateTimeException} when {@code Date.toInstant()}
     * cannot represent the supplied millisecond value.
     */
    @ParameterizedTest(name = "toInstant(java.util.Date({0})) throws DateTimeException")
    @MethodSource("outOfRangeUtilDateProvider")
    void toInstant_outOfRangeUtilDate_throwsDateTimeException(long epochMilli) {
        // GIVEN
        Date outOfRangeDate = new Date(epochMilli);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> DateConversions.toInstant(outOfRangeDate, converter), "Epoch milli " + epochMilli + " should be out of Instant range");
    }

    /**
     * Parameterized test for out‑of‑range epoch values on {@link java.sql.Date}.
     * The implementation creates a new {@code java.util.Date} and then calls
     * {@code toInstant()}, so the same {@link DateTimeException} is expected.
     */
    @ParameterizedTest(name = "toInstant(java.sql.Date({0})) throws DateTimeException")
    @MethodSource("outOfRangeSqlDateProvider")
    void toInstant_outOfRangeSqlDate_throwsDateTimeException(long epochMilli) {
        // GIVEN
        java.sql.Date outOfRangeSqlDate = new java.sql.Date(epochMilli);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> DateConversions.toInstant(outOfRangeSqlDate, converter), "Epoch milli " + epochMilli + " should be out of Instant range for sql.Date");
    }
}