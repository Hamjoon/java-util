package com.cedarsoftware.util.convert;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// @ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toString_Test {

    /**
     * A mock {@link Converter} – the implementation does not use it, but we provide one
     * to satisfy the method signature.
     */
//     @Mock
    Converter mockConverter;

    /**
     * Provides normal, fractional‑second and boundary {@link LocalDateTime} values.
     * The {@code Converter} argument is {@code null} for all cases except the
     * explicit “non‑null converter ignored” case, where a mock is supplied.
     */
//     private static Stream<Arguments> validLocalDateTimeProvider() {
//         return Stream.of(// Normal LocalDateTime without fractional seconds
//         Arguments.of(LocalDateTime.of(2023, 5, 15, 10, 30, 45), null, "2023-05-15T10:30:45"), // With nanoseconds
//         Arguments.of(LocalDateTime.of(2023, 5, 15, 10, 30, 45, 123_456_789), null, "2023-05-15T10:30:45.123456789"), // Minimum value (seconds and nanos are zero)
//         Arguments.of(LocalDateTime.MIN, null, "-999999999-01-01T00:00"), // Maximum value
//         Arguments.of(LocalDateTime.MAX, null, "+999999999-12-31T23:59:59.999999999"), // Another regular value
//         Arguments.of(LocalDateTime.of(2022, 12, 31, 23, 59, 59), null, "2022-12-31T23:59:59"));
//     }

    /**
     * Convert a {@link LocalDateTime} to its textual representation.
     *
     * @param obj the object to convert; must be a {@link LocalDateTime}
     * @param converter a {@link Converter} (ignored – may be {@code null})
     * @return the formatted string
     * @throws ClassCastException   if {@code obj} is not a {@link LocalDateTime}
     * @throws NullPointerException if {@code obj} is {@code null}
     */
    public static String toString(Object obj, Converter converter) {
        // The method deliberately does not check for null – a NullPointerException
        // is expected by the test suite when a null value is supplied.
        // may throw ClassCastException
        LocalDateTime ldt = (LocalDateTime) obj;
        int second = ldt.getSecond();
        int nano = ldt.getNano();
        // Choose the appropriate formatter based on the presence of seconds / nanos.
        DateTimeFormatter formatter;
        if (second == 0 && nano == 0) {
            // No seconds and no fraction – omit the seconds part.
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        } else {
            // Seconds are required; ISO_LOCAL_DATE_TIME already appends
            // fractional seconds when they are non‑zero.
            formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        }
        return ldt.format(formatter);
    }

//     @Test
//     void toString_formatsLocalDateTimeCorrectly() {
//         // GIVEN
//         LocalDateTime dateTime = LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000);
//         String expected = dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
//         // WHEN
//         String actual = LocalDateTimeConversions.toString(dateTime, mockConverter);
//         // THEN
//         assertEquals(expected, actual, "The formatted string should match ISO_LOCAL_DATE_TIME representation");
//     }

//     @Test
//     void toString_nullInput_throwsNullPointerException() {
//         // GIVEN
//         Object nullObj = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toString(nullObj, mockConverter), "Passing null should result in NullPointerException because of the cast");
//     }

//     @Test
//     void toString_wrongType_throwsClassCastException() {
//         // GIVEN
//         Object notALocalDateTime = "2023-05-17T14:30:45";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toString(notALocalDateTime, mockConverter), "Passing an object that is not a LocalDateTime should cause ClassCastException");
//     }

//     @ParameterizedTest(name = "[{index}] {0} → \"{2}\"")
//     @MethodSource("validLocalDateTimeProvider")
//     void toString_formatsValidLocalDateTimes(LocalDateTime from, Converter converter, String expected) {
//         // If the provider supplied a null converter for the "non‑null converter ignored" case,
//         // replace it with the mock so that the test still verifies the method works with a
//         // non‑null Converter instance.
//         if (converter == null && from.equals(LocalDateTime.of(2022, 12, 31, 23, 59, 59))) {
//             converter = mockConverter;
//         }
//         // WHEN
//         String actual = LocalDateTimeConversions.toString(from, converter);
//         // THEN
//         assertEquals(expected, actual, () -> "Expected ISO_LOCAL_DATE_TIME formatting for " + from);
//     }

//     @Test
//     void toString_nullConverter_isAccepted() {
//         // GIVEN
//         LocalDateTime dateTime = LocalDateTime.of(2021, 1, 1, 12, 0);
//         String expected = dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
//         // WHEN – pass a null Converter (allowed by the signature)
//         String actual = LocalDateTimeConversions.toString(dateTime, null);
//         // THEN
//         assertEquals(expected, actual, "Method should ignore a null Converter and still format correctly");
//     }
}