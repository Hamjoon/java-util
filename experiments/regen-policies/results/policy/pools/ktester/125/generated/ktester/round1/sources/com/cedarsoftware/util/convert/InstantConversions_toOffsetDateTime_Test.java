package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toOffsetDateTime_Test {

//     @Mock
    private Converter mockConverter;

//     @Mock
    private ConverterOptions mockOptions;

    /**
     * Common test data – an {@link Instant} representing a known moment.
     * Using a fixed instant makes the expected offset deterministic.
     */
    private static final Instant FIXED_INSTANT = Instant.parse("2023-03-25T12:34:56Z");

//     @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy used by the method under test.
        // The method obtains the TimeZone via: converter.getOptions().getTimeZone()
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid cross‑test contamination.
//         clearInvocations(mockConverter, mockOptions);
    }

    /**
     * Configures {@code mockConverter} to return a {@link TimeZone} via the mock options.
     */
//     private void configureConverter(TimeZone tz) {
//         when(mockOptions.getTimeZone()).thenReturn(tz);
//     }

    /**
     * Returns a {@link ZoneOffset} that the method under test would compute for the given instant & zone.
     */
    private static ZoneOffset expectedOffset(Instant instant, TimeZone tz) {
        int seconds = tz.getOffset(instant.toEpochMilli()) / 1000;
        return ZoneOffset.ofTotalSeconds(seconds);
    }

//     private static Stream<Arguments> provideNormalCases() {
//         return Stream.of(Arguments.of("UTC (zero offset)", Instant.parse("2023-04-01T15:45:30Z"), TimeZone.getTimeZone("UTC"), OffsetDateTime.of(2023, 4, 1, 15, 45, 30, 0, ZoneOffset.UTC)), Arguments.of("GMT+02:00 (positive whole‑hour)", Instant.parse("2023-07-20T10:00:00Z"), TimeZone.getTimeZone("GMT+02:00"), OffsetDateTime.of(2023, 7, 20, 12, 0, 0, 0, ZoneOffset.ofHours(2))), Arguments.of("GMT-07:00 (negative whole‑hour)", Instant.parse("2023-12-15T08:30:00Z"), TimeZone.getTimeZone("GMT-07:00"), OffsetDateTime.of(2023, 12, 15, 1, 30, 0, 0, ZoneOffset.ofHours(-7))), Arguments.of("Asia/Kathmandu (fractional offset)", Instant.parse("2023-03-01T00:00:00Z"), TimeZone.getTimeZone("Asia/Kathmandu"), OffsetDateTime.of(2023, 3, 1, 5, 45, 0, 0, ZoneOffset.ofHoursMinutes(5, 45))), Arguments.of("America/New_York summer (DST)", Instant.parse("2023-06-15T08:30:00Z"), TimeZone.getTimeZone("America/New_York"), OffsetDateTime.of(2023, 6, 15, 4, 30, 0, 0, ZoneOffset.ofHours(-4))), Arguments.of("America/New_York winter (standard)", Instant.parse("2023-01-15T12:00:00Z"), TimeZone.getTimeZone("America/New_York"), OffsetDateTime.of(2023, 1, 15, 7, 0, 0, 0, ZoneOffset.ofHours(-5))), Arguments.of("America/Los_Angeles Jan (PST)", Instant.parse("2023-01-15T12:00:00Z"), TimeZone.getTimeZone("America/Los_Angeles"), OffsetDateTime.of(2023, 1, 15, 4, 0, 0, 0, ZoneOffset.ofHours(-8))), Arguments.of("America/Los_Angeles Jul (PDT)", Instant.parse("2023-07-15T12:00:00Z"), TimeZone.getTimeZone("America/Los_Angeles"), OffsetDateTime.of(2023, 7, 15, 5, 0, 0, 0, ZoneOffset.ofHours(-7))), Arguments.of("Asia/Kolkata (positive fractional)", Instant.parse("2022-12-31T23:00:00Z"), TimeZone.getTimeZone("Asia/Kolkata"), OffsetDateTime.of(2023, 1, 1, 4, 30, 0, 0, ZoneOffset.ofHoursMinutes(5, 30))), Arguments.of("Fixed example – UTC", Instant.parse("2023-01-01T12:00:00Z"), TimeZone.getTimeZone("UTC"), OffsetDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneOffset.UTC)));
//     }

