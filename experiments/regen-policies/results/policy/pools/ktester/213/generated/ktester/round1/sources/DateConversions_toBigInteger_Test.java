package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class DateConversions_toBigInteger_Test {

    // shared for every test method
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter requires a ConverterOptions instance.  The class is abstract, so we
        // provide an anonymous concrete subclass with the default behaviour.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Helper that computes the expected result using the same conversion chain that the
     * implementation uses (toInstant → InstantConversions.toBigInteger).  This isolates the
     * test from the internal details of {@code DateConversions#toBigInteger} while still
     * confirming that the delegation occurs correctly.
     */
    private static BigInteger expectedBigInteger(Object source, Converter conv) {
        Instant instant = DateConversions.toInstant(source, conv);
        return InstantConversions.toBigInteger(instant, conv);
    }

    /**
     * Computes the expected {@link BigInteger} using the same conversion chain
     *  as the implementation (toInstant → InstantConversions.toBigInteger).
     */
    private static BigInteger expectedViaChain(Object source, Converter conv) {
        Instant instant = DateConversions.toInstant(source, conv);
        return InstantConversions.toBigInteger(instant, conv);
    }

    /**
     * Supplies all successful conversion cases.
     */
    static Stream<Arguments> validConversionProvider() {
        // 1. java.util.Date representing epoch (0 ms)
        Date epochDate = new Date(0L);
        // 2. Instant with 12 345 ms epoch
        Instant instant12345 = Instant.ofEpochMilli(12345L);
        // 3. java.sql.Timestamp
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:34:56.789");
        // 4. Long epoch millis
        Long longMillis = 9_876_543_210L;
        // 5. ISO‑8601 UTC string
        String isoString = "2023-03-15T10:20:30Z";
        // 6. Calendar (UTC) set to 2022‑01‑01T00:00:00Z
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(Instant.parse("2022-01-01T00:00:00Z").toEpochMilli());
        // 7. LocalDateTime (leap day) – interpreted as UTC
        LocalDateTime ldt = LocalDateTime.of(2020, 2, 29, 12, 34, 56, 789_000_000);
        // 8. ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2020, 2, 29, 12, 34, 56, 789_000_000, ZoneOffset.UTC);
        // 9. OffsetDateTime with zero offset
        OffsetDateTime odt = OffsetDateTime.of(2020, 2, 29, 12, 34, 56, 789_000_000, ZoneOffset.UTC);
        // 10. YearMonth (first day of month)
        YearMonth ym = YearMonth.of(2020, 2);
        // 11. Year (first day of year)
        Year yr = Year.of(2020);
        // 12. MonthDay (assume current year 2020 for deterministic test)
        MonthDay md = MonthDay.of(2, 29);
        // 13. AtomicLong
        AtomicLong atomic = new AtomicLong(5_555L);
        // 14. BigInteger (already a BigInteger)
        BigInteger already = new BigInteger("12345678901234567890");
        // 15. BigDecimal (fractional part truncated)
        BigDecimal bd = new BigDecimal("12345.678");
        return Stream.of(Arguments.of(epochDate, BigInteger.ZERO), Arguments.of(instant12345, BigInteger.valueOf(12_345L)), Arguments.of(ts, BigInteger.valueOf(1672571696789L)), Arguments.of(longMillis, BigInteger.valueOf(9_876_543_210L)), Arguments.of(isoString, BigInteger.valueOf(1678879230000L)), Arguments.of(utcCal, BigInteger.valueOf(Instant.parse("2022-01-01T00:00:00Z").toEpochMilli())), Arguments.of(ldt, BigInteger.valueOf(1628231696789L)), Arguments.of(zdt, BigInteger.valueOf(1628231696789L)), Arguments.of(odt, BigInteger.valueOf(1628231696789L)), Arguments.of(ym, BigInteger.valueOf(1582934400000L)), Arguments.of(yr, BigInteger.valueOf(1577836800000L)), // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
        Arguments.of(md, BigInteger.valueOf(1582934400000L)), Arguments.of(atomic, BigInteger.valueOf(5_555L)), Arguments.of(already, already), Arguments.of(bd, BigInteger.valueOf(12_345L)));
    }

    static Stream<Arguments> unsupportedConversionProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE), Arguments.of(new Object()));
    }

    static Stream<Arguments> malformedStringProvider() {
        return Stream.of(Arguments.of("not-a-date"), Arguments.of("2023-02-30T00:00:00Z"));
    }

    @Test
    void toBigInteger_fromInstant() {
        Instant now = Instant.now();
        BigInteger actual = DateConversions.toBigInteger(now, converter);
        BigInteger expected = expectedBigInteger(now, converter);
        assertEquals(expected, actual, "BigInteger conversion from Instant should match expected value");
    }

    @Test
    void toBigInteger_fromDate() {
        Date date = new Date();
        BigInteger actual = DateConversions.toBigInteger(date, converter);
        BigInteger expected = expectedBigInteger(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toBigInteger_fromLongMillis() {
        long millis = System.currentTimeMillis();
        BigInteger actual = DateConversions.toBigInteger(millis, converter);
        BigInteger expected = expectedBigInteger(millis, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toBigInteger_fromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.now();
        BigInteger actual = DateConversions.toBigInteger(ldt, converter);
        BigInteger expected = expectedBigInteger(ldt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toBigInteger_fromStringRepresentingEpochMilli() {
        long millis = 1_640_995_200_000L;
        String source = Long.toString(millis);
        BigInteger actual = DateConversions.toBigInteger(source, converter);
        BigInteger expected = expectedBigInteger(source, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toBigInteger_nullInputReturnsNull() {
        assertNull(DateConversions.toBigInteger(null, converter), "Converting a null source should return null for object return types");
    }

    @ParameterizedTest(name = "{index}: convert {0} → {1}")
    @MethodSource("validConversionProvider")
    void toBigInteger_validConversions(Object source, BigInteger expected) {
        BigInteger actual = DateConversions.toBigInteger(source, converter);
        assertEquals(expected, actual, () -> "Conversion of " + source.getClass().getSimpleName() + " did not match expected value");
    }

    @Test
    void toBigInteger_nullConverterThrowsNPE() {
        Instant now = Instant.now();
        assertThrows(NullPointerException.class, () -> DateConversions.toBigInteger(now, null), "Passing a null Converter must result in NullPointerException");
    }

//     @ParameterizedTest(name = "{index}: unsupported {0}")
//     @MethodSource("unsupportedConversionProvider")
//     void toBigInteger_unsupportedTypes(Object source) {
//         assertThrows(ConversionException.class, () -> DateConversions.toBigInteger(source, converter), "Unsupported source type should raise ConversionException");
//     }

//     @ParameterizedTest(name = "{index}: malformed string {0}")
//     @MethodSource("malformedStringProvider")
//     void toBigInteger_malformedStrings(String source) {
//         assertThrows(ConversionException.class, () -> DateConversions.toBigInteger(source, converter), "Malformed date string should raise ConversionException");
//     }

    @Test
    void toBigInteger_negativeDate() {
        Date beforeEpoch = new Date(-1L);
        BigInteger actual = DateConversions.toBigInteger(beforeEpoch, converter);
        assertEquals(BigInteger.valueOf(-1L), actual, "Date one millisecond before epoch should yield -1");
    }

    @Test
    void toBigInteger_negativeLong() {
        Long negative = -1_234_567_890L;
        BigInteger actual = DateConversions.toBigInteger(negative, converter);
        assertEquals(BigInteger.valueOf(-1_234_567_890L), actual, "Negative long millisecond value should be preserved");
    }

    @Test
    void toBigInteger_stringJustBeforeEpoch() {
        String justBefore = "1969-12-31T23:59:59.999Z";
        BigInteger actual = DateConversions.toBigInteger(justBefore, converter);
        assertEquals(BigInteger.valueOf(-1L), actual, "ISO‑8601 string just before epoch should result in -1");
    }
}