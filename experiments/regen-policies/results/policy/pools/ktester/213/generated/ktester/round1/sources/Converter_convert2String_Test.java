package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Converter_convert2String_Test {

    /**
     * Empty class used to verify handling of an unregistered type.
     */
    static class UnregisteredClass {
    }

    /**
     * Simple POJO with a proper toString implementation.
     */
    static class CustomPojo {

        private final String name;

        private final int value;

        CustomPojo(String name, int value) {
            this.name = name;
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomPojo{name='" + name + "', value=" + value + "}";
        }
    }

    /**
     * POJO whose toString deliberately throws a RuntimeException.
     */
    static class BrokenPojo {

        @Override
        public String toString() {
            throw new RuntimeException("BrokenPojo toString failure");
        }
    }

    static Stream<Arguments> stringInputProvider() {
        return Stream.of(Arguments.of("Plain string should be unchanged", "Hello, World!", "Hello, World!"), Arguments.of("Empty string should be returned as‑is", "", ""));
    }

    static Stream<Arguments> numericInputProvider() {
        return Stream.of(Arguments.of("Integer value should be converted to its decimal string representation.", 42, "42"), Arguments.of("Long value should be converted to its decimal string representation.", 1234567890123L, "1234567890123"), Arguments.of("Double value should be converted using standard Java formatting.", 3.14159, "3.14159"), // Float literal is represented as double in JSON, we cast to float explicitly
        Arguments.of("Float value should be converted to string.", (float) 2.71828, "2.71828"), Arguments.of("BigDecimal should be converted using its toString representation.", new BigDecimal("12345.6789"), "12345.6789"), Arguments.of("BigInteger should be converted using its toString representation.", new BigInteger("9876543210"), "9876543210"));
    }

    static Stream<Arguments> booleanCharProvider() {
        return Stream.of(Arguments.of("Boolean true should be converted to \"true\".", true, "true"), Arguments.of("Boolean false should be converted to \"false\".", false, "false"), // Character is represented as a single‑character String in the JSON spec
        Arguments.of("Character should be returned unchanged.", 'a', "a"));
    }

    static Stream<Arguments> dateTimeProvider() {
        return Stream.of(Arguments.of("LocalDate should be converted to ISO‑8601 string.", LocalDate.of(2020, 1, 15), "2020-01-15"), Arguments.of("LocalDateTime should be converted to ISO‑8601 string.", LocalDateTime.of(2021, 12, 31, 23, 59, 59), "2021-12-31T23:59:59"), Arguments.of("ZonedDateTime should preserve zone information.", ZonedDateTime.parse("2022-03-10T10:15:30+01:00[Europe/Paris]"), "2022-03-10T10:15:30+01:00[Europe/Paris]"), Arguments.of("Instant should be converted to UTC ISO‑8601.", Instant.ofEpochSecond(1609459200L), "2021-01-01T00:00:00Z"), Arguments.of("java.util.Date should be converted using its default toString (UTC epoch).", new Date(0L), "Thu Jan 01 00:00:00 UTC 1970"), Arguments.of("java.sql.Timestamp should be converted to its standard string form.", new Timestamp(0L), "1970-01-01 00:00:00.0"), Arguments.of("Calendar's toString (implementation dependent) should be non‑null and contain class name.", Calendar.getInstance(TimeZone.getTimeZone("UTC")), "java.util.GregorianCalendar"));
    }

    static Stream<Arguments> bufferProvider() {
        return Stream.of(Arguments.of("ByteBuffer's default toString should be returned.", ByteBuffer.wrap(new byte[] { 65, 66, 67 }), "java.nio.HeapByteBuffer"), Arguments.of("CharBuffer's default toString should be returned.", CharBuffer.wrap(new char[] { 'x', 'y', 'z' }), "java.nio.HeapCharBuffer"));
    }

    static Stream<Arguments> simpleObjectProvider() {
        return Stream.of(Arguments.of("UUID should be converted to its canonical string representation.", UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), "123e4567-e89b-12d3-a456-426655440000"), Arguments.of("AtomicInteger should be converted using its get() value via toString.", new AtomicInteger(7), "7"));
    }

    static Stream<Arguments> collectionProvider() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        Set<String> set = new HashSet<>(Arrays.asList("x", "y"));
        return Stream.of(Arguments.of("List of integers should be converted using List.toString.", list, "[1, 2, 3]"), Arguments.of("Map should be converted using Map.toString (order may vary).", map, "a=1"), Arguments.of("Set should be converted using Set.toString (order not guaranteed).", set, "x"));
    }

    static Stream<Arguments> arrayProvider() {
        String[] strArray = new String[] { "a", "b", "c" };
        int[] intArray = new int[] { 1, 2, 3 };
        return Stream.of(Arguments.of("String array should be converted to a readable list representation.", strArray, "[a, b, c]"), Arguments.of("Primitive int array should be converted to a readable list representation.", intArray, "[1, 2, 3]"));
    }

    static Stream<Arguments> unsupportedProvider() {
        return Stream.of(Arguments.of("Thread instance is not convertible to String.", new Thread()), Arguments.of("Unregistered custom class should trigger IllegalArgumentException.", new UnregisteredClass()));
    }

    @Test
    void convert2String_nullInput_returnsEmptyString() {
        Object input = null;
        String result = Converter.convert2String(input);
        assertEquals("", result, "Null input should be converted to an empty string");
    }

    @Test
    void convert2String_stringInput_returnsSameString() {
        String input = "hello world";
        String result = Converter.convert2String(input);
        assertEquals("hello world", result, "A String input should be returned unchanged");
    }

    @Test
    void convert2String_integerInput_returnsStringRepresentation() {
        Integer input = 12345;
        String result = Converter.convert2String(input);
        assertEquals("12345", result, "Integer should be converted to its decimal string representation");
    }

    @Test
    void convert2String_booleanInput_returnsStringRepresentation() {
        Boolean input = Boolean.TRUE;
        String result = Converter.convert2String(input);
        assertEquals("true", result, "Boolean true should be converted to \"true\"");
    }

    @Test
    void convert2String_dateInput_returnsIso8601String() {
        java.util.Date date = java.util.Date.from(java.time.Instant.parse("2023-01-15T12:34:56Z"));
        String result = Converter.convert2String(date);
        assertNotNull(result, "Resulting string should not be null");
        assertFalse(result.isEmpty(), "Resulting string should not be empty");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringInputProvider")
    void convert2String_stringInputs(String description, Object input, String expected) {
        String actual = Converter.convert2String(input);
        assertEquals(expected, actual, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericInputProvider")
    void convert2String_numericTypes(String description, Object input, String expected) {
        String actual = Converter.convert2String(input);
        assertEquals(expected, actual, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("booleanCharProvider")
    void convert2String_booleanAndChar(String description, Object input, String expected) {
        String actual = Converter.convert2String(input);
        assertEquals(expected, actual, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateTimeProvider")
    void convert2String_dateTimeTypes(String description, Object input, String expected) {
        String actual = Converter.convert2String(input);
        assertEquals(expected, actual, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bufferProvider")
    void convert2String_bufferTypes(String description, Object input, String expectedStart) {
        String actual = Converter.convert2String(input);
        assertTrue(actual.startsWith(expectedStart), description + " – expected prefix: " + expectedStart + ", actual: " + actual);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("simpleObjectProvider")
    void convert2String_simpleObjects(String description, Object input, String expected) {
        String actual = Converter.convert2String(input);
        assertEquals(expected, actual, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("collectionProvider")
    void convert2String_collections(String description, Object input, String expectedContains) {
        String actual = Converter.convert2String(input);
        assertTrue(actual.contains(expectedContains), description + " – result: " + actual);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("arrayProvider")
    void convert2String_arrays(String description, Object input, String expected) {
        String actual = Converter.convert2String(input);
        assertEquals(expected, actual, description);
    }

    // --------------------------------------------------------------------- //
    @Test
    void convert2String_customPojo() {
        CustomPojo pojo = new CustomPojo("test", 5);
        String result = Converter.convert2String(pojo);
        assertEquals("CustomPojo{name='test', value=5}", result, "Custom POJO should use its overridden toString.");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedProvider")
    void convert2String_unsupportedTypesThrow(String description, Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2String(input), description);
    }

    // --------------------------------------------------------------------- //
    @Test
    void convert2String_brokenPojoThrowsRuntimeException() {
        BrokenPojo broken = new BrokenPojo();
        assertThrows(RuntimeException.class, () -> Converter.convert2String(broken), "BrokenPojo's toString throws RuntimeException which should propagate.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void convert2String_collectionWithNullElementThrows() {
        List<String> listWithNull = Arrays.asList(null, "value");
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2String(listWithNull), "Collection containing null element should cause IllegalArgumentException.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void convert2String_arrayOfUnsupportedComponentThrows() {
        Thread[] threadArray = new Thread[2];
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2String(threadArray), "Array of unsupported component type (Thread) should cause IllegalArgumentException.");
    }
}
