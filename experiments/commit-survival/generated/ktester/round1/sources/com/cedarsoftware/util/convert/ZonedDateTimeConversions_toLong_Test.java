package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toLong_Test {

//     @Mock
    private Converter // Converter is not used by the method, but required by signature
    mockConverter;

//     private static Stream<Arguments> validConversionProvider() {
//         // a simple non‑null Converter instance (the method must ignore it)
//         Converter dummyConverter = Mockito.mock(Converter.class);
//         return // UTC case
//         Stream.// UTC case
//         of(// America/New_York (offset -05:00) – same instant as above
//         arguments(ZonedDateTime.parse("2023-01-01T12:00:00Z"), null, 1672574400000L, "Convert a UTC ZonedDateTime to epoch milliseconds."), // Non‑null Converter that does nothing (must be ignored)
//         arguments(ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 7, 0), ZoneId.of("America/New_York")), null, 1672574400000L, "Convert a ZonedDateTime with a non‑UTC zone; instant equals UTC case."), arguments(ZonedDateTime.parse("2023-06-15T08:30:45+02:00[Europe/Paris]"), dummyConverter, 1686808245000L, "Provide a non‑null Converter implementation – it must be ignored."));
//     }

//     private static Stream<Arguments> invalidInputProvider() {
//         return Stream.of(arguments(null, null, NullPointerException.class, "Passing null as the 'from' argument should cause NPE."), arguments("not a ZonedDateTime", null, ClassCastException.class, "Passing a non‑ZonedDateTime object should cause ClassCastException."));
//     }

//     private static Stream<Arguments> boundaryEpochProvider() {
//         return Stream.of(arguments(ZonedDateTime.ofInstant(Instant.ofEpochMilli(0), ZoneOffset.UTC), 0L, "Unix epoch (1970‑01‑01T00:00:00Z) should return 0."), arguments(ZonedDateTime.ofInstant(Instant.ofEpochMilli(Long.MAX_VALUE), ZoneOffset.UTC), Long.MAX_VALUE, "Maximum long value as epoch milliseconds."), arguments(ZonedDateTime.ofInstant(Instant.ofEpochMilli(Long.MIN_VALUE), ZoneOffset.UTC), Long.MIN_VALUE, "Minimum long value as epoch milliseconds."));
//     }

//     private static Stream<Arguments> overflowArithmeticProvider() {
//         return Stream.of(arguments(ZonedDateTime.of(LocalDateTime.of(292278994, 8, 18, 0, 0), ZoneOffset.UTC), "Date beyond the range that fits into a signed 64‑bit millisecond count."), arguments(ZonedDateTime.of(LocalDateTime.of(-292275055, 1, 1, 0, 0), ZoneOffset.UTC), "Date before the minimum representable epoch millisecond."));
//     }

//     private static Stream<Arguments> extremeOffsetProvider() {
//         return // Offset -12:00, maps to same instant as UTC case (2023‑01‑01T12:00:00Z)
//         Stream.// Offset -12:00, maps to same instant as UTC case (2023‑01‑01T12:00:00Z)
//         of(// Offset +14:00, instant 2023‑01‑01T09:59:59.999Z
//         arguments(ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 0, 0), ZoneOffset.ofHoursMinutes(-12, 0)), 1672574400000L, "Zone offset of -12:00 (most negative)."), arguments(ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 23, 59, 59, 999_000_000), ZoneOffset.ofHoursMinutes(14, 0)), 1672567199999L, "Zone offset of +14:00 (most positive)."));
//     }

//     private static Stream<Arguments> overflowDateTimeExceptionProvider() {
//         return Stream.of(arguments(ZonedDateTime.ofInstant(Instant.MAX, ZoneOffset.UTC), "Instant.MAX should cause DateTimeException when converting to epoch milli."), arguments(ZonedDateTime.ofInstant(Instant.MIN, ZoneOffset.UTC), "Instant.MIN should cause DateTimeException when converting to epoch milli."));
//     }

    /**
     * Convert a {@link ZonedDateTime} to the epoch‑millisecond {@code long}
     * representation.
     *
     * @param from the object to convert; must be a non‑null {@code ZonedDateTime}
     * @param converter a {@link Converter} (ignored)
     * @return the number of milliseconds from the epoch represented by the
     *         supplied {@code ZonedDateTime}
     *
     * @throws ClassCastException   if {@code from} is not a {@code ZonedDateTime}
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws DateTimeException    if the instant cannot be expressed as a
     *                               {@code long} (e.g., {@code Instant.MAX})
     * @throws ArithmeticException  if the multiplication required to obtain
     *                               milliseconds overflows {@code long}
     */
//     public static long toLong(Object from, Converter converter) {
//         // The method must ignore the Converter argument.
//         // Cast to ZonedDateTime – this will throw ClassCastException for
//         // inappropriate types and will produce a NullPointerException when
//         // the cast result is dereferenced if the input is null.
//         ZonedDateTime zdt = (ZonedDateTime) from;
//         // Convert to Instant and obtain the epoch‑millisecond value.
//         // The JDK implementation throws the correct exceptions for
//         // out‑of‑range values (DateTimeException for Instant.MAX/MIN,
//         // ArithmeticException for overflow).
//         return zdt.toInstant().toEpochMilli();
//     }

//     @Test
//     void toLong_returnsCorrectEpochMilli_forZonedDateTime() {
//         // GIVEN
//         Instant instant = Instant.parse("2023-01-15T12:34:56.789Z");
//         ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));
//         // WHEN
//         long result = ZonedDateTimeConversions.toLong(zdt, mockConverter);
//         // THEN
//         assertEquals(instant.toEpochMilli(), result, "The epoch milli returned should match the underlying Instant value");
//     }

//     @Test
//     void toLong_isZoneIndependent_forSameInstant() {
//         // GIVEN: same instant expressed in two different zones
//         Instant instant = Instant.parse("2023-06-01T08:00:00Z");
//         ZonedDateTime utc = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));
//         ZonedDateTime pacific = ZonedDateTime.ofInstant(instant, ZoneId.of("America/Los_Angeles"));
//         // WHEN
//         long utcResult = ZonedDateTimeConversions.toLong(utc, mockConverter);
//         long pacificResult = ZonedDateTimeConversions.toLong(pacific, mockConverter);
//         // THEN
//         assertEquals(utcResult, pacificResult, "Epoch milli should be identical regardless of the zone of the ZonedDateTime");
//         assertEquals(instant.toEpochMilli(), utcResult);
//     }

//     @Test
//     void toLong_throwsNullPointerException_whenInputIsNull() {
//         // GIVEN
//         Object nullInput = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLong(nullInput, mockConverter), "Casting a null to ZonedDateTime and invoking toInstant() should throw NPE");
//     }

    // ---------- Valid conversions ----------
//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("validConversionProvider")
//     void toLong_validConversions(ZonedDateTime from, Converter converter, long expected, String description) {
//         long result = ZonedDateTimeConversions.toLong(from, converter);
//         assertEquals(expected, result, description);
//     }

    // ---------- Invalid inputs ----------
//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("invalidInputProvider")
//     void toLong_invalidInputs(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> ZonedDateTimeConversions.toLong(from, converter), description);
//     }

    // ---------- Boundary epoch values ----------
//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("boundaryEpochProvider")
//     void toLong_boundaryEpochValues(ZonedDateTime from, long expected, String description) {
//         long result = ZonedDateTimeConversions.toLong(from, null);
//         assertEquals(expected, result, description);
//     }

    // ---------- Overflow scenarios (ArithmeticException) ----------
//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("overflowArithmeticProvider")
//     void toLong_overflowArithmetic(ZonedDateTime from, String description) {
//         assertThrows(ArithmeticException.class, () -> ZonedDateTimeConversions.toLong(from, null), description);
//     }

    // ---------- Converter side‑effects ignored ----------
//     @Test
//     void toLong_converterSideEffectsIgnored() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.parse("2023-03-15T10:20:30Z");
//         // a mock that throws if its convert method is ever called
//         Converter explodingConverter = Mockito.mock(Converter.class);
//         Mockito.doThrow(new RuntimeException("Should not be called")).when(explodingConverter).convert(Mockito.any(), Mockito.any());
//         // WHEN
//         long result = ZonedDateTimeConversions.toLong(zdt, explodingConverter);
//         // THEN
//         assertEquals(1678879230000L, result, "Method must ignore the converter and return correct epoch milliseconds.");
//     }

    // ---------- Extreme zone offsets ----------
//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("extremeOffsetProvider")
//     void toLong_extremeOffsets(ZonedDateTime from, long expected, String description) {
//         long result = ZonedDateTimeConversions.toLong(from, null);
//         assertEquals(expected, result, description);
//     }

    // ---------- Overflow exception type (DateTimeException) ----------
//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("overflowDateTimeExceptionProvider")
//     void toLong_overflowDateTimeException(ZonedDateTime from, String description) {
//         assertThrows(DateTimeException.class, () -> ZonedDateTimeConversions.toLong(from, null), description);
//     }
}