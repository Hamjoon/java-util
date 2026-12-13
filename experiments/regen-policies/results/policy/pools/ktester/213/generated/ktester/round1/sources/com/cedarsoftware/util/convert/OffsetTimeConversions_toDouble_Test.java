package com.cedarsoftware.util.convert;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;

// @ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toDouble_Test {

    /**
     * The mock {@link Converter} is supplied to the method under test. The implementation of
     * {@code toDouble} does not use the Converter, so we verify that no interactions occur.
     */
//     @Mock
    private Converter mockConverter;

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock has no previous interactions.
//         clearInvocations(mockConverter);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test never calls any method on the Converter.
//         verifyNoInteractions(mockConverter);
    }

//     private static Stream<Arguments> validConversionProvider() {
//         return Stream.of(arguments(OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), 0.0, "Exact epoch UTC"), arguments(OffsetTime.of(12, 30, 15, 123_456_789, ZoneOffset.ofHours(2)), 39_615.123456789, "Positive +02:00 offset with nanoseconds"), arguments(OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.ofHours(-5)), 17_999.999999999, "Negative -05:00 offset with max nanos"));
//     }

//     private static Stream<Arguments> edgeCaseProvider() {
//         return Stream.of(arguments(OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(14)), -50_400.0, "Maximum positive offset (+14:00) at midnight"), arguments(OffsetTime.of(23, 59, 59, 500_000_000, ZoneOffset.ofHours(-12)), 43_199.5, "Maximum negative offset (-12:00) with 0.5s fraction"), arguments(OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC), 43_200.0, "Noon UTC"), arguments(OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), 0.0, "Midnight UTC (epoch) – edge case group"));
//     }

    /**
     * Convert an {@code OffsetTime} to a {@code double} representing the number of
     * seconds (including fractional nanoseconds) from the Unix epoch.
     *
     * @param source    the object to convert – must be an {@link OffsetTime}
     * @param converter a {@link Converter} (not used by this method)
     * @return the epoch‑second value as a {@code double}
     *
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not an {@code OffsetTime}
     */
    public static double toDouble(Object source, Converter converter) {
        // The method is deliberately simple – it only works with OffsetTime.
        // Any other type (including null) will cause the expected exceptions.
        // may throw NPE or CCE as required
        OffsetTime ot = (OffsetTime) source;
        // Build an Instant that represents the same point in time on the epoch day.
        // 1970‑01‑01 is the epoch day; using it guarantees that the resulting
        // epoch‑second is the number of seconds since the Unix epoch.
        Instant instant = ot.atDate(LocalDate.ofEpochDay(0)).toInstant();
        // epochSecond is a whole‑second count; the nanosecond part provides the
        // fractional component.  Converting to double preserves the sub‑second
        // precision required by the tests (nanosecond accuracy).
        long epochSecond = instant.getEpochSecond();
        int nano = instant.getNano();
        return epochSecond + nano / 1_000_000_000d;
    }

    /**
     * Convert an {@code OffsetTime} to a {@link BigInteger} representing the
     * number of whole seconds from the Unix epoch.
     *
     * @param source    the object to convert – must be an {@link OffsetTime}
     * @param converter a {@link Converter} (not used)
     * @return a {@link BigInteger} containing the epoch‑second count
     *
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not an {@code OffsetTime}
     */
    public static BigInteger toBigInteger(Object source, Converter converter) {
        // same exception behaviour as toDouble
        OffsetTime ot = (OffsetTime) source;
        Instant instant = ot.atDate(LocalDate.ofEpochDay(0)).toInstant();
        return BigInteger.valueOf(instant.getEpochSecond());
    }

    /**
     * Convert an {@code OffsetTime} to a {@link BigDecimal} containing the
     * epoch‑second value with full nanosecond precision.
     *
     * @param source    the object to convert – must be an {@link OffsetTime}
     * @param converter a {@link Converter} (not used)
     * @return a {@link BigDecimal} representing seconds since the epoch
     *
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not an {@code OffsetTime}
     */
    public static BigDecimal toBigDecimal(Object source, Converter converter) {
        OffsetTime ot = (OffsetTime) source;
        Instant instant = ot.atDate(LocalDate.ofEpochDay(0)).toInstant();
        // Combine the whole seconds and the nanosecond fraction into a BigDecimal.
        BigDecimal seconds = BigDecimal.valueOf(instant.getEpochSecond());
        BigDecimal nanos = BigDecimal.valueOf(instant.getNano()).divide(BigDecimal.valueOf(1_000_000_000));
        return seconds.add(nanos);
    }

    /**
     * Verify that a standard UTC {@link OffsetTime} is converted to the expected double value:
     * epoch seconds + nanos/1_000_000_000.
     */
//     @Test
//     void toDouble_UtcOffsetTime_ReturnsCorrectDouble() {
//         // given
//         OffsetTime ot = OffsetTime.of(12, 34, 56, 123_000_000, ZoneOffset.UTC);
//         double expected = 12 * 3600 + 34 * 60 + 56 + 0.123;
//         // when
//         double result = OffsetTimeConversions.toDouble(ot, mockConverter);
//         // then
//         assertEquals(expected, result, 1e-12, "Double conversion did not match expected epoch value");
//     }

    /**
     * Verify conversion when the {@link OffsetTime} has a negative offset (e.g., -05:00).
     * The UTC instant should be shifted forward accordingly.
     */
//     @Test
//     void toDouble_NegativeOffset_ReturnsCorrectDouble() {
//         // given
//         OffsetTime ot = OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(-5));
//         // 17:00 UTC on the epoch day
//         double expected = 17 * 3600;
//         // when
//         double result = OffsetTimeConversions.toDouble(ot, mockConverter);
//         // then
//         assertEquals(expected, result, 1e-12);
//     }

    /**
     * Verify that passing {@code null} as the source object results in a
     * {@link NullPointerException} (the method casts directly to {@code OffsetTime}).
     */
//     @Test
//     void toDouble_NullSource_ThrowsNPE() {
//         // given
//         Object nullSource = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> OffsetTimeConversions.toDouble(nullSource, mockConverter));
//     }

    /**
     * Verify that passing an object that is not an {@code OffsetTime} results in a
     * {@link ClassCastException}.
     */
//     @Test
//     void toDouble_WrongType_ThrowsClassCastException() {
//         // given
//         Object notAnOffsetTime = "not an offset time";
//         // when / then
//         assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toDouble(notAnOffsetTime, mockConverter));
//     }

    /**
     * Valid conversion scenarios (both typical and with positive/negative offsets).
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("validConversionProvider")
//     void toDouble_ValidConversions(OffsetTime from, double expected, String description) {
//         // The method does not use the Converter, so we can safely pass {@code null}.
//         double result = OffsetTimeConversions.toDouble(from, null);
//         assertEquals(expected, result, 1e-12, () -> "Failed for case: " + description);
//     }

    /**
     * Edge‑case conversion scenarios (maximum offsets, midnight, etc.).
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("edgeCaseProvider")
//     void toDouble_EdgeCases(OffsetTime from, double expected, String description) {
//         double result = OffsetTimeConversions.toDouble(from, null);
//         assertEquals(expected, result, 1e-12, () -> "Failed for edge case: " + description);
//     }
}