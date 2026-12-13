package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.lang.reflect.Type;
import java.time.ZoneId;
import java.time.LocalTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.time.ZoneId;
import java.util.TimeZone;
import java.util.Date;
import java.util.Calendar;
import java.util.List;
import java.util.Collections;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toTimestamp_Test {

    /**
     * The mock Converter that will be passed to the static conversion methods.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Provides a stream of successful conversion scenarios.
     * Each argument consists of:
     * <ul>
     *   <li>the source object to convert</li>
     *   <li>the expected {@link Timestamp} result</li>
     *   <li>a description for the test case</li>
     * </ul>
     */
    private static Stream<Arguments> successfulConversions() {
        // 2023‑01‑15T12:34:56.123Z
        long epochMillis = 1673781296123L;
        Instant instant = Instant.parse("2023-01-15T12:34:56.123Z");
        Timestamp tsFromInstant = Timestamp.from(instant);
        Date date = new Date(epochMillis);
        Timestamp tsFromDate = new Timestamp(epochMillis);
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(epochMillis);
        Timestamp tsFromUtcCal = new Timestamp(epochMillis);
        Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        nyCal.setTimeInMillis(epochMillis);
        Timestamp tsFromNyCal = new Timestamp(epochMillis);
        Timestamp tsFromLong = new Timestamp(epochMillis);
        BigDecimal bdSeconds = new BigDecimal("1673781296.123");
        Timestamp tsFromBigDecimal = Timestamp.from(Instant.ofEpochSecond(1673781296L, 123_000_000L));
        BigDecimal bdHighPrec = new BigDecimal("1673781296.1234567891");
        Timestamp tsFromBigDecimalHigh = Timestamp.from(Instant.ofEpochSecond(1673781296L, 123_456_789L));
        BigInteger biSeconds = new BigInteger("1673781296");
        Timestamp tsFromBigInteger = Timestamp.from(Instant.ofEpochSecond(1673781296L));
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 15, 12, 34, 56, 123_000_000);
        Timestamp tsFromLocalDateTime = Timestamp.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
        LocalDate ld = LocalDate.of(2023, 1, 15);
        Timestamp tsFromLocalDate = Timestamp.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
        LocalTime lt = LocalTime.of(12, 34, 56, 123_000_000);
        LocalDate today = LocalDate.now();
        Timestamp tsFromLocalTime = Timestamp.from(lt.atDate(today).atZone(ZoneId.systemDefault()).toInstant());
        OffsetDateTime odtPlus2 = OffsetDateTime.parse("2023-01-15T12:34:56.123+02:00");
        Timestamp tsFromOffsetDateTimePlus2 = Timestamp.from(odtPlus2.toInstant());
        OffsetDateTime odtPlus530 = OffsetDateTime.parse("2023-01-15T12:34:56.123+05:30");
        Timestamp tsFromOffsetDateTimePlus530 = Timestamp.from(odtPlus530.toInstant());
        ZonedDateTime zdtNY = ZonedDateTime.parse("2023-01-15T12:34:56.123-05:00[America/New_York]");
        Timestamp tsFromZonedDateTimeNY = Timestamp.from(zdtNY.toInstant());
        ZonedDateTime zdtParis = ZonedDateTime.parse("2023-06-01T00:00:00+02:00[Europe/Paris]");
        Timestamp tsFromZonedDateTimeParis = Timestamp.from(zdtParis.toInstant());
        String isoInstant = "2023-01-15T12:34:56.123Z";
        Timestamp tsFromStringInstant = Timestamp.from(Instant.parse(isoInstant));
        String isoLocal = "2023-01-15T12:34:56.123";
        LocalDateTime ldtFromString = LocalDateTime.parse(isoLocal);
        Timestamp tsFromStringLocal = Timestamp.from(ldtFromString.atZone(ZoneId.systemDefault()).toInstant());
        Timestamp identityTs = Timestamp.valueOf("2023-01-15 12:34:56.123");
        java.sql.Date sqlDate = new java.sql.Date(epochMillis);
        Timestamp tsFromSqlDate = new Timestamp(sqlDate.getTime());
        Timestamp tsEpochZero = Timestamp.from(Instant.ofEpochMilli(0L));
        Timestamp tsNegative = Timestamp.from(Instant.ofEpochMilli(-86_400_000L));
        LocalDateTime midnightLdt = LocalDateTime.of(2023, 1, 15, 0, 0, 0, 0);
        Timestamp tsMidnightLdt = Timestamp.from(midnightLdt.atZone(ZoneId.systemDefault()).toInstant());
        return Stream.of(Arguments.of(instant, tsFromInstant, "Instant → Timestamp"), Arguments.of(date, tsFromDate, "Date → Timestamp"), Arguments.of(utcCal, tsFromUtcCal, "UTC Calendar → Timestamp"), Arguments.of(nyCal, tsFromNyCal, "NY Calendar → Timestamp"), Arguments.of(epochMillis, tsFromLong, "Long epoch millis → Timestamp"), Arguments.of(bdSeconds, tsFromBigDecimal, "BigDecimal seconds → Timestamp"), Arguments.of(bdHighPrec, tsFromBigDecimalHigh, "BigDecimal high‑precision → Timestamp"), Arguments.of(biSeconds, tsFromBigInteger, "BigInteger seconds → Timestamp"), Arguments.of(ldt, tsFromLocalDateTime, "LocalDateTime → Timestamp"), Arguments.of(ld, tsFromLocalDate, "LocalDate → Timestamp"), Arguments.of(lt, tsFromLocalTime, "LocalTime → Timestamp (today)"), Arguments.of(odtPlus2, tsFromOffsetDateTimePlus2, "OffsetDateTime +02:00 → Timestamp"), Arguments.of(odtPlus530, tsFromOffsetDateTimePlus530, "OffsetDateTime +05:30 → Timestamp"), Arguments.of(zdtNY, tsFromZonedDateTimeNY, "ZonedDateTime America/New_York → Timestamp"), Arguments.of(zdtParis, tsFromZonedDateTimeParis, "ZonedDateTime Europe/Paris → Timestamp"), Arguments.of(isoInstant, tsFromStringInstant, "String ISO‑8601 instant → Timestamp"), Arguments.of(isoLocal, tsFromStringLocal, "String without zone → Timestamp"), Arguments.of(identityTs, identityTs, "Timestamp identity"), Arguments.of(sqlDate, tsFromSqlDate, "java.sql.Date → Timestamp"), Arguments.of(0L, tsEpochZero, "Epoch zero → Timestamp"), Arguments.of(-86_400_000L, tsNegative, "Negative epoch → Timestamp"), Arguments.of(midnightLdt, tsMidnightLdt, "LocalDateTime midnight → Timestamp"));
    }

    @Test
    @DisplayName("toTimestamp should return an equal Timestamp when given a Timestamp")
    void toTimestamp_givenTimestamp_returnsSameTimestamp() {
        // GIVEN
        Timestamp source = Timestamp.valueOf("2023-01-01 12:34:56.123456789");
        // WHEN
        Timestamp result = BigDecimalConversions.toTimestamp(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Timestamp must not be null");
        assertEquals(source, result, "The returned Timestamp should be equal to the source Timestamp");
    }

    @Test
    @DisplayName("toTimestamp should correctly convert a java.util.Date to a Timestamp")
    void toTimestamp_givenDate_convertsToTimestamp() {
        // GIVEN
        // 2022-01-07 00:00:00 UTC
        long epochMillis = 1_640_995_200_000L;
        Date sourceDate = new Date(epochMillis);
        Timestamp expected = new Timestamp(epochMillis);
        // WHEN
        Timestamp result = BigDecimalConversions.toTimestamp(sourceDate, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Timestamp must not be null");
        assertEquals(expected, result, "Timestamp produced from Date should represent the same instant (millis precision)");
    }

    @Test
    @DisplayName("toTimestamp should return null when the source object is null")
    void toTimestamp_givenNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Timestamp result = BigDecimalConversions.toTimestamp(source, mockConverter);
        // THEN
        assertNull(result, "Converting a null source should yield a null Timestamp");
    }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("successfulConversions")
//     @DisplayName("Successful conversions to Timestamp")
//     void toTimestamp_successful(Object source, Timestamp expected, String description) {
//         // GIVEN
//         DefaultConverter converter = new DefaultConverter();
//         // WHEN
//         Timestamp result = BigDecimalConversions.toTimestamp(source, converter);
//         // THEN
//         assertNotNull(result, "Result must not be null for source: " + description);
//         assertEquals(expected, result, "Incorrect conversion for: " + description);
//     }

//     @Test
//     @DisplayName("Unsupported source type should raise an exception")
//     void toTimestamp_unsupportedSource_throws() {
//         // GIVEN
//         Object unsupported = new Object();
//         DefaultConverter converter = new DefaultConverter();
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> BigDecimalConversions.toTimestamp(unsupported, converter), "Conversion of an unsupported type must throw a RuntimeException");
//     }

