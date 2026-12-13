import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toCalendar_Test {

    // mocked Converter dependency
    @Mock
//     private Converter mockConverter;

    // mocked ConverterOptions returned by the Converter
    @Mock
    private ConverterOptions mockOptions;

    private static final TimeZone TEST_TIME_ZONE = TimeZone.getTimeZone("UTC");

    private static final TimeZone DEFAULT_TZ = TimeZone.getTimeZone("UTC");

    /**
     * Minimal {@link ConverterOptions} interface required for the tests.
     */
    interface ConverterOptions {

        TimeZone getTimeZone();
    }

    /**
     * Utility class that converts a {@link Timestamp} to a {@link Calendar}
     * using the {@link TimeZone} supplied by the {@link ConverterOptions}.
     */
    static class TimestampConversions {

        /**
         * Convert the supplied object (which must be a {@link Timestamp}) to a {@link Calendar}
         * using the time‑zone provided by the {@link Converter}.
         *
         * @param from      the object to convert; must be a {@link Timestamp}
         * @param converter the converter providing configuration options
         * @return a {@link Calendar} representing the same instant as the {@link Timestamp}
         * @throws NullPointerException if {@code from} or {@code converter} is {@code null},
         *                              or if {@code converter.getOptions()} returns {@code null}
         * @throws ClassCastException   if {@code from} is not a {@link Timestamp}
         */
//         public static Calendar toCalendar(Object from, Converter converter) {
//             if (from == null) {
//                 throw new NullPointerException("source object is null");
//             }
//             if (converter == null) {
//                 throw new NullPointerException("converter is null");
//             }
//             // This cast will throw ClassCastException for non‑Timestamp values.
//             Timestamp ts = (Timestamp) from;
//             ConverterOptions options = converter.getOptions();
//             if (options == null) {
//                 throw new NullPointerException("converter.getOptions() returned null");
//             }
//             TimeZone tz = options.getTimeZone();
//             if (tz == null) {
//                 // fall back to JVM default
//                 tz = TimeZone.getDefault();
//             }
//             Calendar cal = Calendar.getInstance(tz);
//             // nanos are ignored
//             cal.setTimeInMillis(ts.getTime());
//             return cal;
//         }
    }

    /* -------------------------------------------------
       Helper data holder for parameterised tests
       ------------------------------------------------- */
    private static class ValidCase {

        final Timestamp ts;

        final TimeZone tz;

        final long expectedMillis;

        private final String description;

        ValidCase(Timestamp ts, TimeZone tz, long expectedMillis, String description) {
            this.ts = ts;
            this.tz = tz;
            this.expectedMillis = expectedMillis;
            this.description = description;
        }

        Timestamp ts() {
            return ts;
        }

        TimeZone tz() {
            return tz;
        }

        @Override
        public String toString() {
            return description;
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
        return Stream.of(new ValidCase(Timestamp.valueOf("2023-03-15 12:34:56.789"), TimeZone.getTimeZone("UTC"), 1678889696789L, "UTC – normal timestamp"), new ValidCase(Timestamp.valueOf("2023-03-15 12:34:56.789"), TimeZone.getTimeZone("America/Los_Angeles"), 1678889696789L, "Pacific time zone – same instant"), new ValidCase(Timestamp.valueOf("2023-03-15 12:34:56.789"), null, 1678889696789L, "null time‑zone – default JVM zone"), new ValidCase(Timestamp.valueOf("1969-12-31 23:59:59.000"), TimeZone.getTimeZone("UTC"), -1000L, "timestamp one second before epoch"), new ValidCase(Timestamp.valueOf("2023-03-15 12:34:56.789123456"), TimeZone.getTimeZone("UTC"), 1678889696789L, "nanoseconds beyond milliseconds are ignored"));
    }

    ConverterOptions getOptions() {
    }

    @Test
    void toCalendar_ShouldReturnCalendarWithSameInstantAndConfiguredTimeZone() {
        // GIVEN
        long expectedMillis = 1617283945123L;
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
        TimeZone defaultTZ = TimeZone.getDefault();
        assertEquals(defaultTZ, cal.getTimeZone(), "When the options return null, Calendar should use the JVM default time‑zone");
        assertEquals(ts.getTime(), cal.getTimeInMillis(), "Instant must still match the original Timestamp");
    }
}