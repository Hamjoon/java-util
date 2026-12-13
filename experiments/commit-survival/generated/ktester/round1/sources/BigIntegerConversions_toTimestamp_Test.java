package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toTimestamp_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
        // Using a default‑constructed options object provides the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Release reference for GC; not strictly required but keeps the pattern consistent.
        converter = null;
    }

    @Test
    void toTimestamp_fromInstant_returnsEquivalentTimestamp() {
        // GIVEN an Instant (truncated to milliseconds – Timestamp has millisecond precision)
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Timestamp expected = Timestamp.from(now);
        // WHEN converting
        Timestamp actual = BigIntegerConversions.toTimestamp(now, converter);
        // THEN the resulting Timestamp matches the expected value
        assertEquals(expected, actual, "Timestamp derived from Instant should match the expected value");
    }

    @Test
    void toTimestamp_fromDate_returnsEquivalentTimestamp() {
        // GIVEN a java.util.Date representing the same instant as above
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Date date = Date.from(now);
        Timestamp expected = new Timestamp(date.getTime());
        // WHEN converting
        Timestamp actual = BigIntegerConversions.toTimestamp(date, converter);
        // THEN the Timestamp matches the Date's epoch‑millis
        assertEquals(expected, actual, "Timestamp derived from java.util.Date should match the expected value");
    }

    @Test
    void toTimestamp_fromLongEpochMilli_returnsEquivalentTimestamp() {
        // GIVEN a Long holding epoch‑millis
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Long epochMilli = now.toEpochMilli();
        Timestamp expected = new Timestamp(epochMilli);
        // WHEN converting
        Timestamp actual = BigIntegerConversions.toTimestamp(epochMilli, converter);
        // THEN the Timestamp reflects the same epoch‑millis
        assertEquals(expected, actual, "Timestamp derived from epoch‑millis Long should match the expected value");
    }

    @Test
    void toTimestamp_fromNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Timestamp actual = BigIntegerConversions.toTimestamp(source, converter);
        // THEN
        assertNull(actual, "Converting null should yield null Timestamp");
    }

    @Test
    void toTimestamp_unsupportedType_throwsIllegalArgumentException() {
        // GIVEN a source type that the conversion logic does not understand (UUID)
        UUID uuid = UUID.randomUUID();
        // WHEN & THEN an IllegalArgumentException is thrown
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toTimestamp(uuid, converter), "Converting an unsupported type (UUID) should throw IllegalArgumentException");
    }

    @Test
    void toTimestamp_nullFrom_throwsIllegalArgumentException() {
        // GIVEN a null source object
        Object source = null;
        // WHEN & THEN an IllegalArgumentException is thrown (the method cannot infer an Instant)
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toTimestamp(source, converter), "Passing a null source should throw IllegalArgumentException");
    }

    @Test
    void toTimestamp_nullConverter_throwsNullPointerException() {
        // GIVEN a valid source but a null Converter instance
        Date date = new Date();
        // WHEN & THEN a NullPointerException is thrown when the method tries to delegate
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toTimestamp(date, null), "Providing a null Converter should result in NullPointerException");
    }

    @Test
    void toTimestamp_invalidString_throwsDateTimeParseException() {
        // GIVEN a String that cannot be parsed as a date‑time
        String badString = "not-a-timestamp";
        // WHEN & THEN a DateTimeParseException propagates from the underlying Instant conversion
        assertThrows(DateTimeParseException.class, () -> BigIntegerConversions.toTimestamp(badString, converter), "An unparsable String should cause DateTimeParseException");
    }

    @Test
    void toTimestamp_numericOverflow_throwsIllegalArgumentException() {
        // GIVEN a BigInteger larger than Long.MAX_VALUE (epoch‑millis overflow)
        // Long.MAX_VALUE + 1
        BigInteger overflow = new BigInteger("9223372036854775808");
        // WHEN & THEN an IllegalArgumentException is thrown because the value cannot be represented as epoch‑millis
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toTimestamp(overflow, converter), "Numeric overflow beyond Long.MAX_VALUE should throw IllegalArgumentException");
    }

    @Test
    void toTimestamp_localDateWithoutZone_throwsDateTimeException() {
        // GIVEN a LocalDate (no time‑zone or time‑of‑day information)
        LocalDate localDate = LocalDate.of(2023, 1, 1);
        // WHEN & THEN a DateTimeException is thrown due to ambiguity in conversion to Instant
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toTimestamp(localDate, converter), "Converting a LocalDate without zone information should throw DateTimeException");
    }
}