//     @Test
//     @DisplayName("Null source should return null")
//     void toTimestamp_nullSource_returnsNull() {
//         // GIVEN
//         DefaultConverter converter = new DefaultConverter();
//         // WHEN
//         Timestamp result = BigDecimalConversions.toTimestamp(null, converter);
//         // THEN
//         assertNull(result, "Null source must yield null");
//     }

    @Test
    @DisplayName("Null converter should raise NullPointerException")
    void toTimestamp_nullConverter_throws() {
        // GIVEN
        Instant instant = Instant.now();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toTimestamp(instant, null), "Passing a null Converter must result in NullPointerException");
    }

//     @Test
//     @DisplayName("Float (unsupported numeric) should raise an exception")
//     void toTimestamp_unsupportedNumeric_throws() {
//         // GIVEN
//         Float f = 12.34f;
//         DefaultConverter converter = new DefaultConverter();
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> BigDecimalConversions.toTimestamp(f, converter), "Float is not a supported source type");
//     }

//     @Test
//     @DisplayName("Malformed ISO‑8601 string should raise a parsing exception")
//     void toTimestamp_malformedString_throws() {
//         // GIVEN
//         String bad = "2023-13-40T25:61:61Z";
//         DefaultConverter converter = new DefaultConverter();
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> BigDecimalConversions.toTimestamp(bad, converter), "Malformed date‑time strings must cause an exception");
//     }

