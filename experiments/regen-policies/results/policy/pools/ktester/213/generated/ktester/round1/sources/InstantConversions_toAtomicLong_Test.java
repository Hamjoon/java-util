package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toAtomicLong_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Provides a variety of temporal objects that should be converted
     * to their epoch‑millisecond representation and wrapped in an {@link AtomicLong}.
     */
    private static Stream<Arguments> temporalConversionProvider() {
        return Stream.of(// LocalDateTime interpreted as UTC
        Arguments.of(LocalDateTime.of(2023, 12, 31, 23, 59, 59), 1_704_067_199_000L), // ZonedDateTime in UTC
        Arguments.of(ZonedDateTime.of(2020, 2, 29, 12, 0, 0, 0, ZoneId.of("UTC")), 1_582_977_600_000L), // OffsetDateTime with +02:00 offset (should be normalized to UTC)
        Arguments.of(OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(2)), -7_200_000L), // java.sql.Timestamp (treated as UTC for the purpose of these tests)
        Arguments.of(Timestamp.valueOf("2021-07-01 12:34:56"), 1_625_146_496_000L), // LocalDate at epoch day (midnight UTC)
        Arguments.of(LocalDate.of(1970, 1, 1), 0L), // LocalTime midnight (no date component, interpreted as 0‑offset from epoch)
        Arguments.of(LocalTime.of(0, 0, 0, 0), 0L));
    }

    @Test
    void toAtomicLong_fromLong() {
        Long source = 123L;
        AtomicLong result = InstantConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(123L, result.get());
    }

    @Test
    void toAtomicLong_fromInteger() {
        Integer source = 45;
        AtomicLong result = InstantConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(45L, result.get());
    }

    @Test
    void toAtomicLong_fromString() {
        String source = "6789";
        AtomicLong result = InstantConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(6789L, result.get());
    }

    @Test
    void toAtomicLong_fromInstant() {
        Instant now = Instant.now();
        AtomicLong result = InstantConversions.toAtomicLong(now, converter);
        assertNotNull(result);
        assertEquals(now.toEpochMilli(), result.get());
    }

    @Test
    void toAtomicLong_fromDate() {
        Date date = new Date();
        AtomicLong result = InstantConversions.toAtomicLong(date, converter);
        assertNotNull(result);
        assertEquals(date.getTime(), result.get());
    }

    @Test
    void toAtomicLong_fromCalendar() {
        Calendar cal = new GregorianCalendar();
        cal.setTimeInMillis(1_600_000_000_000L);
        AtomicLong result = InstantConversions.toAtomicLong(cal, converter);
        assertNotNull(result);
        assertEquals(1_600_000_000_000L, result.get());
    }

    @Test
    void toAtomicLong_fromNull() {
        AtomicLong result = InstantConversions.toAtomicLong(null, converter);
        assertNotNull(result);
        // Converter returns 0 for null when converting to a primitive long
        assertEquals(0L, result.get());
    }

    @ParameterizedTest(name = "[{index}] Convert {0} → AtomicLong({1})")
    @MethodSource("temporalConversionProvider")
    void toAtomicLong_temporalConversions(Object from, long expectedEpochMillis) {
        // When converting temporal objects, the Converter instance is required only for options;
        // the actual conversion logic resides in InstantConversions.toLong().
        AtomicLong result = InstantConversions.toAtomicLong(from, converter);
        assertNotNull(result, "Resulting AtomicLong should never be null");
        assertEquals(expectedEpochMillis, result.get(), () -> "Unexpected epoch‑millis for source: " + from);
    }
}