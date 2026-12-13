package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLong_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Dummy Converter used only for the null‑input provider (its value is never used).
     */
//     private static final Converter DUMMY_CONVERTER = Mockito.mock(Converter.class);

    /**
     * Simple stub that behaves like a normal {@link Converter}.
     */
//     private static class SimpleConverter extends Converter {

        SimpleConverter() {
//             super(new ConverterOptions());
        }
    }

    /**
     * Simple concrete {@link ConverterOptions} implementation required to instantiate {@link Converter}.
     */
//     private static class SimpleOptions extends ConverterOptions {
        // No additional behaviour required for the tests.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The library’s Converter requires a ConverterOptions instance.
//         converter = new Converter(new SimpleOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static boolean isException(Object o) {
        return o instanceof Class && Throwable.class.isAssignableFrom((Class<?>) o);
    }

    static Stream<Arguments> nullInputProvider() {
        // The Converter argument is ignored – we just need a placeholder (null works fine).
        return Stream.of(Arguments.of(null, null, null));
    }

    static Stream<Arguments> numberInputProvider() {
        return Stream.of(Arguments.of(42, 42L, "A plain Integer should be converted directly to a Long."), Arguments.of(1234567890123L, 1234567890123L, "A Long instance should be returned unchanged."), Arguments.of(new BigDecimal("98765.43"), 98765L, "BigDecimal should be truncated."), // Use a BigInteger that fits into a long (less than Long.MAX_VALUE)
        Arguments.of(new BigInteger("1234567890123456789"), 1234567890123456789L, "BigInteger conversion (fits in long)."));
    }

    static Stream<Arguments> stringInputProvider() {
        return Stream.of(Arguments.of("  777  ", 777L, "Numeric String with surrounding whitespace."), Arguments.of("-42", -42L, "Negative numeric String."), Arguments.of("notANumber", NumberFormatException.class, "Non‑numeric String throws NFE."));
    }

    static Stream<Arguments> mapStandardKeysProvider() {
        Map<String, Object> map1 = Map.of("value", 555);
        Map<String, Object> map2 = Map.of("_v", "777");
        CompactLinkedMap<String, Object> map3 = new CompactLinkedMap<>() {

            {
                put("value", "123");
                put("_v", 456L);
            }
        };
        return Stream.of(Arguments.of(map1, 555L, "Standard key \"value\" with Number."), Arguments.of(map2, 777L, "Alternative key \"_v\" with numeric String."), Arguments.of(map3, 123L, "Both keys present – prefers \"value\"."));
    }

    static Stream<Arguments> mapDateTimeKeysProvider() {
        return Stream.of(Arguments.of(Map.of("date", new Date(1_600_000_000_000L)), 1_600_000_000_000L, "Map with key \"date\" containing java.util.Date."), Arguments.of(Map.of("epochMillis", 123456789L), 123456789L, "Map with key \"epochMillis\" directly provides the Long value."), Arguments.of(Map.of("time", new Timestamp(2_000_000_000_000L)), 2_000_000_000_000L, "Map with key \"time\" holding java.sql.Timestamp."));
    }

    static Stream<Arguments> calendarTemporalProvider() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_234_567_890L);
        Instant instant = Instant.ofEpochMilli(9_876_543_210L);
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 12, 15, 30, 45);
        // Convert LocalDateTime to epoch millis using the system default zone (as the library does)
        long ldtMillis = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        return Stream.of(Arguments.of(cal, 1_234_567_890L, "Calendar → epoch millis."), Arguments.of(instant, 9_876_543_210L, "Instant → epoch millis."), Arguments.of(ldt, ldtMillis, "LocalDateTime → epoch millis (system default zone)."));
    }

    static Stream<Arguments> booleanInputProvider() {
        return Stream.of(Arguments.of(true, 1L, "Boolean true → 1L."), Arguments.of(false, 0L, "Boolean false → 0L."));
    }

    static Stream<Arguments> otherNumericProvider() {
        return Stream.of(Arguments.of((byte) 7, 7L, "Byte → Long."), Arguments.of((short) -12, -12L, "Short → Long."), Arguments.of(123.987d, 123L, "Double with fraction → truncated."), Arguments.of(45.6f, 45L, "Float with fraction → truncated."));
    }

    static Stream<Arguments> stringEdgeCasesProvider() {
        return Stream.of(Arguments.of("+00123", 123L, "Leading plus and zeros."), Arguments.of("   ", NumberFormatException.class, "Whitespace only → NFE."), Arguments.of("", NumberFormatException.class, "Empty string → NFE."));
    }

    static Stream<Arguments> atomicTypesProvider() {
        return Stream.of(Arguments.of(new AtomicLong(5555L), 5555L, "AtomicLong → value."), Arguments.of(new AtomicInteger(-99), -99L, "AtomicInteger → value."), Arguments.of(new AtomicBoolean(true), 1L, "AtomicBoolean true → 1L."));
    }

    @Test
    void toLong_WithLongValueInMap_ReturnsSameLong() {
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", 123L);
        Long result = MapConversions.toLong(map, converter);
        assertEquals(123L, result);
    }

    @Test
    void toLong_WithIntegerValueInMap_ConvertsToLong() {
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", 45);
        Long result = MapConversions.toLong(map, converter);
        assertEquals(45L, result);
    }

    @Test
    void toLong_WithStringNumericValueInMap_ParsesToLong() {
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", "67");
        Long result = MapConversions.toLong(map, converter);
        assertEquals(67L, result);
    }

    @Test
    void toLong_WithNullSource_ReturnsNull() {
        Object source = null;
        Long result = MapConversions.toLong(source, converter);
        assertNull(result);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullInputProvider")
    void toLong_NullInput(Object from, Converter ignored, Object expected) {
        Long result = MapConversions.toLong(from, converter);
        assertNull(result);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("numberInputProvider")
    void toLong_NumberInput(Object from, Long expected, String description) {
        Long result = MapConversions.toLong(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("stringInputProvider")
    void toLong_StringInput(Object from, Object expected, String description) {
        if (isException(expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toLong(from, converter), description);
        } else {
            Long result = MapConversions.toLong(from, converter);
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapStandardKeysProvider")
    void toLong_MapStandardKeys(Object from, Long expected, String description) {
        Long result = MapConversions.toLong(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapDateTimeKeysProvider")
    void toLong_MapDateTimeKeys(Object from, Long expected, String description) {
        Long result = MapConversions.toLong(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("calendarTemporalProvider")
    void toLong_CalendarAndTemporal(Object from, Long expected, String description) {
        Long result = MapConversions.toLong(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("booleanInputProvider")
    void toLong_BooleanInput(Object from, Long expected, String description) {
        Long result = MapConversions.toLong(from, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void toLong_UnsupportedObject_ThrowsIllegalArgumentException() {
        Object from = new Object();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(from, converter));
    }

    @Test
    void toLong_NullConverter_WithNonNullSource_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toLong(123, null));
    }

    @Test
    void toLong_NullConverter_WithNullSource_ReturnsNull() {
        Long result = MapConversions.toLong(null, null);
        assertNull(result);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("otherNumericProvider")
    void toLong_OtherNumericTypes(Object from, Long expected, String description) {
        Long result = MapConversions.toLong(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("stringEdgeCasesProvider")
    void toLong_StringEdgeCases(Object from, Object expected, String description) {
        if (isException(expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toLong(from, converter), description);
        } else {
            Long result = MapConversions.toLong(from, converter);
            assertEquals(expected, result, description);
        }
    }

    @Test
    void toLong_MapEpochMillisString_ParsesToLong() {
        Map<String, Object> map = Map.of("epochMillis", "9876543210");
        Long result = MapConversions.toLong(map, converter);
        assertEquals(9_876_543_210L, result);
    }

    @Test
    void toLong_MapDateComponentKeys_Full() {
        Map<String, Object> map = Map.of("year", 2022, "month", 3, "day", 15, "hour", 10, "minute", 30, "second", 45, "millis", 123);
        Long result = MapConversions.toLong(map, converter);
        assertEquals(1_647_349_845_123L, result);
    }

    @Test
    void toLong_MapDateComponentKeys_EpochStart() {
        Map<String, Object> map = Map.of("year", 1970, "month", 1, "day", 1, "hour", 0, "minute", 0, "second", 0);
        Long result = MapConversions.toLong(map, converter);
        assertEquals(0L, result);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("atomicTypesProvider")
    void toLong_AtomicTypes(Object from, Long expected, String description) {
        Long result = MapConversions.toLong(from, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void toLong_BigIntegerOverflow_ThrowsIllegalArgumentException() {
        // Long.MAX_VALUE + 1
        BigInteger tooBig = new BigInteger("9223372036854775808");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(tooBig, converter));
    }

    @Test
    void toLong_BigDecimalUnderflow_ThrowsIllegalArgumentException() {
        // Long.MIN_VALUE - 1
        BigDecimal tooSmall = new BigDecimal("-9.223372036854775808E18");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(tooSmall, converter));
    }

    @Test
    void toLong_EmptyMap_ThrowsIllegalArgumentException() {
        Map<String, Object> empty = new HashMap<>();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(empty, converter));
    }

    @Test
    void toLong_MapWithUnknownKey_ThrowsIllegalArgumentException() {
        Map<String, Object> map = Map.of("unknown", 123);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_ZonedDateTimeUTC_ConvertsToEpochMillis() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        Long result = MapConversions.toLong(zdt, converter);
        assertEquals(1_640_995_199_000L, result);
    }

    @Test
    void toLong_OffsetDateTimeMinus5_ConvertsToEpochMillis() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-5));
        Long result = MapConversions.toLong(odt, converter);
        assertEquals(1_640_998_800_000L, result);
    }

    @Test
    void toLong_MapValueNonNumericString_ThrowsNumberFormatException() {
        Map<String, Object> map = Map.of("value", "notNumber");
        assertThrows(NumberFormatException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_MapDateKeyWrongType_ThrowsIllegalArgumentException() {
        Map<String, Object> map = Map.of("date", "2023-01-01");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_MapMissingDateFields_ThrowsIllegalArgumentException() {
        Map<String, Object> map = Map.of("year", 2022, "month", 5);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_MapInvalidMonth_ThrowsIllegalArgumentException() {
        Map<String, Object> map = Map.of("year", 2022, "month", 13, "day", 1, "hour", 0, "minute", 0, "second", 0);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(map, converter));
    }

    @Test
    void toLong_DoubleNaN_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(Double.NaN, converter));
    }

    @Test
    void toLong_FloatPositiveInfinity_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(Float.POSITIVE_INFINITY, converter));
    }

    @Test
    void toLong_ListUnsupported_ThrowsIllegalArgumentException() {
        List<Integer> list = List.of(1, 2, 3);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(list, converter));
    }

    @Test
    void toLong_ArrayUnsupported_ThrowsIllegalArgumentException() {
        int[] arr = { 1, 2, 3 };
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(arr, converter));
    }

    @Test
    void toLong_StringBuilderUnsupported_ThrowsIllegalArgumentException() {
        StringBuilder sb = new StringBuilder("123");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(sb, converter));
    }
}