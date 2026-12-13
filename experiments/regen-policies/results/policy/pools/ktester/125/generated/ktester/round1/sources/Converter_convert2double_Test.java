package com.cedarftware.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.time.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Converter_convert2double_Test {

//     private static Stream<Arguments> validConversionProvider() {
//         return Stream.of(Arguments.of("Integer (123)", 123, 123.0), Arguments.of("Double object (123.456)", 123.456, 123.456), Arguments.of("Numeric String \"789.01\"", "789.01", 789.01), Arguments.of("Boolean true → 1.0", true, 1.0), Arguments.of("Boolean false → 0.0", false, 0.0), Arguments.of("BigDecimal \"10.5\"", new BigDecimal("10.5"), 10.5), Arguments.of("BigInteger \"42\"", new BigInteger("42"), 42.0), Arguments.of("LocalDate 2023‑01‑01 → epoch seconds", LocalDate.of(2023, 1, 1), 1672531200.0), Arguments.of("Map with \"_v\" key", Map.of("_v", "77.77"), 77.77));
//     }

//     private static Stream<Arguments> invalidConversionProvider() {
//         return Stream.of(// Unsupported plain Object
//         Arguments.of("Unsupported plain Object", new Object(), IllegalArgumentException.class), // Non‑numeric String
//         Arguments.of("Non‑numeric String", "non-numeric string", NumberFormatException.class), // Empty String
//         Arguments.of("Empty String", "", NumberFormatException.class), // Whitespace only String
//         Arguments.of("Whitespace String", "   ", NumberFormatException.class), // Character (unsupported)
//         Arguments.of("Character 'a'", 'a', IllegalArgumentException.class), // LocalDateTime (unsupported for primitive double)
//         Arguments.of("LocalDateTime", LocalDateTime.of(2023, 1, 1, 12, 34, 56), IllegalArgumentException.class), // ZonedDateTime (unsupported)
//         Arguments.of("ZonedDateTime", ZonedDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.UTC), IllegalArgumentException.class), // UUID (unsupported)
//         Arguments.of("UUID", UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), IllegalArgumentException.class), // ByteBuffer (unsupported)
//         Arguments.of("ByteBuffer", ByteBuffer.allocate(4), IllegalArgumentException.class));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionProvider")
//     void testValidConversions(String description, Object input, double expected) {
//         double actual = Converter.instance.convert2double(input);
//         org.junit.jupiter.api.Assertions.assertEquals(expected, actual, 1e-12, () -> "Conversion failed for case: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidConversionProvider")
//     void testInvalidConversions(String description, Object input, Class<? extends Throwable> expectedException) {
//         org.junit.jupiter.api.Assertions.assertThrows(expectedException, () -> Converter.instance.convert2double(input), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
//     }
}