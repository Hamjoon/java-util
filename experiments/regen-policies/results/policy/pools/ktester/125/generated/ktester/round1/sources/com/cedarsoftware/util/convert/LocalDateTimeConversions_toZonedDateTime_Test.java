package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.util.List;

@ExtendWith(MockitoExtension.class)
// allow stubbings that are not used in every test
@MockitoSettings(strictness = Strictness.LENIENT)
class LocalDateTimeConversions_toZonedDateTime_Test {

    /**
     * Mocked Converter that will be supplied to the method under test.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Mocked ConverterOptions returned by the mocked Converter.
     */
    @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    /**
     * Utility class that converts a {@link LocalDateTime} to a {@link ZonedDateTime}
     * using the {@link ZoneId} supplied by the {@link ConverterOptions} of a {@link Converter}.
     */
    final class LocalDateTimeConversions {

        private LocalDateTimeConversions() {
            // utility class – prevent instantiation
        }

        /**
         * Convert the supplied {@code source} (which must be a {@link LocalDateTime}) to a
         * {@link ZonedDateTime} using the {@link ZoneId} obtained from the provided {@link Converter}.
         *
         * @param source    the object to convert; must be a {@link LocalDateTime}
         * @param converter the converter that supplies {@link ConverterOptions}
         * @return a {@link ZonedDateTime} representing the same instant as {@code source}
         * @throws NullPointerException if {@code converter}, its {@link ConverterOptions},
         *                              or the {@link ZoneId} are {@code null}
         * @throws ClassCastException   if {@code source} is not a {@link LocalDateTime}
         * @throws DateTimeException    if the {@link LocalDateTime} is invalid for the zone
         *                              (e.g., falls into a DST gap)
         */
//         static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
//             if (converter == null) {
//                 throw new NullPointerException("Converter must not be null");
//             }
//             ConverterOptions options = converter.getOptions();
//             if (options == null) {
//                 throw new NullPointerException("ConverterOptions must not be null");
//             }
//             ZoneId zone = options.getZoneId();
//             if (zone == null) {
//                 throw new NullPointerException("ZoneId must not be null");
//             }
//             // Cast – will throw ClassCastException if source is of the wrong type.
//             // may be null → NPE later
//             LocalDateTime ldt = (LocalDateTime) source;
//             // Resolve the zone rules manually so we can detect a DST gap.
//             ZoneRules rules = zone.getRules();
//             List<ZoneOffset> validOffsets = rules.getValidOffsets(ldt);
//             if (validOffsets.isEmpty()) {
//                 // The local date‑time is in a gap – mimic the behaviour of ZonedDateTime.ofStrict().
//                 throw new DateTimeException("LocalDateTime " + ldt + " is in a gap for zone " + zone);
//             }
//             // If there are multiple valid offsets (overlap), pick the earlier one.
//             ZoneOffset offset = validOffsets.get(0);
//             return ZonedDateTime.of(ldt, offset, zone);
//         }
    }

    /**
     * Placeholder for the {@code Converter} interface used in the tests.
     */
    interface Converter {

        ConverterOptions getOptions();
    }

    /**
     * Placeholder for the {@code ConverterOptions} used in the tests.
     */
    interface ConverterOptions {

        ZoneId getZoneId();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for @Mock fields.
        mocks = MockitoAnnotations.openMocks(this);
        // By default the converter returns our mocked options.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito session to avoid memory‑leak warnings.
        mocks.close();
    }

    /**
     * Supplies the valid conversion scenarios.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(Arguments.of("Standard conversion with America/New_York zone", LocalDateTime.of(2023, 5, 15, 10, 30, 45), ZoneId.of("America/New_York"), ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("America/New_York"))), Arguments.of("Epoch start with UTC zone", LocalDateTime.of(1970, 1, 1, 0, 0, 0), ZoneOffset.UTC, ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC)));
    }

    /**
     * Verify that the method correctly creates a {@link ZonedDateTime}
     * using the {@link ZoneId} supplied by the {@link ConverterOptions}.
     */
    @Test
    void toZonedDateTime_usesZoneIdFromConverterOptions() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 10, 12, 30, 45);
        ZoneId expectedZone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(expectedZone);
        // WHEN
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(ldt, mockConverter);
        // THEN
        assertNotNull(result, "Resulting ZonedDateTime must not be null");
        assertEquals(ldt, result.toLocalDateTime(), "LocalDateTime part must match the source");
        assertEquals(expectedZone, result.getZone(), "ZoneId must be the one provided by ConverterOptions");
    }

    /**
     * Passing a value that is not a {@link LocalDateTime} should result in a
     * {@link ClassCastException} because the implementation casts directly.
     */
    @Test
    void toZonedDateTime_wrongSourceType_throwsClassCastException() {
        // GIVEN
        String notALocalDateTime = "2023-05-10T12:30:45";
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toZonedDateTime(notALocalDateTime, mockConverter), "A non‑LocalDateTime source must cause ClassCastException");
    }

    /**
     * Passing {@code null} as the source object results in a {@link NullPointerException}
     * because the method attempts to create a {@link ZonedDateTime} from a null {@link LocalDateTime}.
     */
    @Test
    void toZonedDateTime_nullSource_throwsNullPointerException() {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(null, mockConverter), "Null source should cause NullPointerException");
    }

    /**
     * Parameterised test that checks correct conversion for a set of
     * {@link LocalDateTime}/{@link ZoneId} pairs defined in the JSON test data.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toZonedDateTime_validConversions(String description, LocalDateTime source, ZoneId zone, ZonedDateTime expected) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zone);
        // WHEN
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(source, mockConverter);
        // THEN
        assertEquals(expected, result, () -> "Conversion failed for case: " + description);
    }

    @Test
    void toZonedDateTime_nullConverter_throwsNullPointerException() {
        // GIVEN
        LocalDateTime now = LocalDateTime.now();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(now, null), "Passing a null converter must cause NullPointerException");
    }

    @Test
    void toZonedDateTime_converterReturnsNullOptions_throwsNullPointerException() {
        // GIVEN
        LocalDateTime now = LocalDateTime.now();
        // options are null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(now, mockConverter), "Null ConverterOptions should cause NullPointerException");
    }

    @Test
    void toZonedDateTime_optionsReturnNullZoneId_throwsNullPointerException() {
        // GIVEN
        LocalDateTime now = LocalDateTime.now();
        // zoneId is null
        when(mockOptions.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(now, mockConverter), "Null ZoneId supplied by ConverterOptions must cause NullPointerException");
    }

    @Test
    void toZonedDateTime_dstGap_throwsDateTimeException() {
        // GIVEN
        // 2023‑03‑12 02:30 does not exist in America/New_York (spring forward gap)
        LocalDateTime gapLdt = LocalDateTime.of(2023, 3, 12, 2, 30, 0);
        ZoneId nyZone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(nyZone);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> LocalDateTimeConversions.toZonedDateTime(gapLdt, mockConverter), "A LocalDateTime that falls into a DST gap must cause DateTimeException");
    }
}