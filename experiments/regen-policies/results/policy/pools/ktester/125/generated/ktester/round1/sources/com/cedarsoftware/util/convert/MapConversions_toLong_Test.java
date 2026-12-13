package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.Mock;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLong_Test {

    private static Converter converter;

    @Mock
    Converter // Mockito mock for custom converter tests
    customConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; use the default constructor.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> numericStringProvider() {
        return Stream.of(Arguments.of("0", 0L), Arguments.of("42", 42L), Arguments.of("-17", -17L));
    }

    private static Stream<Arguments> mapEpochMillisProvider() {
        return Stream.of(Arguments.of(Map.of("epochMillis", 123456789L), 123456789L), Arguments.of(Map.of("epochMillis", "987654321"), 987654321L));
    }

    @Test
    void toLong_fromMapWithDefaultKey_shouldReturnLong() {
        Map<String, Object> map = new HashMap<>();
        // the default key used by MapConversions is "_v"
        map.put(MapConversions.V, "123");
        Long result = MapConversions.toLong(map, converter);
        assertEquals(Long.valueOf(123L), result);
    }

    @Test
    void toLong_fromMapWithValueKey_shouldReturnLong() {
        Map<String, Object> map = new HashMap<>();
        // some conversions also honour the "value" key
        map.put("value", "456");
        Long result = MapConversions.toLong(map, converter);
        assertEquals(Long.valueOf(456L), result);
    }

    @Test
    void toLong_fromLongInstance_shouldReturnSameLong() {
        Long source = 789L;
        Long result = MapConversions.toLong(source, converter);
        assertSame(source, result);
    }

    @Test
    void toLong_fromInteger_shouldConvertToLong() {
        Integer source = 321;
        Long result = MapConversions.toLong(source, converter);
        assertEquals(Long.valueOf(321L), result);
    }

    @Test
    void toLong_fromStringNumber_shouldConvertToLong() {
        String source = "654";
        Long result = MapConversions.toLong(source, converter);
        assertEquals(Long.valueOf(654L), result);
    }

    @Test
    void toLong_fromNull_shouldReturnNull() {
        assertNull(MapConversions.toLong(null, converter));
    }

    @Test
    void toLong_fromLongInstance_shouldReturnSameInstance() {
        Long src = 123L;
        Long result = MapConversions.toLong(src, converter);
        assertSame(src, result);
    }

    @Test
    void toLong_fromInteger_shouldConvert() {
        Integer src = 456;
        Long result = MapConversions.toLong(src, converter);
        assertEquals(456L, result);
    }

    @Test
    void toLong_fromStringNumber_shouldParse() {
        String src = "789";
        Long result = MapConversions.toLong(src, converter);
        assertEquals(789L, result);
    }

    @Test
    void toLong_fromBigDecimalWholeNumber_shouldConvert() {
        BigDecimal src = new BigDecimal("321.00");
        Long result = MapConversions.toLong(src, converter);
        assertEquals(321L, result);
    }

    @Test
    void toLong_fromDoubleWholeNumber_shouldTruncate() {
        Double src = 123.0;
        Long result = MapConversions.toLong(src, converter);
        assertEquals(123L, result);
    }

    @Test
    void toLong_fromFloatWholeNumber_shouldTruncate() {
        // fractional part will be dropped
        Float src = 456.78f;
        Long result = MapConversions.toLong(src, converter);
        assertEquals(456L, result);
    }

    @Test
    void toLong_fromAtomicLong_shouldUnwrap() {
        AtomicLong src = new AtomicLong(777L);
        Long result = MapConversions.toLong(src, converter);
        assertEquals(777L, result);
    }

    @Test
    void toLong_fromAtomicInteger_shouldConvert() {
        AtomicInteger src = new AtomicInteger(888);
        Long result = MapConversions.toLong(src, converter);
        assertEquals(888L, result);
    }

    @Test
    void toLong_fromDate_shouldReturnEpochMillis() {
        Date src = new Date(1609459200000L);
        Long result = MapConversions.toLong(src, converter);
        assertEquals(1609459200000L, result);
    }

    @Test
    void toLong_fromTimestamp_shouldReturnEpochMillis() {
        Timestamp src = new Timestamp(1609459200000L);
        Long result = MapConversions.toLong(src, converter);
        assertEquals(1609459200000L, result);
    }

    @Test
    void toLong_fromInstant_shouldReturnEpochMillis() {
        Instant src = Instant.ofEpochMilli(1609459200000L);
        Long result = MapConversions.toLong(src, converter);
        assertEquals(1609459200000L, result);
    }

    @Test
    void toLong_fromLocalDateTime_assumedUTC_shouldReturnEpochMillis() {
        LocalDateTime src = LocalDateTime.of(2021, 1, 1, 0, 0);
        Long result = MapConversions.toLong(src, converter);
        assertEquals(1609459200000L, result);
    }

    @Test
    void toLong_fromZonedDateTime_UTC_shouldReturnEpochMillis() {
        ZonedDateTime src = ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        Long result = MapConversions.toLong(src, converter);
        assertEquals(1609459200000L, result);
    }

    @Test
    void toLong_fromLongMaxValue_shouldReturnSame() {
        Long src = Long.MAX_VALUE;
        Long result = MapConversions.toLong(src, converter);
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test
    void toLong_fromLongMinValue_shouldReturnSame() {
        Long src = Long.MIN_VALUE;
        Long result = MapConversions.toLong(src, converter);
        assertEquals(Long.MIN_VALUE, result);
    }

    @Test
    void toLong_fromMapWithValueKey_shouldExtractLong() {
        Map<String, Object> map = Map.of("value", 321L);
        Long result = MapConversions.toLong(map, converter);
        assertEquals(321L, result);
    }

    @Test
    void toLong_fromMapWithDefaultVKey_stringNumber_shouldParse() {
        Map<String, Object> map = Map.of(MapConversions.V, "654");
        Long result = MapConversions.toLong(map, converter);
        assertEquals(654L, result);
    }

    @Test
    void toLong_fromMapWithEpochMillisLong_shouldReturnIt() {
        Map<String, Object> map = Map.of("epochMillis", 1609459200000L);
        Long result = MapConversions.toLong(map, converter);
        assertEquals(1609459200000L, result);
    }

    @Test
    void toLong_fromMapWithEpochMillisString_shouldParse() {
        Map<String, Object> map = Map.of("epochMillis", "1609459200000");
        Long result = MapConversions.toLong(map, converter);
        assertEquals(1609459200000L, result);
    }

    @Test
    void toLong_fromMapWithEpochMillisInvalidString_shouldThrow() {
        Map<String, Object> map = Map.of("epochMillis", "notANumber");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_fromMapWithDateString_shouldConvertToInstantEpoch() {
        Map<String, Object> map = Map.of("date", "2023-01-01T00:00:00Z");
        Long result = MapConversions.toLong(map, converter);
        assertEquals(1672531200000L, result);
    }

    @Test
    void toLong_fromMapWithEmptyMap_shouldThrow() {
        Map<String, Object> map = Map.of();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_fromMapWithUnrecognisedKey_shouldThrow() {
        Map<String, Object> map = Map.of("unknownKey", 123);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_fromMapWithNullValue_shouldThrow() {
        Map<String, Object> map = Map.of("value", null);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_fromMapWithYearMonthDay_shouldInterpretAsMidnightUTC() {
        Map<String, Object> map = Map.of("year", 2022, "month", 12, "day", 31);
        Long result = MapConversions.toLong(map, converter);
        assertEquals(1672444800000L, result);
    }

    @Test
    void toLong_fromMapWithFullDateTimeComponents_shouldCombineCorrectly() {
        Map<String, Object> map = Map.of("year", 2022, "month", 12, "day", 31, "hour", 23, "minute", 59, "second", 59, "nanos", 0);
        Long result = MapConversions.toLong(map, converter);
        assertEquals(1672531199000L, result);
    }

    @Test
    void toLong_fromMapMissingDayComponent_shouldThrow() {
        Map<String, Object> map = Map.of("year", 2022, "month", 12);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_fromMapNonNumericYearComponent_shouldThrow() {
        Map<String, Object> map = Map.of("year", "2022", "month", 12, "day", 31);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_fromMapWithOffsetHour_shouldAdjustInstant() {
        Map<String, Object> map = Map.of("year", 2022, "month", 1, "day", 1, "hour", 0, "offsetHour", 2);
        Long result = MapConversions.toLong(map, converter);
        // 2022‑01‑01T00:00+02:00 == 2021‑12‑31T22:00Z
        assertEquals(1640988000000L, result);
    }

    @Test
    void toLong_fromMapWithDateTimeAndZone_shouldCombineToZonedDateTime() {
        Map<String, Object> map = Map.of("date", "2023-01-01", "time", "12:34:56", "zone", "Europe/Paris");
        Long result = MapConversions.toLong(map, converter);
        // 2023‑01‑01T12:34:56+01:00 (Paris in winter)
        assertEquals(1672570496000L, result);
    }

    @Test
    void toLong_fromStringOverflow_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong("9223372036854775808", converter));
    }

    @Test
    void toLong_fromStringUnderflow_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong("-9223372036854775809", converter));
    }

    @Test
    void toLong_fromBigIntegerTooLarge_shouldThrow() {
        BigInteger src = new BigInteger("9223372036854775808");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(src, converter));
    }

    @Test
    void toLong_fromNonNumericString_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong("not-a-number", converter));
    }

    @Test
    void toLong_fromArbitraryObject_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(new Object(), converter));
    }

    @Test
    void toLong_fromNaNDouble_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(Double.NaN, converter));
    }

    @Test
    void toLong_fromInfiniteFloat_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(Float.POSITIVE_INFINITY, converter));
    }

    @Test
    void toLong_fromInvalidUUIDString_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong("not-a-uuid", converter));
    }

    @Test
    void toLong_fromInvalidURIString_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong("ht!tp://bad_uri", converter));
    }

    @Test
    void toLong_fromInvalidURLString_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong("ht!tp://bad_url", converter));
    }

    @Test
    void toLong_fromMapMissingUUIDBits_shouldThrow() {
        Map<String, Object> map = Map.of("mostSigBits", 123L);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_withCustomConverterAddingOne_shouldReturnAdjustedValue() {
        // Configure mock to add 1 to the parsed long value
        when(customConverter.convert(any(), eq(Long.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            return Long.parseLong(src.toString()) + 1L;
        });
        Long result = MapConversions.toLong("12345", customConverter);
        assertEquals(12346L, result);
        verify(customConverter).convert(eq("12345"), eq(Long.class));
    }

    @Test
    void toLong_customConverterReturningWrongType_shouldThrow() {
        // Mock returns a String (cast to Long to satisfy the compiler)
        when(customConverter.convert(any(), eq(Long.class))).thenReturn((Long) (Object) "notALong");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong("123", customConverter));
        verify(customConverter).convert(eq("123"), eq(Long.class));
    }

    @Test
    void toLong_nullConverterArgument_shouldThrowNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toLong(123, null));
    }

    @ParameterizedTest(name = "String \"{0}\" should be parsed to {1}")
    @MethodSource("numericStringProvider")
    void toLong_fromVariousStringNumbers(String source, Long expected) {
        assertEquals(expected, MapConversions.toLong(source, converter));
    }

    @ParameterizedTest(name = "Map {0} should yield {1}")
    @MethodSource("mapEpochMillisProvider")
    void toLong_fromMapEpochMillisVariants(Map<String, Object> map, Long expected) {
        assertEquals(expected, MapConversions.toLong(map, converter));
    }
}