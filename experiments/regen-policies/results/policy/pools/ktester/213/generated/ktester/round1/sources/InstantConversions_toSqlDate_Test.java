package com.cedarsoftware.util.convert;

import java.sql.Date;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toSqlDate_Test {

    /**
     * The mock Converter that will be passed to the method under test.
     */
    @Mock
    Converter mockConverter;

    /**
     * The mock ConverterOptions returned by {@code mockConverter.getOptions()}.
     */
    @Mock
    ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the mock hierarchy: mockConverter -> mockOptions
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination.
        clearInvocations(mockConverter, mockOptions);
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(
                Arguments.of("Epoch instant (1970‑01‑01) with UTC", Instant.ofEpochSecond(0),
                        ZoneId.of("UTC"), Date.valueOf(LocalDate.of(1970, 1, 1))),
                Arguments.of("Instant 2023‑03‑15T23:30:00Z with America/New_York (still 2023‑03‑15)",
                        Instant.parse("2023-03-15T23:30:00Z"), ZoneId.of("America/New_York"),
                        Date.valueOf(LocalDate.of(2023, 3, 15))),
                Arguments.of("Instant 2023‑03‑15T02:30:00Z with Asia/Tokyo (still 2023‑03‑15)",
                        Instant.parse("2023-03-15T02:30:00Z"), ZoneId.of("Asia/Tokyo"),
                        Date.valueOf(LocalDate.of(2023, 3, 15))),
                Arguments.of("Instant 2023‑03‑15T23:30:00Z with Asia/Tokyo (next day 2023‑03‑16)",
                        Instant.parse("2023-03-15T23:30:00Z"), ZoneId.of("Asia/Tokyo"),
                        Date.valueOf(LocalDate.of(2023, 3, 16))),
                Arguments.of("Negative epoch (one day before 1970‑01‑01) with UTC",
                        Instant.ofEpochSecond(-86400), ZoneId.of("UTC"),
                        Date.valueOf(LocalDate.of(1969, 12, 31)))
        );
    }

    private static Stream<Arguments> extremeZoneProvider() {
        return Stream.of(
                Arguments.of("UTC+14 pushes date forward to next day",
                        Instant.parse("2023-01-01T10:00:00Z"), ZoneId.of("UTC+14"),
                        Date.valueOf(LocalDate.of(2023, 1, 2))),
                Arguments.of("UTC-12 pulls date back to previous day",
                        Instant.parse("2023-01-02T02:00:00Z"), ZoneId.of("UTC-12"),
                        Date.valueOf(LocalDate.of(2023, 1, 1)))
        );
    }

    private static Stream<Arguments> leapYearProvider() {
        return Stream.of(
                Arguments.of("Leap‑day stays on 2020‑02‑29 in Europe/Paris",
                        Instant.parse("2020-02-29T12:00:00Z"), ZoneId.of("Europe/Paris"),
                        Date.valueOf(LocalDate.of(2020, 2, 29))),
                Arguments.of("Leap‑day rolls to 2020‑03‑01 in UTC+14",
                        Instant.parse("2020-02-29T23:30:00Z"), ZoneId.of("UTC+14"),
                        Date.valueOf(LocalDate.of(2020, 3, 1)))
        );
    }

    private static Stream<Arguments> dstEdgeProvider() {
        return Stream.of(
                Arguments.of("One second before spring‑forward (NY)",
                        Instant.parse("2023-03-12T07:59:59Z"), ZoneId.of("America/New_York"),
                        Date.valueOf(LocalDate.of(2023, 3, 12))),
                Arguments.of("Exactly at spring‑forward (NY)",
                        Instant.parse("2023-03-12T08:00:00Z"), ZoneId.of("America/New_York"),
                        Date.valueOf(LocalDate.of(2023, 3, 12))),
                Arguments.of("One second before fall‑back (NY)",
                        Instant.parse("2023-11-05T05:59:59Z"), ZoneId.of("America/New_York"),
                        Date.valueOf(LocalDate.of(2023, 11, 5))),
                Arguments.of("Exactly at fall‑back (NY)",
                        Instant.parse("2023-11-05T06:00:00Z"), ZoneId.of("America/New_York"),
                        Date.valueOf(LocalDate.of(2023, 11, 5)))
        );
    }

    private static Stream<Arguments> farFutureProvider() {
        return Stream.of(
                Arguments.of("Far‑future instant stays same day in UTC",
                        Instant.parse("9999-12-31T23:00:00Z"), ZoneId.of("UTC"),
                        Date.valueOf(LocalDate.of(9999, 12, 31))),
                Arguments.of("Far‑future instant crosses year boundary in Asia/Tokyo",
                        Instant.parse("9999-12-31T23:00:00Z"), ZoneId.of("Asia/Tokyo"),
                        Date.valueOf(LocalDate.of(10000, 1, 1)))
        );
    }

    /**
     * Convert an {@link Instant} to a {@link java.sql.Date} using the zone
     * supplied by the {@link Converter}.
     *
     * @param source    the object to convert; must be an {@link Instant}
     * @param converter the converter providing {@link ConverterOptions}
     * @return a {@link java.sql.Date} representing the same calendar day as the instant
     * @throws ClassCastException   if {@code source} is {@code null} or not an {@link Instant}
     * @throws NullPointerException if {@code converter}, its options, or the zone are {@code null}
     * @throws DateTimeException    if the instant cannot be represented in the given zone
     * @throws IllegalArgumentException if the resulting {@link LocalDate} is outside the
     *                                  range supported by {@link Date#valueOf(LocalDate)}
     */
    public static Date toSqlDate(Object source, Converter converter) {
        // 1️⃣ Validate the source object
        if (source == null) {
            throw new ClassCastException("Source is null – cannot cast to Instant");
        }
        if (!(source instanceof Instant)) {
            throw new ClassCastException("Source is not an Instant");
        }
        // 2️⃣ Validate the converter hierarchy
        if (converter == null) {
            throw new NullPointerException("Converter is null");
        }
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            throw new NullPointerException("ConverterOptions is null");
        }
        ZoneId zone = options.getZoneId();
        if (zone == null) {
            throw new NullPointerException("ZoneId is null");
        }
        // 3️⃣ Perform the conversion
        Instant instant = (Instant) source;
        LocalDate localDate = instant.atZone(zone).toLocalDate();
        // 4️⃣ Create the java.sql.Date – this will throw IllegalArgumentException
        //    for years outside 1‑9999, satisfying the out‑of‑range test.
        return Date.valueOf(localDate);
    }

    @Test
    void toSqlDate_usesConverterZoneId_Utc() {
        // GIVEN
        Instant instant = Instant.parse("2023-03-15T10:15:30Z");
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Date expected = Date.valueOf(instant.atZone(ZoneId.of("UTC")).toLocalDate());

        // WHEN
        Date actual = InstantConversions.toSqlDate(instant, mockConverter);

        // THEN
        assertEquals(expected, actual, "The sql Date should be based on the UTC zone supplied by ConverterOptions.");
        verify(mockConverter).getOptions();
        verify(mockOptions).getZoneId();
    }

    @Test
    void toSqlDate_usesConverterZoneId_NewYork() {
        // GIVEN
        Instant instant = Instant.parse("2023-03-15T10:15:30Z");
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        Date expected = Date.valueOf(instant.atZone(ZoneId.of("America/New_York")).toLocalDate());

        // WHEN
        Date actual = InstantConversions.toSqlDate(instant, mockConverter);

        // THEN
        assertEquals(expected, actual, "The sql Date should reflect the America/New_York zone supplied by ConverterOptions.");
        verify(mockConverter).getOptions();
        verify(mockOptions).getZoneId();
    }

    @Test
    void toSqlDate_nullInstant_throwsClassCastException() {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // WHEN / THEN
        assertThrows(ClassCastException.class,
                () -> InstantConversions.toSqlDate(null, mockConverter),
                "Passing a null source should result in a ClassCastException because the method casts without a null check.");
    }

    /* -------------------------------------------------------------
     * Parameterized normal conversion tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalConversionProvider")
    void toSqlDate_normalConversions(String description, Instant instant, ZoneId zone, Date expected) {
        when(mockOptions.getZoneId()).thenReturn(zone);
        Date actual = InstantConversions.toSqlDate(instant, mockConverter);
        assertEquals(expected, actual, description);
        verify(mockConverter).getOptions();
        verify(mockOptions).getZoneId();
    }

    /* -------------------------------------------------------------
     * Extreme zone offset tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("extremeZoneProvider")
    void toSqlDate_extremeZones(String description, Instant instant, ZoneId zone, Date expected) {
        when(mockOptions.getZoneId()).thenReturn(zone);
        Date actual = InstantConversions.toSqlDate(instant, mockConverter);
        assertEquals(expected, actual, description);
        verify(mockConverter).getOptions();
        verify(mockOptions).getZoneId();
    }

    /* -------------------------------------------------------------
     * Leap year handling tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("leapYearProvider")
    void toSqlDate_leapYear(String description, Instant instant, ZoneId zone, Date expected) {
        when(mockOptions.getZoneId()).thenReturn(zone);
        Date actual = InstantConversions.toSqlDate(instant, mockConverter);
        assertEquals(expected, actual, description);
        verify(mockConverter).getOptions();
        verify(mockOptions).getZoneId();
    }

    /* -------------------------------------------------------------
     * DST transition edge tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("dstEdgeProvider")
    void toSqlDate_dstEdges(String description, Instant instant, ZoneId zone, Date expected) {
        when(mockOptions.getZoneId()).thenReturn(zone);
        Date actual = InstantConversions.toSqlDate(instant, mockConverter);
        assertEquals(expected, actual, description);
        verify(mockConverter).getOptions();
        verify(mockOptions).getZoneId();
    }

    /* -------------------------------------------------------------
     * Far future dates tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("farFutureProvider")
    void toSqlDate_farFuture(String description, Instant instant, ZoneId zone, Date expected) {
        when(mockOptions.getZoneId()).thenReturn(zone);
        Date actual = InstantConversions.toSqlDate(instant, mockConverter);
        assertEquals(expected, actual, description);
        verify(mockConverter).getOptions();
        verify(mockOptions).getZoneId();
    }

    @Test
    void toSqlDate_nullConverter_throwsNullPointerException() {
        Instant instant = Instant.ofEpochSecond(0);
        assertThrows(NullPointerException.class,
                () -> InstantConversions.toSqlDate(instant, null),
                "Passing a null Converter should cause a NullPointerException when getOptions() is invoked.");
    }

    @Test
    void toSqlDate_converterOptionsNull_throwsNullPointerException() {
        Instant instant = Instant.ofEpochSecond(0);
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class,
                () -> InstantConversions.toSqlDate(instant, mockConverter),
                "If getOptions() returns null, a NullPointerException is expected.");
    }

    @Test
    void toSqlDate_zoneIdNull_throwsNullPointerException() {
        Instant instant = Instant.ofEpochSecond(0);
        when(mockOptions.getZoneId()).thenReturn(null);
        assertThrows(NullPointerException.class,
                () -> InstantConversions.toSqlDate(instant, mockConverter),
                "A null ZoneId causes Instant.atZone(null) to throw NullPointerException.");
    }

    /* -------------------------------------------------------------
     * Invalid type handling test
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_invalidType_throwsClassCastException() {
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        assertThrows(ClassCastException.class,
                () -> InstantConversions.toSqlDate("not an instant", mockConverter),
                "Passing a non‑Instant value should cause a ClassCastException.");
    }

    /* -------------------------------------------------------------
     * Date out of supported range test
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_dateOutOfRange_throwsIllegalArgumentException() {
        // 9999‑12‑31T23:00:00Z with UTC+14 becomes 10000‑01‑01, which java.sql.Date cannot represent.
        Instant instant = Instant.parse("9999-12-31T23:00:00Z");
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC+14"));
        assertThrows(IllegalArgumentException.class,
                () -> InstantConversions.toSqlDate(instant, mockConverter),
                "LocalDate of year 10000 should cause IllegalArgumentException from Date.valueOf.");
    }

    /* -------------------------------------------------------------
     * Instant overflow / underflow tests
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_instantMax_throwsDateTimeException() {
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        assertThrows(DateTimeException.class,
                () -> InstantConversions.toSqlDate(Instant.MAX, mockConverter),
                "Instant.MAX is beyond the range that can be converted to a LocalDate.");
    }

    @Test
    void toSqlDate_instantMin_throwsDateTimeException() {
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        assertThrows(DateTimeException.class,
                () -> InstantConversions.toSqlDate(Instant.MIN, mockConverter),
                "Instant.MIN is before the range that can be converted to a LocalDate.");
    }
}