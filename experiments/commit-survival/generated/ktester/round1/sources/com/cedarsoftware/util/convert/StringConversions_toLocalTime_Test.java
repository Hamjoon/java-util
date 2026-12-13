package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLocalTime_Test {

    /**
     * The Converter instance used for the tests – it is never really consulted because
     *  we stub the static {@code toZonedDateTime} method.
     */
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        mockConverter = mock(Converter.class);
    }

    @Test
    void toLocalTime_ParsesValidLocalTimeString_ReturnsLocalTime() {
        // GIVEN
        String valid = "12:34:56";
        // WHEN – we call the real method while allowing static mocking of the same class.
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            // No stubbing for toZonedDateTime – we want to verify it is *not* invoked.
            LocalTime result = StringConversions.toLocalTime(valid, mockConverter);
            // THEN
            assertEquals(LocalTime.of(12, 34, 56), result, "Should parse directly to LocalTime");
            // Verify that the fallback was never used.
            mocked.verify(() -> StringConversions.toZonedDateTime(anyString(), any()), never());
        }
    }

    @Test
    void toLocalTime_InvalidLocalTimeString_DelegatesToZonedDateTime_ReturnsItsLocalTime() {
        // GIVEN
        String notALocalTime = "2021-08-19T12:34:56Z";
        ZonedDateTime stubZdt = ZonedDateTime.of(LocalDate.of(2021, 8, 19), LocalTime.of(12, 34, 56), ZoneId.of("UTC"));
        // WHEN
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            // Stub the fallback conversion.
            mocked.when(() -> StringConversions.toZonedDateTime(eq(notALocalTime), any(Converter.class))).thenReturn(stubZdt);
            LocalTime result = StringConversions.toLocalTime(notALocalTime, mockConverter);
            // THEN
            assertEquals(LocalTime.of(12, 34, 56), result, "Should return the LocalTime part of the stubbed ZonedDateTime");
            // Verify that the fallback was indeed called once.
            mocked.verify(() -> StringConversions.toZonedDateTime(eq(notALocalTime), eq(mockConverter)), times(1));
        }
    }

    @Test
    void toLocalTime_InvalidLocalTimeString_DelegatesToZonedDateTime_ReturnsNullWhenZdtIsNull() {
        // GIVEN
        String notALocalTime = "some nonsense";
        // WHEN
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            // Simulate a failed fallback conversion.
            mocked.when(() -> StringConversions.toZonedDateTime(eq(notALocalTime), any(Converter.class))).thenReturn(null);
            LocalTime result = StringConversions.toLocalTime(notALocalTime, mockConverter);
            // THEN
            assertNull(result, "When toZonedDateTime returns null the method should return null");
            mocked.verify(() -> StringConversions.toZonedDateTime(eq(notALocalTime), eq(mockConverter)), times(1));
        }
    }

    @Test
    void toLocalTime_ParsesValidLocalTimeWithFractionalSeconds_Millis_ReturnsLocalTime() {
        // GIVEN
        String input = "13:45:30.123";
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            LocalTime result = StringConversions.toLocalTime(input, mockConverter);
            assertEquals(LocalTime.of(13, 45, 30, 123_000_000), result, "Should preserve milliseconds (123 ms) as nanoseconds");
            mocked.verify(() -> StringConversions.toZonedDateTime(anyString(), any()), never());
        }
    }

    @Test
    void toLocalTime_ParsesValidLocalTimeWithFractionalSeconds_Nanos_ReturnsLocalTime() {
        // GIVEN
        String input = "13:45:30.123456789";
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            LocalTime result = StringConversions.toLocalTime(input, mockConverter);
            assertEquals(LocalTime.of(13, 45, 30, 123_456_789), result, "Should preserve full nanosecond precision");
            mocked.verify(() -> StringConversions.toZonedDateTime(anyString(), any()), never());
        }
    }

    @Test
    void toLocalTime_NullInput_ThrowsNullPointerException() {
        // GIVEN
        String from = null;
        // WHEN / THEN
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            // No stubbing – let the real toZonedDateTime be invoked, which will also hit a NPE.
            assertThrows(NullPointerException.class, () -> StringConversions.toLocalTime(from, mockConverter), "Passing null should result in NullPointerException");
        }
    }

    @Test
    void toLocalTime_NonStringInput_ThrowsClassCastException() {
        // GIVEN
        // not a String
        Integer from = 123;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.toLocalTime(from, mockConverter), "Non‑String input should cause a ClassCastException before any parsing");
    }

    @Test
    void toLocalTime_NullConverter_FallbackThrowsNullPointerException() {
        // GIVEN
        String zoned = "2023-03-25T10:15:30+02:00[Europe/Paris]";
        // WHEN / THEN
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            // Stub the fallback to throw NPE when converter is null.
            mocked.when(() -> StringConversions.toZonedDateTime(eq(zoned), isNull())).thenThrow(new NullPointerException("Converter is null"));
            assertThrows(NullPointerException.class, () -> StringConversions.toLocalTime(zoned, null), "Null converter should cause NullPointerException in fallback");
            mocked.verify(() -> StringConversions.toZonedDateTime(eq(zoned), isNull()), times(1));
        }
    }

    @Test
    void toLocalTime_FallbackThrowsDateTimeParseException_PropagatesException() {
        // GIVEN
        String malformed = "2023-02-30T25:61:61";
        // WHEN / THEN
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            // Stub fallback to throw DateTimeParseException.
            mocked.when(() -> StringConversions.toZonedDateTime(eq(malformed), any(Converter.class))).thenThrow(DateTimeParseException.class);
            assertThrows(DateTimeParseException.class, () -> StringConversions.toLocalTime(malformed, mockConverter), "Malformed input should cause DateTimeParseException from fallback");
            mocked.verify(() -> StringConversions.toZonedDateTime(eq(malformed), eq(mockConverter)), times(1));
        }
    }
}