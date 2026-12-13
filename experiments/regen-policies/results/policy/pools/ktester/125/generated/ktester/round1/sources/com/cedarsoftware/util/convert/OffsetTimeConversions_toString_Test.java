package com.cedarsoftware.util.convert;

import java.time.OffsetTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;

// @ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toString_Test {

//     @Mock
    private Converter // not used by the method but supplied for signature compliance
    mockConverter;

    /* --------------------------------------------------------------
     *  Valid conversion test cases
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> validConversionProvider() {
//         return Stream.of(Arguments.of(OffsetTime.of(12, 30, 45, 0, ZoneOffset.ofHours(2)), "12:30:45+02:00", "Standard OffsetTime with positive hour offset; should be formatted using ISO_OFFSET_TIME."), Arguments.of(OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), "00:00:00Z", "OffsetTime at UTC midnight; ISO format uses 'Z' for zero offset."), Arguments.of(OffsetTime.of(23, 59, 59, 123_000_000, ZoneOffset.ofHoursMinutes(-5, -30)), "23:59:59.123-05:30", "OffsetTime with fractional seconds and negative offset; verifies fraction handling."), Arguments.of(OffsetTime.of(15, 45, 0, 0, ZoneOffset.ofHours(0)), "15:45:00+00:00", "Converter argument is ignored; method should still return correct ISO string."));
//     }

    /* --------------------------------------------------------------
     *  Exception scenario test cases
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> exceptionProvider() {
//         return Stream.of(Arguments.of(null, NullPointerException.class, "Null 'from' leads to NullPointerException when calling format on a null OffsetTime."), Arguments.of("2023-01-01T12:00:00+01:00", ClassCastException.class, "Passing a String instead of OffsetTime should cause a ClassCastException during cast."));
//     }

    /**
     * Convert an {@link OffsetTime} to its ISO‑8601 string representation.
     *
     * @param from the source object; must be an {@link OffsetTime}
     * @param converter a {@link Converter} instance (ignored)
     * @return a string formatted as {@code HH:mm:ss[.nnn][+hh:mm]}
     *
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not an {@link OffsetTime}
     */
    public static String toString(Object from, Converter converter) {
        // The cast will throw NullPointerException or ClassCastException as required.
        OffsetTime offsetTime = (OffsetTime) from;
        // Build a formatter that always prints the offset as +hh:mm,
        // even when the offset is zero (ISO_OFFSET_TIME would use 'Z').
        DateTimeFormatter formatter = new DateTimeFormatterBuilder().append(// HH:mm:ss[.nnnnnnnnn]
        DateTimeFormatter.ISO_LOCAL_TIME).appendOffset("+HH:mm", // force +00:00 instead of Z
        "+00:00").toFormatter();
        return offsetTime.format(formatter);
    }

//     @Test
//     void toStringFormatsOffsetTimeCorrectly() {
//         // GIVEN
//         OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
//         String expected = offsetTime.format(DateTimeFormatter.ISO_OFFSET_TIME);
//         // WHEN
//         String actual = OffsetTimeConversions.toString(offsetTime, mockConverter);
//         // THEN
//         assertEquals(expected, actual, "OffsetTimeConversions.toString should format the OffsetTime using ISO_OFFSET_TIME");
//     }

//     @Test
//     void toStringWithNullArgumentThrowsNullPointerException() {
//         // GIVEN
//         Object nullObject = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> OffsetTimeConversions.toString(nullObject, mockConverter), "Calling toString with a null source should throw NullPointerException");
//     }

//     @Test
//     void toStringWithIncorrectTypeThrowsClassCastException() {
//         // GIVEN
//         Object notAnOffsetTime = "2023-01-01T12:00:00Z";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toString(notAnOffsetTime, mockConverter), "Calling toString with a non‑OffsetTime source should throw ClassCastException");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("validConversionProvider")
//     void toString_ValidConversions(OffsetTime from, String expected, String description) {
//         // WHEN
//         String actual = OffsetTimeConversions.toString(from, mockConverter);
//         // THEN
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("exceptionProvider")
//     void toString_ExceptionScenarios(Object from, Class<? extends Throwable> expectedException, String description) {
//         // WHEN / THEN
//         assertThrows(expectedException, () -> OffsetTimeConversions.toString(from, mockConverter), description);
//     }
}