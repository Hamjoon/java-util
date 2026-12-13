package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TimeZone;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.SimpleTimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toString_Test {

    @Mock
    private Converter // not used by the method, but required for the signature
    mockConverter;

    /**
     * Supplies the successful test cases.
     */
    static Stream<Arguments> provideSuccessfulCases() {
        // Converter that throws if its convert method is ever invoked (should never happen)
        Converter throwingConverter = mock(Converter.class);
        doAnswer(invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        }).when(throwingConverter).convert(any(), any());
        // Converter used in one specific test case (also throws if called)
        Converter throwingOnConvert = mock(Converter.class);
        doAnswer(invocation -> {
            throw new RuntimeException("Should not be called");
        }).when(throwingOnConvert).convert(any(), any());
        // Anonymous TimeZone subclasses using SimpleTimeZone as a base
        SimpleTimeZone overriddenIdTZ = new SimpleTimeZone(0, "Base") {

            @Override
            public String getID() {
                return "OverriddenID";
            }
        };
        SimpleTimeZone nullIdTZ = new SimpleTimeZone(0, "Base") {

            @Override
            public String getID() {
                return null;
            }
        };
        SimpleTimeZone emptyIdTZ = new SimpleTimeZone(0, "Base") {

            @Override
            public String getID() {
                return "";
            }
        };
        return Stream.of(// Standard IDs
        Arguments.of(TimeZone.getTimeZone("GMT"), null, "GMT", "Standard TimeZone instance with ID 'GMT' should return its ID."), Arguments.of(TimeZone.getTimeZone("America/New_York"), null, "America/New_York", "TimeZone for a region should return the exact region ID."), // Unknown ID falls back to GMT
        Arguments.of(TimeZone.getTimeZone("Invalid/Zone"), null, "GMT", "TimeZone.getTimeZone returns GMT for an unknown ID; the method should return 'GMT'."), // SimpleTimeZone subclass
        Arguments.of(new SimpleTimeZone(0, "CustomTZ"), null, "CustomTZ", "A subclass of TimeZone (SimpleTimeZone) should be handled correctly and return its ID."), // Converter argument ignored (real instance)
        Arguments.of(TimeZone.getTimeZone("UTC"), throwingOnConvert, "UTC", "The 'converter' argument is ignored; method should still return the TimeZone ID."), // Positive GMT offset
        Arguments.of(TimeZone.getTimeZone("GMT+05:30"), null, "GMT+05:30", "TimeZone created with a positive GMT offset should return the exact offset string as its ID."), // Negative GMT offset
        Arguments.of(TimeZone.getTimeZone("GMT-04:00"), null, "GMT-04:00", "TimeZone created with a negative GMT offset should return the offset string as its ID."), // Anonymous subclass overriding getID()
        Arguments.of(overriddenIdTZ, null, "OverriddenID", "Anonymous TimeZone subclass overrides getID(); the method should return the overridden value."), // Anonymous subclass returning null from getID()
        Arguments.of(nullIdTZ, null, null, "Anonymous TimeZone subclass returns null from getID(); the method should propagate the null result."), // Anonymous subclass returning empty string from getID()
        Arguments.of(emptyIdTZ, null, "", "Anonymous TimeZone subclass returns an empty string from getID(); the method should return the empty string unchanged."), // Converter that throws if used (should be ignored)
        Arguments.of(TimeZone.getTimeZone("UTC"), throwingConverter, "UTC", "Even when a Converter instance that throws on use is supplied, the method ignores it and correctly returns the TimeZone ID."));
    }

    /**
     * Supplies the exception test cases.
     */
    static Stream<Arguments> provideExceptionCases() {
        // Anonymous TimeZone subclass whose getID() throws an exception
        SimpleTimeZone throwingIdTZ = new SimpleTimeZone(0, "Base") {

            @Override
            public String getID() {
                throw new IllegalStateException("ID not available");
            }
        };
        return Stream.of(// Null source object
        Arguments.of(null, null, NullPointerException.class, "Passing null for 'from' leads to a NullPointerException when calling getID()."), // Non‑TimeZone object (String)
        Arguments.of("GMT", null, ClassCastException.class, "A non‑TimeZone object (String) should cause a ClassCastException during casting."), // TimeZone subclass whose getID() throws
        Arguments.of(throwingIdTZ, null, IllegalStateException.class, "A TimeZone subclass whose getID() throws an exception should cause that exception to propagate from toString."));
    }

    @Test
    void toString_returnsTimeZoneId_forUtc() {
        // given
        TimeZone utc = TimeZone.getTimeZone("UTC");
        // when
        String result = TimeZoneConversions.toString(utc, mockConverter);
        // then
        assertEquals("UTC", result);
    }

    @Test
    void toString_returnsTimeZoneId_forNewYork() {
        // given
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        // when
        String result = TimeZoneConversions.toString(ny, mockConverter);
        // then
        assertEquals("America/New_York", result);
    }

    @Test
    void toString_throwsNullPointerException_whenSourceIsNull() {
        // given: a null source object
        // when / then
        assertThrows(NullPointerException.class, () -> TimeZoneConversions.toString(null, mockConverter));
    }

    /**
     * Parameterized test covering all scenarios where {@code toString} is expected
     * to return a value (including {@code null}).  The {@code description}
     * argument is used only for readable test names.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideSuccessfulCases")
    void toString_returnsExpectedValue(Object from, Converter converter, Object expected, String description) {
        // when
        String result = TimeZoneConversions.toString(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    /**
     * Parameterized test covering all scenarios where {@code toString} is expected
     * to throw an exception.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideExceptionCases")
    void toString_throwsExpectedException(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> TimeZoneConversions.toString(from, converter), description);
    }
}
