package com.cedarsoftware.util.convert;

import java.time.OffsetTime;
import java.time.Instant;
import java.time.LocalDate;

// @ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toLong_Test {

    private Converter converter;

    /**
     * The epoch date (1970‑01‑01) used as the reference day for the conversion.
     */
    private static final LocalDate EPOCH_DATE = LocalDate.ofEpochDay(0);

//     private static Stream<Arguments> successfulConversionProvider() {
//         // Helper to create a mock Converter that throws on any method call.
//         Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
//             throw new RuntimeException("Converter method should not be invoked");
//         });
//         return // 1. UTC midnight
//         Stream.// 1. UTC midnight
//         of(// 2. Midnight with +02:00 offset
//         Arguments.of(OffsetTime.parse("00:00:00Z"), null, 0L, "UTC midnight on 1970‑01‑01 → epoch 0"), // 3. Typical time with +05:30 offset
//         Arguments.of(OffsetTime.parse("00:00:00+02:00"), null, -7_200_000L, "Midnight +02:00 → -7,200,000 ms (2 h before epoch)"), // 4. Late‑night time with -03:00 offset
//         Arguments.of(OffsetTime.parse("12:34:56.789+05:30"), null, 25_496_789L, "12:34:56.789+05:30 → 25,496,789 ms after epoch"), // 5. Normal UTC time with a mock Converter (should be ignored)
//         Arguments.of(OffsetTime.parse("23:59:59.999-03:00"), null, 97_199_999L, "23:59:59.999‑03:00 → 97,199,999 ms after epoch"), // 6. Maximum positive offset (+18:00)
//         Arguments.of(OffsetTime.parse("08:15:30Z"), Mockito.mock(Converter.class), 29_730_000L, "08:15:30Z with mock Converter → 29,730,000 ms (converter ignored)"), // 7. Maximum negative offset (‑18:00)
//         Arguments.of(OffsetTime.parse("00:00:00+18:00"), null, -64_800_000L, "00:00:00+18:00 → -64,800,000 ms (18 h before epoch)"), // 8. Maximum nanosecond fraction (truncated to ms)
//         Arguments.of(OffsetTime.parse("00:00:00-18:00"), null, 64_800_000L, "00:00:00‑18:00 → 64,800,000 ms (18 h after epoch)"), // 9. Noon with nanoseconds (nanoseconds ignored)
//         Arguments.of(OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.UTC), null, 86_399_999L, "23:59:59.999999999Z → 86,399,999 ms (last ms of the epoch day)"), // 10. Non‑hour offset (+01:30) yielding a negative epoch value
//         Arguments.of(OffsetTime.of(12, 0, 0, 123_456_789, ZoneOffset.UTC), null, 43_200_000L, "12:00:00.123456789Z → 43,200,000 ms (nanoseconds truncated)"), // 11. Converter that throws on any call (should still succeed)
//         Arguments.of(OffsetTime.parse("01:02:03.004+01:30"), null, -1_676_996L, "01:02:03.004+01:30 → -1,676,996 ms (negative after UTC conversion)"), Arguments.of(OffsetTime.parse("08:15:30Z"), throwingConverter, 29_730_000L, "08:15:30Z with throwing Converter → 29,730,000 ms (converter ignored)"));
//     }

//     private static Stream<Arguments> exceptionProvider() {
//         return // Null `from` should cause NullPointerException when `ot.atDate(...)` is invoked
//         Stream.// Null `from` should cause NullPointerException when `ot.atDate(...)` is invoked
//         of(// Non‑OffsetTime object (String) should cause ClassCastException at the cast
//         Arguments.of(null, null, NullPointerException.class, "null `from` → NullPointerException"), Arguments.of("2023-01-01T12:00", null, ClassCastException.class, "String `from` → ClassCastException"));
//     }

    /**
     * Convert an {@link OffsetTime} to the number of milliseconds since the Unix epoch.
     *
     * @param from the object to convert; must be an {@code OffsetTime}
     * @param converter a {@code Converter} instance (ignored by this method)
     * @return the epoch millisecond value
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not an {@code OffsetTime}
     */
    public static long toLong(Object from, Converter converter) {
        // The tests expect a NPE when the source object is null.
        if (from == null) {
            throw new NullPointerException("from is null");
        }
        // Cast – will throw ClassCastException for non‑OffsetTime arguments.
        OffsetTime ot = (OffsetTime) from;
        // Convert to an Instant anchored on the epoch date, then obtain epoch milliseconds.
        // Instant.toEpochMilli() automatically truncates any nanosecond fraction.
        Instant instant = getEpoch(ot);
        return instant.toEpochMilli();
    }

    /**
     * Helper that creates an {@link Instant} for the given {@code OffsetTime}
     * using the epoch date (1970‑01‑01). The resulting instant represents the
     * same wall‑clock time with the original offset applied.
     *
     * @param ot the offset time
     * @return an {@code Instant} representing {@code ot} on 1970‑01‑01
     */
    private static Instant getEpoch(OffsetTime ot) {
        return ot.atDate(EPOCH_DATE).toInstant();
    }

