package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import com.cedarsoftware.util.CompactMap;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toDate_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions provides the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    // ---------- toDate from Long ----------
    static Stream<Arguments> longInputs() {
        return Stream.of(Arguments.of(0L, 0L, "Zero epoch milliseconds should be converted to the epoch Date."), Arguments.of(1_622_548_800_123L, 1_622_548_800_123L, "A positive long value representing a specific moment should be converted to the correct Date."), Arguments.of(-86_400_000L, -86_400_000L, "Negative epoch milliseconds (date before 1970) should be handled correctly."));
    }

    // ---------- toDate from String ----------
    static Stream<Arguments> stringInputs() {
        return Stream.of(Arguments.of("1622548800123", 1_622_548_800_123L, "String containing a numeric epoch millisecond value should be parsed and converted to the corresponding Date."), Arguments.of("not-a-number", IllegalArgumentException.class, "A non‑numeric string cannot be parsed to a long and must cause an IllegalArgumentException."));
    }

    // ---------- toDate from ZonedDateTime ----------
    static Stream<Arguments> zonedDateTimeInputs() {
        return Stream.of(Arguments.of(ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 123_000_000, ZoneOffset.UTC), 1_622_548_800_123L, "ZonedDateTime in UTC should be converted to the correct Date."), Arguments.of(ZonedDateTime.of(2021, 6, 1, 8, 0, 0, 0, ZoneId.of("America/New_York")), 1_622_548_800_000L, "ZonedDateTime with a non‑UTC zone should be converted to the equivalent UTC instant."));
    }

    // ---------- toDate from BigDecimal ----------
    static Stream<Arguments> bigDecimalInputs() {
        return Stream.of(Arguments.of(new BigDecimal("1622548800123"), 1_622_548_800_123L, "BigDecimal containing a whole number of milliseconds should be converted correctly."), Arguments.of(new BigDecimal("1622548800.123"), IllegalArgumentException.class, "BigDecimal with a fractional part cannot be interpreted as whole milliseconds and must cause an IllegalArgumentException."));
    }

    @Test
    void toDate_fromDate_returnsSameInstant() {
        // arbitrary epoch millis
        Date source = new Date(1_600_000_000_000L);
        Date result = ZonedDateTimeConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(), "Date conversion should preserve the original epoch milliseconds");
    }

    @Test
    void toDate_fromLong_returnsCorrespondingDate() {
        Long epochMillis = 1_600_123_456_789L;
        Date result = ZonedDateTimeConversions.toDate(epochMillis, converter);
        assertNotNull(result);
        assertEquals(epochMillis.longValue(), result.getTime(), "Long epoch milliseconds should be converted to a Date with the same time");
    }

    @Test
    void toDate_fromZonedDateTime_returnsCorrespondingDate() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 12, 30, 45, 123_000_000, ZoneId.of("UTC"));
        Date expected = Date.from(zdt.toInstant());
        Date result = ZonedDateTimeConversions.toDate(zdt, converter);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "ZonedDateTime should be converted to a Date representing the same instant");
    }

    @Test
    void toDate_fromMapWithDateKey_returnsCorrespondingDate() {
        Date innerDate = new Date(1_610_000_000_000L);
        Map<String, Object> map = new CompactMap<>();
        // key defined in MapConversions
        map.put(MapConversions.DATE, innerDate);
        Date result = ZonedDateTimeConversions.toDate(map, converter);
        assertNotNull(result);
        assertEquals(innerDate.getTime(), result.getTime(), "Map containing a DATE key should be converted to the Date stored under that key");
    }

    @Test
    void toDate_fromNull_returnsEpochZeroDate() {
        // According to Converter contract, null source yields 0 for numeric primitives.
        Date result = ZonedDateTimeConversions.toDate(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Null source should be treated as epoch 0 (new Date(0))");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("longInputs")
    void toDate_fromLong_parametrized(Long input, long expectedMillis, String description) {
        Date result = ZonedDateTimeConversions.toDate(input, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("stringInputs")
    void toDate_fromString_parametrized(String input, Object expected, String description) {
        if (expected instanceof Class && ((Class<?>) expected).equals(IllegalArgumentException.class)) {
            assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(input, converter), description);
        } else {
            Date result = ZonedDateTimeConversions.toDate(input, converter);
            assertNotNull(result);
            assertEquals(((Long) expected).longValue(), result.getTime(), description);
        }
    }

    // ---------- toDate from Calendar ----------
    @Test
    void toDate_fromCalendar_returnsCorrespondingDate() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(1_622_548_800_123L);
        Date result = ZonedDateTimeConversions.toDate(calendar, converter);
        assertNotNull(result);
        assertEquals(1_622_548_800_123L, result.getTime(), "A Calendar set to a specific instant should be converted to a Date with the same epoch milliseconds.");
    }

    // ---------- toDate from Instant ----------
    @Test
    void toDate_fromInstant_returnsCorrespondingDate() {
        Instant instant = Instant.ofEpochMilli(1_622_548_800_123L);
        Date result = ZonedDateTimeConversions.toDate(instant, converter);
        assertNotNull(result);
        assertEquals(1_622_548_800_123L, result.getTime(), "An Instant should be converted to a Date with the same epoch milliseconds.");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("zonedDateTimeInputs")
    void toDate_fromZonedDateTime_parametrized(ZonedDateTime input, long expectedMillis, String description) {
        Date result = ZonedDateTimeConversions.toDate(input, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), description);
    }

    // ---------- toDate from OffsetDateTime ----------
    @Test
    void toDate_fromOffsetDateTime_returnsCorrespondingDate() {
        OffsetDateTime odt = OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2));
        Date result = ZonedDateTimeConversions.toDate(odt, converter);
        assertNotNull(result);
        assertEquals(1_622_546_400_000L, result.getTime(), "OffsetDateTime should be converted to the corresponding UTC instant.");
    }

    // ---------- toDate from java.sql.Date ----------
    @Test
    void toDate_fromSqlDate_returnsCorrespondingDate() {
        java.sql.Date sqlDate = new java.sql.Date(1_622_548_800_123L);
        Date result = ZonedDateTimeConversions.toDate(sqlDate, converter);
        assertNotNull(result);
        assertEquals(1_622_548_800_123L, result.getTime(), "java.sql.Date (which extends java.util.Date) should be converted preserving the instant.");
    }

    // ---------- toDate from java.sql.Timestamp ----------
    @Test
    void toDate_fromTimestamp_returnsCorrespondingDate() {
        Timestamp ts = new Timestamp(1_622_548_800_123L);
        Date result = ZonedDateTimeConversions.toDate(ts, converter);
        assertNotNull(result);
        assertEquals(1_622_548_800_123L, result.getTime(), "java.sql.Timestamp should be converted to a Date with the same epoch milliseconds.");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("bigDecimalInputs")
    void toDate_fromBigDecimal_parametrized(BigDecimal input, Object expected, String description) {
        if (expected instanceof Class && ((Class<?>) expected).equals(IllegalArgumentException.class)) {
            assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(input, converter), description);
        } else {
            Date result = ZonedDateTimeConversions.toDate(input, converter);
            assertNotNull(result);
            assertEquals(((Long) expected).longValue(), result.getTime(), description);
        }
    }

    // ---------- toDate from null (explicit) ----------
    @Test
    void toDate_fromNull_returnsNull() {
        Date result = ZonedDateTimeConversions.toDate(null, converter);
        // According to the JSON spec this should be null; if implementation differs, the test will highlight it.
        assertNull(result, "When the source object is null the method should return null.");
    }

    // ---------- toDate from invalid type ----------
    @Test
    void toDate_fromInvalidType_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(Boolean.TRUE, converter), "A type that cannot be interpreted as a date (e.g., Boolean) should cause an IllegalArgumentException.");
    }

    // ---------- toDate from BigInteger out of range ----------
    @Test
    void toDate_fromBigIntegerOutOfRange_throwsIllegalArgumentException() {
        // Long.MAX_VALUE + 1
        BigInteger tooBig = new BigInteger("9223372036854775808");
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(tooBig, converter), "BigInteger value exceeding Long.MAX_VALUE cannot be represented as epoch milliseconds and must cause an IllegalArgumentException.");
    }
}