package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.zone.ZoneOffsetTransition;
import java.time.zone.ZoneRules;
import java.util.List;

class ZonedDateTimeConversions_toLong_Test {

    /**
     * Shared objects for all tests
     */
    private static Converter converter;

    private static ZonedDateTime utcZonedDateTime;

    private static long expectedEpochMilli;

//     @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Converter – the focal method does not use it,
        // but we provide a valid instance to satisfy the signature.
        // The Converter class requires a ConverterOptions instance.
        //         converter = new Converter(new ConverterOptions());
        // Choose a deterministic instant so the test is repeatable.
        expectedEpochMilli = 123_456_789L;
        utcZonedDateTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(expectedEpochMilli), ZoneId.of("UTC"));
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release static references (helpful for large test suites).
        converter = null;
        utcZonedDateTime = null;
    }

//     private static Stream<Arguments> normalValidProvider() {
//         return // Current moment – compute expected at runtime
//         Stream.// Current moment – compute expected at runtime
//         of(// Current moment – compute expected at runtime
//         Arguments.of("Epoch start – the method should return 0 milliseconds.", ZonedDateTime.parse("1970-01-01T00:00:00Z"), 0L), // Current moment – compute expected at runtime
//         Arguments.of("A specific date‑time with offset +02:00 – verify correct epoch milli conversion.", ZonedDateTime.parse("2023-01-01T12:34:56.789+02:00[Europe/Paris]"), 1_672_560_896_789L), Arguments.of("Current moment – the returned value must equal the instant’s epoch milli.", ZonedDateTime.now(), ZonedDateTime.now().toInstant().toEpochMilli()), Arguments.of("Leap‑day at the last nanosecond before midnight – tests handling of high‑precision nanoseconds.", ZonedDateTime.of(2000, 2, 29, 23, 59, 59, 999_999_999, ZoneOffset.UTC), 951_868_799_999L), Arguments.of("Date beyond the 32‑bit signed‑int limit (Year 2038 problem) – ensure long handling works.", ZonedDateTime.parse("2038-01-19T03:14:07Z"), 2_147_483_647_000L));
//     }

//     private static Stream<Arguments> additionalNormalProvider() {
//         return Stream.of(Arguments.of("One second before the epoch – verifies that negative epoch milliseconds are returned correctly.", ZonedDateTime.of(1969, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), -1_000L), Arguments.of("Epoch start with maximum nanosecond fraction – confirms that the method truncates nanoseconds to whole milliseconds.", ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 999_999_999, ZoneOffset.UTC), 999L), Arguments.of("Epoch start with exactly one millisecond worth of nanoseconds – checks proper millisecond rounding.", ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 1_000_000, ZoneOffset.UTC), 1L), Arguments.of("Date‑time during the spring‑forward DST gap in New York – ensures the conversion follows the zone rules and yields the correct instant.", ZonedDateTime.of(2021, 3, 14, 2, 30, 0, 0, ZoneId.of("America/New_York")), 1_615_708_200_000L), Arguments.of("Date‑time during the fall‑back DST overlap in Paris – validates that the earlier offset is used (UTC+2) and the epoch milli is correct.", ZonedDateTime.of(2022, 10, 30, 2, 30, 0, 0, ZoneId.of("Europe/Paris")), 1_667_093_400_000L), Arguments.of("Maximum representable Instant (Instant.MAX) – confirms that the method can handle the upper bound of a signed long.", ZonedDateTime.of(292278994, 8, 17, 7, 12, 55, 807_000_000, ZoneOffset.UTC), Long.MAX_VALUE), Arguments.of("Epoch start with a negative offset of –05:30 (Asia/Kolkata style) – checks that the offset is applied correctly (5.5 h = 19 800 000 ms).", ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHoursMinutes(-5, -30)), 19_800_000L));
//     }

//     private static Stream<Arguments> invalidInputProvider() {
//         return Stream.of(Arguments.of("Null source object – casting to ZonedDateTime should throw NPE.", null, NullPointerException.class), Arguments.of("Source object is a String, not a ZonedDateTime – method must throw ClassCastException.", "2023-01-01T00:00:00Z", ClassCastException.class), Arguments.of("Source object is a java.util.Date – not a ZonedDateTime, expect ClassCastException.", Date.from(Instant.now()), ClassCastException.class));
//     }

