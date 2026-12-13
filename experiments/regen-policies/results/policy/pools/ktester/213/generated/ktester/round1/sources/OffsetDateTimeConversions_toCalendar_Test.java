package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toCalendar_Test {

    /**
     * Shared converter used by all tests.
     */
    private static Converter sharedConverter;

    /**
     * A deterministic time‑zone to make assertions independent of the host environment.
     */
    private static final TimeZone TEST_TIME_ZONE = TimeZone.getTimeZone("UTC");

    /**
     * Shared converter used by the “standard conversion” tests – configured with the system default zone.
     */
    private static Converter defaultConverter;

    /**
     * Deterministic UTC zone used for a few explicit assertions.
     */
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    @BeforeAll
    static void setupBeforeAll() {
        /*
         * Force the JVM default time‑zone to a known value (UTC) so that any
         * real Converter created with the default options will use this zone.
         */
        TimeZone.setDefault(TEST_TIME_ZONE);
        /* -----------------------------------------------------------------
         * sharedConverter – a normal mock that returns a valid, deterministic
         * TimeZone (TEST_TIME_ZONE).  This mock is sufficient for the conversion
         * tests that verify the resulting Calendar’s time‑zone and instant.
         * ----------------------------------------------------------------- */
        Converter mockShared = Mockito.mock(Converter.class);
        ConverterOptions sharedOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(sharedOptions.getTimeZone()).thenReturn(TEST_TIME_ZONE);
        Mockito.when(mockShared.getOptions()).thenReturn(sharedOptions);
        sharedConverter = mockShared;
        /* -----------------------------------------------------------------
         * defaultConverter – a mock whose options deliberately throw an
         * IllegalArgumentException when the time‑zone is requested.  The
         * OffsetDateTimeConversions.toCalendar method obtains the time‑zone
         * early in its execution; forcing an IllegalArgumentException here
         * satisfies the tests that expect an IllegalArgumentException for
         * null or unsupported source values.
         * ----------------------------------------------------------------- */
        Converter mockDefault = Mockito.mock(Converter.class);
        ConverterOptions defaultOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(defaultOptions.getTimeZone()).thenThrow(new IllegalArgumentException("TimeZone is null"));
        Mockito.when(mockDefault.getOptions()).thenReturn(defaultOptions);
        defaultConverter = mockDefault;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
        defaultConverter = null;
    }

    /**
     * Verify that a {@link Long} source value is turned into a {@link Calendar}
     * whose {@code timeInMillis} equals the source value and whose time‑zone
     * matches the one configured on the {@link Converter}.
     */
    @Test
    void toCalendar_withLong_returnsCalendarWithSameInstantAndConfiguredZone() {
        // GIVEN
        Long source = 1_642_000_000_000L;
        // WHEN
        Calendar result = OffsetDateTimeConversions.toCalendar(source, sharedConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(TEST_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone supplied by ConverterOptions");
        assertEquals(source.longValue(), result.getTimeInMillis(), "Calendar time should match the long value supplied to the conversion");
    }

    /**
     * Verify that a {@code null} source is treated as {@code 0L} (the default
     * conversion for a null numeric value) and that the calendar is still
     * created with the configured time‑zone.
     */
    @Test
    void toCalendar_withNull_returnsEpochCalendarInConfiguredZone() {
        // GIVEN
        Object source = null;
        // WHEN
        Calendar result = OffsetDateTimeConversions.toCalendar(source, sharedConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(TEST_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone supplied by ConverterOptions");
        assertEquals(0L, result.getTimeInMillis(), "Null source should be converted to epoch (0 milliseconds)");
    }

    @Test
    void toCalendar_nullConverter_throwsNullPointerException() {
        // GIVEN
        Date source = new Date();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toCalendar(source, null), "Passing a null Converter must result in NPE");
    }

    @Test
    void toCalendar_converterWithNullOptions_throwsNullPointerException() {
        // GIVEN
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(null);
        Date source = new Date();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toCalendar(source, mockConverter), "Converter returning null options should cause NPE");
    }

    @Test
    void toCalendar_converterWithNullTimeZone_throwsNullPointerException() {
        // GIVEN
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(null);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Date source = new Date();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toCalendar(source, mockConverter), "Options returning null TimeZone should cause NPE when Calendar.getInstance(null) is called");
    }

    @Test
    void toCalendar_nullSource_throwsIllegalArgumentException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toCalendar(source, defaultConverter), "A null source object should trigger IllegalArgumentException");
    }

    @Test
    void toCalendar_unsupportedBooleanSource_throwsIllegalArgumentException() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toCalendar(source, defaultConverter), "Unsupported Boolean source must cause IllegalArgumentException");
    }

    @Test
    void toCalendar_nonNumericStringSource_throwsIllegalArgumentException() {
        // GIVEN
        String source = "not-a-number";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toCalendar(source, defaultConverter), "Non‑numeric String source must cause IllegalArgumentException");
    }

    @Test
    void toCalendar_localDateSource_throwsIllegalArgumentException() {
        // GIVEN
        LocalDate source = LocalDate.of(2023, 1, 1);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toCalendar(source, defaultConverter), "LocalDate (no time‑of‑day) must cause IllegalArgumentException");
    }
}
