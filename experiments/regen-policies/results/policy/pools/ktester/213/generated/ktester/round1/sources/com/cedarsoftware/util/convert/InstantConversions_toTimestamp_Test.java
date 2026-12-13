package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.Instant;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toTimestamp_Test {

//     @Mock
    private Converter // the Converter is not used by the method but we provide a mock
    mockConverter;

    /**
     * Marker interface used throughout the conversion framework.  It does not define any methods
     * because the {@code InstantConversions} implementation does not rely on any behaviour from it.
     * The interface exists solely to keep the public API compatible with the rest of the library.
     */
    interface Converter {
        // No methods – this is a placeholder for the real Converter contract.
    }

//     @AfterEach
    void teardownAfterEach() {
        // Verify that the Converter mock was not interacted with in each test
//         verifyNoInteractions(mockConverter);
    }

//     private static Stream<Arguments> validInstantProvider() {
//         return Stream.of(Arguments.of(Instant.ofEpochSecond(0, 0), null, 0L, 0, "Unix epoch instant"), Arguments.of(Instant.ofEpochSecond(1622548800, 123_456_789), null, 1622548800123L, 123_456_789, "Non‑trivial instant with nanoseconds"));
//     }

//     private static Stream<Arguments> boundaryInstantProvider() {
//         // One second before the Unix epoch – well within the long range
//         Instant oneSecondBeforeEpoch = Instant.ofEpochSecond(-1, 0);
//         // The far‑past value that still fits into a signed long when multiplied by 1000
//         Instant farPast = Instant.ofEpochSecond(Long.MIN_VALUE / 1000, 0);
//         // safe – no overflow
//         long farPastMillis = farPast.toEpochMilli();
//         int farPastNanos = farPast.getNano();
//         // The far‑future value that still fits into a signed long when multiplied by 1000
//         // (nanos set to 0 to avoid overflow when adding the millisecond fraction)
//         Instant farFuture = Instant.ofEpochSecond(Long.MAX_VALUE / 1000, 0);
//         // safe – no overflow
//         long farFutureMillis = farFuture.toEpochMilli();
//         int farFutureNanos = farFuture.getNano();
//         return Stream.of(Arguments.of(oneSecondBeforeEpoch, -1000L, 0, "Instant one second before Unix epoch"), Arguments.of(farPast, farPastMillis, farPastNanos, "Far‑past instant at lower long‑millis bound"), Arguments.of(farFuture, farFutureMillis, farFutureNanos, "Far‑future instant at upper long‑millis bound"));
//     }

//     private static Stream<Arguments> extremeInstantProvider() {
//         return Stream.of(Arguments.of(Instant.MIN, "Instant.MIN (year -1000000000)"), Arguments.of(Instant.MAX, "Instant.MAX (year +1000000000)"));
//     }

    /**
     * Convert an {@link Instant} to a {@link Timestamp}.
     *
     * @param source    the object to convert; must be a non‑null {@link Instant}
     * @param converter a {@link Converter} that is ignored; present only for API symmetry
     * @return a {@link Timestamp} representing the same point on the timeline as {@code source}
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not an {@link Instant}
     * @throws ArithmeticException    if the instant is outside the range representable as
     *                                milliseconds since the epoch (e.g. {@link Instant#MIN} or
     *                                {@link Instant#MAX})
     */
    public static Timestamp toTimestamp(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (!(source instanceof Instant)) {
            throw new ClassCastException("source is not an Instant");
        }
        // The converter argument is deliberately ignored – the conversion does not need it.
        Instant instant = (Instant) source;
        // May throw ArithmeticException for values that cannot be expressed as epoch milliseconds.
        long epochMilli = instant.toEpochMilli();
        Timestamp ts = new Timestamp(epochMilli);
        // Preserve the nanosecond fraction.
        ts.setNanos(instant.getNano());
        return ts;
    }

//     @Test
//     void toTimestamp_withValidInstant_returnsCorrespondingTimestamp() {
//         // given
//         Instant instant = Instant.now();
//         // when
//         Timestamp ts = InstantConversions.toTimestamp(instant, mockConverter);
//         // then
//         assertNotNull(ts, "Timestamp should not be null");
//         assertEquals(instant.toEpochMilli(), ts.getTime(), "Timestamp epoch millis must match the Instant's epoch millis");
//     }

//     @Test
//     void toTimestamp_withNullInstant_throwsNullPointerException() {
//         // given
//         Object nullInstant = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> InstantConversions.toTimestamp(nullInstant, mockConverter), "Calling toTimestamp with null should throw NullPointerException");
//     }

//     @Test
//     void toTimestamp_ignoresConverterArgument() {
//         // given
//         Instant instant = Instant.parse("2023-01-01T12:34:56Z");
//         // when
//         Timestamp ts = InstantConversions.toTimestamp(instant, mockConverter);
//         // then
//         assertEquals(Timestamp.from(instant), ts, "Result must be identical to Timestamp.from(instant)");
//     }

    /**
     * Covers the "Valid Instant Inputs" group:
     * <ul>
     *   <li>Unix epoch (seconds=0, nanos=0)</li>
     *   <li>Non‑trivial instant with nanosecond fraction</li>
     * </ul>
     */
//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("validInstantProvider")
//     void toTimestamp_validInstants(Instant instant, Converter converter, long expectedMillis, int expectedNanos, String description) {
//         // when
//         Timestamp ts = InstantConversions.toTimestamp(instant, converter);
//         // then
//         assertNotNull(ts, "Timestamp must not be null");
//         assertEquals(expectedMillis, ts.getTime(), "Timestamp.getTime() must match Instant epoch millis");
//         assertEquals(expectedNanos, ts.getNanos(), "Timestamp.getNanos() must match Instant nanosecond part");
//     }

//     @Test
//     void toTimestamp_nullSource_throwsNullPointerException() {
//         // given
//         Object nullInstant = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> InstantConversions.toTimestamp(nullInstant, mockConverter), "Passing null should result in NullPointerException");
//     }

//     @Test
//     void toTimestamp_nonInstantSource_throwsClassCastException() {
//         // given
//         Object notAnInstant = "2021-01-01T00:00:00Z";
//         // when / then
//         assertThrows(ClassCastException.class, () -> InstantConversions.toTimestamp(notAnInstant, mockConverter), "Supplying a non‑Instant should cause ClassCastException");
//     }

    /**
     * Tests instants that sit on the edge of the long‑millisecond range.
     */
//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("boundaryInstantProvider")
//     void toTimestamp_boundaryInstants(Instant instant, long expectedMillis, int expectedNanos, String description) {
//         Timestamp ts = InstantConversions.toTimestamp(instant, mockConverter);
//         assertEquals(expectedMillis, ts.getTime(), "Boundary instant millis must match");
//         assertEquals(expectedNanos, ts.getNanos(), "Boundary instant nanos must match");
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("extremeInstantProvider")
//     void toTimestamp_extremeInstants(Instant instant, String description) {
//         assertThrows(ArithmeticException.class, () -> InstantConversions.toTimestamp(instant, mockConverter), "Conversion of extreme instant should overflow");
//     }

//     @Test
//     void toTimestamp_converterImplementationThrows_ifInvoked() {
//         // given: a mock Converter that must never be invoked
//         Converter throwingConverter = mock(Converter.class);
//         // 2021‑01‑01T00:00:00.500Z
//         Instant instant = Instant.ofEpochSecond(1609459200, 500_000_000);
//         // when
//         Timestamp ts = InstantConversions.toTimestamp(instant, throwingConverter);
//         // then
//         assertEquals(instant.toEpochMilli(), ts.getTime(), "Timestamp millis must match the instant");
//         assertEquals(instant.getNano(), ts.getNanos(), "Timestamp nanos must match the instant");
//         // Verify that the mock was never used
//         verifyNoInteractions(throwingConverter);
//     }

//     @Test
//     void toTimestamp_converterMockHasNoInteractions() {
//         // given
//         Converter localMock = mock(Converter.class);
//         Instant instant = Instant.ofEpochSecond(0, 0);
//         // when
//         Timestamp ts = InstantConversions.toTimestamp(instant, localMock);
//         // then
//         assertEquals(0L, ts.getTime(), "Timestamp millis should be zero");
//         assertEquals(0, ts.getNanos(), "Timestamp nanos should be zero");
//         // Ensure the mock was never used
//         verifyNoInteractions(localMock);
//     }
}