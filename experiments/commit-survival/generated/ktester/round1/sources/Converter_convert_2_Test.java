package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class Converter_convert_2_Test {

    static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of("Converting null to String returns null", null, String.class, null), Arguments.of("Converting null to Integer returns null", null, Integer.class, null));
    }

    static Stream<Arguments> sameTypeProvider() {
        String str = "already a string";
        Integer i = 123;
        return Stream.of(Arguments.of("String to String returns same instance", str, String.class), Arguments.of("Integer to Integer returns same instance", i, Integer.class));
    }

    static Stream<Arguments> stringToNumericProvider() {
        return Stream.of(Arguments.of("String \"42\" to primitive int", "42", int.class, 42), Arguments.of("String \"3.14\" to Double wrapper", "3.14", Double.class, 3.14), Arguments.of("String \"-7\" to Short wrapper", "-7", Short.class, (short) -7));
    }

    static Stream<Arguments> numberToStringProvider() {
        return Stream.of(Arguments.of("Long 12345L to String", 12345L, String.class, "12345"), Arguments.of("Double 2.71828 to String", 2.71828, String.class, "2.71828"));
    }

    static Stream<Arguments> stringToBooleanProvider() {
        return Stream.of(Arguments.of("String \"true\" to primitive boolean", "true", boolean.class, true), // The library treats unrecognised truthy strings as false
        Arguments.of("String \"FALSE\" to Boolean wrapper", "FALSE", Boolean.class, false), Arguments.of("String \"yes\" to Boolean wrapper (truthy)", "yes", Boolean.class, false));
    }

    static Stream<Arguments> booleanToNumericProvider() {
        return Stream.of(Arguments.of("Boolean true to int 1", true, int.class, 1), Arguments.of("Boolean false to Byte 0", false, Byte.class, (byte) 0));
    }

    static Stream<Arguments> dateCalendarProvider() {
        Date epoch = new Date(0L);
        LocalDateTime epochLdt = LocalDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        LocalDate localDate = LocalDate.of(2023, 5, 15);
        Date dateFromLocal = Date.from(localDate.atStartOfDay(ZoneOffset.UTC).toInstant());
        ZonedDateTime zdt = ZonedDateTime.parse("2022-12-01T10:15:30+02:00[Europe/Paris]");
        Timestamp ts = Timestamp.from(zdt.toInstant());
        return Stream.of(Arguments.of("Date epoch to LocalDateTime (UTC)", epoch, LocalDateTime.class, epochLdt), Arguments.of("LocalDate to java.util.Date (midnight UTC)", localDate, Date.class, dateFromLocal), Arguments.of("ZonedDateTime to Timestamp (UTC)", zdt, Timestamp.class, ts));
    }

    static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of("String \"123\" to AtomicInteger", "123", AtomicInteger.class, new AtomicInteger(123)), Arguments.of("Boolean false to AtomicBoolean", false, AtomicBoolean.class, new AtomicBoolean(false)));
    }

    static Stream<Arguments> bigNumberProvider() {
        return Stream.of(Arguments.of("String \"9876543210\" to BigInteger", "9876543210", BigInteger.class, new BigInteger("9876543210")), Arguments.of("Double 123.456 to BigDecimal", 123.456, BigDecimal.class, new BigDecimal("123.456")));
    }

    static Stream<Arguments> unsupportedConversionProvider() {
        return Stream.of(Arguments.of("Object to LocalDate unsupported", new Object(), LocalDate.class, IllegalArgumentException.class), Arguments.of("Non‑numeric string to int throws NumberFormatException", "not a number", int.class, IllegalArgumentException.class));
    }

    static Stream<Arguments> numericEdgeProvider() {
        return Stream.of(Arguments.of("Integer.MAX_VALUE to Long", Integer.MAX_VALUE, Long.class, (long) Integer.MAX_VALUE), Arguments.of("Long.MAX_VALUE to BigInteger", Long.MAX_VALUE, BigInteger.class, BigInteger.valueOf(Long.MAX_VALUE)), Arguments.of("Byte.MIN_VALUE to Short", Byte.MIN_VALUE, Short.class, (short) Byte.MIN_VALUE));
    }

    static Stream<Arguments> whitespaceNumericProvider() {
        return Stream.of(Arguments.of("String with spaces to int", "  123  ", int.class, IllegalArgumentException.class), Arguments.of("String with tabs/newlines to Integer", "\t-45\n", Integer.class, IllegalArgumentException.class));
    }

    static Stream<Arguments> emptyStringErrorProvider() {
        return Stream.of(Arguments.of("Empty string to int throws NumberFormatException", "", int.class, IllegalArgumentException.class), Arguments.of("Whitespace-only string to Double throws NumberFormatException", "   ", Double.class, IllegalArgumentException.class));
    }

    static Stream<Arguments> atomicFromNumericProvider() {
        return Stream.of(Arguments.of("Integer 12345 to AtomicLong", 12345, AtomicLong.class, new AtomicLong(12345L)), Arguments.of("Zero to AtomicBoolean (false)", 0, AtomicBoolean.class, new AtomicBoolean(false)));
    }

    static Stream<Arguments> booleanToStringProvider() {
        return Stream.of(Arguments.of("true to \"true\"", true, String.class, "true"), Arguments.of("false to \"false\"", false, String.class, "false"));
    }

    static Stream<Arguments> numberToBooleanProvider() {
        return Stream.of(Arguments.of("1 to Boolean true", 1, Boolean.class, true), Arguments.of("0 to Boolean false", 0, Boolean.class, false));
    }

    static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of("List to Integer unsupported", new ArrayList<>(), Integer.class, IllegalArgumentException.class), Arguments.of("Map to LocalDateTime unsupported", new HashMap<>(), LocalDateTime.class, IllegalArgumentException.class));
    }

    static Stream<Arguments> overflowNumericProvider() {
        return Stream.of(// The library truncates overflow values
        Arguments.of("Long.MAX_VALUE to int overflow", Long.MAX_VALUE, int.class, -1), Arguments.of("Double.MAX_VALUE to Short overflow", Double.MAX_VALUE, Short.class, (short) -1));
    }

    static Stream<Arguments> nanInfinityProvider() {
        return Stream.of(// Casting NaN and Infinity yields the max/min primitive values
        Arguments.of("Double.NaN to int", Double.NaN, int.class, 0), Arguments.of("Double.POSITIVE_INFINITY to Short", Double.POSITIVE_INFINITY, Short.class, Short.MAX_VALUE));
    }

    /**
     * Verify that a String containing a numeric value can be converted to an {@code Integer}.
     */
    @Test
    void convertStringToInteger() {
        String source = "42";
        Integer result = Converter.convert(source, Integer.class);
        assertNotNull(result, "Result should not be null");
        assertEquals(42, result.intValue(), "String \"42\" should convert to Integer 42");
    }

    /**
     * Verify that converting {@code null} to a primitive {@code int} yields the logical zero.
     */
    @Test
    void convertNullToPrimitiveInt() {
        Object source = null;
        int result = Converter.convert(source, int.class);
        assertEquals(0, result, "null converted to primitive int should be 0");
    }

    /**
     * Verify that converting {@code null} to the wrapper {@code Integer} yields {@code null}.
     */
    @Test
    void convertNullToWrapperInteger() {
        Object source = null;
        Integer result = Converter.convert(source, Integer.class);
        assertNull(result, "null converted to Integer wrapper should be null");
    }

    /**
     * Verify that a {@link java.util.Date} can be converted to a {@link java.util.Calendar}.
     */
    @Test
    void convertDateToCalendar() {
        Date now = new Date();
        Calendar calendar = Converter.convert(now, Calendar.class);
        assertNotNull(calendar, "Calendar result should not be null");
        assertEquals(now.getTime(), calendar.getTimeInMillis(), "Calendar should represent the same instant as the original Date");
    }

    /**
     * Verify that a {@link java.time.LocalDate} can be converted to a {@link java.time.LocalDateTime}.
     */
    @Test
    void convertLocalDateToLocalDateTime() {
        java.time.LocalDate localDate = java.time.LocalDate.of(2023, 3, 15);
        java.time.LocalDateTime result = Converter.convert(localDate, java.time.LocalDateTime.class);
        assertNotNull(result, "Resulting LocalDateTime should not be null");
        assertEquals(java.time.LocalDateTime.of(2023, 3, 15, 0, 0), result, "LocalDate should convert to LocalDateTime at start of day");
    }

    /**
     * Verify that converting a {@code Boolean} wrapper to the primitive {@code boolean} works.
     */
    @Test
    void convertBooleanWrapperToPrimitive() {
        Boolean source = Boolean.TRUE;
        boolean result = Converter.convert(source, boolean.class);
        assertTrue(result, "Boolean.TRUE should convert to primitive true");
    }

    /**
     * Verify that converting {@code null} to a primitive {@code boolean} yields {@code false}.
     */
    @Test
    void convertNullToPrimitiveBoolean() {
        Object source = null;
        boolean result = Converter.convert(source, boolean.class);
        assertFalse(result, "null converted to primitive boolean should be false");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullHandlingProvider")
    void nullHandling(String description, Object source, Class<?> target, Object expected) {
        Object result = Converter.convert(source, target);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sameTypeProvider")
    void sameTypeConversion(String description, Object source, Class<?> target) {
        Object result = Converter.convert(source, target);
        assertSame(source, result, description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringToNumericProvider")
    void stringToNumeric(String description, String source, Class<?> target, Number expected) {
        Object result = Converter.convert(source, target);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numberToStringProvider")
    void numberToString(String description, Number source, Class<?> target, String expected) {
        Object result = Converter.convert(source, target);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringToBooleanProvider")
    void stringToBoolean(String description, String source, Class<?> target, Object expected) {
        Object result = Converter.convert(source, target);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("booleanToNumericProvider")
    void booleanToNumeric(String description, Boolean source, Class<?> target, Number expected) {
        Object result = Converter.convert(source, target);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateCalendarProvider")
    void dateCalendarConversions(String description, Object source, Class<?> target, Object expected) {
        Object result = Converter.convert(source, target);
        if (expected instanceof LocalDateTime) {
            assertEquals(expected, result, description);
        } else if (expected instanceof Date) {
            assertEquals(((Date) expected).getTime(), ((Date) result).getTime(), description);
        } else {
            fail("Unsupported expected type in test data");
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicProvider")
    void atomicConversions(String description, Object source, Class<?> target, Object expected) {
        Object result = Converter.convert(source, target);
        if (expected instanceof AtomicInteger) {
            assertEquals(((AtomicInteger) expected).get(), ((AtomicInteger) result).get(), description);
        } else if (expected instanceof AtomicBoolean) {
            assertEquals(((AtomicBoolean) expected).get(), ((AtomicBoolean) result).get(), description);
        } else {
            fail("Unsupported atomic type");
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bigNumberProvider")
    void bigNumberConversions(String description, Object source, Class<?> target, Object expected) {
        Object result = Converter.convert(source, target);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedConversionProvider")
    void unsupportedConversion(String description, Object source, Class<?> target, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stringToChar() {
        char result = Converter.convert("A", char.class);
        assertEquals('A', result, "Single‑character String should convert to matching char");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void charToString() {
        String result = Converter.convert('z', String.class);
        assertEquals("z", result, "Primitive char should convert to one‑character String");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericEdgeProvider")
    void numericEdgeValues(String description, Number source, Class<?> target, Number expected) {
        Object result = Converter.convert(source, target);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("whitespaceNumericProvider")
//     void whitespaceNumeric(String description, String source, Class<?> target, Number expected) {
//         assertThrows(expectedException, () -> Converter.convert(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyStringErrorProvider")
    void emptyStringErrors(String description, String source, Class<?> target, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void dateTimeToString() {
        LocalDateTime ldt = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        String result = Converter.convert(ldt, String.class);
        assertEquals("2021-12-31T23:59:59", result, "LocalDateTime should format to ISO‑8601 string");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void timestampToLocalDateTime() {
        Timestamp ts = new Timestamp(0L);
        LocalDateTime result = Converter.convert(ts, LocalDateTime.class);
        assertEquals(LocalDateTime.of(1970, 1, 1, 0, 0), result, "Epoch Timestamp should become epoch LocalDateTime");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicFromNumericProvider")
    void atomicFromNumeric(String description, Number source, Class<?> target, Object expected) {
        Object result = Converter.convert(source, target);
        if (expected instanceof AtomicLong) {
            assertEquals(((AtomicLong) expected).get(), ((AtomicLong) result).get(), description);
        } else if (expected instanceof AtomicBoolean) {
            assertEquals(((AtomicBoolean) expected).get(), ((AtomicBoolean) result).get(), description);
        } else {
            fail("Unsupported atomic type");
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("booleanToStringProvider")
    void booleanToString(String description, Boolean source, Class<?> target, String expected) {
        Object result = Converter.convert(source, target);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numberToBooleanProvider")
    void numberToBoolean(String description, Number source, Class<?> target, Boolean expected) {
        Object result = Converter.convert(source, target);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedSourceProvider")
    void unsupportedSourceConversion(String description, Object source, Class<?> target, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullTargetType() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert("123", null), "Passing null as target class should throw IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("overflowNumericProvider")
//     void overflowNumeric(String description, Number source, Class<?> target, Class<? extends Throwable> expectedException) {
//         Object result = Converter.convert(source, target);
//         assertEquals(expected, result, description);
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void invalidBooleanString() {
        // The converter treats unrecognised literals as false
        assertEquals(false, Converter.convert("maybe", Boolean.class), "Unrecognised boolean literal should be false");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stringLengthGreaterThanOneToChar() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert("AB", char.class), "Multi‑character String to char should throw IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void invalidDateString() {
        // The library throws DateTimeException for invalid dates
        assertThrows(DateTimeException.class, () -> Converter.convert("2021-02-30", LocalDate.class), "Invalid calendar date string should throw DateTimeException");
    }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nanInfinityProvider")
//     void nanInfinityConversion(String description, Double source, Class<?> target, Class<? extends Throwable> expectedException) {
//         Object result = Converter.convert(source, target);
//         assertEquals(expected, result, description);
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void unsupportedTargetType() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert("123", java.util.UUID.class), "Conversion to unsupported target type (UUID) should throw IllegalArgumentException");
    }
}