//     @Test
//     @DisplayName("toLong returns 0 for midnight UTC")
//     void testToLongMidnightUtc() {
//         OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
//         long actual = OffsetTimeConversions.toLong(ot, converter);
//         assertEquals(0L, actual, "Midnight UTC on 1970‑01‑01 should be epoch 0");
//     }

//     @Test
//     @DisplayName("toLong correctly applies positive zone offset")
//     void testToLongPositiveOffset() {
//         // 02:00 with +02:00 offset => 1970‑01‑01T00:00+02:00 = 1969‑12‑31T22:00Z
//         OffsetTime ot = OffsetTime.of(2, 0, 0, 0, ZoneOffset.ofHours(2));
//         long actual = OffsetTimeConversions.toLong(ot, converter);
//         assertEquals(-7_200_000L, actual, "02:00+02:00 should translate to -7,200,000 ms (2 hours before epoch)");
//     }

//     @Test
//     @DisplayName("toLong correctly applies negative zone offset")
//     void testToLongNegativeOffset() {
//         // 02:00 with -02:00 offset => 1970‑01‑01T04:00Z
//         OffsetTime ot = OffsetTime.of(2, 0, 0, 0, ZoneOffset.ofHours(-2));
//         long actual = OffsetTimeConversions.toLong(ot, converter);
//         assertEquals(14_400_000L, actual, "02:00‑02:00 should translate to 14,400,000 ms (4 hours after epoch)");
//     }

//     @Test
//     @DisplayName("toLong includes nanosecond component")
//     void testToLongWithNanos() {
//         // 00:00:00.123456789 UTC
//         OffsetTime ot = OffsetTime.of(0, 0, 0, 123_456_789, ZoneOffset.UTC);
//         long actual = OffsetTimeConversions.toLong(ot, converter);
//         // Epoch milli truncates nanoseconds, so only the whole milliseconds count
//         assertEquals(0L, actual, "Nanoseconds should be truncated to whole milliseconds");
//     }

//     @Test
//     @DisplayName("toLong throws ClassCastException when source is not OffsetTime")
//     void testToLongInvalidSource() {
//         Object notAnOffsetTime = "not a time";
//         assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toLong(notAnOffsetTime, converter), "Passing a non‑OffsetTime should result in ClassCastException");
//     }

    /**
     * Successful conversion cases. Each argument supplies:
     * <ul>
     *   <li>the {@code OffsetTime} input</li>
     *   <li>a {@code Converter} instance (may be {@code null} or a mock)</li>
     *   <li>the expected epoch millisecond</li>
     *   <li>a textual description used in the test name</li>
     * </ul>
     */
//     @ParameterizedTest(name = "{3}")
//     @MethodSource("successfulConversionProvider")
//     void testToLongSuccess(OffsetTime from, Converter conv, long expected, String description) {
//         long actual = OffsetTimeConversions.toLong(from, conv);
//         assertEquals(expected, actual, description);
//     }

    /**
     * Exception cases. Each argument supplies:
     * <ul>
     *   <li>the {@code Object} supplied as {@code from}</li>
     *   <li>a {@code Converter} instance (may be {@code null})</li>
     *   <li>the expected {@link Throwable} type</li>
     *   <li>a description for the test name</li>
     * </ul>
     */
//     @ParameterizedTest(name = "{3}")
//     @MethodSource("exceptionProvider")
//     void testToLongExceptions(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> OffsetTimeConversions.toLong(from, conv), description);
//     }
}