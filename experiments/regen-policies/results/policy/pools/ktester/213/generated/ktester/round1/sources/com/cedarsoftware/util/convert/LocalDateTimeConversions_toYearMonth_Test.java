package com.cedarsoftware.util.convert;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toYearMonth_Test {

    private Converter converterUtc;

    private Converter converterMinusTwo;

//     @BeforeEach
    void setupBeforeEach() {
        // Converter that uses UTC – the simplest, deterministic zone.
//         converterUtc = createConverterWithZone(ZoneId.of("UTC"));
        // Converter that uses a zone two hours behind UTC, to test date‑rollover behaviour.
//         converterMinusTwo = createConverterWithZone(ZoneId.of("-02:00"));
    }

    /**
     * Convenience factory for a {@link Converter} that uses the supplied {@link ZoneId}.
     * Internally a mocked {@link ConverterOptions} is used because {@code ConverterOptions}
     * is abstract in this library.
     */
//     private static Converter createConverterWithZone(ZoneId zoneId) {
//         ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
//         Mockito.when(mockOptions.getZoneId()).thenReturn(zoneId);
//         return new Converter(mockOptions);
//     }

    /**
     * Convenience factory for a mocked {@link ConverterOptions} that returns the given {@link ZoneId}.
     * Used by tests that need direct access to the {@code ConverterOptions} instance.
     */
//     private static ConverterOptions createMockOptions(ZoneId zoneId) {
//         ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
//         Mockito.when(mockOptions.getZoneId()).thenReturn(zoneId);
//         return mockOptions;
//     }

    /**
     * Convert an {@code Object} that must be a {@link LocalDateTime} to a {@link YearMonth}
     * using the {@link ZoneId} supplied by the {@link Converter}.
     *
     * @param from      the object to convert; must be a {@link LocalDateTime}
     * @param converter the {@link Converter} providing conversion options
     * @return the {@link YearMonth} derived from the supplied {@code LocalDateTime}
     *
     * @throws NullPointerException if {@code from}, {@code converter},
     *                              {@code converter.getOptions()}, or the zone are {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link LocalDateTime}
     */
//     public static YearMonth toYearMonth(Object from, Converter converter) {
//         // ---- argument validation -------------------------------------------------
//         Objects.requireNonNull(from, "from must not be null");
//         Objects.requireNonNull(converter, "converter must not be null");
//         ConverterOptions options = converter.getOptions();
//         Objects.requireNonNull(options, "converter.getOptions() must not be null");
//         ZoneId zone = options.getZoneId();
//         Objects.requireNonNull(zone, "options.getZoneId() must not be null");
//         if (!(from instanceof LocalDateTime)) {
//             throw new ClassCastException("Expected LocalDateTime but got " + from.getClass().getName());
//         }
//         // ---- conversion ---------------------------------------------------------
//         LocalDateTime ldt = (LocalDateTime) from;
//         // Treat the LocalDateTime as an instant in UTC
//         Instant instant = ldt.atOffset(ZoneOffset.UTC).toInstant();
//         // Shift that instant into the target zone
//         ZonedDateTime zoned = instant.atZone(zone);
//         // Extract YearMonth from the zoned date‑time
//         return YearMonth.from(zoned);
//     }

//     @Test
//     void toYearMonth_WithUtcZone_ReturnsCorrectYearMonth() {
//         // GIVEN
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 15, 10, 20, 30);
//         // WHEN
//         YearMonth result = LocalDateTimeConversions.toYearMonth(ldt, converterUtc);
//         // THEN
//         assertEquals(YearMonth.of(2023, 5), result, "YearMonth should be derived directly from the supplied LocalDateTime when the zone is UTC");
//     }

