package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.Date;
import java.sql.Timestamp;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toLocalDateTime_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Provides arguments for the exception‑related test cases.
     */
    private static Stream<Arguments> exceptionProvider() {
        // default options – reuse the same converter instance
        Converter defaultConv = converter;
        return Stream.of(// 1. source object is null
        Arguments.of(null, defaultConv, NullPointerException.class, "Source object is null – should throw NPE"), // 2. converter argument is null
        Arguments.of(ZonedDateTime.now(), null, NullPointerException.class, "Converter argument is null – should throw NPE"), // 3. unsupported source type (Boolean)
        Arguments.of(Boolean.TRUE, defaultConv, IllegalArgumentException.class, "Unsupported source type (Boolean) – should throw IAE"), // 4. unparsable string
        Arguments.of("not-a-date", defaultConv, DateTimeParseException.class, "String that cannot be parsed – should throw DateTimeParseException"), // 5. epoch‑millis value far beyond supported range
        Arguments.of(Long.MAX_VALUE, defaultConv, DateTimeException.class, "Overflowing epoch‑millis – should throw DateTimeException"), // 6. BigDecimal representing a negative epoch second outside the valid range
        Arguments.of(new BigDecimal("-9223372036854775808"), defaultConv, DateTimeException.class, "Negative BigDecimal epoch second out of range – should throw DateTimeException"));
    }

    @Test
    void toLocalDateTime_fromLocalDateTime_returnsSameInstance() {
        // truncate nanos for deterministic comparison
        LocalDateTime now = LocalDateTime.now().withNano(0);
        LocalDateTime result = converter.convert(now, LocalDateTime.class);
        assertEquals(now, result, "Converting a LocalDateTime should return the same value");
    }

    @Test
    void toLocalDateTime_fromZonedDateTime_stripsZone() {
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 12, 14, 30, 45, 0, ZoneId.of("America/New_York"));
        LocalDateTime expected = zoned.toLocalDateTime();
        LocalDateTime result = converter.convert(zoned, LocalDateTime.class);
        assertEquals(expected, result, "ZonedDateTime should be converted to its LocalDateTime component");
    }

    @Test
    void toLocalDateTime_fromOffsetDateTime_stripsOffset() {
        OffsetDateTime offset = OffsetDateTime.of(2023, 5, 12, 14, 30, 45, 0, ZoneOffset.ofHours(-4));
        LocalDateTime expected = offset.toLocalDateTime();
        LocalDateTime result = converter.convert(offset, LocalDateTime.class);
        assertEquals(expected, result, "OffsetDateTime should be converted to its LocalDateTime component");
    }

    @Test
    void toLocalDateTime_fromDate_convertsUsingSystemDefaultZone() {
        // 2023-04-12T00:00:00Z
        long epochMilli = 1_680_000_000_000L;
        Date date = new Date(epochMilli);
        LocalDateTime expected = Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime result = converter.convert(date, LocalDateTime.class);
        assertEquals(expected, result, "Date should be converted to LocalDateTime using the system default zone");
    }

    @Test
    void toLocalDateTime_fromTimestamp_convertsUsingSystemDefaultZone() {
        long epochMilli = 1_680_000_000_000L;
        Timestamp ts = new Timestamp(epochMilli);
        LocalDateTime expected = ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime result = converter.convert(ts, LocalDateTime.class);
        assertEquals(expected, result, "Timestamp should be converted to LocalDateTime using the system default zone");
    }

    @Test
    void toLocalDateTime_fromString_parsesStandardISOFormat() {
        String iso = "2023-07-01T15:45:30";
        LocalDateTime expected = LocalDateTime.parse(iso);
        LocalDateTime result = converter.convert(iso, LocalDateTime.class);
        assertEquals(expected, result, "ISO‑8601 string should be parsed to LocalDateTime");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("exceptionProvider")
    void testToLocalDateTimeExceptions(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // When the converter argument itself is null we cannot call the instance method,
        // so we handle that case separately.
        if (conv == null) {
            assertThrows(expectedException, () -> {
                // This will throw NPE because we try to invoke a method on a null reference.
                conv.convert(from, LocalDateTime.class);
            }, description);
        } else {
            assertThrows(expectedException, () -> conv.convert(from, LocalDateTime.class), description);
        }
    }
}