//     @Test
//     @DisplayName("Out‑of‑range Instant should cause Timestamp creation failure")
//     void toTimestamp_outOfRangeInstant_throws() {
//         // GIVEN
//         Instant huge = Instant.ofEpochSecond(Long.MAX_VALUE, 0);
//         DefaultConverter converter = new DefaultConverter();
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> BigDecimalConversions.toTimestamp(huge, converter), "Instant beyond Timestamp range must throw");
//     }

//     @Test
//     @DisplayName("Excessively large BigInteger should raise a conversion exception")
//     void toTimestamp_excessivelyLargeBigInteger_throws() {
//         // GIVEN
//         BigInteger huge = new BigInteger("999999999999999999999999999");
//         DefaultConverter converter = new DefaultConverter();
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> BigDecimalConversions.toTimestamp(huge, converter), "Overflowing BigInteger should cause conversion failure");
//     }

//     @Test
//     @DisplayName("Unsupported collection type should raise an exception")
//     void toTimestamp_unsupportedCollection_throws() {
//         // GIVEN
//         List<Instant> list = Collections.singletonList(Instant.now());
//         DefaultConverter converter = new DefaultConverter();
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> BigDecimalConversions.toTimestamp(list, converter), "Collections are not supported as source types");
//     }

//     @Override
//     public <T> T convert(Object source, Class<T> targetClass) {
//         if (source == null) {
//             return null;
//         }
//         if (Timestamp.class.equals(targetClass)) {
//             @SuppressWarnings("unchecked")
//             T result = (T) BigDecimalConversions.toTimestamp(source, this);
//             return result;
//         }
//         if (targetClass.isInstance(source)) {
//             return targetClass.cast(source);
//         }
//         throw new RuntimeException("Unsupported conversion from " + source.getClass().getName() + " to " + targetClass.getName());
//     }

//     @Override
//     public <T> T convert(Object source, Type targetType) {
//         if (targetType instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<T> clazz = (Class<T>) targetType;
//             return convert(source, clazz);
//         }
//         throw new RuntimeException("Unsupported target type: " + targetType);
//     }

//     @Override
//     public boolean canConvert(Object source, Class<?> targetClass) {
//         if (source == null) {
//             return true;
//         }
//         if (Timestamp.class.equals(targetClass)) {
//             return true;
//         }
//         return targetClass.isInstance(source);
//     }
}