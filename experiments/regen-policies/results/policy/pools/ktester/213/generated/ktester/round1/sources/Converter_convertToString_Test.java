package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToString_Test {

    // --------------------------------------------------------------------- //
    private static class ObjectWithBadToString {

        @Override
        public String toString() {
            throw new RuntimeException("bad toString");
        }
    }

    private static Stream<Arguments> primitiveTypeProvider() {
        return Stream.of(Arguments.of("int primitive (autoboxed) → \"42\"", 42, "42"), Arguments.of("boolean primitive → \"true\"", true, "true"), Arguments.of("char primitive (as Character) → \"c\"", 'c', "c"), Arguments.of("double primitive → \"3.1415\"", 3.1415, "3.1415"));
    }

    private static Stream<Arguments> wrapperTypeProvider() {
        return Stream.of(Arguments.of("Integer object → \"12345\"", Integer.valueOf(12345), "12345"), Arguments.of("Boolean object → \"false\"", Boolean.FALSE, "false"), Arguments.of("Character object → \"Z\"", Character.valueOf('Z'), "Z"), Arguments.of("Double object → \"9.99\"", Double.valueOf(9.99), "9.99"));
    }

    private static Stream<Arguments> stringEdgeCaseProvider() {
        return Stream.of(Arguments.of("Empty string", "", ""), Arguments.of("Whitespace only", "   ", "   "), Arguments.of("Unicode characters", "Hello, 世界", "Hello, 世界"));
    }

    private static Stream<Arguments> dateTimeProvider() {
        return Stream.of(Arguments.of("LocalDate → ISO‑8601", LocalDate.of(2026, 12, 12), "2026-12-12"), Arguments.of("LocalDateTime → ISO‑8601 (no offset)", LocalDateTime.of(2026, 12, 12, 15, 30, 45), "2026-12-12T15:30:45"), Arguments.of("ZonedDateTime (UTC) → ISO‑8601 with Z", ZonedDateTime.ofInstant(Instant.parse("2026-12-12T15:30:45Z"), ZoneOffset.UTC), "2026-12-12T15:30:45Z"));
    }

    private static Stream<Arguments> bigNumbersAndUuidProvider() {
        return Stream.of(Arguments.of("BigInteger → same decimal string", new BigInteger("123456789012345678901234567890"), "123456789012345678901234567890"), Arguments.of("BigDecimal → plain string (no scientific notation)", new BigDecimal("12345.67890"), "12345.67890"), Arguments.of("UUID → canonical string", UUID.fromString("550e8400-e29b-41d4-a716-446655440000"), "550e8400-e29b-41d4-a716-446655440000"));
    }

    private static Stream<Arguments> specialNumericProvider() {
        return Stream.of(Arguments.of("Double.NaN → \"NaN\"", Double.NaN, "NaN"), Arguments.of("Double.POSITIVE_INFINITY → \"Infinity\"", Double.POSITIVE_INFINITY, "Infinity"), Arguments.of("Double.NEGATIVE_INFINITY → \"-Infinity\"", Double.NEGATIVE_INFINITY, "-Infinity"));
    }

    private static Stream<Arguments> collectionProvider() {
        List<Integer> intList = Arrays.asList(1, 2, 3);
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        List<String> strList = Arrays.asList("x", "y", "z");
        return Stream.of(Arguments.of("List<Integer> → \"[1, 2, 3]\"", intList, "[1, 2, 3]"), Arguments.of("Map<String,Integer> → \"{a=1, b=2}\" (insertion order)", map, "{a=1, b=2}"), Arguments.of("List<String> → \"[x, y, z]\"", strList, "[x, y, z]"));
    }

    @Test
    void convertToString_nullInput_returnsNull() {
        // given
        Object input = null;
        // when
        String result = Converter.convertToString(input);
        // then
        assertNull(result, "Converting null should return null");
    }

    @Test
    void convertToString_StringInput_returnsSameString() {
        // given
        String input = "Hello, World!";
        // when
        String result = Converter.convertToString(input);
        // then
        assertEquals(input, result, "String input should be returned unchanged");
    }

    @Test
    void convertToString_IntegerInput_returnsStringRepresentation() {
        // given
        Integer input = 12345;
        // when
        String result = Converter.convertToString(input);
        // then
        assertEquals("12345", result);
    }

    @Test
    void convertToString_BooleanInput_returnsStringRepresentation() {
        // given
        Boolean input = Boolean.TRUE;
        // when
        String result = Converter.convertToString(input);
        // then
        assertEquals("true", result);
    }

    @Test
    void convertToString_UUIDInput_returnsStandardStringForm() {
        // given
        UUID uuid = UUID.randomUUID();
        // when
        String result = Converter.convertToString(uuid);
        // then
        assertEquals(uuid.toString(), result);
    }

    @Test
    void convertToString_BigDecimalInput_returnsPlainString() {
        // given
        BigDecimal input = new BigDecimal("12345.6789");
        // when
        String result = Converter.convertToString(input);
        // then
        assertEquals("12345.6789", result);
    }

    @Test
    void convertToString_DateInput_returnsDateToString() {
        // given
        // epoch
        Date date = new Date(0L);
        // Converter uses Date's toString for String conversion
        String expected = date.toString();
        // when
        String result = Converter.convertToString(date);
        // then
        assertEquals(expected, result);
    }

    @Test
    void convertToString_LocalDateInput_returnsISO8601String() {
        // given
        LocalDate localDate = LocalDate.of(2023, 1, 15);
        // ISO‑8601 format
        String expected = localDate.toString();
        // when
        String result = Converter.convertToString(localDate);
        // then
        assertEquals(expected, result);
    }

    // ---------- Primitive Types ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("primitiveTypeProvider")
    void convertToString_PrimitiveTypes(String description, Object input, String expected) {
        String result = Converter.convertToString(input);
        assertEquals(expected, result, description);
    }

    // ---------- Wrapper Types ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("wrapperTypeProvider")
    void convertToString_WrapperTypes(String description, Object input, String expected) {
        String result = Converter.convertToString(input);
        assertEquals(expected, result, description);
    }

    // ---------- String Edge Cases ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringEdgeCaseProvider")
    void convertToString_StringEdgeCases(String description, String input, String expected) {
        String result = Converter.convertToString(input);
        assertEquals(expected, result, description);
    }

    // ---------- Date and Time Types ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("dateTimeProvider")
    void convertToString_DateAndTimeTypes(String description, Object input, String expected) {
        String result = Converter.convertToString(input);
        assertEquals(expected, result, description);
    }

    // ---------- Big Numbers and UUID ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("bigNumbersAndUuidProvider")
    void convertToString_BigNumbersAndUuid(String description, Object input, String expected) {
        String result = Converter.convertToString(input);
        assertEquals(expected, result, description);
    }

    // ---------- Special Numeric Values ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("specialNumericProvider")
    void convertToString_SpecialNumericValues(String description, Double input, String expected) {
        String result = Converter.convertToString(input);
        assertEquals(expected, result, description);
    }

    // ---------- Collections ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("collectionProvider")
    void convertToString_Collections(String description, Object input, String expected) {
        String result = Converter.convertToString(input);
        assertEquals(expected, result, description);
    }

    // ---------- CharBuffer ----------
    @Test
    void convertToString_CharBufferInput_returnsSameString() {
        CharBuffer buffer = CharBuffer.wrap("Hello Buffer");
        String result = Converter.convertToString(buffer);
        assertEquals("Hello Buffer", result);
    }

    // ---------- Unsupported Type ----------
    @Test
    void convertToString_UnsupportedType_throwsIllegalArgumentException() {
        java.io.File file = new java.io.File("/tmp/test.txt");
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToString(file), "Converting an unsupported type should throw IllegalArgumentException");
    }

    // ---------- Array Input ----------
    @Test
    void convertToString_PrimitiveArray_throwsIllegalArgumentException() {
        int[] intArray = new int[] { 1, 2, 3 };
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToString(intArray), "Primitive array conversion should fail with IllegalArgumentException");
    }

    @Test
    void convertToString_ObjectArray_throwsIllegalArgumentException() {
        String[] strArray = new String[] { "a", "b", "c" };
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToString(strArray), "Object array conversion should fail with IllegalArgumentException");
    }

    // ---------- ByteBuffer Input ----------
    @Test
    void convertToString_ByteBufferInput_throwsIllegalArgumentException() {
        ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[] { 0x01, 0x02, 0x03 });
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToString(byteBuffer), "ByteBuffer conversion should fail with IllegalArgumentException");
    }

    // ---------- Faulty toString Implementation ----------
    @Test
    void convertToString_ObjectWithBadToString_propagatesRuntimeException() {
        Object bad = new ObjectWithBadToString();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> Converter.convertToString(bad), "Exception from faulty toString should be propagated");
        assertEquals("bad toString", ex.getMessage());
    }

    // ---------- Null Inside Collection ----------
    @Test
    void convertToString_CollectionWithNullElement_returnsStringWithNull() {
        List<Object> list = new ArrayList<>();
        list.add(null);
        list.add("value");
        String result = Converter.convertToString(list);
        assertEquals("[null, value]", result, "Collection containing null should be represented as \"[null, value]\"");
    }
}
