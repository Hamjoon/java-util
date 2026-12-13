package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToBoolean_Test {

    /**
     * Sources for all valid conversions (including the explicit null case).
     */
    private static Stream<Arguments> validBooleanConversions() {
        return Stream.of(// Simple true/false strings (case‑insensitive)
        Arguments.of("true", Boolean.TRUE), Arguments.of("FALSE", Boolean.FALSE), // Additional truthy/falsy literals
        Arguments.of("yes", Boolean.TRUE), Arguments.of("no", Boolean.FALSE), Arguments.of("1", Boolean.TRUE), Arguments.of("0", Boolean.FALSE), Arguments.of("on", Boolean.TRUE), Arguments.of("off", Boolean.FALSE), Arguments.of("Y", Boolean.TRUE), Arguments.of("n", Boolean.FALSE), Arguments.of("   true   ", Boolean.TRUE), Arguments.of("   FALSE   ", Boolean.FALSE), Arguments.of("+1", Boolean.TRUE), Arguments.of("-0", Boolean.FALSE), // Direct Boolean objects
        Arguments.of(Boolean.TRUE, Boolean.TRUE), Arguments.of(Boolean.FALSE, Boolean.FALSE), // Numeric primitives and wrappers
        Arguments.of(1, Boolean.TRUE), Arguments.of(0, Boolean.FALSE), Arguments.of(-5, Boolean.TRUE), Arguments.of(0.0, Boolean.FALSE), Arguments.of(3.14, Boolean.TRUE), // Numeric wrapper types
        Arguments.of(Long.valueOf(0L), Boolean.FALSE), Arguments.of(Long.valueOf(123L), Boolean.TRUE), Arguments.of(BigInteger.ZERO, Boolean.FALSE), Arguments.of(BigInteger.valueOf(42), Boolean.TRUE), Arguments.of(BigDecimal.ZERO, Boolean.FALSE), Arguments.of(BigDecimal.valueOf(-0.0001), Boolean.TRUE), Arguments.of(Short.valueOf((short) 0), Boolean.FALSE), Arguments.of(Short.valueOf((short) -7), Boolean.TRUE), Arguments.of(Byte.valueOf((byte) 0), Boolean.FALSE), Arguments.of(Byte.valueOf((byte) 5), Boolean.TRUE), Arguments.of(Float.valueOf(0.0f), Boolean.FALSE), Arguments.of(Float.valueOf(-2.5f), Boolean.TRUE), // Atomic types
        Arguments.of(new AtomicBoolean(true), Boolean.TRUE), Arguments.of(new AtomicBoolean(false), Boolean.FALSE), Arguments.of(new AtomicInteger(0), Boolean.FALSE), Arguments.of(new AtomicInteger(99), Boolean.TRUE), Arguments.of(new AtomicLong(0L), Boolean.FALSE), Arguments.of(new AtomicLong(-123L), Boolean.TRUE), // Character literals
        Arguments.of('T', Boolean.TRUE), Arguments.of('f', Boolean.FALSE), Arguments.of('1', Boolean.TRUE), Arguments.of('0', Boolean.FALSE), // Collections / arrays – empty vs non‑empty
        Arguments.of(Collections.emptyList(), Boolean.FALSE), Arguments.of(Arrays.asList(1, 2, 3), Boolean.TRUE), Arguments.of(new int[0], Boolean.FALSE), Arguments.of(new int[] { 1, 2, 3 }, Boolean.TRUE), Arguments.of(new String[0], Boolean.FALSE), Arguments.of(new String[] { "a" }, Boolean.TRUE), Arguments.of(Collections.emptySet(), Boolean.FALSE), Arguments.of(Collections.singleton("elem"), Boolean.TRUE), // Null input – tri‑state behaviour
        Arguments.of(null, null));
    }

    /**
     * Sources for all conversions that must raise {@link ConversionException}.
     */
//     private static Stream<Arguments> invalidBooleanConversions() {
//         return Stream.of(// Unrecognised strings
//         Arguments.of("maybe", ConversionException.class), Arguments.of("2", ConversionException.class), Arguments.of("", ConversionException.class), Arguments.of("   ", ConversionException.class), Arguments.of("\t\n", ConversionException.class), // Date / time types (unsupported)
//         Arguments.of(new Date(), ConversionException.class), Arguments.of(LocalDate.now(), ConversionException.class), Arguments.of(LocalDateTime.now(), ConversionException.class), Arguments.of(ZonedDateTime.now(), ConversionException.class), // Enum
//         Arguments.of(DayOfWeek.MONDAY, ConversionException.class), // Unsupported objects
//         Arguments.of(new File("/tmp/test.txt"), ConversionException.class), Arguments.of(Optional.of(true), ConversionException.class), Arguments.of(new AtomicReference<>(Boolean.TRUE), ConversionException.class), Arguments.of(UUID.randomUUID(), ConversionException.class), Arguments.of(new Object(), ConversionException.class), // Unsupported CharSequence implementations
//         Arguments.of(new StringBuilder("true"), ConversionException.class), Arguments.of(new StringBuffer("false"), ConversionException.class), // Unsupported array types
//         Arguments.of(new Boolean[] { Boolean.TRUE }, ConversionException.class), Arguments.of(new Object[] { new Object() }, ConversionException.class), // Unrecognised character
//         Arguments.of('x', ConversionException.class));
//     }

    @Test
    void convertNullReturnsNull() {
        // given
        Object input = null;
        // when
        Boolean result = Converter.convertToBoolean(input);
        // then
        assertNull(result, "Converting null should yield null");
    }

    @Test
    void convertBooleanPassesThrough() {
        // given
        Boolean trueVal = Boolean.TRUE;
        Boolean falseVal = Boolean.FALSE;
        // when
        Boolean resultTrue = Converter.convertToBoolean(trueVal);
        Boolean resultFalse = Converter.convertToBoolean(falseVal);
        // then
        assertEquals(Boolean.TRUE, resultTrue);
        assertEquals(Boolean.FALSE, resultFalse);
    }

    @Test
    void convertStringTrueFalseVariants() {
        // given
        String[] trueStrings = { "true", "TRUE", "True", "yes", "YES", "1", "on", "ON" };
        String[] falseStrings = { "false", "FALSE", "False", "no", "NO", "0", "off", "OFF" };
        // when / then
        for (String s : trueStrings) {
            assertEquals(Boolean.TRUE, Converter.convertToBoolean(s), "String '" + s + "' should be converted to Boolean.TRUE");
        }
        for (String s : falseStrings) {
            assertEquals(Boolean.FALSE, Converter.convertToBoolean(s), "String '" + s + "' should be converted to Boolean.FALSE");
        }
    }

    @Test
    void convertNumericZeroOne() {
        // given
        Integer one = 1;
        Integer zero = 0;
        Long longOne = 1L;
        Long longZero = 0L;
        Double doubleOne = 1.0;
        Double doubleZero = 0.0;
        BigDecimal bdOne = new BigDecimal("1");
        BigDecimal bdZero = new BigDecimal("0");
        BigInteger biOne = BigInteger.ONE;
        BigInteger biZero = BigInteger.ZERO;
        // when / then
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(one));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(zero));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(longOne));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(longZero));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(doubleOne));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(doubleZero));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(bdOne));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(bdZero));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(biOne));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(biZero));
    }

    @Test
    void convertAtomicBoolean() {
        // given
        AtomicBoolean atomicTrue = new AtomicBoolean(true);
        AtomicBoolean atomicFalse = new AtomicBoolean(false);
        // when
        Boolean resultTrue = Converter.convertToBoolean(atomicTrue);
        Boolean resultFalse = Converter.convertToBoolean(atomicFalse);
        // then
        assertEquals(Boolean.TRUE, resultTrue);
        assertEquals(Boolean.FALSE, resultFalse);
    }

    @Test
    void convertUnsupportedObjectReturnsNull() {
        // given
        Object unknown = new Object();
        // when
        Boolean result = Converter.convertToBoolean(unknown);
        // then
        assertNull(result, "Conversion of an unsupported type should return null");
    }

    /**
     * VALID CONVERSIONS – expected Boolean result (including null) **
     */
    @ParameterizedTest(name = "[{index}] convertToBoolean({0}) => {1}")
    @MethodSource("validBooleanConversions")
    void convertValid(Object input, Boolean expected) {
        assertEquals(expected, Converter.convertToBoolean(input));
    }

    /**
     * INVALID / UNSUPPORTED CONVERSIONS – expected ConversionException **
     */
    @ParameterizedTest(name = "[{index}] convertToBoolean({0}) throws {1}")
    @MethodSource("invalidBooleanConversions")
    void convertInvalid(Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToBoolean(input));
    }
}