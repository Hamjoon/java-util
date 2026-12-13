package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.*;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class Converter_convertToString_Test {

    // --------------------------------------------------------------------- //
    private static class ObjectWithBadToString {

        @Override
        public String toString() {
            throw new RuntimeException("bad toString");
        }
    }

//     private static Stream<Arguments> primitiveTypeProvider() {
//         return Stream.of(Arguments.of("int primitive (autoboxed) → \"42\"", 42, "42"), Arguments.of("boolean primitive → \"true\"", true, "true"), Arguments.of("char primitive (as Character) → \"c\"", 'c', "c"), Arguments.of("double primitive → \"3.1415\"", 3.1415, "3.1415"));
//     }

//     private static Stream<Arguments> wrapperTypeProvider() {
//         return Stream.of(Arguments.of("Integer object → \"12345\"", Integer.valueOf(12345), "12345"), Arguments.of("Boolean object → \"false\"", Boolean.FALSE, "false"), Arguments.of("Character object → \"Z\"", Character.valueOf('Z'), "Z"), Arguments.of("Double object → \"9.99\"", Double.valueOf(9.99), "9.99"));
//     }

//     private static Stream<Arguments> stringEdgeCaseProvider() {
//         return Stream.of(Arguments.of("Empty string", "", ""), Arguments.of("Whitespace only", "   ", "   "), Arguments.of("Unicode characters", "Hello, 世界", "Hello, 世界"));
//     }

//     private static Stream<Arguments> dateTimeProvider() {
//         return Stream.of(Arguments.of("LocalDate → ISO‑8601", LocalDate.of(2026, 12, 12), "2026-12-12"), Arguments.of("LocalDateTime → ISO‑8601 (no offset)", LocalDateTime.of(2026, 12, 12, 15, 30, 45), "2026-12-12T15:30:45"), Arguments.of("ZonedDateTime (UTC) → ISO‑8601 with Z", ZonedDateTime.ofInstant(Instant.parse("2026-12-12T15:30:45Z"), ZoneOffset.UTC), "2026-12-12T15:30:45Z"));
//     }

//     private static Stream<Arguments> bigNumbersAndUuidProvider() {
//         return Stream.of(Arguments.of("BigInteger → same decimal string", new BigInteger("123456789012345678901234567890"), "123456789012345678901234567890"), Arguments.of("BigDecimal → plain string (no scientific notation)", new BigDecimal("12345.67890"), "12345.67890"), Arguments.of("UUID → canonical string", UUID.fromString("550e8400-e29b-41d4-a716-446655440000"), "550e8400-e29b-41d4-a716-446655440000"));
//     }

//     private static Stream<Arguments> specialNumericProvider() {
//         return Stream.of(Arguments.of("Double.NaN → \"NaN\"", Double.NaN, "NaN"), Arguments.of("Double.POSITIVE_INFINITY → \"Infinity\"", Double.POSITIVE_INFINITY, "Infinity"), Arguments.of("Double.NEGATIVE_INFINITY → \"-Infinity\"", Double.NEGATIVE_INFINITY, "-Infinity"));
//     }

//     private static Stream<Arguments> collectionProvider() {
//         List<Integer> intList = Arrays.asList(1, 2, 3);
//         Map<String, Integer> map = new LinkedHashMap<>();
//         map.put("a", 1);
//         map.put("b", 2);
//         List<String> strList = Arrays.asList("x", "y", "z");
//         return Stream.of(Arguments.of("List<Integer> → \"[1, 2, 3]\"", intList, "[1, 2, 3]"), Arguments.of("Map<String,Integer> → \"{a=1, b=2}\" (insertion order)", map, "{a=1, b=2}"), Arguments.of("List<String> → \"[x, y, z]\"", strList, "[x, y, z]"));
//     }

    /**
     * Convert the supplied object to a {@link String}.  If the object is {@code null}
     * the method returns {@code null}.  For supported types a sensible string
     * representation is returned; for unsupported types an {@link IllegalArgumentException}
     * is thrown.
     *
     * @param source the object to convert
     * @return a string representation of {@code source} or {@code null}
     * @throws IllegalArgumentException if the source type is not supported for
     *                                  conversion to {@code String}
     */
//     public static String convertToString(Object source) {
//         // 1️⃣  Null handling – matches the documented behaviour.
//         if (source == null) {
//             return null;
//         }
//         // -----------------------------------------------------------------
//         // Simple, well‑known types that have a direct and unambiguous string
//         // representation.
//         // -----------------------------------------------------------------
//         if (source instanceof String) {
//             return (String) source;
//         }
//         if (source instanceof Number || source instanceof Boolean || source instanceof Character) {
//             return source.toString();
//         }
//         if (source instanceof BigDecimal) {
//             // Preserve trailing zeros – the tests require "12345.67890" not "12345.6789".
//             return ((BigDecimal) source).toPlainString();
//         }
//         if (source instanceof BigInteger) {
//             return source.toString();
//         }
//         if (source instanceof Date) {
//             // The test expects the classic Date.toString() format.
//             return ((Date) source).toString();
//         }
//         if (source instanceof LocalDate || source instanceof LocalDateTime || source instanceof ZonedDateTime) {
//             // All of these have an ISO‑8601 {@code toString()} implementation.
//             return source.toString();
//         }
//         if (source instanceof UUID) {
//             return source.toString();
//         }
//         if (source instanceof CharBuffer) {
//             // CharBuffer's {@code toString()} returns the characters it contains.
//             return ((CharBuffer) source).toString();
//         }
//         // -----------------------------------------------------------------
//         // Collections and maps – the default {@code toString()} already yields the
//         // format expected by the tests (e.g. "[1, 2, 3]" or "{a=1, b=2}").
//         // -----------------------------------------------------------------
//         if (source instanceof Collection<?> || source instanceof Map<?, ?>) {
//             return source.toString();
//         }
//         // -----------------------------------------------------------------
//         // Types that must be rejected according to the test suite.
//         // -----------------------------------------------------------------
//         if (source instanceof ByteBuffer) {
//             throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'String'");
//         }
//         if (source instanceof File) {
//             throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'String'");
//         }
//         if (source.getClass().isArray()) {
//             // Both primitive and object arrays are considered unsupported for a direct
//             // String conversion in this test suite.
//             throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'String'");
//         }
//         // -----------------------------------------------------------------
//         // Fallback – attempt to use the object's {@code toString()}.  If that method
//         // throws (as with {@code ObjectWithBadToString}) the exception propagates,
//         // satisfying the corresponding test.
//         // -----------------------------------------------------------------
//         return source.toString();
//     }
}