//     @Test
//     void toYearMonth_WithNegativeOffsetCausesPreviousMonth() {
//         // GIVEN
//         // 2023‑01‑01T00:30 in a zone that is UTC‑02:00 becomes 2022‑12‑31 in UTC,
//         // therefore the resulting YearMonth should be 2022‑12.
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.JANUARY, 1, 0, 30);
//         // WHEN
//         YearMonth result = LocalDateTimeConversions.toYearMonth(ldt, converterMinusTwo);
//         // THEN
//         assertEquals(YearMonth.of(2022, 12), result, "A zone offset that moves the instant to the previous day should affect the YearMonth");
//     }

//     @Test
//     void toYearMonth_WithPositiveOffsetDoesNotChangeMonth() {
//         // GIVEN
//         // 2023‑03‑31T23:30 in a zone that is UTC+02:00 becomes 2023‑04‑01T01:30 UTC,
//         // therefore the resulting YearMonth should be 2023‑04.
//         Converter plusTwoConverter = createConverterWithZone(ZoneId.of("+02:00"));
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 31, 23, 30);
//         // WHEN
//         YearMonth result = LocalDateTimeConversions.toYearMonth(ldt, plusTwoConverter);
//         // THEN
//         assertEquals(YearMonth.of(2023, 4), result, "A positive zone offset that rolls the date forward should be reflected in the YearMonth");
//     }

    /**
     * Normal conversion – UTC zone.
     */
//     @Test
//     void normalConversion_UtcZone() {
//         LocalDateTime from = LocalDateTime.of(2023, 5, 15, 10, 30);
//         Converter converter = new Converter(createMockOptions(ZoneId.of("UTC")));
//         YearMonth expected = YearMonth.of(2023, 5);
//         YearMonth actual = LocalDateTimeConversions.toYearMonth(from, converter);
//         assertEquals(expected, actual);
//     }

    /**
     * Normal conversion – non‑UTC zone (Europe/Paris). The zone is attached
     * without shifting the local fields, therefore the month stays the same.
     */
//     @Test
//     void normalConversion_NonUtcZone_EuropeParis() {
//         LocalDateTime from = LocalDateTime.of(2023, 12, 31, 23, 45);
//         Converter converter = new Converter(createMockOptions(ZoneId.of("Europe/Paris")));
//         YearMonth expected = YearMonth.of(2023, 12);
//         YearMonth actual = LocalDateTimeConversions.toYearMonth(from, converter);
//         assertEquals(expected, actual);
//     }

    /**
     * Null `from` argument should result in a {@link NullPointerException}.
     */
//     @Test
//     void nullFromArgument_throwsNPE() {
//         Converter converter = new Converter(createMockOptions(ZoneId.of("UTC")));
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toYearMonth(null, converter));
//     }

    /**
     * Null `converter` argument should result in a {@link NullPointerException}.
     */
//     @Test
//     void nullConverterArgument_throwsNPE() {
//         LocalDateTime from = LocalDateTime.now();
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toYearMonth(from, null));
//     }

    /**
     * Converter that returns {@code null} for {@code getOptions()}.
     * Expect a {@link NullPointerException} when the method accesses the options.
     */
//     @Test
//     void converterWithNullOptions_throwsNPE() {
//         // Mock a Converter that returns null for getOptions()
//         Converter mockConverter = Mockito.mock(Converter.class);
//         Mockito.when(mockConverter.getOptions()).thenReturn(null);
//         LocalDateTime from = LocalDateTime.now();
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toYearMonth(from, mockConverter));
//     }

    /**
     * Options that contain a {@code null} {@link ZoneId}.
     * The call to {@code atZone(null)} must throw a {@link NullPointerException}.
     */
//     @Test
//     void optionsWithNullZoneId_throwsNPE() {
//         // Mock options whose getZoneId() returns null
//         ConverterOptions optionsWithNullZone = Mockito.mock(ConverterOptions.class);
//         Mockito.when(optionsWithNullZone.getZoneId()).thenReturn(null);
//         Converter converter = new Converter(optionsWithNullZone);
//         LocalDateTime from = LocalDateTime.now();
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toYearMonth(from, converter));
//     }

    /**
     * Invalid `from` type (String) should cause a {@link ClassCastException}.
     */
