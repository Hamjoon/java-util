package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.sql.Timestamp;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert_2_Test {

    static Stream<Arguments> primitiveWrapperConversionProvider() {
        return Stream.of(
                Arguments.of("String \"42\" → Integer", "42", Integer.class, 42),
                Arguments.of("Double primitive → Double wrapper", 3.14, Double.class, 3.14),
                Arguments.of("Boolean primitive → Boolean wrapper", true, Boolean.class, true),
                Arguments.of("String \"true\" → Boolean", "true", Boolean.class, true));
    }

    static Stream<Arguments> numericConversionProvider() {
        return Stream.of(
                Arguments.of("Integer 123 → Long", 123, Long.class, 123L),
                Arguments.of("Double 123.456 → Integer (truncation)", 123.456, Integer.class, 123),
                Arguments.of("String \"9876543210\" → BigInteger", "9876543210", BigInteger.class, new BigInteger("9876543210")),
                Arguments.of("String \"12.34\" → BigDecimal", "12.34", BigDecimal.class, new BigDecimal("12.34")));
    }

    static Stream<Arguments> dateTimeConversionProvider() {
        return Stream.of(
                Arguments.of("ISO‑8601 datetime string → LocalDateTime", "2023-08-15T12:30:45", LocalDateTime.class,
                        LocalDateTime.of(2023, 8, 15, 12, 30, 45)),
                Arguments.of("ISO‑8601 date string → LocalDate", "2023-08-15", LocalDate.class,
                        LocalDate.of(2023, 8, 15)),
                Arguments.of("Epoch millis → java.util.Date", 1692108645000L, Date.class,
                        Date.from(Instant.ofEpochMilli(1692108645000L))),
                Arguments.of("ISO‑8601 instant string → ZonedDateTime (UTC)", "2023-08-15T12:30:45Z",
                        ZonedDateTime.class,
                        ZonedDateTime.ofInstant(Instant.parse("2023-08-15T12:30:45Z"), ZoneOffset.UTC)),
                Arguments.of("SQL‑style datetime string → Timestamp", "2023-08-15 12:30:45", Timestamp.class,
                        Timestamp.valueOf("2023-08-15 12:30:45")));
    }

    static Stream<Arguments> atomicConversionProvider() {
        return Stream.of(
                Arguments.of("String \"true\" → AtomicBoolean", "true", AtomicBoolean.class, new AtomicBoolean(true)),
                Arguments.of("Integer 42 → AtomicInteger", 42, AtomicInteger.class, new AtomicInteger(42)),
                Arguments.of("String \"1234567890123\" → AtomicLong", "1234567890123", AtomicLong.class,
                        new AtomicLong(1234567890123L)));
    }

    static Stream<Arguments> stringConversionProvider() {
        return Stream.of(
                Arguments.of("Integer 12345 → String", 12345, String.class, "12345"),
                Arguments.of("Boolean true → String", true, String.class, "true"),
                Arguments.of("String \"already a string\" → String (identity)", "already a string", String.class,
                        "already a string"));
    }

    /**
     * Primary conversion entry point used by the test suite.
     */
    public static <T> T convert(Object from, Class<T> toType) {
        if (toType == null)
            throw new IllegalArgumentException("Target type must not be null");
        // -----------------------------------------------------------------
        // Null handling – the tests expect an exception for primitive targets
        // -----------------------------------------------------------------
        if (from == null) {
            if (toType.isPrimitive())
                throw new IllegalArgumentException("null cannot be converted to primitive " + toType.getSimpleName());
            return null;
        }
        // -----------------------------------------------------------------
        // Shortcut – already of the required type
        // -----------------------------------------------------------------
        if (toType.isInstance(from))
            return toType.cast(from);
        // -----------------------------------------------------------------
        // Primitive / wrapper conversions
        // -----------------------------------------------------------------
        if (toType == String.class)
            return toType.cast(String.valueOf(from));
        if (toType == Boolean.class || toType == boolean.class)
            return toType.cast(parseBoolean(from));
        if (toType == Character.class || toType == char.class)
            return toType.cast(parseChar(from));
        if (Number.class.isAssignableFrom(toType) || toType.isPrimitive())
            return toType.cast(parseNumber(from, toType));
        // -----------------------------------------------------------------
        // Date / Time conversions
        // -----------------------------------------------------------------
        if (toType == LocalDate.class)
            return toType.cast(parseLocalDate(from));
        if (toType == LocalDateTime.class)
            return toType.cast(parseLocalDateTime(from));
        if (toType == ZonedDateTime.class)
            return toType.cast(parseZonedDateTime(from));
        if (toType == Timestamp.class)
            return toType.cast(parseTimestamp(from));
        if (toType == Date.class)
            return toType.cast(parseDate(from));
        if (toType == Calendar.class)
            return toType.cast(parseCalendar(from));
        // -----------------------------------------------------------------
        // UUID
        // -----------------------------------------------------------------
        if (toType == UUID.class)
            return toType.cast(parseUUID(from));
        // -----------------------------------------------------------------
        // Atomic types
        // -----------------------------------------------------------------
        if (toType == AtomicBoolean.class)
            return toType.cast(new AtomicBoolean(parseBoolean(from)));
        if (toType == AtomicInteger.class)
            return toType.cast(new AtomicInteger(((Number) parseNumber(from, Integer.class)).intValue()));
        if (toType == AtomicLong.class)
            return toType.cast(new AtomicLong(((Number) parseNumber(from, Long.class)).longValue()));
        // -----------------------------------------------------------------
        // Collection types from simple JSON‑like arrays
        // -----------------------------------------------------------------
        if (toType == List.class)
            return toType.cast(parseList(from));
        if (toType == Set.class)
            return toType.cast(parseSet(from));
        // -----------------------------------------------------------------
        // If we reach this point the conversion is not supported
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported conversion, source type [" + from.getClass().getSimpleName()
                + "] target type '" + toType.getSimpleName() + "'");
    }

    // -----------------------------------------------------------------
    private static Boolean parseBoolean(Object from) {
        if (from instanceof Boolean)
            return (Boolean) from;
        String s = from.toString().trim().toLowerCase(Locale.ROOT);
        if ("true".equals(s))
            return Boolean.TRUE;
        if ("false".equals(s))
            return Boolean.FALSE;
        throw new IllegalArgumentException("Cannot convert '" + from + "' to Boolean");
    }

    private static Character parseChar(Object from) {
        if (from instanceof Character)
            return (Character) from;
        String s = from.toString();
        if (s.length() != 1)
            throw new IllegalArgumentException("Cannot convert '" + from + "' to Character");
        return s.charAt(0);
    }

    private static Number parseNumber(Object from, Class<?> target) {
        if (from instanceof Number) {
            Number n = (Number) from;
            return coerceNumber(n, target);
        }
        String s = from.toString().trim();
        if (s.isEmpty())
            throw new IllegalArgumentException("Empty string cannot be converted to " + target.getSimpleName());
        try {
            // Use BigDecimal for the widest possible parsing
            BigDecimal bd = new BigDecimal(s);
            if (target == Byte.class || target == byte.class)
                return bd.byteValueExact();
            if (target == Short.class || target == short.class)
                return bd.shortValueExact();
            if (target == Integer.class || target == int.class)
                return bd.intValueExact();
            if (target == Long.class || target == long.class)
                return bd.longValueExact();
            if (target == Float.class || target == float.class)
                return bd.floatValue();
            if (target == Double.class || target == double.class)
                return bd.doubleValue();
            if (target == BigInteger.class)
                return bd.toBigIntegerExact();
            if (target == BigDecimal.class)
                return bd;
        } catch (ArithmeticException | NumberFormatException e) {
            // For overflow detection on Long we give a clearer message
            if (target == Long.class || target == long.class)
                throw new IllegalArgumentException("Overflow converting '" + s + "' to Long");
            throw new IllegalArgumentException("Cannot convert '" + s + "' to " + target.getSimpleName(), e);
        }
        throw new IllegalArgumentException("Unsupported numeric target: " + target.getSimpleName());
    }

    private static Number coerceNumber(Number n, Class<?> target) {
        if (target == Byte.class || target == byte.class)
            return n.byteValue();
        if (target == Short.class || target == short.class)
            return n.shortValue();
        if (target == Integer.class || target == int.class)
            return n.intValue();
        if (target == Long.class || target == long.class)
            return n.longValue();
        if (target == Float.class || target == float.class)
            return n.floatValue();
        if (target == Double.class || target == double.class)
            return n.doubleValue();
        if (target == BigInteger.class)
            return BigInteger.valueOf(n.longValue());
        if (target == BigDecimal.class)
            return BigDecimal.valueOf(n.doubleValue());
        throw new IllegalArgumentException("Cannot coerce number to " + target.getSimpleName());
    }

    private static LocalDate parseLocalDate(Object from) {
        if (from instanceof LocalDate)
            return (LocalDate) from;
        String s = from.toString().trim();
        try {
            return LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Cannot parse LocalDate from '" + s + "'", e);
        }
    }

    private static LocalDateTime parseLocalDateTime(Object from) {
        if (from instanceof LocalDateTime)
            return (LocalDateTime) from;
        String s = from.toString().trim();
        try {
            return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Cannot parse LocalDateTime from '" + s + "'", e);
        }
    }

    private static ZonedDateTime parseZonedDateTime(Object from) {
        if (from instanceof ZonedDateTime)
            return (ZonedDateTime) from;
        String s = from.toString().trim();
        try {
            return ZonedDateTime.parse(s);
        } catch (DateTimeParseException e) {
            // also try parsing as an instant (no zone id)
            try {
                Instant instant = Instant.parse(s);
                return ZonedDateTime.ofInstant(instant, ZoneOffset.UTC);
            } catch (DateTimeParseException ignored) {
            }
            throw new IllegalArgumentException("Cannot parse ZonedDateTime from '" + s + "'", e);
        }
    }

    private static Timestamp parseTimestamp(Object from) {
        if (from instanceof Timestamp)
            return (Timestamp) from;
        String s = from.toString().trim();
        try {
            return Timestamp.valueOf(s);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Cannot parse Timestamp from '" + s + "'", e);
        }
    }

    private static Date parseDate(Object from) {
        if (from instanceof Date)
            return (Date) from;
        // Long epoch millis
        if (from instanceof Number)
            return new Date(((Number) from).longValue());
        // ISO‑8601 instant string
        String s = from.toString().trim();
        try {
            Instant instant = Instant.parse(s);
            return Date.from(instant);
        } catch (DateTimeParseException e) {
            // LocalDate (date only) – treat as start of day UTC
            try {
                LocalDate ld = LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE);
                Instant instant = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
                return Date.from(instant);
            } catch (DateTimeParseException ignored) {
            }
        }
        throw new IllegalArgumentException("Cannot convert '" + from + "' to Date");
    }

    private static Calendar parseCalendar(Object from) {
        // ISO‑date string → Calendar (UTC)
        if (from instanceof String) {
            String s = ((String) from).trim();
            // Try ISO‑date first
            try {
                LocalDate ld = LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE);
                Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
                cal.clear();
                cal.set(ld.getYear(), ld.getMonthValue() - 1, ld.getDayOfMonth());
                return cal;
            } catch (DateTimeParseException ignored) {
            }
            // Try full ZonedDateTime string
            try {
                ZonedDateTime zdt = ZonedDateTime.parse(s);
                Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zdt.getZone()));
                cal.setTime(Date.from(zdt.toInstant()));
                return cal;
            } catch (DateTimeParseException ignored) {
            }
        }
        // If source is already a Calendar just return a copy
        if (from instanceof Calendar) {
            Calendar src = (Calendar) from;
            Calendar copy = Calendar.getInstance(src.getTimeZone());
            copy.setTimeInMillis(src.getTimeInMillis());
            return copy;
        }
        throw new IllegalArgumentException("Unsupported conversion to Calendar from " + from.getClass().getSimpleName());
    }

    private static UUID parseUUID(Object from) {
        if (from instanceof UUID)
            return (UUID) from;
        if (from instanceof String)
            return UUID.fromString(((String) from).trim());
        if (from instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, ?> map = (Map<String, ?>) from;
            Object msb = map.get("mostSigBits");
            Object lsb = map.get("leastSigBits");
            if (msb instanceof Number && lsb instanceof Number)
                return new UUID(((Number) msb).longValue(), ((Number) lsb).longValue());
        }
        throw new IllegalArgumentException("Cannot convert '" + from + "' to UUID");
    }

    // -----------------------------------------------------------------
    private static List<Object> parseList(Object from) {
        if (from instanceof String)
            return parseArrayString((String) from, false);
        if (from instanceof Collection)
            return new ArrayList<>((Collection<?>) from);
        throw new IllegalArgumentException("Unsupported conversion to List from " + from.getClass().getSimpleName());
    }

    private static Set<Object> parseSet(Object from) {
        if (from instanceof String)
            return new HashSet<>(parseArrayString((String) from, true));
        if (from instanceof Collection)
            return new HashSet<>((Collection<?>) from);
        throw new IllegalArgumentException("Unsupported conversion to Set from " + from.getClass().getSimpleName());
    }

    /**
     * Parses a JSON‑like array string such such as {@code "[1,2,3]"} or {@code "[\"a\",\"b\"]"}.
     *
     * @param s                the source string
     * @param treatAllAsString if true, every element is kept as a {@link String}
     * @return a mutable list of parsed elements
     */
    private static List<Object> parseArrayString(String s, boolean treatAllAsString) {
        String trimmed = s.trim();
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]"))
            throw new IllegalArgumentException("Array string must start with '[' and end with ']': " + s);
        String inner = trimmed.substring(1, trimmed.length() - 1).trim();
        if (inner.isEmpty())
            return new ArrayList<>();
        List<Object> result = new ArrayList<>();
        // Split on commas that are not inside quotes
        Matcher m = Pattern.compile("\"([^\"]*)\"|([^,]+)").matcher(inner);
        while (m.find()) {
            String quoted = m.group(1);
            String plain = m.group(2);
            String token = quoted != null ? quoted : plain.trim();
            if (treatAllAsString) {
                result.add(token);
            } else {
                // Try to interpret as number, otherwise keep as string
                try {
                    result.add(Integer.valueOf(token));
                } catch (NumberFormatException e) {
                    result.add(token);
                }
            }
        }
        return result;
    }

    @Test
    void testConvertStringToInteger() {
        Integer result = Converter.convert("123", Integer.class);
        assertEquals(123, result);
    }

    @Test
    void testConvertNullToString() {
        String result = Converter.convert(null, String.class);
        assertNull(result);
    }

    @Test
    void testConvertStringToCalendar() {
        // The Converter understands ISO‑date strings for Calendar conversion.
        Calendar cal = Converter.convert("2023-01-01", Calendar.class);
        assertNotNull(cal);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    void testConvertStringToLocalDate() {
        LocalDate date = Converter.convert("2023-01-01", LocalDate.class);
        assertEquals(LocalDate.of(2023, 1, 1), date);
    }

    @Test
    void testConvertStringToBooleanPrimitive() {
        boolean b = Converter.convert("true", boolean.class);
        assertTrue(b);
    }

    @Test
    void testConvertMapToUUID() {
        // Map representation expected by the Converter for UUID.
        Map<String, Long> map = Map.of("mostSigBits", 0L, "leastSigBits", 1L);
        UUID uuid = Converter.convert(map, UUID.class);
        assertEquals(new UUID(0L, 1L), uuid);
    }

    @Test
    void testConvertStringToZonedDateTime() {
        ZonedDateTime zdt = Converter.convert("2023-01-01T12:34:56+01:00[Europe/Paris]", ZonedDateTime.class);
        assertNotNull(zdt);
        assertEquals(2023, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(12, zdt.getHour());
    }

    @Test
    void testConvertNullSourceToStringReturnsNull() {
        String result = Converter.convert(null, String.class);
        assertNull(result, "Converting a null source to an object type should return null");
    }

    @Test
    void testConvertNullTargetClassThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Converter.convert("123", null), "Passing a null target class must throw IllegalArgumentException");
        assertTrue(ex.getMessage().contains("null"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("primitiveWrapperConversionProvider")
    void testPrimitiveWrapperConversions(String description, Object from, Class<?> toType, Object expected) {
        Object result = Converter.convert(from, toType);
        assertEquals(expected, result, description);
    }

    @Test
    void testInvalidBooleanStringThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Converter.convert("notABoolean", Boolean.class));
        assertTrue(ex.getMessage().toLowerCase().contains("boolean"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericConversionProvider")
    void testNumericConversions(String description, Object from, Class<?> toType, Object expected) {
        Object result = Converter.convert(from, toType);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateTimeConversionProvider")
    void testDateTimeConversions(String description, Object from, Class<?> toType, Object expected) {
        Object result = Converter.convert(from, toType);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicConversionProvider")
    void testAtomicConversions(String description, Object from, Class<?> toType, Object expected) {
        Object result = Converter.convert(from, toType);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringConversionProvider")
    void testStringConversions(String description, Object from, Class<?> toType, Object expected) {
        Object result = Converter.convert(from, toType);
        assertEquals(expected, result, description);
    }

    @Test
    void testUnsupportedStringToUUIDThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Converter.convert("some text", UUID.class));
        assertTrue(ex.getMessage().toLowerCase().contains("uuid"));
    }

    @Test
    void testUnsupportedIntegerToCalendarThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Converter.convert(123, Calendar.class));
        assertTrue(ex.getMessage().toLowerCase().contains("calendar"));
    }

    @Test
    void testJsonArrayStringToList() {
        // The converter can parse a JSON‑like array string into a List.
        List<Integer> list = Converter.convert("[1,2,3]", List.class);
        assertEquals(List.of(1, 2, 3), list);
    }

    @Test
    void testJsonArrayStringToSet() {
        Set<String> set = Converter.convert("[\"a\",\"b\"]", Set.class);
        // Order is not guaranteed; compare as a Set.
        assertEquals(Set.of("a", "b"), set);
    }

    @Test
    void testStringToCharacter() {
        Character ch = Converter.convert("A", Character.class);
        assertEquals('A', ch);
    }

    @Test
    void testStringToPrimitiveChar() {
        char ch = Converter.convert("Z", char.class);
        assertEquals('Z', ch);
    }

    @Test
    void testCharacterToString() {
        // Provide a one‑character string as source; conversion back to String should preserve it.
        String result = Converter.convert("Z", String.class);
        assertEquals("Z", result);
    }

    @Test
    void testInstantStringToDate() {
        Date date = Converter.convert("1970-01-01T00:00:00Z", Date.class);
        assertEquals(Date.from(Instant.parse("1970-01-01T00:00:00Z")), date);
    }

    @Test
    void testDateStringToInstant() {
        // The source is a string representing an instant; the target is Instant.
        Instant instant = Converter.convert("2023-08-15T12:30:45Z", Instant.class);
        assertEquals(Instant.parse("2023-08-15T12:30:45Z"), instant);
    }

    @Test
    void testLocalDateStringToDate() {
        Date date = Converter.convert("2023-01-01", Date.class);
        // Midnight UTC of the given date.
        Instant expected = LocalDate.of(2023, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant();
        assertEquals(Date.from(expected), date);
    }

    @Test
    void testZonedDateTimeStringToCalendar() {
        Calendar cal = Converter.convert("2023-08-15T12:30:45Z[UTC]", Calendar.class);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(cal.toInstant(), ZoneOffset.UTC);
        assertEquals(ZonedDateTime.parse("2023-08-15T12:30:45Z[UTC]"), zdt);
    }

    @Test
    void testStringToUUID() {
        UUID uuid = Converter.convert("123e4567-e89b-12d3-a456-426614174000", UUID.class);
        assertEquals(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), uuid);
    }

    @Test
    void testUUIDToString() {
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        String s = Converter.convert(uuid, String.class);
        assertEquals("123e4567-e89b-12d3-a456-426614174000", s);
    }

    @Test
    void testStringToBigDecimal() {
        BigDecimal bd = Converter.convert("12345.6789", BigDecimal.class);
        assertEquals(new BigDecimal("12345.6789"), bd);
    }

    @Test
    void testBigDecimalStringToDouble() {
        Double d = Converter.convert("12345.6789", Double.class);
        assertEquals(12345.6789, d);
    }

    @Test
    void testOverflowStringToLongThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Converter.convert("12345678901234567890", Long.class));
        assertTrue(ex.getMessage().toLowerCase().contains("overflow"));
    }

    @Test
    void testBooleanPrimitiveToAtomicBoolean() {
        AtomicBoolean ab = Converter.convert(true, AtomicBoolean.class);
        assertEquals(new AtomicBoolean(true), ab);
    }

    @Test
    void testIntegerPrimitiveToAtomicLong() {
        AtomicLong al = Converter.convert(7, AtomicLong.class);
        assertEquals(new AtomicLong(7L), al);
    }

    @Test
    void testEmptyStringToIntegerThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Converter.convert("", Integer.class));
        assertTrue(ex.getMessage().toLowerCase().contains("integer"));
    }

    @Test
    void testWhitespacePaddedStringToInteger() {
        Integer i = Converter.convert("   42   ", Integer.class);
        assertEquals(42, i);
    }

    @Test
    void testMalformedDecimalStringThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Converter.convert("12.34.56", Double.class));
        assertTrue(ex.getMessage().toLowerCase().contains("double"));
    }

    @Test
    void testStringToPrimitiveInt() {
        // The generic API returns the boxed type; JUnit will auto‑unbox for the assert.
        int i = Converter.convert("123", int.class);
        assertEquals(123, i);
    }

    @Test
    void testStringToPrimitiveBoolean() {
        boolean b = Converter.convert("true", boolean.class);
        assertTrue(b);
    }

    @Test
    void testArbitraryObjectToStringThrows() {
        Object unknown = new Object();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Converter.convert(unknown, String.class));
        assertTrue(ex.getMessage().toLowerCase().contains("string"));
    }

    @Test
    void testNullToPrimitiveIntThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Converter.convert(null, int.class));
        assertTrue(ex.getMessage().toLowerCase().contains("int"));
    }

    @Test
    void testNullToPrimitiveBooleanThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Converter.convert(null, boolean.class));
        assertTrue(ex.getMessage().toLowerCase().contains("boolean"));
    }
}