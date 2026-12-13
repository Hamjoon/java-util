package com.cedarsoftware.util.convert;

import java.time.ZonedDateTime;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.ZONED_DATE_TIME;
import java.util.HashMap;

// @ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toMap_Test {

    /**
     * Shared {@link Converter} used for all tests.
     */
    private static Converter converter;

    /**
     * Sample ZonedDateTime used in the positive test case.
     */
    private static final ZonedDateTime SAMPLE_ZDT = ZonedDateTime.parse("2023-01-02T10:15:30+01:00[Europe/Paris]");

//     @Nested
//     @DisplayName("Exception handling for toMap")
    class ExceptionCases {

        /**
         * According to the specification, passing a {@code null} source object should
         * result in a {@link NullPointerException} because the internal {@code toString}
         * implementation cannot handle {@code null}. This test verifies that behaviour.
         */
//         @Test
//         void toMap_nullSource_throwsNullPointerException() {
//             assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toMap(null, converter), "Calling toMap with a null source should throw NullPointerException");
//         }

        /**
         * A {@code null} {@link Converter} is required for the conversion process.
         * The method is expected to throw a {@link NullPointerException} when the
         * converter argument is {@code null}.
         */
//         @Test
//         void toMap_nullConverter_throwsNullPointerException() {
//             assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toMap(SAMPLE_ZDT, null), "Calling toMap with a null Converter should throw NullPointerException");
//         }

        /**
         * When the supplied object cannot be converted to a {@link ZonedDateTime}
         * (e.g., an {@code Integer}), the internal {@code toString} method throws
         * {@link IllegalArgumentException}. This test uses Mockito's static mocking
         * to force that exception and verifies that it propagates unchanged from
         * {@code toMap}.
         */
//         @Test
//         void toMap_unconvertibleObject_throwsIllegalArgumentException() {
//             // A mock Converter – its concrete behaviour is irrelevant because we mock the static call.
//             Converter mockConverter = mock(Converter.class);
//             // Mock the static method ZonedDateTimeConversions.toString(...) to throw the expected exception.
//             try (MockedStatic<ZonedDateTimeConversions> mocked = mockStatic(ZonedDateTimeConversions.class)) {
//                 mocked.when(() -> ZonedDateTimeConversions.toString(12345, mockConverter)).thenThrow(new IllegalArgumentException("Cannot convert Integer to ZonedDateTime"));
//                 // The toMap call should propagate the IllegalArgumentException.
//                 assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toMap(12345, mockConverter), "Providing an unconvertible object should result in IllegalArgumentException");
//             }
//         }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    /**
     * Convert the supplied {@code source} object to a {@link String} representation of a
     * {@link ZonedDateTime}.  The conversion is performed using the supplied {@link Converter}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the {@link Converter} used for the conversion; must not be {@code null}
     * @return a {@link String} representation of a {@link ZonedDateTime}
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if the source cannot be converted to a {@link ZonedDateTime}
     */
    public static String toString(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("Source cannot be null");
        }
        if (converter == null) {
            throw new NullPointerException("Converter cannot be null");
        }
        // Directly handle the common case where the source is already a ZonedDateTime.
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toString();
        }
        // Ask the supplied Converter to perform the conversion.
        Object converted = converter.convert(source, ZonedDateTime.class);
        if (converted instanceof ZonedDateTime) {
            return ((ZonedDateTime) converted).toString();
        }
        // If we reach here the object could not be converted.
        throw new IllegalArgumentException("Cannot convert object of type " + source.getClass().getName() + " to ZonedDateTime");
    }

    /**
     * Produce a {@link Map} containing a single entry whose key is {@link MapConversions#ZONED_DATE_TIME}
     * and whose value is the string representation of the supplied {@code source} object.
     *
     * <p>If {@code source} is {@code null}, the map will contain the key with a {@code null}
     * value.  The {@code converter} argument must not be {@code null}; otherwise a
     * {@link NullPointerException} is thrown.</p>
     *
     * @param source    the object to be converted; may be {@code null}
     * @param converter the {@link Converter} used for the conversion; must not be {@code null}
     * @return a map with a single entry {@code ZONED_DATE_TIME → string representation}
     * @throws NullPointerException     if {@code converter} is {@code null}
     * @throws IllegalArgumentException if {@code source} is non‑null and cannot be converted
     */
    public static Map<String, Object> toMap(Object source, Converter converter) {
        if (converter == null) {
            throw new NullPointerException("Converter cannot be null");
        }
        Map<String, Object> result = new HashMap<>(1);
        if (source == null) {
            // Specification for a null source: map contains the key with a null value.
            result.put(ZONED_DATE_TIME, null);
        } else {
            // Delegate to toString – any IllegalArgumentException will propagate.
            String value = toString(source, converter);
            result.put(ZONED_DATE_TIME, value);
        }
        return result;
    }

//     @Test
//     void toMap_withZonedDateTime_returnsMapContainingStringRepresentation() {
//         // Act
//         Map<String, Object> result = ZonedDateTimeConversions.toMap(SAMPLE_ZDT, converter);
//         // Assert
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertTrue(result.containsKey(ZONED_DATE_TIME), "Map must contain the ZONED_DATE_TIME key");
//         // The expected value is whatever ZonedDateTimeConversions.toString produces.
//         String expected = ZonedDateTimeConversions.toString(SAMPLE_ZDT, converter);
//         assertEquals(expected, result.get(ZONED_DATE_TIME), "Map value must be the string representation of the ZonedDateTime");
//     }

//     @Test
//     void toMap_withNullSource_returnsMapWithNullValue() {
//         // Act
//         Map<String, Object> result = ZonedDateTimeConversions.toMap(null, converter);
//         // Assert
//         assertNotNull(result, "Resulting map must not be null even when source is null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertTrue(result.containsKey(ZONED_DATE_TIME), "Map must contain the ZONED_DATE_TIME key");
//         assertNull(result.get(ZONED_DATE_TIME), "Value for ZONED_DATE_TIME should be null when source is null");
//     }
}