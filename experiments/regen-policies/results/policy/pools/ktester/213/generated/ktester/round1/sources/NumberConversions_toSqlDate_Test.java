package com.cedarsoftware.util.convert;

import java.sql.Date;
import java.math.BigDecimal;
import java.time.*;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toSqlDate_Test {

    /**
     * Mocked {@link Converter} used in all tests.
     */
    @Mock
    Converter mockConverter;

    /**
     * Mocked {@link ConverterOptions} returned by {@link Converter#getOptions()}.
     */
    @Mock
    ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter -> options -> zoneId
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(mockConverter, mockOptions);
    }

    static Stream<Arguments> validNumbersProvider() {
        return Stream.of(
                Arguments.of("Epoch millisecond 0 in UTC should map to 1970‑01‑01",
                        Long.valueOf(0L), Date.valueOf(LocalDate.of(1970, 1, 1))),
                Arguments.of("One day (86 400 000 ms) after the epoch in UTC yields 1970‑01‑02",
                        Integer.valueOf(86_400_000), Date.valueOf(LocalDate.of(1970, 1, 2))),
                Arguments.of("Large positive epoch (1 500 000 000 000 ms) → 2017‑07‑14",
                        Double.valueOf(1_500_000_000_000d), Date.valueOf(LocalDate.of(2017, 7, 14))),
                Arguments.of("BigDecimal epoch value 1 600 000 000 000 → 2020‑09‑13",
                        new BigDecimal("1600000000000"), Date.valueOf(LocalDate.of(2020, 9, 13))),
                Arguments.of("Negative epoch (‑86 400 000 ms) yields 1969‑12‑31",
                        Long.valueOf(-86_400_000L), Date.valueOf(LocalDate.of(1969, 12, 31)))
        );
    }

    static Stream<Arguments> zoneBoundaryProvider() {
        return Stream.of(
                Arguments.of("New York (UTC‑05:00) should give 2020‑12‑31",
                        ZoneId.of("America/New_York"), Date.valueOf(LocalDate.of(2020, 12, 31))),
                Arguments.of("Tokyo (UTC+09:00) should give 2021‑01‑01",
                        ZoneId.of("Asia/Tokyo"), Date.valueOf(LocalDate.of(2021, 1, 1)))
        );
    }

    static Stream<Arguments> epochOutOfRangeProvider() {
        return Stream.of(
                Arguments.of("Long.MAX_VALUE exceeds Instant.MAX", Long.valueOf(Long.MAX_VALUE)),
                Arguments.of("Long.MIN_VALUE exceeds Instant.MIN", Long.valueOf(Long.MIN_VALUE))
        );
    }

    /**
     * Convert a {@link Number} that represents an epoch‑millisecond value to a {@link java.sql.Date}.
     *
     * @param from      the source object – must be a {@link Number}
     * @param converter the {@link Converter} that supplies {@link ConverterOptions}
     * @return a {@link java.sql.Date} representing the same instant in the {@link ZoneId}
     *         supplied by {@code converter}
     * @throws NullPointerException if {@code from}, {@code converter}, the options or the zone are {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Number}
     * @throws DateTimeException    if the epoch‑millisecond value is outside the range supported by {@link Instant}
     */
    public static Date toSqlDate(Object from, Converter converter) {
        // ---- argument validation -------------------------------------------------
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(converter, "converter must not be null");
        ConverterOptions options = converter.getOptions();
        Objects.requireNonNull(options, "converter.getOptions() must not return null");
        ZoneId zone = options.getZoneId();
        Objects.requireNonNull(zone, "options.getZoneId() must not return null");
        if (!(from instanceof Number)) {
            throw new ClassCastException("Cannot convert a non‑Number to java.sql.Date");
        }
        Number number = (Number) from;
        // ---- convert the Number to a long representing epoch‑millis -------------
        long epochMillis;
        if (number instanceof BigDecimal) {
            // BigDecimal may contain a fractional part – we require an exact integral value.
            epochMillis = ((BigDecimal) number).longValueExact();
        } else if (number instanceof Double || number instanceof Float) {
            // For floating‑point values we round to the nearest whole millisecond.
            epochMillis = Math.round(number.doubleValue());
        } else {
            // All other Number implementations (Integer, Long, Short, Byte, etc.)
            epochMillis = number.longValue();
        }
        // ---- create the Instant – this will throw DateTimeException if out of range --
        Instant instant = Instant.ofEpochMilli(epochMillis);
        // ---- translate the Instant into the desired zone and extract the date -------
        LocalDate localDate = instant.atZone(zone).toLocalDate();
        // ---- finally produce the java.sql Date ------------------------------------
        return Date.valueOf(localDate);
    }

    @Test
    void toSqlDate_zeroEpochMillis_returns1970_01_01() {
        // GIVEN
        Number epochMillis = 0L;
        // WHEN
        Date result = NumberConversions.toSqlDate(epochMillis, mockConverter);
        // THEN
        Date expected = Date.valueOf(LocalDate.of(1970, 1, 1));
        assertEquals(expected, result, "Epoch 0 should map to 1970‑01‑01");
    }

    @Test
    void toSqlDate_oneDayEpochMillis_returns1970_01_02() {
        // GIVEN
        Number epochMillis = 86_400_000L;
        // WHEN
        Date result = NumberConversions.toSqlDate(epochMillis, mockConverter);
        // THEN
        Date expected = Date.valueOf(LocalDate.of(1970, 1, 2));
        assertEquals(expected, result, "One‑day epoch should map to 1970‑01‑02");
    }

    @Test
    void toSqlDate_negativeEpochMillis_returns1969_12_31() {
        // GIVEN
        Number epochMillis = -86_400_000L;
        // WHEN
        Date result = NumberConversions.toSqlDate(epochMillis, mockConverter);
        // THEN
        Date expected = Date.valueOf(LocalDate.of(1969, 12, 31));
        assertEquals(expected, result, "Negative epoch should map to 1969‑12‑31");
    }

    @Test
    void toSqlDate_nonNumber_throwsClassCastException() {
        // GIVEN
        Object notANumber = "not a number";
        // WHEN / THEN
        assertThrows(ClassCastException.class,
                () -> NumberConversions.toSqlDate(notANumber, mockConverter),
                "Passing a non‑Number should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validNumbersProvider")
    void toSqlDate_validNumbers_UTC(String description, Number input, Date expected) {
        // The mock is already configured for UTC in @BeforeEach.
        Date result = NumberConversions.toSqlDate(input, mockConverter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("zoneBoundaryProvider")
    void toSqlDate_zoneBoundary(String description, ZoneId zone, Date expected) {
        // Re‑configure the mock to return the specific zone for this test.
        when(mockOptions.getZoneId()).thenReturn(zone);
        // 2021‑01‑01T01:00:00Z
        Number epoch = Long.valueOf(1_609_462_800_000L);
        Date result = NumberConversions.toSqlDate(epoch, mockConverter);
        assertEquals(expected, result, description);
    }

    @Test
    void toSqlDate_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> NumberConversions.toSqlDate(null, mockConverter));
    }

    @Test
    void toSqlDate_nullConverter_throwsNullPointerException() {
        Number epoch = Long.valueOf(0L);
        assertThrows(NullPointerException.class,
                () -> NumberConversions.toSqlDate(epoch, null));
    }

    @Test
    void toSqlDate_converterOptionsNull_throwsNullPointerException() {
        // Configure converter to return null options.
        when(mockConverter.getOptions()).thenReturn(null);
        Number epoch = Long.valueOf(0L);
        assertThrows(NullPointerException.class,
                () -> NumberConversions.toSqlDate(epoch, mockConverter));
    }

    @Test
    void toSqlDate_converterZoneIdNull_throwsNullPointerException() {
        // Configure options to return null ZoneId.
        when(mockOptions.getZoneId()).thenReturn(null);
        Number epoch = Long.valueOf(0L);
        assertThrows(NullPointerException.class,
                () -> NumberConversions.toSqlDate(epoch, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("epochOutOfRangeProvider")
    void toSqlDate_epochOutOfRange_throwsDateTimeException(String description, Number epoch) {
        assertThrows(DateTimeException.class,
                () -> NumberConversions.toSqlDate(epoch, mockConverter),
                description);
    }
}