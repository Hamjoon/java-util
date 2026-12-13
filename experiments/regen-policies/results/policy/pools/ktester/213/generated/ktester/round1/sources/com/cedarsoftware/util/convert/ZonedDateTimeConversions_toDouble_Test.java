package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toDouble_Test {

    /**
     * Real {@link Converter} used for the happy‑path test.
     */
    private static Converter realConverter;

    /**
     * A dummy {@link Converter} that will be passed to the method under test in the
     * remaining tests.
     */
    private static Converter dummyConverter;

//     @BeforeAll
    static void setupBeforeAll() {
        // Use Mockito mocks – the actual conversion logic is exercised via
        // InstantConversions, which we mock where necessary.
//         realConverter = mock(Converter.class);
//         dummyConverter = mock(Converter.class);
    }

    /**
     * Convert a {@link ZonedDateTime} to a {@code double} value.
     * <p>
     * The conversion is performed by first converting the {@code ZonedDateTime}
     * to an {@link Instant} and then delegating to {@link InstantConversions#toDouble(Object, Converter)}.
     *
     * @param source    the object to convert; must be a {@link ZonedDateTime}
     * @param converter the {@link Converter} to use for the underlying conversion
     * @return the {@code double} representation of the supplied {@code ZonedDateTime}
     * @throws NullPointerException if {@code source} is {@code null} or if {@code converter} is {@code null}
     * @throws ClassCastException   if {@code source} is not a {@link ZonedDateTime}
     */
//     public static double toDouble(Object source, Converter converter) {
//         // The method historically relied on a cast to trigger a NPE for a null source.
//         // Keeping that behaviour for compatibility.
//         // may throw NPE or ClassCastException
//         ZonedDateTime zdt = (ZonedDateTime) source;
//         // New requirement: a null converter must cause a NullPointerException.
//         if (converter == null) {
//             throw new NullPointerException("Converter argument is null");
//         }
//         // Convert to Instant and delegate.
//         Instant instant = zdt.toInstant();
//         return InstantConversions.toDouble(instant, converter);
//     }

    /**
     * Convert a {@link ZonedDateTime} to an {@link Instant}.
     * This helper mirrors the pattern used in other conversion classes.
     *
     * @param source    the object to convert; must be a {@link ZonedDateTime}
     * @param converter the {@link Converter} (currently unused but kept for API symmetry)
     * @return the {@link Instant} representation of the supplied {@code ZonedDateTime}
     * @throws NullPointerException if {@code source} is {@code null}
     * @throws ClassCastException   if {@code source} is not a {@link ZonedDateTime}
     */
//     public static Instant toInstant(Object source, Converter converter) {
//         // The converter argument is not needed for this simple conversion,
//         // but we keep it to stay consistent with the other conversion utilities.
//         // may throw NPE or ClassCastException
//         ZonedDateTime zdt = (ZonedDateTime) source;
//         return zdt.toInstant();
//     }

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to a {@code double}
     * by delegating to {@link InstantConversions#toDouble(Object, Converter)}.
     */
//     @Test
//     void toDouble_givenZonedDateTime_returnsInstantConversion() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 30, 45, 123_456_789, ZoneOffset.UTC);
//         Instant instant = zdt.toInstant();
//         // default behaviour of InstantConversions
//         double expected = instant.toEpochMilli();
//         // Mock the static call so we know exactly what InstantConversions returns
//         try (MockedStatic<InstantConversions> mocked = mockStatic(InstantConversions.class)) {
//             mocked.when(() -> InstantConversions.toDouble(eq(instant), eq(realConverter))).thenReturn(expected);
//             // WHEN
//             double actual = ZonedDateTimeConversions.toDouble(zdt, realConverter);
//             // THEN
//             assertEquals(expected, actual, 1e-12, "ZonedDateTimeConversions.toDouble should delegate to InstantConversions.toDouble");
//             mocked.verify(() -> InstantConversions.toDouble(eq(instant), eq(realConverter)), times(1));
//         }
//     }

    /**
     * Passing {@code null} as the source should result in a {@link NullPointerException}
     * because the method casts the argument to {@link ZonedDateTime} without a null‑check.
     */
//     @Test
//     void toDouble_givenNull_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toDouble(null, realConverter));
//     }

    /**
     * Passing an object that is not a {@link ZonedDateTime} must cause a {@link ClassCastException}
     * due to the unchecked cast performed inside the method.
     */
//     @Test
//     void toDouble_givenNonZonedDateTime_throwsClassCastException() {
//         Object notZdt = "I am not a ZonedDateTime";
//         assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toDouble(notZdt, realConverter));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void toDouble_givenZonedDateTime_delegatesToInstantConversions() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneId.of("UTC"));
//         Instant instant = zdt.toInstant();
//         double expected = instant.toEpochMilli();
//         // Mock the static call
//         try (MockedStatic<InstantConversions> mocked = mockStatic(InstantConversions.class)) {
//             mocked.when(() -> InstantConversions.toDouble(eq(instant), eq(dummyConverter))).thenReturn(expected);
//             // WHEN
//             double actual = ZonedDateTimeConversions.toDouble(zdt, dummyConverter);
//             // THEN
//             assertEquals(expected, actual, 1e-12, "ZonedDateTimeConversions.toDouble must forward the Instant to InstantConversions");
//             mocked.verify(() -> InstantConversions.toDouble(eq(instant), eq(dummyConverter)), times(1));
//         }
//     }

    /* --------------------------------------------------------------- */
//     @Test
//     void toDouble_converterThrowsRuntimeException_propagates() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("UTC"));
//         Instant instant = zdt.toInstant();
//         RuntimeException cause = new RuntimeException("converter failure");
//         try (MockedStatic<InstantConversions> mocked = mockStatic(InstantConversions.class)) {
//             mocked.when(() -> InstantConversions.toDouble(eq(instant), any())).thenThrow(cause);
//             // WHEN / THEN
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> ZonedDateTimeConversions.toDouble(zdt, dummyConverter));
//             assertSame(cause, thrown, "Exception from the Converter must propagate unchanged");
//         }
//     }

    /* --------------------------------------------------------------- */
//     @Test
//     void toDouble_givenZonedDateTimeInOtherZone_returnsUtcEpochMillis() {
//         // GIVEN: New York is UTC‑4 on 2023‑05‑15
//         ZonedDateTime nyZdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("America/New_York"));
//         Instant instant = nyZdt.toInstant();
//         double expected = instant.toEpochMilli();
//         try (MockedStatic<InstantConversions> mocked = mockStatic(InstantConversions.class)) {
//             mocked.when(() -> InstantConversions.toDouble(eq(instant), eq(dummyConverter))).thenReturn(expected);
//             double actual = ZonedDateTimeConversions.toDouble(nyZdt, dummyConverter);
//             assertEquals(expected, actual, 1e-12, "Conversion must use the UTC instant, not the local wall‑time");
//         }
//     }

    /* --------------------------------------------------------------- */
//     @Test
//     void toDouble_converterReturnsEpochSeconds() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("UTC"));
//         Instant instant = zdt.toInstant();
//         double expected = (double) instant.getEpochSecond();
//         try (MockedStatic<InstantConversions> mocked = mockStatic(InstantConversions.class)) {
//             mocked.when(() -> InstantConversions.toDouble(eq(instant), eq(dummyConverter))).thenReturn(expected);
//             double actual = ZonedDateTimeConversions.toDouble(zdt, dummyConverter);
//             assertEquals(expected, actual, 1e-12, "Result must equal the epoch seconds supplied by the custom converter");
//         }
//     }

    /* --------------------------------------------------------------- */
//     @Test
//     void toDouble_converterReturnsNaN_propagatesNaN() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
//         Instant instant = zdt.toInstant();
//         double expected = Double.NaN;
//         try (MockedStatic<InstantConversions> mocked = mockStatic(InstantConversions.class)) {
//             mocked.when(() -> InstantConversions.toDouble(eq(instant), eq(dummyConverter))).thenReturn(expected);
//             double actual = ZonedDateTimeConversions.toDouble(zdt, dummyConverter);
//             assertTrue(Double.isNaN(actual), "NaN returned by the converter must be propagated");
//         }
//     }

    /* --------------------------------------------------------------- */
//     @Test
//     void toDouble_nullConverter_throwsNullPointerException() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("UTC"));
//         // The method itself does not check for null, so the NPE will be thrown
//         // inside InstantConversions.toDouble.  We simply assert the exception.
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toDouble(zdt, null));
//     }
}