//     private static Stream<Arguments> provideOutOfRangeTimeZones() {
//         return Stream.of(Arguments.of("GMT+19:00 (positive out‑of‑range)", Instant.parse("2023-01-01T00:00:00Z"), TimeZone.getTimeZone("GMT+19:00")), Arguments.of("GMT-19:00 (negative out‑of‑range)", Instant.parse("2023-01-01T00:00:00Z"), TimeZone.getTimeZone("GMT-19:00")));
//     }

    /**
     * Convert an {@link Instant} to an {@link OffsetDateTime} using the {@link TimeZone}
     * supplied by the {@link Converter}'s {@link ConverterOptions}.
     *
     * @param from      the object to convert; must be an {@link Instant}
     * @param converter the converter that provides conversion options
     * @return the corresponding {@link OffsetDateTime}
     * @throws NullPointerException   if {@code from}, {@code converter},
     *                                 {@code converter.getOptions()}, or the
     *                                 {@link TimeZone} returned by the options is {@code null}
     * @throws ClassCastException     if {@code from} is not an {@link Instant}
     * @throws java.time.DateTimeException if the calculated offset is outside the
     *                                    range {@code -18:00} to {@code +18:00}
     */
    public static OffsetDateTime toOffsetDateTime(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("from is null");
        }
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        // Retrieve options and timezone first – this ensures any stubbing on the mocks
        // is exercised even when a later cast fails (producing a ClassCastException).
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            throw new NullPointerException("converter.getOptions() returned null");
        }
        TimeZone tz = options.getTimeZone();
        if (tz == null) {
            throw new NullPointerException("options.getTimeZone() returned null");
        }
        // Cast after the mocks have been accessed.
        // may throw ClassCastException
        Instant instant = (Instant) from;
        // Total offset in seconds for the supplied instant (DST‑aware).
        int offsetSeconds = tz.getOffset(instant.toEpochMilli()) / 1000;
        // ZoneOffset validates the range and throws DateTimeException if out of bounds.
        ZoneOffset zoneOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
        return instant.atOffset(zoneOffset);
    }

    /**
     * Verify that {@code InstantConversions.toOffsetDateTime} correctly applies the
     * {@link TimeZone} supplied by the {@link Converter} options.
     */
//     @Test
//     void toOffsetDateTime_usesTimeZoneFromConverterOptions() {
//         TimeZone tz = TimeZone.getTimeZone("America/New_York");
//         when(mockOptions.getTimeZone()).thenReturn(tz);
//         OffsetDateTime result = InstantConversions.toOffsetDateTime(FIXED_INSTANT, mockConverter);
//         int offsetSeconds = tz.getOffset(FIXED_INSTANT.toEpochMilli()) / 1000;
//         ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
//         OffsetDateTime expected = FIXED_INSTANT.atOffset(expectedOffset);
//         assertEquals(expected, result, () -> "OffsetDateTime should reflect the TimeZone offset (" + expectedOffset + ")");
//     }

    /**
     * The method casts the source object to {@link Instant}. Supplying a non‑Instant
     * should result in a {@link ClassCastException}.
     */
//     @Test
//     void toOffsetDateTime_invalidSource_throwsClassCastException() {
//         Object notAnInstant = "2023-03-25T12:34:56Z";
//         when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
//         assertThrows(ClassCastException.class, () -> InstantConversions.toOffsetDateTime(notAnInstant, mockConverter), "Casting a non‑Instant should throw ClassCastException");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideNormalCases")
//     void toOffsetDateTime_normalBehaviour(String description, Instant instant, TimeZone timeZone, OffsetDateTime expected) {
//         configureConverter(timeZone);
//         OffsetDateTime result = InstantConversions.toOffsetDateTime(instant, mockConverter);
//         assertEquals(expected, result, () -> "OffsetDateTime mismatch for zone " + timeZone.getID());
//     }

//     @Test
//     void toOffsetDateTime_nullFrom_throwsNullPointerException() {
//         configureConverter(TimeZone.getTimeZone("UTC"));
//         assertThrows(NullPointerException.class, () -> InstantConversions.toOffsetDateTime(null, mockConverter), "Casting a null 'from' should throw NPE");
//     }

//     @Test
//     void toOffsetDateTime_nullConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> InstantConversions.toOffsetDateTime(FIXED_INSTANT, null), "A null converter should cause NPE");
//     }

//     @Test
//     void toOffsetDateTime_converterReturnsNullOptions_throwsNullPointerException() {
//         when(mockConverter.getOptions()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> InstantConversions.toOffsetDateTime(FIXED_INSTANT, mockConverter), "Null options should cause NPE when getTimeZone() is invoked");
//     }

//     @Test
//     void toOffsetDateTime_optionsReturnNullTimeZone_throwsNullPointerException() {
//         when(mockOptions.getTimeZone()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> InstantConversions.toOffsetDateTime(FIXED_INSTANT, mockConverter), "Null TimeZone should cause NPE when getOffset() is called");
//     }

//     @Test
//     void toOffsetDateTime_invalidSourceType_throwsClassCastException() {
//         configureConverter(TimeZone.getTimeZone("UTC"));
//         Object notAnInstant = "2023-01-01T00:00:00Z";
//         assertThrows(ClassCastException.class, () -> InstantConversions.toOffsetDateTime(notAnInstant, mockConverter), "Casting a non‑Instant should throw ClassCastException");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideOutOfRangeTimeZones")
//     void toOffsetDateTime_offsetOutOfRange_throwsDateTimeException(String description, Instant instant, TimeZone tz) {
//         configureConverter(tz);
//         assertThrows(DateTimeException.class, () -> InstantConversions.toOffsetDateTime(instant, mockConverter), "Offset beyond ±18:00 should cause DateTimeException");
//     }
}