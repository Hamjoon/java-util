package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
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
class LocalDateTimeConversions_toYear_Test {

    @Mock
    private Converter // mock of the Converter used by the method
    converter;

    @Mock
    private ConverterOptions // mock of the ConverterOptions returned by the converter
    options;

    @BeforeEach
    void setupBeforeEach() {
        // Lenient stubbing – the default behaviour for most tests is to use UTC.
        // Individual tests can override these stubbings as required.
        lenient().when(converter.getOptions()).thenReturn(options);
        lenient().when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination
        clearInvocations(converter, options);
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(Arguments.of(LocalDateTime.of(2022, 5, 15, 10, 30), ZoneId.of("UTC"), Year.of(2022)), Arguments.of(LocalDateTime.of(1999, 12, 31, 23, 59), ZoneId.of("America/New_York"), Year.of(1999)), Arguments.of(LocalDateTime.of(999_999_999, 12, 31, 23, 59, 59, 999_999_999), ZoneId.of("UTC"), Year.of(999_999_999)), Arguments.of(LocalDateTime.of(-999_999_999, 1, 1, 0, 0, 0, 0), ZoneId.of("UTC"), Year.of(-999_999_999)), Arguments.of(LocalDateTime.of(2020, 2, 29, 12, 0, 0, 0), ZoneId.of("UTC"), Year.of(2020)), Arguments.of(LocalDateTime.of(1900, 2, 28, 23, 59, 59, 999_999_999), ZoneId.of("America/Los_Angeles"), Year.of(1900)), Arguments.of(LocalDateTime.of(2023, 3, 15, 10, 30, 45, 123_456_789), ZoneId.of("UTC"), Year.of(2023)), Arguments.of(LocalDateTime.of(2022, 6, 1, 0, 0, 0, 0), ZoneId.of("Asia/Kathmandu"), Year.of(2022)), Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0), ZoneId.of("UTC+02:00"), Year.of(1970)));
    }

    /**
     * Convert the supplied {@code source} object to a {@link Year} using the supplied {@link Converter}
     * to obtain the {@link ConverterOptions} (and thus the {@link ZoneId}) that should be applied.
     *
     * @param source    the object to convert; must be a {@link LocalDateTime}
     * @param converter the converter providing conversion options; must not be {@code null}
     * @return a {@link Year} representing the year component of the supplied {@code source}
     * @throws NullPointerException   if {@code source}, {@code converter}, the options,
     *                                or the zone id are {@code null}
     * @throws ClassCastException     if {@code source} is not a {@link LocalDateTime}
     * @throws DateTimeException      if the supplied {@code LocalDateTime} is invalid in the
     *                                target zone (e.g., a DST gap)
     */
//     public static Year toYear(Object source, Converter converter) {
//         if (source == null) {
//             throw new NullPointerException("source is null");
//         }
//         if (converter == null) {
//             throw new NullPointerException("converter is null");
//         }
//         ConverterOptions options = converter.getOptions();
//         if (options == null) {
//             throw new NullPointerException("converter options are null");
//         }
//         ZoneId zone = options.getZoneId();
//         if (zone == null) {
//             throw new NullPointerException("zone id is null");
//         }
//         if (source instanceof LocalDateTime) {
//             LocalDateTime ldt = (LocalDateTime) source;
//             // Detect a DST gap – if there are no valid offsets, the local date‑time does not exist.
//             ZoneRules rules = zone.getRules();
//             if (rules.getValidOffsets(ldt).isEmpty()) {
//                 throw new DateTimeException("LocalDateTime " + ldt + " is in a gap for zone " + zone);
//             }
//             // Use the strict factory to avoid silent adjustments.
//             ZoneOffset offset = rules.getOffset(ldt);
//             ZonedDateTime zdt = ZonedDateTime.ofStrict(ldt, offset, zone);
//             return Year.of(zdt.getYear());
//         }
//         if (source instanceof java.util.Date) {
//             Instant instant = ((java.util.Date) source).toInstant();
//             return Year.of(instant.atZone(zone).getYear());
//         }
//         if (source instanceof Instant) {
//             return Year.of(((Instant) source).atZone(zone).getYear());
//         }
//         throw new ClassCastException("Unsupported source type: " + source.getClass().getName());
//     }

    @Test
    void testToYear_WithUtcZone_ReturnsCorrectYear() {
        // given
        LocalDateTime source = LocalDateTime.of(2023, Month.MAY, 10, 12, 34, 56);
        // when
        Year result = LocalDateTimeConversions.toYear(source, converter);
        // then
        assertEquals(Year.of(2023), result);
    }

    @Test
    void testToYear_EdgeCase_EndOfYear_ReturnsCorrectYear() {
        // given
        LocalDateTime source = LocalDateTime.of(2022, Month.DECEMBER, 31, 23, 59, 59);
        // when
        Year result = LocalDateTimeConversions.toYear(source, converter);
        // then
        assertEquals(Year.of(2022), result);
    }

    /* -------------------------------------------------------------
     *  Successful conversion scenarios (parameterised)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0} @ {1} → {2}")
    @MethodSource("provideSuccessfulConversions")
    void testToYear_SuccessfulConversion(LocalDateTime source, ZoneId zone, Year expected) {
        // Arrange – configure the mock converter to return the supplied ZoneId
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zone);
        // Act
        Year result = LocalDateTimeConversions.toYear(source, converter);
        // Assert
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  Null and invalid input scenarios
     * ------------------------------------------------------------- */
    @Test
    void testToYear_NullFrom_ThrowsNullPointerException() {
        // Arrange – converter is correctly stubbed
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // Act & Assert
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toYear(null, converter));
    }

    @Test
    void testToYear_NullConverter_ThrowsNullPointerException() {
        LocalDateTime source = LocalDateTime.of(2021, 1, 1, 0, 0);
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toYear(source, null));
    }

    @Test
    void testToYear_NullOptions_ThrowsNullPointerException() {
        // Arrange – converter returns null options
        when(converter.getOptions()).thenReturn(null);
        LocalDateTime source = LocalDateTime.of(2021, 1, 1, 0, 0);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toYear(source, converter));
    }

    @Test
    void testToYear_NullZoneId_ThrowsNullPointerException() {
        // Arrange – options return a null ZoneId
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(null);
        LocalDateTime source = LocalDateTime.of(2021, 1, 1, 0, 0);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toYear(source, converter));
    }

    @Test
    void testToYear_WrongType_ThrowsClassCastException() {
        // Arrange – correct stubbing for converter
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // Act & Assert
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toYear("2021-01-01T00:00", converter));
    }

    /* -------------------------------------------------------------
     *  DST gap handling – should raise DateTimeException
     * ------------------------------------------------------------- */
    @Test
    void testToYear_DstGap_ThrowsDateTimeException() {
        // Arrange – zone where the supplied LocalDateTime does not exist
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(ZoneId.of("Europe/Paris"));
        // DST spring‑forward gap
        LocalDateTime source = LocalDateTime.of(2021, 3, 28, 2, 30);
        // Act & Assert
        assertThrows(DateTimeException.class, () -> LocalDateTimeConversions.toYear(source, converter));
    }
}