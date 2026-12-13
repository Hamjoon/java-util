package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.stream.Stream;

class OffsetDateTimeConversions_toMap_Test {

    private Converter converter;

    /**
     * Converter that always returns the constant string "converted-value".
     */
//     static final class ConstantConverter extends Converter {

        ConstantConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> targetClass) {
//             return "converted-value";
//         }
    }

    /**
     * Converter that appends "|converted" to any incoming {@link String}.
     */
//     static final class AppendSuffixConverter extends Converter {

        AppendSuffixConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> targetClass) {
//             return (source instanceof String) ? source + "|converted" : source;
//         }
    }

    /**
     * Converter that always returns {@code null}.
     */
//     static final class NullReturningConverter extends Converter {

        NullReturningConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> targetClass) {
//             return null;
//         }
    }

    /**
     * Converter that throws a {@link RuntimeException} when invoked.
     */
//     static final class RuntimeExceptionThrowingConverter extends Converter {

        RuntimeExceptionThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> targetClass) {
//             throw new RuntimeException("Intentional runtime exception");
//         }
    }

    /**
     * Converter that throws a checked exception wrapped in a {@link RuntimeException}.
     */
//     static final class CheckedExceptionThrowingConverter extends Converter {

        CheckedExceptionThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> targetClass) {
//             try {
//                 throw new Exception("Checked exception");
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         }
    }

    /**
     * Simple concrete subclass of the abstract {@link ConverterOptions}.
     */
//     static class SimpleConverterOptions extends ConverterOptions {
    }

    @BeforeEach
    void setupBeforeEach() {
        // No need to create a real Converter for these tests; we pass {@code null} explicitly.
        converter = null;
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Supplies all test scenarios described in the JSON specification.
     */
    static Stream<Arguments> toMapScenarios() {
        return Stream.of(// ----- basic functionality -------------------------------------------------
        Arguments.of("Both from and converter are null", null, null, null, null), Arguments.of("OffsetDateTime string with null converter", "2023-05-15T10:20:30+02:00", null, null, "2023-05-15T10:20:30+02:00"), Arguments.of("Plain String with null converter", "some random string", null, null, "some random string"), Arguments.of("String already representing an offset‑date‑time, null converter", "2022-12-31T23:59:59-05:00", null, null, "2022-12-31T23:59:59-05:00"), // ----- additional scenarios ------------------------------------------------
        Arguments.of("Real OffsetDateTime instance, null converter", OffsetDateTime.parse("2023-01-01T12:34:56+03:00"), null, null, "2023-01-01T12:34:56+03:00"), Arguments.of("java.util.Date epoch, null converter", new Date(0L), null, null, "1970-01-01T00:00:00Z"), Arguments.of("Unsupported type (Integer), null converter", 12345, null, null, null), Arguments.of("Null from with null converter (should produce null value)", null, null, null, null), // ----- exception scenarios -------------------------------------------------
        Arguments.of("Impossible date (Feb 30) – expect DateTimeParseException", "2023-02-30T12:00:00+01:00", null, DateTimeParseException.class, null), Arguments.of("Completely malformed string – expect DateTimeParseException", "not-a-date-time", null, DateTimeParseException.class, null), Arguments.of("Unexpected object type leading to ClassCastException", new Object(), null, ClassCastException.class, null));
    }

    @Test
    void toMap_WithNonNullObject_ReturnsMapContainingStringValue() {
        // GIVEN
        String source = "hello world";
        // WHEN
        Map<String, Object> result = OffsetDateTimeConversions.toMap(source, null);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.OFFSET_DATE_TIME), "Map should contain the OFFSET_DATE_TIME key");
        assertEquals(source, result.get(MapConversions.OFFSET_DATE_TIME), "Value associated with the key should be the original string");
    }

    @Test
    void toMap_WithNullObject_ReturnsMapContainingNullValue() {
        // GIVEN
        Object source = null;
        // WHEN
        Map<String, Object> result = OffsetDateTimeConversions.toMap(source, null);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.OFFSET_DATE_TIME), "Map should contain the OFFSET_DATE_TIME key");
        assertNull(result.get(MapConversions.OFFSET_DATE_TIME), "Value associated with the key should be null when source is null");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("toMapScenarios")
    void toMap_VariousScenarios(String description, Object from, Converter converter, Class<? extends Throwable> expectedException, String expectedMapValue) {
        if (expectedException != null) {
            // Exception is expected – verify propagation.
            assertThrows(expectedException, () -> OffsetDateTimeConversions.toMap(from, converter), "Expected exception of type " + expectedException.getSimpleName());
            return;
        }
        // Normal (non‑exceptional) execution.
        Map<String, Object> result = OffsetDateTimeConversions.toMap(from, converter);
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map must contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.OFFSET_DATE_TIME), "Map must contain the key defined in MapConversions.OFFSET_DATE_TIME");
        Object actualValue = result.get(MapConversions.OFFSET_DATE_TIME);
        assertEquals(expectedMapValue, actualValue, () -> "Map value mismatch for scenario: " + description);
    }
}