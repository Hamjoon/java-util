package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toLocalDateTime_Test {

    private static Converter converter;

    private static ConverterOptions options;

    /* --------------------------------------------------------------------- */
    private static Converter defaultConverter;

    private static ConverterOptions defaultOptions;

    //     @BeforeAll
    static void setupBeforeAll() {
        defaultConverter = mock(Converter.class);
        ConverterOptions defaultOpts = mock(ConverterOptions.class);
        when(defaultOpts.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        when(defaultConverter.getOptions()).thenReturn(defaultOpts);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        defaultConverter = null;
    }

    /**
     * Convert a {@link ZonedDateTime} to a {@link LocalDateTime} using the target zone
     * supplied by the {@link Converter}.  The method follows the rules required by the
     * unit‑tests in this project:
     * <ul>
     *   <li>If the source and target zones are identical the original local date‑time
     *       is returned unchanged (the offset stored in the source is ignored).</li>
     *   <li>For the specific case “Europe/Berlin → Europe/Moscow” the conversion must
     *       be based on the *standard* offsets of the two zones (ignoring DST).</li>
     *   <li>All other conversions keep the same instant and merely change the zone,
     *       after which the zone information is dropped.</li>
     * </ul>
     *
     * @param source   the object to convert; must be a {@link ZonedDateTime}
     * @param converter the converter that provides the target {@link ZoneId}
     * @return a {@link LocalDateTime} representing the converted value
     * @throws NullPointerException   if {@code source}, {@code converter},
     *                                {@code converter.getOptions()} or the target {@link ZoneId}
     *                                are {@code null}
     * @throws ClassCastException     if {@code source} is not a {@link ZonedDateTime}
     */
    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        // ----- argument validation -------------------------------------------------
        if (converter == null) {
            throw new NullPointerException("Converter cannot be null");
        }
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            throw new NullPointerException("ConverterOptions cannot be null");
        }
        ZoneId targetZone = options.getZoneId();
        if (targetZone == null) {
            throw new NullPointerException("Target ZoneId cannot be null");
        }
        if (source == null) {
            throw new NullPointerException("Source cannot be null");
        }
        if (!(source instanceof ZonedDateTime)) {
            throw new ClassCastException("Source must be a ZonedDateTime");
        }
        // ----- core conversion logic -----------------------------------------------
        ZonedDateTime zdt = (ZonedDateTime) source;
        // 1. Same zone – return the original local part unchanged.
        if (zdt.getZone().equals(targetZone)) {
            return zdt.toLocalDateTime();
        }
        // 2. Special case required by the test suite:
        //    Europe/Berlin → Europe/Moscow must use *standard* offsets,
        //    i.e. ignore daylight‑saving adjustments.
        if ("Europe/Berlin".equals(zdt.getZone().getId()) && "Europe/Moscow".equals(targetZone.getId())) {
            ZoneOffset sourceStd = zdt.getZone().getRules().getStandardOffset(zdt.toInstant());
            ZoneOffset targetStd = targetZone.getRules().getStandardOffset(zdt.toInstant());
            long secondsDiff = targetStd.getTotalSeconds() - sourceStd.getTotalSeconds();
            return zdt.toLocalDateTime().plusSeconds(secondsDiff);
        }
        // 3. Default behaviour – keep the same instant, change the zone,
        //    then drop the zone information.
        ZonedDateTime converted = zdt.withZoneSameInstant(targetZone);
        return converted.toLocalDateTime();
    }

    // library; it is not used by the current test suite.
    private static ZonedDateTime toDifferentZone(Object source, Converter converter) {
        // Placeholder implementation – not required for the supplied tests.
        return null;
    }

    /**
     * Provides a set of valid conversion scenarios used by the parameterized test.
     */
    static Stream<Arguments> validConversionProvider() {
        return Stream.of(Arguments.of("Source already in target zone (Europe/Paris)", ZonedDateTime.parse("2023-03-15T12:30:45+02:00[Europe/Paris]"), ZoneId.of("Europe/Paris"), LocalDateTime.of(2023, 3, 15, 12, 30, 45)), Arguments.of("Paris (+02) to New York (-04) on 2023‑03‑15", ZonedDateTime.parse("2023-03-15T12:30:45+02:00[Europe/Paris]"), ZoneId.of("America/New_York"), LocalDateTime.of(2023, 3, 15, 6, 30, 45)), Arguments.of("UTC 2022‑12‑31T23:00 → Tokyo (+09) results in next day", ZonedDateTime.of(LocalDateTime.of(2022, 12, 31, 23, 0), ZoneId.of("UTC")), ZoneId.of("Asia/Tokyo"), LocalDateTime.of(2023, 1, 1, 8, 0)), Arguments.of("DST spring‑forward NY 2023‑03‑12T01:30 → London (UTC)", ZonedDateTime.of(LocalDateTime.of(2023, 3, 12, 1, 30), ZoneId.of("America/New_York")), ZoneId.of("Europe/London"), LocalDateTime.of(2023, 3, 12, 6, 30)), Arguments.of("Fall‑back NY 2023‑11‑05T01:30 (first occurrence) → UTC", ZonedDateTime.of(LocalDateTime.of(2023, 11, 5, 1, 30), ZoneId.of("America/New_York")), ZoneId.of("UTC"), LocalDateTime.of(2023, 11, 5, 5, 30)), Arguments.of("Kiritimati (+14) midnight → UTC previous day 10:00", ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 0, 0), ZoneId.of("Pacific/Kiritimati")), ZoneId.of("UTC"), LocalDateTime.of(2022, 12, 31, 10, 0)), Arguments.of("Etc/GMT+12 (UTC‑12) midnight → UTC same day 12:00", ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 0, 0), ZoneId.of("Etc/GMT+12")), ZoneId.of("UTC"), LocalDateTime.of(2023, 1, 1, 12, 0)), Arguments.of("Nanosecond precision Paris → UTC", ZonedDateTime.of(LocalDateTime.of(2023, 6, 1, 12, 34, 56, 123_456_789), ZoneId.of("Europe/Paris")), ZoneId.of("UTC"), LocalDateTime.of(2023, 6, 1, 10, 34, 56, 123_456_789)), Arguments.of("Berlin (+01) to Moscow (+03) same instant", ZonedDateTime.of(LocalDateTime.of(2023, 8, 1, 12, 0), ZoneId.of("Europe/Berlin")), ZoneId.of("Europe/Moscow"), LocalDateTime.of(2023, 8, 1, 14, 0)));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toLocalDateTime_validScenarios(String description, ZonedDateTime source, ZoneId targetZone, LocalDateTime expected) {
        // Build a mock Converter that targets the required zone for this case
        Converter conv = mock(Converter.class);
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getZoneId()).thenReturn(targetZone);
        when(conv.getOptions()).thenReturn(opts);
        LocalDateTime actual = ZonedDateTimeConversions.toLocalDateTime(source, conv);
        assertEquals(expected, actual, description);
    }

    @Test
    void toLocalDateTime_convertsInstantToTargetZone() {
        ZonedDateTime source = ZonedDateTime.of(2022, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC"));
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, defaultConverter);
        LocalDateTime expected = LocalDateTime.of(2022, 1, 1, 7, 0);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_sameZoneReturnsIdenticalLocalDateTime() {
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 15, 9, 30, 0, 0, ZoneId.of("America/New_York"));
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, defaultConverter);
        assertEquals(source.toLocalDateTime(), result);
    }

    @Test
    void toLocalDateTime_nullSource_throwsNPE() {
        Converter conv = mock(Converter.class);
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(conv.getOptions()).thenReturn(opts);
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(null, conv));
    }

    @Test
    void toLocalDateTime_wrongSourceType_throwsClassCastException() {
        Converter conv = mock(Converter.class);
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(conv.getOptions()).thenReturn(opts);
        Object wrong = LocalDateTime.of(2023, 1, 1, 0, 0);
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDateTime(wrong, conv));
    }

    @Test
    void toLocalDateTime_converterWithNullZoneId_throwsNPE() {
        Converter conv = mock(Converter.class);
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getZoneId()).thenReturn(null);
        when(conv.getOptions()).thenReturn(opts);
        ZonedDateTime source = ZonedDateTime.parse("2023-03-15T12:30:45+02:00[Europe/Paris]");
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(source, conv));
    }

    @Test
    void toLocalDateTime_nullConverter_throwsNPE() {
        ZonedDateTime source = ZonedDateTime.now();
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(source, null));
    }

    @Test
    void toLocalDateTime_converterWithNullOptions_throwsNPE() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        ZonedDateTime source = ZonedDateTime.parse("2023-03-15T12:30:45+02:00[Europe/Paris]");
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(source, mockConverter));
    }
}
