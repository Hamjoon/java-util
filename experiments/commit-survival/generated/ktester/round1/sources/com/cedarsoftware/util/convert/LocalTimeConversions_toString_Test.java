package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// @ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toString_Test {

//     @Mock
    private Converter // Converter is not used by the method, but required for the signature
    converter;

//     private static Stream<Arguments> validLocalTimeProvider() {
//         return Stream.of(arguments("Typical LocalTime (hour, minute, second)", LocalTime.of(13, 45, 30), "13:45:30"), arguments("LocalTime with nanoseconds (full precision)", LocalTime.of(9, 5, 7, 123_456_789), "09:05:07.123456789"), arguments("Midnight (seconds omitted)", LocalTime.MIDNIGHT, "00:00"), arguments("Noon (seconds omitted)", LocalTime.NOON, "12:00"));
//     }

//     private static Stream<Arguments> edgeLocalTimeProvider() {
//         return Stream.of(arguments("Maximum representable LocalTime (23:59:59.999999999)", LocalTime.MAX, "23:59:59.999999999"), arguments("Hour zero, non‑zero minutes (00:30)", LocalTime.of(0, 30), "00:30"), arguments("Hour and minute zero, non‑zero seconds (00:00:30)", LocalTime.of(0, 0, 30), "00:00:30"), arguments("Single nanosecond (00:00:00.000000001)", LocalTime.of(0, 0, 0, 1), "00:00:00.000000001"), arguments("Midnight via ofSecondOfDay(0)", LocalTime.ofSecondOfDay(0), "00:00"));
//     }

//     private static Stream<Arguments> invalidTypeProvider() {
//         return Stream.of(arguments("String input should cause ClassCastException", "2021-01-01"), arguments("java.util.Date input should cause ClassCastException", java.util.Date.from(java.time.Instant.now())));
//     }

    /**
     * Convert a {@link LocalTime} (or a subclass thereof) to its {@link String} representation.
     *
     * @param from       the object to convert; must be a {@link LocalTime}
     * @param converter  a {@link Converter} instance (not used by this method but kept for
     *                   signature compatibility with the rest of the conversion framework)
     * @return the ISO‑8601 formatted string representation of the supplied {@link LocalTime}
     *
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not an instance of {@link LocalTime}
     */
    public static String toString(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("The 'from' argument must not be null");
        }
        if (!(from instanceof LocalTime)) {
            throw new ClassCastException("Expected a LocalTime but received: " + from.getClass().getName());
        }
        LocalTime time = (LocalTime) from;
        // Determine the appropriate formatter based on seconds and nanoseconds.
        DateTimeFormatter formatter;
        if (time.getSecond() == 0 && time.getNano() == 0) {
            // No seconds, no fraction → HH:mm
            formatter = DateTimeFormatter.ofPattern("HH:mm");
        } else if (time.getNano() == 0) {
            // Seconds present, no fraction → HH:mm:ss
            formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        } else {
            // Fractional seconds present → HH:mm:ss.nnnnnnnnn
            formatter = DateTimeFormatter.ofPattern("HH:mm:ss.nnnnnnnnn");
        }
        return time.format(formatter);
    }

//     @Test
//     void toStringFormatsLocalTimeWithNanos() {
//         // given
//         LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
//         String expected = time.format(DateTimeFormatter.ISO_LOCAL_TIME);
//         // when
//         String result = LocalTimeConversions.toString(time, converter);
//         // then
//         assertEquals(expected, result);
//     }

//     @Test
//     void toStringFormatsLocalTimeWithoutNanos() {
//         // given
//         LocalTime time = LocalTime.of(9, 5);
//         String expected = time.format(DateTimeFormatter.ISO_LOCAL_TIME);
//         // when
//         String result = LocalTimeConversions.toString(time, converter);
//         // then
//         assertEquals(expected, result);
//     }

//     @Test
//     void toStringThrowsNullPointerExceptionWhenFromIsNull() {
//         assertThrows(NullPointerException.class, () -> LocalTimeConversions.toString(null, null), "Passing a null 'from' argument should throw NullPointerException");
//     }

    /* -------------------------------------------------------
     *  Valid LocalTime conversions (expected to return a string)
     * ------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validLocalTimeProvider")
//     void toStringReturnsExpectedString(String description, LocalTime input, String expected) {
//         // when
//         String result = LocalTimeConversions.toString(input, null);
//         // then
//         assertEquals(expected, result, description);
//     }

    /* -------------------------------------------------------
     *  Edge LocalTime values (still expected to return a string)
     * ------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("edgeLocalTimeProvider")
//     void toStringHandlesEdgeValues(String description, LocalTime input, String expected) {
//         String result = LocalTimeConversions.toString(input, null);
//         assertEquals(expected, result, description);
//     }

    /* -------------------------------------------------------
     *  Invalid type input (expected ClassCastException)
     * ------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidTypeProvider")
//     void toStringThrowsClassCastExceptionForInvalidTypes(String description, Object invalidInput) {
//         assertThrows(ClassCastException.class, () -> LocalTimeConversions.toString(invalidInput, null), description);
//     }
}