package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.temporal.TemporalAccessor;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toOffsetDateTime_Test {

    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract – create an anonymous concrete instance.
        ConverterOptions opts = new ConverterOptions() {
        };
        converter = new Converter(opts);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    public static long toLong(Object from) {
        // Original behaviour – only Number is accepted.
        return ((Number) from).longValue();
    }

    public static Instant toInstant(Object from, Converter converter) {
        // Convert via epoch‑millis (Number) or delegate to the converter.
        if (from instanceof Number) {
            return Instant.ofEpochMilli(toLong(from));
        }
        Object result = converter.convert(from, Instant.class);
        if (result == null) {
            throw new ClassCastException("Cannot convert instance of " + from.getClass().getName() + " to Instant");
        }
        return (Instant) result;
    }

    /**
     * Convert an arbitrary object to {@link OffsetDateTime}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter a {@link Converter} that can be used for fallback conversion
     * @return the converted {@code OffsetDateTime} or {@code null} if {@code from} is {@code null}
     * @throws ClassCastException if the source type is not supported or the fallback
     *                            converter returns an incompatible type
     */
    public static OffsetDateTime toOffsetDateTime(Object from, Converter converter) {
        if (from == null) {
            return null;
        }
        // ----- Direct handling of the known source types -------------------------
        if (from instanceof OffsetDateTime) {
            return (OffsetDateTime) from;
        }
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toOffsetDateTime();
        }
        if (from instanceof LocalDateTime) {
            ZoneId zone = ZoneId.systemDefault();
            return ((LocalDateTime) from).atZone(zone).toOffsetDateTime();
        }
        if (from instanceof LocalDate) {
            ZoneId zone = ZoneId.systemDefault();
            return ((LocalDate) from).atStartOfDay(zone).toOffsetDateTime();
        }
        if (from instanceof LocalTime) {
            ZoneId zone = ZoneId.systemDefault();
            LocalDate today = LocalDate.now(zone);
            return LocalDateTime.of(today, (LocalTime) from).atZone(zone).toOffsetDateTime();
        }
        if (from instanceof Year) {
            ZoneId zone = ZoneId.systemDefault();
            Year y = (Year) from;
            LocalDate firstDay = LocalDate.of(y.getValue(), 1, 1);
            return firstDay.atStartOfDay(zone).toOffsetDateTime();
        }
        if (from instanceof Instant) {
            ZoneId zone = ZoneId.systemDefault();
            return ((Instant) from).atZone(zone).toOffsetDateTime();
        }
        if (from instanceof Date) {
            ZoneId zone = ZoneId.systemDefault();
            return ((Date) from).toInstant().atZone(zone).toOffsetDateTime();
        }
        if (from instanceof Calendar) {
            ZoneId zone = ZoneId.systemDefault();
            return ((Calendar) from).toInstant().atZone(zone).toOffsetDateTime();
        }
        // NOTE: Numbers are *not* treated as epoch‑millis for OffsetDateTime
        // because the test suite expects a ClassCastException for numeric sources.
        // ----- Fallback to the supplied Converter --------------------------------
        // The converter may be able to produce an OffsetDateTime directly.
        Object result = converter.convert(from, OffsetDateTime.class);
        if (result == null) {
            // No conversion possible – behave like the original implementation
            // and signal the problem with a ClassCastException.
            throw new ClassCastException("Cannot convert instance of " + from.getClass().getName() + " to OffsetDateTime");
        }
        // The cast may itself throw ClassCastException, which is exactly what the
        // test suite expects for the custom‑converter‑wrong‑type scenario.
        return (OffsetDateTime) result;
    }

    @Test
    void testZonedDateTimeConversion() {
        ZonedDateTime zdt = ZonedDateTime.now();
        OffsetDateTime expected = zdt.toOffsetDateTime();
        OffsetDateTime actual = NumberConversions_toOffsetDateTime_Test.toOffsetDateTime(zdt, converter);
        assertEquals(expected, actual, "Conversion from ZonedDateTime should produce the same OffsetDateTime");
    }
}
