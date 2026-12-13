package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toAtomicLong_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared default Converter used for most tests.
     */
    private static Converter defaultConverter;

    /**
     * Mocked Converter for the custom‑converter scenarios.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The library provides a no‑arg constructor that uses default options.
//         defaultConverter = new Converter();
        // For the majority of tests we can reuse the same instance.
        converter = defaultConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
        defaultConverter = null;
    }

    private static Stream<Arguments> numericProvider() {
        return Stream.of(// Long
        Arguments.of(123L, 123L), // Integer
        Arguments.of(Integer.valueOf(456), 456L), // Short
        Arguments.of(Short.valueOf((short) 12), 12L), // Byte
        Arguments.of(Byte.valueOf((byte) 7), 7L), // Float (truncates)
        Arguments.of(Float.valueOf(3.14f), 3L), // Double (truncates)
        Arguments.of(Double.valueOf(5.99), 5L), // BigDecimal (truncates)
        Arguments.of(new BigDecimal("789.99"), 789L));
    }

    private static Stream<Arguments> stringProvider() {
        return Stream.of(Arguments.of("321", 321L), Arguments.of("-654", -654L));
    }

    @Test
    void toAtomicLong_fromLong_returnsSameValue() {
        Long source = 12345L;
        AtomicLong result = InstantConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(source.longValue(), result.get());
    }

    @Test
    void toAtomicLong_fromInteger_returnsConvertedLong() {
        Integer source = 42;
        AtomicLong result = InstantConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(source.longValue(), result.get());
    }

    @Test
    void toAtomicLong_fromStringNumeric_returnsParsedLong() {
        String source = "9876543210";
        AtomicLong result = InstantConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(Long.parseLong(source), result.get());
    }

    @Test
    void toAtomicLong_fromInstant_returnsEpochMilli() {
        Instant instant = Instant.ofEpochMilli(1_600_000_002_345L);
        AtomicLong result = InstantConversions.toAtomicLong(instant, defaultConverter);
        assertNotNull(result);
        assertEquals(instant.toEpochMilli(), result.get());
    }

    @Test
    void toAtomicLong_fromDate_returnsTime() {
        // 2020‑09‑13T12:26:40Z
        Date date = new Date(1_600_000_000_000L);
        AtomicLong result = InstantConversions.toAtomicLong(date, converter);
        assertNotNull(result);
        assertEquals(date.getTime(), result.get());
    }

    @Test
    void toAtomicLong_fromCalendar_returnsTime() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_500_000_000_000L);
        AtomicLong result = InstantConversions.toAtomicLong(cal, converter);
        assertNotNull(result);
        assertEquals(cal.getTimeInMillis(), result.get());
    }

    @Test
    void toAtomicLong_fromLocalDateTime_assumesSystemDefaultZone() {
        LocalDateTime ldt = LocalDateTime.of(2022, Month.MARCH, 10, 15, 30, 45);
        long expected = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        AtomicLong result = InstantConversions.toAtomicLong(ldt, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @Test
    void toAtomicLong_fromZonedDateTime_returnsEpochMilli() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 123_000_000, ZoneId.of("America/New_York"));
        long expected = zdt.toInstant().toEpochMilli();
        AtomicLong result = InstantConversions.toAtomicLong(zdt, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @Test
    void toAtomicLong_fromOffsetDateTime_returnsEpochMilli() {
        OffsetDateTime odt = OffsetDateTime.of(2020, 2, 29, 6, 0, 0, 0, ZoneOffset.ofHours(-5));
        long expected = odt.toInstant().toEpochMilli();
        AtomicLong result = InstantConversions.toAtomicLong(odt, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @Test
    void toAtomicLong_fromMapWithValueKey_returnsParsedLong() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "5555");
        AtomicLong result = InstantConversions.toAtomicLong(map, converter);
        assertNotNull(result);
        assertEquals(5555L, result.get());
    }

    @Test
    void toAtomicLong_fromNull_returnsZeroAtomicLong() {
        // According to Converter contract, null → 0 for primitive numeric targets.
        AtomicLong result = InstantConversions.toAtomicLong(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.get());
    }

    @Test
    void toAtomicLong_fromUnsupportedType_throwsException() {
        Object unsupported = new Object();
        assertThrows(RuntimeException.class, () -> InstantConversions.toAtomicLong(unsupported, converter));
    }

    @ParameterizedTest(name = "[{index}] Convert {0} → {1}")
    @MethodSource("numericProvider")
    void toAtomicLong_numericConversions(Object source, long expected) {
        AtomicLong result = InstantConversions.toAtomicLong(source, defaultConverter);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "Expected AtomicLong value " + expected + " for source " + source);
    }

    @ParameterizedTest(name = "[{index}] Convert string \"{0}\" → {1}")
    @MethodSource("stringProvider")
    void toAtomicLong_stringConversions(String source, long expected) {
        AtomicLong result = InstantConversions.toAtomicLong(source, defaultConverter);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "Expected AtomicLong value " + expected + " for string \"" + source + "\"");
    }

    @Test
    void toAtomicLong_fromDate_returnsEpochMilli() {
        Date date = new Date(1_600_000_000_000L);
        AtomicLong result = InstantConversions.toAtomicLong(date, defaultConverter);
        assertNotNull(result);
        assertEquals(date.getTime(), result.get());
    }

//     @Test
//     void toAtomicLong_fromTimestamp_returnsEpochMilli() {
//         Timestamp ts = new Timestamp(1_600_000_001_234L);
//         AtomicLong result = InstantConversions.toAtomicLong(ts, defaultConverter);
//         assertNotNull(result);
//         assertEquals(ts.getTime(), result.get());
//     }

    @Test
    void toAtomicLong_fromLocalDateTime_assumesUTC() {
        // The library treats a LocalDateTime as UTC when converting to epoch millis.
        LocalDateTime ldt = LocalDateTime.of(2020, 9, 13, 12, 30, 0);
        long expected = ldt.atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
        AtomicLong result = InstantConversions.toAtomicLong(ldt, defaultConverter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @Test
    void toAtomicLong_fromZonedDateTime_respectsZoneOffset() {
        ZonedDateTime zdt = ZonedDateTime.of(2020, 9, 13, 12, 30, 0, 0, ZoneId.of("America/New_York"));
        long expected = zdt.toInstant().toEpochMilli();
        AtomicLong result = InstantConversions.toAtomicLong(zdt, defaultConverter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @Test
    void toAtomicLong_fromCalendar_UTC() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_600_000_003_456L);
        AtomicLong result = InstantConversions.toAtomicLong(cal, defaultConverter);
        assertNotNull(result);
        assertEquals(cal.getTimeInMillis(), result.get());
    }

    @Test
    void toAtomicLong_fromMapWithValueKey_parsesLong() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "5555");
        AtomicLong result = InstantConversions.toAtomicLong(map, defaultConverter);
        assertNotNull(result);
        assertEquals(5555L, result.get());
    }

    @Test
    void toAtomicLong_fromNull_throwsNullPointerException() {
        // According to the JSON spec, a null source should raise NPE.
        assertThrows(NullPointerException.class, () -> InstantConversions.toAtomicLong(null, defaultConverter));
    }

    @Test
    void toAtomicLong_fromUnsupportedType_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> InstantConversions.toAtomicLong(unsupported, defaultConverter));
    }

    @Test
    void toAtomicLong_customConverter_returnsConfiguredLong() {
        // Mock: any conversion request for Long returns 999L.
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(999L);
        AtomicLong result = InstantConversions.toAtomicLong("custom", mockConverter);
        assertNotNull(result);
        assertEquals(999L, result.get());
        verify(mockConverter).convert(eq("custom"), eq(Long.class));
    }

    @Test
    void toAtomicLong_customConverter_throwsException() {
        // Mock: conversion throws IllegalStateException.
        when(mockConverter.convert(any(), eq(Long.class))).thenThrow(new IllegalStateException("converter failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> InstantConversions.toAtomicLong("any", mockConverter));
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void toAtomicLong_customConverter_returnsNull_throwsNullPointerException() {
        // Mock: conversion returns null → unboxing to long triggers NPE.
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> InstantConversions.toAtomicLong("any", mockConverter));
    }

    @Test
    void toAtomicLong_customConverter_returnsWrongType_throwsClassCastException() {
        // Mock: conversion returns a String instead of a Number.
        when(mockConverter.convert(any(), eq(Long.class))).thenAnswer(invocation -> "123");
        assertThrows(ClassCastException.class, () -> InstantConversions.toAtomicLong("any", mockConverter));
    }

    @Test
    void toAtomicLong_fromNonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> InstantConversions.toAtomicLong("abc", defaultConverter));
    }

    @Test
    void toAtomicLong_fromOverflowString_throwsNumberFormatException() {
        // Value larger than Long.MAX_VALUE.
        String overflow = "9223372036854775808";
        assertThrows(NumberFormatException.class, () -> InstantConversions.toAtomicLong(overflow, defaultConverter));
    }

    @Test
    void toAtomicLong_fromDate_returnsTimeUsingConverter() {
        // 2020‑09‑13T12:26:40Z
        Date date = new Date(1_600_000_000_000L);
        AtomicLong result = InstantConversions.toAtomicLong(date, converter);
        assertNotNull(result);
        assertEquals(date.getTime(), result.get());
    }

    @Test
    void toAtomicLong_fromDate_returnsEpochMilliUsingDefault() {
        Date date = new Date(1_600_000_000_000L);
        AtomicLong result = InstantConversions.toAtomicLong(date, defaultConverter);
        assertNotNull(result);
        assertEquals(date.getTime(), result.get());
    }

    @Test
    void toAtomicLong_fromMapWithValueKey_returnsParsedLongUsingConverter() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "5555");
        AtomicLong result = InstantConversions.toAtomicLong(map, converter);
        assertNotNull(result);
        assertEquals(5555L, result.get());
    }

    @Test
    void toAtomicLong_fromMapWithValueKey_parsesLongUsingDefault() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "5555");
        AtomicLong result = InstantConversions.toAtomicLong(map, defaultConverter);
        assertNotNull(result);
        assertEquals(5555L, result.get());
    }

    @Test
    void toAtomicLong_fromDate_returnsTime_usingConverter() {
        // 2020‑09‑13T12:26:40Z
        Date date = new Date(1_600_000_000_000L);
        AtomicLong result = InstantConversions.toAtomicLong(date, converter);
        assertNotNull(result);
        assertEquals(date.getTime(), result.get());
    }

    @Test
    void toAtomicLong_fromMapWithValueKey_usingConverter() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "5555");
        AtomicLong result = InstantConversions.toAtomicLong(map, converter);
        assertNotNull(result);
        assertEquals(5555L, result.get());
    }

    @Test
    void toAtomicLong_fromDate_returnsEpochMilli_usingDefault() {
        Date date = new Date(1_600_000_000_000L);
        AtomicLong result = InstantConversions.toAtomicLong(date, defaultConverter);
        assertNotNull(result);
        assertEquals(date.getTime(), result.get());
    }

    @Test
    void toAtomicLong_fromMapWithValueKey_parsesLong_usingDefault() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "5555");
        AtomicLong result = InstantConversions.toAtomicLong(map, defaultConverter);
        assertNotNull(result);
        assertEquals(5555L, result.get());
    }
}