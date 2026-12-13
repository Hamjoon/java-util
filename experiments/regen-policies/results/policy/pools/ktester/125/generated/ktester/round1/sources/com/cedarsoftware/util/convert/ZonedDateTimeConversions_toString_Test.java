package com.cedarsoftware.util.convert;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

// @ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toString_Test {

//     @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    /**
     * Supplies all test scenarios.
     */
//     static Stream<Arguments> provideToStringCases() {
//         return Stream.of(arguments("Standard case: Europe/Paris offset +02:00", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneId.of("Europe/Paris")), null, "2023-05-15T10:30:45.123+02:00"), arguments("Leap‑year UTC", ZonedDateTime.of(2020, 2, 29, 23, 59, 59, 0, ZoneOffset.UTC), null, "2020-02-29T23:59:59Z"), arguments("Null from argument", null, null, NullPointerException.class), arguments("Wrong type (LocalDate)", LocalDate.of(2021, 12, 31), null, ClassCastException.class), arguments("New York offset -05:00 with mock converter", ZonedDateTime.ofInstant(Instant.parse("2000-01-01T00:00:00Z"), ZoneId.of("America/New_York")), Mockito.mock(Converter.class), "1999-12-31T19:00:00-05:00"), arguments("Positive offset +05:30", ZonedDateTime.of(2022, 10, 5, 12, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)), null, "2022-10-05T12:00:00+05:30"), arguments("Negative offset -04:45", ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHoursMinutes(-4, -45)), null, "2022-12-31T23:59:59-04:45"), arguments("Maximum nanosecond precision UTC", ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 999_999_999, ZoneOffset.UTC), null, "2021-01-01T00:00:00.999999999Z"), arguments("Far‑future year 9999 with +14:00 offset", ZonedDateTime.of(9999, 12, 31, 23, 59, 59, 999_000_000, ZoneOffset.ofHours(14)), null, "9999-12-31T23:59:59.999+14:00"), arguments("London on 2023‑03‑10 (UTC) with mock converter", ZonedDateTime.of(2023, 3, 10, 8, 15, 30, 0, ZoneId.of("Europe/London")), Mockito.mock(Converter.class), "2023-03-10T08:15:30Z"));
//     }

    /**
     * Convert a {@link ZonedDateTime} to its ISO‑8601 string representation.
     *
     * @param source    the object to convert; must be a non‑null {@link ZonedDateTime}
     * @param converter a {@link Converter} instance (present for signature compatibility;
     *                  it is not used by this method)
     * @return the ISO‑8601 string for the supplied {@code ZonedDateTime}
     *
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not a {@link ZonedDateTime}
     */
    public static String toString(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (!(source instanceof ZonedDateTime)) {
            throw new ClassCastException("source must be a ZonedDateTime but was " + source.getClass().getName());
        }
        ZonedDateTime zdt = (ZonedDateTime) source;
        // Format using the ISO_OFFSET_DATE_TIME formatter – this yields strings like
        // 2023-05-15T10:30:45.123+02:00 or 2020-02-29T23:59:59Z.
        return zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

//     @Test
//     void toString_returnsIsoDateTimeString() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 14, 30, 15, 123_456_789, ZoneId.of("UTC"));
//         String expected = zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
//         // WHEN
//         String actual = ZonedDateTimeConversions.toString(zdt, mockConverter);
//         // THEN
//         assertEquals(expected, actual, "The ISO‑8601 string should match the formatter output");
//     }

//     @Test
//     void toString_nullInput_throwsNullPointerException() {
//         // GIVEN
//         Object nullInput = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toString(nullInput, mockConverter), "Calling toString with a null source should throw NPE");
//     }

//     @Test
//     void toString_wrongType_throwsClassCastException() {
//         // GIVEN
//         Object notAZonedDateTime = "2023-05-10T14:30:15Z";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toString(notAZonedDateTime, mockConverter), "Calling toString with a non‑ZonedDateTime should throw CCE");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideToStringCases")
//     @SuppressWarnings("unchecked")
//     void toString_parameterised(String description, Object from, Converter converter, Object expected) {
//         if (expected instanceof String) {
//             // Expected normal string result
//             String actual = ZonedDateTimeConversions.toString(from, converter);
//             assertEquals(expected, actual, description);
//             // Verify that a mock Converter, if supplied, is never touched
//             if (converter != null) {
//                 Mockito.verifyNoInteractions(converter);
//             }
//         } else if (expected instanceof Class) {
//             // Expected an exception to be thrown
//             assertThrows((Class<? extends Throwable>) expected, () -> ZonedDateTimeConversions.toString(from, converter), description);
//         } else {
//             fail("Test case definition error: expected must be String or Exception class");
//         }
//     }
}