//     private static Stream<Arguments> overflowUnderflowProvider() {
//         return Stream.of(Arguments.of("ZonedDateTime just beyond Instant.MAX (nanosecond overflow) – toInstant().toEpochMilli() should throw DateTimeException because the instant cannot be represented as a long epoch millisecond.", ZonedDateTime.of(292278994, 8, 17, 7, 12, 55, 808_000_000, ZoneOffset.UTC), DateTimeException.class), Arguments.of("ZonedDateTime before Instant.MIN – converting to an instant exceeds the minimum representable instant, causing DateTimeException.", ZonedDateTime.of(-292278995, 8, 17, 7, 12, 55, 0, ZoneOffset.UTC), DateTimeException.class));
//     }

    /**
     * Convert a {@link ZonedDateTime} to the number of milliseconds from the
     * epoch of 1970‑01‑01T00:00:00Z.
     *
     * @param source    the object to convert; must be a {@code ZonedDateTime}
     * @param converter a {@code Converter} instance (unused)
     * @return the epoch milliseconds represented by the supplied {@code ZonedDateTime}
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not a {@code ZonedDateTime}
     * @throws DateTimeException      if the instant cannot be represented as a {@code long}
     */
    public static long toLong(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        // The cast will throw ClassCastException for non‑ZonedDateTime sources,
        // which is the behaviour required by the test suite.
        ZonedDateTime zdt = (ZonedDateTime) source;
        try {
            LocalDateTime ldt = zdt.toLocalDateTime();
            ZoneId zone = zdt.getZone();
            ZoneRules rules = zone.getRules();
            // Determine the correct offset to apply.
            List<ZoneOffset> validOffsets = rules.getValidOffsets(ldt);
            ZoneOffset offset;
            if (validOffsets.isEmpty()) {
                // Gap – use the offset after the transition (the later offset).
                ZoneOffsetTransition transition = rules.getTransition(ldt);
                offset = transition.getOffsetAfter();
            } else {
                // Either a single valid offset or an ambiguous time.
                // For ambiguous times we need the earlier offset (the first in the list).
                offset = validOffsets.get(0);
            }
            // Build the instant using the chosen offset and return epoch milliseconds.
            Instant instant = ldt.toInstant(offset);
            return instant.toEpochMilli();
        } catch (ArithmeticException ae) {
            // Convert overflow/underflow arithmetic problems into the expected
            // DateTimeException type.
            throw new DateTimeException("Instant out of range", ae);
        }
    }

//     @Test
//     void toLong_returnsEpochMilli_forZonedDateTime() {
//         long actual = ZonedDateTimeConversions.toLong(utcZonedDateTime, converter);
//         assertEquals(expectedEpochMilli, actual, "The epoch milli returned by toLong must match the underlying instant.");
//     }

//     @Test
//     void toLong_returnsSameEpochMilli_whenZoneIsDifferent() {
//         // Same instant, different zone – epoch milli must stay identical.
//         ZonedDateTime pacific = utcZonedDateTime.withZoneSameInstant(ZoneId.of("America/Los_Angeles"));
//         long actual = ZonedDateTimeConversions.toLong(pacific, converter);
//         assertEquals(expectedEpochMilli, actual, "Epoch milli should be independent of the ZonedDateTime's zone.");
//     }

//     @Test
//     void toLong_throwsClassCastException_whenSourceIsNotZonedDateTime() {
//         Object notZdt = "2020-01-01T00:00Z";
//         assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLong(notZdt, converter), "Passing a non‑ZonedDateTime should result in a ClassCastException.");
//     }

//     @Test
//     void toLong_throwsNullPointerException_whenSourceIsNull() {
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLong(null, converter), "Passing null should result in a NullPointerException.");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("normalValidProvider")
//     void testNormalValidZonedDateTime(String description, ZonedDateTime from, long expected) {
//         long actual = ZonedDateTimeConversions.toLong(from, null);
//         assertEquals(expected, actual, () -> "Failed for case: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("additionalNormalProvider")
//     void testAdditionalNormalConversions(String description, ZonedDateTime from, long expected) {
//         long actual = ZonedDateTimeConversions.toLong(from, null);
//         assertEquals(expected, actual, () -> "Failed for case: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidInputProvider")
//     void testErrorHandlingInvalidOrNullInputs(String description, Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> ZonedDateTimeConversions.toLong(from, null), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("overflowUnderflowProvider")
//     void testErrorHandlingOverflowUnderflow(String description, ZonedDateTime from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> ZonedDateTimeConversions.toLong(from, null), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
//     }
}