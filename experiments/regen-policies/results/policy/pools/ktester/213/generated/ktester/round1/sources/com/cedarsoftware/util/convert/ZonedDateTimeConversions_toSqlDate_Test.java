package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.sql.Date;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toSqlDate_Test {

    /**
     * The Converter used for all tests.
     */
    private Converter converter;

    /**
     * Options supplied to the Converter – we keep the default zone (system default).
     */
    private ConverterOptions options;

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh Converter for each test so that state cannot leak between tests.
        // Use the constructor that accepts ConverterOptions – we create a default options instance.
        // <-- initialise options
//         options = new ConverterOptions();
        // <-- now options is non‑null
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current implementation.
        converter = null;
        options = null;
    }

    /**
     * Parameter source for normal conversion scenarios.
     *
     * Each {@link Arguments} contains:
     *   1. source {@link ZonedDateTime}
     *   2. {@link ZoneId} that the {@link Converter} should use
     *   3. expected {@link java.sql.Date}
     */
    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// 2023‑03‑15T10:30:00Z → same day when converter zone is UTC
        Arguments.of(ZonedDateTime.parse("2023-03-15T10:30:00Z"), ZoneId.of("UTC"), Date.valueOf("2023-03-15"), "UTC source, UTC converter – same calendar day"), // 2023‑03‑15T10:30:00Z → same day when converter zone is America/New_York (UTC‑5)
        Arguments.of(ZonedDateTime.parse("2023-03-15T10:30:00Z"), ZoneId.of("America/New_York"), Date.valueOf("2023-03-15"), "UTC source, America/New_York converter – still same calendar day"), // 2023‑01‑01T01:00:00Z → previous day when converter zone is America/Los_Angeles (UTC‑8)
        Arguments.of(ZonedDateTime.parse("2023-01-01T01:00:00Z"), ZoneId.of("America/Los_Angeles"), Date.valueOf("2022-12-31"), "UTC source, Los_Angeles converter – rolls back to previous day"));
    }

    /**
     * Verify that {@code ZonedDateTimeConversions.toSqlDate} returns a {@link java.sql.Date}
     * that represents the same calendar day as the source {@link ZonedDateTime}
     * after it has been converted to the zone defined in {@link ConverterOptions}.
     */
    @Test
    void testToSqlDateRespectsConverterZone() {
        // GIVEN – a ZonedDateTime in UTC and a Converter that uses the system default zone.
        ZonedDateTime utcDateTime = ZonedDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        15, // minute
        30, // second
        0, // nano‑of‑second
        0, // <-- correct call, no stray argument
        ZoneId.of("UTC"));
        // WHEN – the conversion method is invoked.
        Date actual = ZonedDateTimeConversions.toSqlDate(utcDateTime, converter);
        // THEN – the result must equal the java.sql.Date obtained by applying the same
        // zone‑conversion logic that the method under test uses.
        ZoneId converterZone = converter.getOptions().getZoneId();
        ZonedDateTime expectedZdt = utcDateTime.withZoneSameInstant(converterZone).toLocalDate().atStartOfDay(converterZone);
        Date expected = Date.valueOf(expectedZdt.toLocalDate());
        assertEquals(expected, actual, "The sql Date should represent the local date after applying the Converter's ZoneId.");
    }

    /**
     * Verify that a {@code null} source argument leads to a {@link NullPointerException}.
     * The method casts the argument to {@link ZonedDateTime}, so a null value cannot be
     * accepted.
     */
    @Test
    void testToSqlDateNullSource() {
        // GIVEN – a null source.
        Object nullSource = null;
        // WHEN / THEN – the method should throw NPE.
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toSqlDate(nullSource, converter), "Calling toSqlDate with a null source must throw NullPointerException.");
    }

    /**
     * Verify that passing an object that is not a {@link ZonedDateTime} results in a
     * {@link ClassCastException}. This mirrors the behaviour of the internal cast.
     */
    @Test
    void testToSqlDateInvalidSourceType() {
        // GIVEN – an object of an incompatible type.
        Object notAZonedDateTime = "2023-05-10T15:30:00Z";
        // WHEN / THEN – a ClassCastException is expected.
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toSqlDate(notAZonedDateTime, converter), "Calling toSqlDate with a non‑ZonedDateTime source must throw ClassCastException.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalConversionProvider")
    void testToSqlDateNormalConversions(ZonedDateTime from, ZoneId converterZone, Date expected, String description) {
        // GIVEN – a mock Converter that returns the supplied zone via its options.
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(converterZone);
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN – the conversion method is invoked.
        Date actual = ZonedDateTimeConversions.toSqlDate(from, mockConverter);
        // THEN – the result must match the expected java.sql.Date.
        assertEquals(expected, actual, () -> "Failed conversion: " + description);
    }

    /**
     * Verify that a {@code null} {@link Converter} leads to a {@link NullPointerException}
     * when the method attempts to dereference it.
     */
    @Test
    void testToSqlDateNullConverter() {
        ZonedDateTime zdt = ZonedDateTime.parse("2023-03-15T10:30:00Z");
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toSqlDate(zdt, null), "Calling toSqlDate with a null Converter must throw NullPointerException.");
    }

    /**
     * Verify that a {@link Converter} whose {@link Converter#getOptions()} returns {@code null}
     * causes a {@link NullPointerException}.
     */
    @Test
    void testToSqlDateConverterWithNullOptions() {
        // GIVEN – a mock Converter that returns null options.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        ZonedDateTime zdt = ZonedDateTime.parse("2023-03-15T10:30:00Z");
        // WHEN / THEN – NPE because the code dereferences options.getZoneId()
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toSqlDate(zdt, mockConverter), "Converter with null options must cause NullPointerException.");
    }

    /**
     * Verify that a {@link Converter} whose {@link ConverterOptions#getZoneId()} returns {@code null}
     * causes a {@link NullPointerException} when the method calls {@code withZoneSameInstant(null)}.
     */
    @Test
    void testToSqlDateConverterWithNullZoneId() {
        // GIVEN – a mock options returning null ZoneId.
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(null);
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        ZonedDateTime zdt = ZonedDateTime.parse("2023-03-15T10:30:00Z");
        // WHEN / THEN – NPE because withZoneSameInstant(null) is illegal.
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toSqlDate(zdt, mockConverter), "Converter with null ZoneId must cause NullPointerException.");
    }
}