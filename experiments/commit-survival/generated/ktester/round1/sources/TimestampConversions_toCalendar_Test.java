package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toCalendar_Test {

    @Mock
    private Converter // mocked Converter dependency
    mockConverter;

    @Mock
    private ConverterOptions // mocked ConverterOptions returned by the Converter
    mockOptions;

    private static final TimeZone TEST_TIME_ZONE = TimeZone.getTimeZone("UTC");

    private static final TimeZone DEFAULT_TZ = TimeZone.getTimeZone("UTC");

    /* -------------------------------------------------
       Helper data holder for parameterised tests
       ------------------------------------------------- */
    private static class ValidCase {

        public final Timestamp ts;

        public final TimeZone tz;

        public final long expectedMillis;

        public final String description;

        ValidCase(Timestamp ts, TimeZone tz, long expectedMillis, String description) {
            this.ts = ts;
            this.tz = tz;
            this.expectedMillis = expectedMillis;
            this.description = description;
        }

        // Convenience accessor methods used by the test code
        Timestamp ts() {
            return ts;
        }

        TimeZone tz() {
            return tz;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy so that converter.getOptions().getTimeZone() returns TEST_TIME_ZONE.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(TEST_TIME_ZONE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        clearInvocations(mockConverter, mockOptions);
    }

    private static Stream<ValidCase> validConversionProvider() {
        return Stream.of(// Default (UTC) time‑zone
        new ValidCase(Timestamp.valueOf("2023-03-15 12:34:56.789"), TimeZone.getTimeZone("UTC"), 1678889696789L, "UTC – normal timestamp"), // Non‑UTC – America/Los_Angeles
        new ValidCase(Timestamp.valueOf("2023-03-15 12:34:56.789"), TimeZone.getTimeZone("America/Los_Angeles"), 1678889696789L, "Pacific time zone – same instant"), // Null time‑zone – should fall back to JVM default (which is UTC on CI)
        new ValidCase(Timestamp.valueOf("2023-03-15 12:34:56.789"), null, 1678889696789L, "null time‑zone – default JVM zone"), // Edge case – before Unix epoch
        new ValidCase(Timestamp.valueOf("1969-12-31 23:59:59.000"), TimeZone.getTimeZone("UTC"), -1000L, "timestamp one second before epoch"), // Edge case – nanoseconds beyond milliseconds are ignored
        new ValidCase(Timestamp.valueOf("2023-03-15 12:34:56.789123456"), TimeZone.getTimeZone("UTC"), 1678889696789L, "nanoseconds beyond milliseconds are ignored"));
    }

    @Test
    void toCalendar_ShouldReturnCalendarWithSameInstantAndConfiguredTimeZone() {
        // GIVEN
        long expectedMillis = 1_617_283_945_123L;
        Timestamp timestamp = new Timestamp(expectedMillis);
        // WHEN
        Calendar result = TimestampConversions.toCalendar(timestamp, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar must not be null");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar should contain the same epoch milliseconds as the Timestamp");
        assertEquals(TEST_TIME_ZONE, result.getTimeZone(), "Calendar should use the TimeZone supplied by ConverterOptions");
    }

    @Test
    void toCalendar_ShouldRespectDifferentTimeZone() {
        // GIVEN
        TimeZone parisTZ = TimeZone.getTimeZone("Europe/Paris");
        when(mockOptions.getTimeZone()).thenReturn(parisTZ);
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        // WHEN
        Calendar cal = TimestampConversions.toCalendar(ts, mockConverter);
        // THEN
        assertEquals(parisTZ, cal.getTimeZone(), "Calendar must reflect the TimeZone provided by the mocked ConverterOptions");
        assertEquals(ts.getTime(), cal.getTimeInMillis(), "Calendar instant must match the Timestamp instant regardless of TimeZone");
    }

    @Test
    void toCalendar_ShouldThrowClassCastExceptionWhenInputIsNotTimestamp() {
        // GIVEN
        Object notATimestamp = new Object();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toCalendar(notATimestamp, mockConverter), "Method should throw ClassCastException when the supplied object is not a java.sql.Timestamp");
    }

    @ParameterizedTest(name = "[{index}] {0.description}")
    @MethodSource("validConversionProvider")
    void toCalendar_ValidConversions_ReturnsCorrectCalendar(ValidCase vc) {
        // GIVEN
        when(mockOptions.getTimeZone()).thenReturn(vc.tz());
        // WHEN
        Calendar cal = TimestampConversions.toCalendar(vc.ts(), mockConverter);
        // THEN
        assertNotNull(cal, "Resulting Calendar must not be null");
        assertEquals(vc.expectedMillis, cal.getTimeInMillis(), "Calendar should contain the same epoch milliseconds as the Timestamp");
        TimeZone expectedTZ = (vc.tz() != null) ? vc.tz() : TimeZone.getDefault();
        assertEquals(expectedTZ, cal.getTimeZone(), "Calendar should use the supplied TimeZone (or default if null)");
    }

    @Test
    void toCalendar_ShouldThrowNullPointerExceptionWhenFromIsNull() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toCalendar(nullFrom, mockConverter), "Passing a null source object should cause NullPointerException during the cast");
    }

    @Test
    void toCalendar_ShouldThrowNullPointerExceptionWhenConverterIsNull() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-03-15 12:34:56.789");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toCalendar(ts, null), "Passing a null Converter should cause NullPointerException when the method invokes getOptions()");
    }

    @Test
    void toCalendar_ShouldThrowNullPointerExceptionWhenConverterOptionsIsNull() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-03-15 12:34:56.789");
        // simulate missing options
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toCalendar(ts, mockConverter), "If Converter.getOptions() returns null, a NullPointerException is expected");
    }

    @Test
    void toCalendar_ShouldUseDefaultTimeZoneWhenOptionsReturnNullTimeZone() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-03-15 12:34:56.789");
        // Options exist but return null for the time‑zone.
        when(mockOptions.getTimeZone()).thenReturn(null);
        // WHEN
        Calendar cal = TimestampConversions.toCalendar(ts, mockConverter);
        // THEN
        // According to the JDK, Calendar.getInstance(null) falls back to the JVM default.
        TimeZone defaultTZ = TimeZone.getDefault();
        assertEquals(defaultTZ, cal.getTimeZone(), "When the options return null, Calendar should use the JVM default time‑zone");
        assertEquals(ts.getTime(), cal.getTimeInMillis(), "Instant must still match the original Timestamp");
    }
}