//     @Test
//     void invalidFromType_throwsClassCastException() {
//         Converter converter = new Converter(createMockOptions(ZoneId.of("UTC")));
//         assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toYearMonth("2023-05-01", converter));
//     }

    /**
     * Leap‑year February conversion.
     */
//     @Test
//     void leapYearFebruaryConversion() {
//         LocalDateTime from = LocalDateTime.of(2020, 2, 29, 15, 45);
//         Converter converter = new Converter(createMockOptions(ZoneId.of("UTC")));
//         YearMonth expected = YearMonth.of(2020, 2);
//         YearMonth actual = LocalDateTimeConversions.toYearMonth(from, converter);
//         assertEquals(expected, actual);
//     }

    /**
     * Minimum {@link LocalDateTime} conversion (year -999999999).
     */
//     @Test
//     void minimumLocalDateTimeConversion() {
//         LocalDateTime from = LocalDateTime.of(-999_999_999, 1, 1, 0, 0);
//         Converter converter = new Converter(createMockOptions(ZoneId.of("UTC")));
//         YearMonth expected = YearMonth.of(-999_999_999, 1);
//         YearMonth actual = LocalDateTimeConversions.toYearMonth(from, converter);
//         assertEquals(expected, actual);
//     }

    /**
     * Maximum {@link LocalDateTime} conversion (year 999999999).
     */
//     @Test
//     void maximumLocalDateTimeConversion() {
//         LocalDateTime from = LocalDateTime.of(999_999_999, 12, 31, 23, 59, 59, 999_999_999);
//         Converter converter = new Converter(createMockOptions(ZoneId.of("UTC")));
//         YearMonth expected = YearMonth.of(999_999_999, 12);
//         YearMonth actual = LocalDateTimeConversions.toYearMonth(from, converter);
//         assertEquals(expected, actual);
//     }

    /**
     * Conversion with a non‑standard offset ZoneId (+05:30). The month should stay unchanged.
     */
//     @Test
//     void nonStandardOffsetZoneId_Plus0530() {
//         LocalDateTime from = LocalDateTime.of(2023, 8, 15, 12, 0);
//         Converter converter = new Converter(createMockOptions(ZoneOffset.ofHoursMinutes(5, 30)));
//         YearMonth expected = YearMonth.of(2023, 8);
//         YearMonth actual = LocalDateTimeConversions.toYearMonth(from, converter);
//         assertEquals(expected, actual);
//     }

    /**
     * Conversion during the DST gap in America/New_York.
     * The local date‑time 2023‑03‑12T02:30 does not exist, but the method should still
     * return the month March 2023.
     */
//     @Test
//     void dstGap_AmericaNewYork() {
//         LocalDateTime from = LocalDateTime.of(2023, 3, 12, 2, 30);
//         Converter converter = new Converter(createMockOptions(ZoneId.of("America/New_York")));
//         YearMonth expected = YearMonth.of(2023, 3);
//         YearMonth actual = LocalDateTimeConversions.toYearMonth(from, converter);
//         assertEquals(expected, actual);
//     }

    /**
     * Verify that the original {@link LocalDateTime} instance remains unchanged after conversion.
     */
//     @Test
//     void originalLocalDateTimeImmutability() {
//         LocalDateTime original = LocalDateTime.of(2022, 11, 5, 9, 15);
//         // reference for later comparison
//         LocalDateTime copyBefore = original;
//         Converter converter = new Converter(createMockOptions(ZoneId.of("Europe/London")));
//         YearMonth result = LocalDateTimeConversions.toYearMonth(original, converter);
//         assertEquals(YearMonth.of(2022, 11), result);
//         // The original instance must be exactly the same (immutability guarantee)
//         assertSame(copyBefore, original, "LocalDateTime should remain unchanged (same instance)");
//     }
}