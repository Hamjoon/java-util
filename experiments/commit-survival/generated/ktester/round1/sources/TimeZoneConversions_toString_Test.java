package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.SimpleTimeZone;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toString_Test {

    @Mock
    private Converter // Converter is not used by the method, but required as a parameter
    mockConverter;

    /**
     * A minimal {@link TimeZone} implementation whose {@code getID()} method
     * throws a supplied unchecked exception.  All other abstract methods are
     * given trivial implementations because they are never invoked by the
     * method under test.
     */
    private static final class ThrowingTimeZone extends TimeZone {

        private final Class<? extends Throwable> exceptionClass;

        ThrowingTimeZone(Class<? extends Throwable> exceptionClass) {
            this.exceptionClass = exceptionClass;
        }

        @Override
        public String getID() {
            try {
                Throwable t = exceptionClass.getDeclaredConstructor().newInstance();
                if (t instanceof RuntimeException) {
                    throw (RuntimeException) t;
                } else if (t instanceof Error) {
                    throw (Error) t;
                } else {
                    // Checked exceptions are wrapped in a RuntimeException
                    throw new RuntimeException(t);
                }
            } catch (ReflectiveOperationException e) {
                // Wrap any reflection problems in a RuntimeException
                throw new RuntimeException(e);
            }
        }

        // The following methods are required abstract members; they are not used in the tests.
        @Override
        public int getOffset(long date) {
            return 0;
        }

        @Override
        public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
            return 0;
        }

        @Override
        public void setRawOffset(int offsetMillis) {
        }

        @Override
        public int getRawOffset() {
            return 0;
        }

        @Override
        public boolean inDaylightTime(java.util.Date date) {
            return false;
        }

        @Override
        public boolean useDaylightTime() {
            return false;
        }

        @Override
        public TimeZone clone() {
            return (TimeZone) super.clone();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito @Mock fields are initialized automatically by the extension
        // Ensure no leftover interactions from previous tests
        clearInvocations(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test does not interact with the Converter
        verifyNoInteractions(mockConverter);
    }

    private static Stream<Arguments> validTimeZoneInputs() {
        return Stream.of(Arguments.of("Standard GMT", TimeZone.getTimeZone("GMT"), "GMT"), Arguments.of("America/New_York", TimeZone.getTimeZone("America/New_York"), "America/New_York"), Arguments.of("Custom offset GMT+02:00", TimeZone.getTimeZone("GMT+02:00"), "GMT+02:00"));
    }

    private static Stream<Arguments> nullAndInvalidInputs() {
        return Stream.of(Arguments.of("null `from` should cause NPE", null, NullPointerException.class), Arguments.of("non‑TimeZone object should cause CCE", "Just a String", ClassCastException.class));
    }

    private static Stream<Arguments> converterVariations() {
        return Stream.of(Arguments.of(TimeZone.getTimeZone("GMT"), "GMT"), Arguments.of(TimeZone.getTimeZone("America/Los_Angeles"), "America/Los_Angeles"));
    }

    private static Stream<Arguments> additionalTimeZoneIds() {
        return Stream.of(Arguments.of("UTC identifier", TimeZone.getTimeZone("UTC"), "UTC"), Arguments.of("Negative offset GMT-05:00", TimeZone.getTimeZone("GMT-05:00"), "GMT-05:00"), Arguments.of("IANA Etc/GMT+5", TimeZone.getTimeZone("Etc/GMT+5"), "Etc/GMT+5"), Arguments.of("SimpleTimeZone with custom ID", new SimpleTimeZone(0, "Custom"), "Custom"), Arguments.of("Zero offset GMT+00:00", TimeZone.getTimeZone("GMT+00:00"), "GMT+00:00"));
    }

    private static Stream<Arguments> throwingTimeZoneCases() {
        return Stream.of(Arguments.of("TimeZone that throws IllegalStateException", new ThrowingTimeZone(IllegalStateException.class), IllegalStateException.class), Arguments.of("TimeZone that throws RuntimeException", new ThrowingTimeZone(RuntimeException.class), RuntimeException.class));
    }

    @Test
    void toString_returnsUtcId() {
        // GIVEN
        TimeZone utc = TimeZone.getTimeZone("UTC");
        // WHEN
        String result = TimeZoneConversions.toString(utc, mockConverter);
        // THEN
        assertEquals("UTC", result);
    }

    @Test
    void toString_returnsAmericaNewYorkId() {
        // GIVEN
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        // WHEN
        String result = TimeZoneConversions.toString(ny, mockConverter);
        // THEN
        assertEquals("America/New_York", result);
    }

    @Test
    void toString_withCustomTimeZoneId() {
        // GIVEN
        // Create a TimeZone with a custom ID (using GMT offset)
        TimeZone custom = TimeZone.getTimeZone("GMT+02:00");
        // WHEN
        String result = TimeZoneConversions.toString(custom, mockConverter);
        // THEN
        // The ID returned by TimeZone.getID() for this zone is "GMT+02:00"
        assertEquals("GMT+02:00", result);
    }

    @ParameterizedTest(name = "{index}: {1} → \"{2}\"")
    @MethodSource("validTimeZoneInputs")
    void toString_returnsExpectedId(String description, TimeZone from, String expected) {
        // WHEN
        String result = TimeZoneConversions.toString(from, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullAndInvalidInputs")
    void toString_invalidInput_throwsException(String description, Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> TimeZoneConversions.toString(from, mockConverter), description);
    }

    @ParameterizedTest(name = "{index}: {1} with non‑null converter")
    @MethodSource("converterVariations")
    void toString_ignoresConverter(Object from, String expected) {
        // WHEN
        // mockConverter is a non‑null instance
        String result = TimeZoneConversions.toString(from, mockConverter);
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("additionalTimeZoneIds")
    void toString_additionalIds(String description, TimeZone from, String expected) {
        // WHEN
        String result = TimeZoneConversions.toString(from, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("throwingTimeZoneCases")
    void toString_propagatesExceptionFromTimeZone(String description, TimeZone from, Class<? extends Throwable> expected) {
        // WHEN / THEN
        assertThrows(expected, () -> TimeZoneConversions.toString(from, mockConverter), description);
    }
}
