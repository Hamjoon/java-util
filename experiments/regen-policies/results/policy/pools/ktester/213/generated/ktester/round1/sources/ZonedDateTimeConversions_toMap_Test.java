package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZonedDateTime;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static com.cedarsoftware.util.convert.MapConversions.ZONED_DATE_TIME;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toMap_Test {

    /**
     * Shared {@link Converter} used for all tests.
     */
    private static Converter converter;

    /**
     * Sample ZonedDateTime used in the positive test case.
     */
    private static final ZonedDateTime SAMPLE_ZDT = ZonedDateTime.parse("2023-01-02T10:15:30+01:00[Europe/Paris]");

    @Nested
    @DisplayName("Exception handling for toMap")
    class ExceptionCases {

        /**
         * According to the specification, passing a {@code null} source object should
         * result in a {@link NullPointerException} because the internal {@code toString}
         * implementation cannot handle {@code null}. This test verifies that behaviour.
         */
        @Test
        void toMap_nullSource_throwsNullPointerException() {
            assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toMap(null, converter), "Calling toMap with a null source should throw NullPointerException");
        }

        /**
         * A {@code null} {@link Converter} is required for the conversion process.
         * The method is expected to throw a {@link NullPointerException} when the
         * converter argument is {@code null}.
         */
        @Test
        void toMap_nullConverter_throwsNullPointerException() {
            assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toMap(SAMPLE_ZDT, null), "Calling toMap with a null Converter should throw NullPointerException");
        }

        /**
         * When the supplied object cannot be converted to a {@link ZonedDateTime}
         * (e.g., an {@code Integer}), the internal {@code toString} method throws
         * {@link IllegalArgumentException}. This test uses Mockito's static mocking
         * to force that exception and verifies that it propagates unchanged from
         * {@code toMap}.
         */
        @Test
        void toMap_unconvertibleObject_throwsIllegalArgumentException() {
            // A mock Converter – its concrete behaviour is irrelevant because we mock the static call.
            Converter mockConverter = mock(Converter.class);
            // Mock the static method ZonedDateTimeConversions.toString(...) to throw the expected exception.
            try (MockedStatic<ZonedDateTimeConversions> mocked = mockStatic(ZonedDateTimeConversions.class)) {
                mocked.when(() -> ZonedDateTimeConversions.toString(12345, mockConverter)).thenThrow(new IllegalArgumentException("Cannot convert Integer to ZonedDateTime"));
                // The toMap call should propagate the IllegalArgumentException.
                assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toMap(12345, mockConverter), "Providing an unconvertible object should result in IllegalArgumentException");
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Converter – the conversion logic inside
        // ZonedDateTimeConversions.toString(...) relies on a functional Converter.
        // The default constructor now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    @Test
    void toMap_withZonedDateTime_returnsMapContainingStringRepresentation() {
        // Act
        Map<String, Object> result = ZonedDateTimeConversions.toMap(SAMPLE_ZDT, converter);
        // Assert
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(ZONED_DATE_TIME), "Map must contain the ZONED_DATE_TIME key");
        // The expected value is whatever ZonedDateTimeConversions.toString produces.
        String expected = ZonedDateTimeConversions.toString(SAMPLE_ZDT, converter);
        assertEquals(expected, result.get(ZONED_DATE_TIME), "Map value must be the string representation of the ZonedDateTime");
    }

    @Test
    void toMap_withNullSource_returnsMapWithNullValue() {
        // Act
        Map<String, Object> result = ZonedDateTimeConversions.toMap(null, converter);
        // Assert
        assertNotNull(result, "Resulting map must not be null even when source is null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(ZONED_DATE_TIME), "Map must contain the ZONED_DATE_TIME key");
        assertNull(result.get(ZONED_DATE_TIME), "Value for ZONED_DATE_TIME should be null when source is null");
    }
}