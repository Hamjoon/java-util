package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toLong_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The method under test does not depend on the Converter, but we provide a real instance
        // to mimic typical usage. In some tests we replace it with a mock.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper to create a {@link Timestamp} from a date string and time components.
     */
    private static Timestamp createTimestamp(String date, int hour, int minute, int second, int nano) {
        return Timestamp.valueOf(LocalDate.parse(date).atTime(LocalTime.of(hour, minute, second, nano)));
    }

    private static Stream<Arguments> provideValidTimestamps() {
        return Stream.of(Arguments.of("Standard timestamp – 2021‑06‑01T00:00:00Z", new Timestamp(1622548800000L), 1622548800000L), Arguments.of("Epoch start (0 ms)", new Timestamp(0L), 0L), Arguments.of("Maximum long value as epoch millis", new Timestamp(Long.MAX_VALUE), Long.MAX_VALUE), Arguments.of("Negative timestamp – one day before epoch", new Timestamp(-86_400_000L), -86_400_000L), Arguments.of("Minimum long value as epoch millis", new Timestamp(Long.MIN_VALUE), Long.MIN_VALUE));
    }

    private static Stream<Arguments> provideInvalidTypes() {
        return Stream.of(Arguments.of("String instead of Timestamp", "2021-06-01"), Arguments.of("java.util.Date (not java.sql.Timestamp)", new java.util.Date()));
    }

    @Test
    void toLong_returnsTimestampEpochMillis() {
        Timestamp ts = createTimestamp("2023-06-15", 12, 34, 56, 123_456_789);
        // direct value from the Timestamp
        long expected = ts.getTime();
        long actual = TimestampConversions.toLong(ts, converter);
        assertEquals(expected, actual, "toLong should return the same epoch millis as Timestamp#getTime()");
    }

    @Test
    void toLong_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLong(null, converter), "Passing null should result in NPE when getTime() is invoked");
    }

    @Test
    void toLong_invalidType_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> TimestampConversions.toLong("not a timestamp", converter), "Passing a non‑Timestamp object should cause a ClassCastException");
    }

    /* -------------------------------------------------
     *  Normal behavior – multiple valid timestamps
     * ------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideValidTimestamps")
    void toLong_returnsExpectedMillis(String description, Timestamp input, long expected) {
        long actual = TimestampConversions.toLong(input, converter);
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------
     *  Nanosecond handling – getTime() returns only millis
     * ------------------------------------------------- */
    @Test
    void toLong_timestampWithNanos_ignoresNanoseconds() {
        // millis part
        Timestamp ts = new Timestamp(1_234_567_890L);
        // set nanoseconds (will not affect getTime())
        ts.setNanos(987_654_321);
        long actual = TimestampConversions.toLong(ts, converter);
        assertEquals(1_234_567_890L, actual, "Timestamp#getTime() should return only the millisecond component, ignoring nanos");
    }

    /* -------------------------------------------------
     *  Non‑null converter is ignored – verify no interaction
     * ------------------------------------------------- */
    @Test
    void toLong_nonNullConverter_isIgnored(@Mock Converter mockConverter) {
        // 2020‑12‑31T00:00:00Z
        Timestamp ts = new Timestamp(1_609_459_200_000L);
        long result = TimestampConversions.toLong(ts, mockConverter);
        assertEquals(ts.getTime(), result, "Result must equal Timestamp#getTime() regardless of converter");
        // Verify that the converter was never used.
        verifyNoInteractions(mockConverter);
    }
}
