package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convert_2_Test {

    // -----------------------------------------------------------------
    static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(// from = null, toType = String.class -> expect null result
        Arguments.of(null, String.class, null), // from = "some text", toType = null -> expect IllegalArgumentException
        Arguments.of("some text", null, IllegalArgumentException.class));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> stringToNumericProvider() {
        return Stream.of(Arguments.of("123", Integer.class, 123), Arguments.of("-456", Long.class, -456L), Arguments.of("   78   ", Short.class, (short) 78), Arguments.of("2147483647", Integer.class, 2147483647), Arguments.of("2147483648", Integer.class, NumberFormatException.class), Arguments.of("abc", Integer.class, NumberFormatException.class), Arguments.of("12.34", Long.class, NumberFormatException.class));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> numericToStringProvider() {
        return Stream.of(Arguments.of(42, String.class, "42"), Arguments.of(3.14159, String.class, "3.14159"), Arguments.of(0.0, String.class, "0.0"), Arguments.of(1234567890123456789L, String.class, "1234567890123456789"));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> dateTimeProvider() {
        return Stream.of(// ISO‑8601 LocalDateTime string
        Arguments.of("2023-04-01T12:30:45", LocalDateTime.class, "2023-04-01T12:30:45"), // ISO‑8601 LocalDate string
        Arguments.of("2023-04-01", LocalDate.class, "2023-04-01"), // epoch millis to java.util.Date
        Arguments.of(1680341445000L, Date.class, 1680341445000L), // ISO‑8601 UTC timestamp to ZonedDateTime
        Arguments.of("2023-04-01T12:30:45Z", ZonedDateTime.class, "2023-04-01T12:30:45Z[UTC]"), // Invalid date string -> IllegalArgumentException
        Arguments.of("not-a-date", Date.class, IllegalArgumentException.class));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> booleanProvider() {
        return Stream.of(Arguments.of("true", Boolean.class, true), Arguments.of("FALSE", Boolean.class, false), Arguments.of(1, Boolean.class, true), Arguments.of(0, Boolean.class, false), Arguments.of("yes", Boolean.class, IllegalArgumentException.class));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of(10, AtomicInteger.class, Map.of("atomicInteger", 10)), Arguments.of(true, AtomicBoolean.class, Map.of("atomicBoolean", true)), Arguments.of(1234567890123L, AtomicLong.class, Map.of("atomicLong", 1234567890123L)));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> unsupportedProvider() {
        return Stream.of(Arguments.of("550e8400-e29b-41d4-a716-446655440000", UUID.class, IllegalArgumentException.class), Arguments.of(Map.of("key", "value"), Integer.class, IllegalArgumentException.class));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> specialFloatProvider() {
        return Stream.of(Arguments.of("NaN", Double.class, Double.NaN), Arguments.of("Infinity", Double.class, Double.POSITIVE_INFINITY), Arguments.of("-Infinity", Double.class, Double.NEGATIVE_INFINITY), Arguments.of(Double.NaN, String.class, "NaN"));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> enumProvider() {
        return Stream.of(Arguments.of("MONDAY", DayOfWeek.class, DayOfWeek.MONDAY), Arguments.of("invalid", DayOfWeek.class, IllegalArgumentException.class));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> collectionProvider() {
        return Stream.of(// List<Integer> -> Set<Integer>
        Arguments.of(Arrays.asList(1, 2, 3), Set.class, Set.of(1, 2, 3)), // Empty List -> List
        Arguments.of(Collections.emptyList(), List.class, Collections.emptyList()), // List<String> -> ArrayList
        Arguments.of(Arrays.asList("a", "b", "c"), ArrayList.class, List.of("a", "b", "c")));
    }

    /**
     * Verify that a {@link java.util.Date} instance is correctly converted to a {@link Calendar}.
     */
    @Test
    void convert_Date_to_Calendar() {
        // given
        Date now = new Date();
        // when
        Calendar cal = Converter.convert(now, Calendar.class);
        // then
        assertNotNull(cal, "Conversion should produce a non‑null Calendar");
        assertEquals(now.getTime(), cal.getTimeInMillis(), "Calendar time should match the original Date time");
    }

    /**
     * Verify that a numeric timestamp (Long) is converted to a Calendar with the same epoch millis.
     */
    @Test
    void convert_Long_to_Calendar() {
        // given
        long epochMillis = System.currentTimeMillis();
        // when
        Calendar cal = Converter.convert(epochMillis, Calendar.class);
        // then
        assertNotNull(cal);
        assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar should represent the same instant as the supplied long value");
    }

    /**
     * Verify that converting {@code null} returns {@code null} for reference target types.
     */
    @Test
    void convert_Null_to_Calendar_returnsNull() {
        // given
        Object source = null;
        // when
        Calendar result = Converter.convert(source, Calendar.class);
        // then
        assertNull(result, "Converting null to Calendar should return null");
    }

    /**
     * Verify that the convenience method {@code convertToCalendar} delegates to the generic convert method.
     */
    @Test
    void convertToCalendar_delegatesToConvert() {
        // given
        Date date = new Date();
        // when
        Calendar viaStatic = Converter.convertToCalendar(date);
        Calendar viaGeneric = Converter.convert(date, Calendar.class);
        // then
        assertNotNull(viaStatic);
        assertEquals(viaGeneric.getTimeInMillis(), viaStatic.getTimeInMillis(), "convertToCalendar should produce the same result as the generic convert method");
    }

    @ParameterizedTest(name = "Null handling: convert({0}, {1})")
    @MethodSource("nullHandlingProvider")
    void convert_NullHandling(Object from, Class<?> toType, Object expected) {
        if (expected == null) {
            assertNull(Converter.convert(from, toType), "Converting null source should return null for reference target types");
        } else if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert(from, toType), "Expected exception for invalid parameters");
        }
    }

    @ParameterizedTest(name = "String to numeric: convert(\"{0}\", {1})")
    @MethodSource("stringToNumericProvider")
    void convert_StringToNumeric(String from, Class<?> toType, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert(from, toType), "Expected exception for invalid numeric conversion");
        } else {
            Object result = Converter.convert(from, toType);
            assertEquals(expected, result, "Numeric conversion result does not match expected value");
        }
    }

    @ParameterizedTest(name = "Numeric to String: convert({0}, String)")
    @MethodSource("numericToStringProvider")
    void convert_NumericToString(Object from, Class<?> toType, String expected) {
        Object result = Converter.convert(from, toType);
        assertEquals(expected, result, "Conversion of numeric value to String produced unexpected result");
    }

    @ParameterizedTest(name = "Date/Time conversion: convert({0}, {1})")
    @MethodSource("dateTimeProvider")
    void convert_DateTime(Object from, Class<?> toType, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert(from, toType), "Expected exception for invalid date/time conversion");
            return;
        }
        Object result = Converter.convert(from, toType);
        assertNotNull(result, "Result of date/time conversion should not be null");
        if (toType == LocalDateTime.class) {
            LocalDateTime expectedLdt = LocalDateTime.parse((String) expected);
            assertEquals(expectedLdt, result);
        } else if (toType == LocalDate.class) {
            LocalDate expectedLd = LocalDate.parse((String) expected);
            assertEquals(expectedLd, result);
        } else if (toType == ZonedDateTime.class) {
            ZonedDateTime expectedZdt = ZonedDateTime.parse((String) expected);
            assertEquals(expectedZdt, result);
        } else if (toType == Date.class) {
            long expectedMillis = (Long) expected;
            Date date = (Date) result;
            assertEquals(expectedMillis, date.getTime(), "Date conversion should match the supplied epoch milliseconds");
        } else {
            fail("Unsupported target type in date/time test");
        }
    }

    @ParameterizedTest(name = "Boolean conversion: convert({0}, Boolean)")
    @MethodSource("booleanProvider")
    void convert_ToBoolean(Object from, Class<?> toType, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert(from, toType), "Expected exception for invalid boolean conversion");
        } else {
            Object result = Converter.convert(from, toType);
            assertEquals(expected, result, "Boolean conversion result does not match expected value");
        }
    }

    @ParameterizedTest(name = "Atomic conversion: convert({0}, {1})")
    @MethodSource("atomicProvider")
    void convert_ToAtomic(Object from, Class<?> toType, Map<String, Object> expectedMap) {
        Object result = Converter.convert(from, toType);
        assertNotNull(result, "Atomic conversion should not return null");
        if (toType == AtomicInteger.class) {
            AtomicInteger ai = (AtomicInteger) result;
            assertEquals(expectedMap.get("atomicInteger"), ai.get());
        } else if (toType == AtomicBoolean.class) {
            AtomicBoolean ab = (AtomicBoolean) result;
            assertEquals(expectedMap.get("atomicBoolean"), ab.get());
        } else if (toType == AtomicLong.class) {
            AtomicLong al = (AtomicLong) result;
            assertEquals(expectedMap.get("atomicLong"), al.get());
        } else {
            fail("Unexpected atomic target type");
        }
    }

    @ParameterizedTest(name = "Unsupported conversion: convert({0}, {1})")
    @MethodSource("unsupportedProvider")
    void convert_Unsupported(Object from, Class<?> toType, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert(from, toType), "Unsupported conversion should raise IllegalArgumentException");
    }

    @ParameterizedTest(name = "Special floating‑point: convert({0}, {1})")
    @MethodSource("specialFloatProvider")
    void convert_SpecialFloatingPoint(Object from, Class<?> toType, Object expected) {
        Object result = Converter.convert(from, toType);
        assertNotNull(result, "Result should not be null");
        if (expected instanceof Double) {
            double expectedDouble = (Double) expected;
            double actual = ((Double) result).doubleValue();
            if (Double.isNaN(expectedDouble)) {
                assertTrue(Double.isNaN(actual), "Expected NaN");
            } else {
                assertEquals(expectedDouble, actual, "Floating‑point conversion mismatch");
            }
        } else {
            // Expected is a String representation
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "Enum conversion: convert({0}, DayOfWeek)")
    @MethodSource("enumProvider")
    void convert_ToEnum(String from, Class<?> toType, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert(from, toType), "Invalid enum name should raise IllegalArgumentException");
        } else {
            Object result = Converter.convert(from, toType);
            assertEquals(expected, result, "Enum conversion did not produce the expected constant");
        }
    }

    @ParameterizedTest(name = "Collection conversion: convert({0}, {1})")
    @MethodSource("collectionProvider")
    void convert_Collections(Object from, Class<?> toType, Object expected) {
        Object result = Converter.convert(from, toType);
        assertNotNull(result, "Collection conversion result should not be null");
        if (toType == Set.class) {
            assertTrue(result instanceof Set, "Result should be a Set");
            assertEquals(expected, result);
        } else if (toType == List.class) {
            assertTrue(result instanceof List, "Result should be a List");
            assertEquals(expected, result);
        } else if (toType == ArrayList.class) {
            assertTrue(result instanceof ArrayList, "Result should be an ArrayList");
            // Compare content ignoring concrete type specifics
            assertEquals(expected, result);
        } else {
            fail("Unexpected collection target type");
        }
    }
}
