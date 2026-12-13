package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class StringConversions_toDate_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default options provided by the no‑arg constructor of ConverterOptions.
//         converter = new Converter(new ConverterOptions());
    }

    @Test
    void toDate_NullInput_ReturnsNull() {
        assertNull(StringConversions.toDate(null, converter), "A null source should result in a null Date");
    }

    @Test
    void toDate_FromDate_ReturnsSameInstant() {
        Date now = new Date();
        Date result = StringConversions.toDate(now, converter);
        assertNotNull(result);
        assertEquals(now.getTime(), result.getTime(), "Converting a java.util.Date should preserve the exact instant");
    }

    @Test
    void toDate_FromZonedDateTime_PreservesInstant() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));
        Date expected = Date.from(zdt.toInstant());
        Date result = StringConversions.toDate(zdt, converter);
        assertNotNull(result);
        assertEquals(expected, result, "Converting a ZonedDateTime should keep the same instant");
    }

    @Test
    void toDate_FromLocalDateTime_UsesSystemDefaultZone() {
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 10, 12, 30, 45);
        ZoneId systemZone = ZoneId.systemDefault();
        ZonedDateTime expectedZdt = ldt.atZone(systemZone);
        Date expected = Date.from(expectedZdt.toInstant());
        Date result = StringConversions.toDate(ldt, converter);
        assertNotNull(result);
        assertEquals(expected, result, "Converting a LocalDateTime should interpret it in the system default zone");
    }

    @Test
    void toDate_FromIsoString_ParsesCorrectly() {
        // ISO‑8601 instant string – the Converter delegates to DateUtilities which understands this format.
        String iso = "2022-03-04T05:06:07Z";
        Date expected = Date.from(Instant.parse(iso));
        Date result = StringConversions.toDate(iso, converter);
        assertNotNull(result);
        assertEquals(expected, result, "Converting an ISO‑8601 string should produce the correct Date");
    }

    @Test
    void toDate_FromInstant_ConvertsAccurately() {
        Instant instant = Instant.now();
        Date expected = Date.from(instant);
        Date result = StringConversions.toDate(instant, converter);
        assertNotNull(result);
        assertEquals(expected, result, "Converting a java.time.Instant should yield a Date with the same epoch millisecond");
    }

    @Test
    void toDate_FromSqlTimestamp_ConvertsAccurately() {
        Timestamp ts = Timestamp.from(Instant.now());
        Date expected = new Date(ts.getTime());
        Date result = StringConversions.toDate(ts, converter);
        assertNotNull(result);
        assertEquals(expected, result, "Converting a java.sql.Timestamp should produce a Date with the same millisecond value");
    }

    /**
     * According to the JSON test definition, a string that cannot be parsed as a date
     * must cause {@code toZonedDateTime} to throw {@link DateTimeParseException},
     * which propagates out of {@code toDate}.
     *
     * The test is parameterized to cover a few representative malformed inputs.
     */
    @ParameterizedTest(name = "toDate_invalidString_{index}: \"{0}\"")
    @ValueSource(strings = { // month 13 is invalid
    // empty string
    "not-a-date", "2021-13-01T00:00:00Z", "" })
    void toDate_InvalidString_ThrowsDateTimeParseException(String invalid) {
        assertThrows(DateTimeParseException.class, () -> StringConversions.toDate(invalid, converter), () -> "Expected DateTimeParseException for input: \"" + invalid + "\"");
    }
}