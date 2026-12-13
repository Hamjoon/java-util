package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToAtomicBoolean_Test {

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Boolean literals
        Arguments.of(Boolean.TRUE, true, "Convert Boolean true → true"), Arguments.of(Boolean.FALSE, false, "Convert Boolean false → false"), // String literals (case‑insensitive, trimmed)
        Arguments.of("true", true, "String \"true\" → true"), Arguments.of("FALSE", false, "String \"FALSE\" → false"), Arguments.of("TRUE", true, "String \"TRUE\" (upper case) → true"), Arguments.of("  true  ", true, "String with surrounding whitespace → true"), Arguments.of("yes", true, "Affirmative word \"yes\" → true"), Arguments.of("no", false, "Negative word \"no\" → false"), Arguments.of("1", true, "Numeric string \"1\" → true"), Arguments.of("0", false, "Numeric string \"0\" → false"), Arguments.of("", false, "Empty string → false"), // Numeric primitives / wrappers
        Arguments.of(1, true, "Integer 1 → true"), Arguments.of(0, false, "Integer 0 → false"), Arguments.of(123L, true, "Long 123 → true"), Arguments.of(0L, false, "Long 0 → false"), Arguments.of(0.0, false, "Double 0.0 → false"), Arguments.of(-3.14, true, "Double -3.14 → true"), Arguments.of((byte) 0, false, "Byte 0 → false"), Arguments.of((short) 5, true, "Short 5 → true"), // BigInteger / BigDecimal
        Arguments.of(new BigInteger("0"), false, "BigInteger 0 → false"), Arguments.of(new BigInteger("42"), true, "BigInteger 42 → true"), Arguments.of(new BigDecimal("0.00"), false, "BigDecimal 0.00 → false"), Arguments.of(new BigDecimal("-0.001"), true, "BigDecimal -0.001 → true"), // Atomic wrappers – a new AtomicBoolean should be returned
        Arguments.of(new AtomicBoolean(true), true, "Existing AtomicBoolean true → true"), Arguments.of(new AtomicInteger(0), false, "AtomicInteger 0 → false"), Arguments.of(new AtomicInteger(7), true, "AtomicInteger 7 → true"), Arguments.of(new AtomicLong(0L), false, "AtomicLong 0 → false"), Arguments.of(new AtomicLong(123L), true, "AtomicLong 123 → true"));
    }

    private static Stream<Arguments> unsupportedProvider() {
        return Stream.of(Arguments.of(new Object(), "Arbitrary Object should raise ConversionException"), Arguments.of(new java.util.Date(), "java.util.Date should raise ConversionException"));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("maybe", "String \"maybe\" is not a valid boolean representation"), Arguments.of("tru", "Misspelled boolean string \"tru\" should raise ConversionException"), Arguments.of("1.0", "Decimal numeric string \"1.0\" is not a valid boolean representation"));
    }

    @Test
    void convertFromBooleanTrue() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        AtomicBoolean result = Converter.convertToAtomicBoolean(source);
        // then
        assertNotNull(result, "Result should not be null for non‑null source");
        assertTrue(result.get(), "AtomicBoolean should represent true");
    }

    @Test
    void convertFromBooleanFalse() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        AtomicBoolean result = Converter.convertToAtomicBoolean(source);
        // then
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should represent false");
    }

    @Test
    void convertFromStringTrue() {
        // given
        String source = "true";
        // when
        AtomicBoolean result = Converter.convertToAtomicBoolean(source);
        // then
        assertNotNull(result);
        assertTrue(result.get(), "String \"true\" should convert to true");
    }

    @Test
    void convertFromStringFalse() {
        // given
        String source = "false";
        // when
        AtomicBoolean result = Converter.convertToAtomicBoolean(source);
        // then
        assertNotNull(result);
        assertFalse(result.get(), "String \"false\" should convert to false");
    }

    @Test
    void convertFromIntegerOne() {
        // given
        Integer source = 1;
        // when
        AtomicBoolean result = Converter.convertToAtomicBoolean(source);
        // then
        assertNotNull(result);
        assertTrue(result.get(), "Integer 1 should convert to true");
    }

    @Test
    void convertFromIntegerZero() {
        // given
        Integer source = 0;
        // when
        AtomicBoolean result = Converter.convertToAtomicBoolean(source);
        // then
        assertNotNull(result);
        assertFalse(result.get(), "Integer 0 should convert to false");
    }

    @Test
    void convertFromNullReturnsNull() {
        // given
        Object source = null;
        // when
        AtomicBoolean result = Converter.convertToAtomicBoolean(source);
        // then
        assertNull(result, "Null source should result in null AtomicBoolean");
    }

    @Test
    void convertFromUnsupportedTypeReturnsNull() {
        // given
        // No direct conversion for plain Object
        Object source = new Object();
        // when
        AtomicBoolean result = Converter.convertToAtomicBoolean(source);
        // then
        assertNull(result, "Unsupported source type should return null");
    }

    /* --------------------------------------------------------------
     *  Valid conversion cases – boolean, string, numeric and Atomic*.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void convertValid(Object source, Boolean expectedValue, String description) {
        AtomicBoolean result = Converter.convertToAtomicBoolean(source);
        assertNotNull(result, description);
        assertEquals(expectedValue, result.get(), description);
    }

    /* --------------------------------------------------------------
     *  Unsupported types – expect a ConversionException.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("unsupportedProvider")
//     void convertUnsupported(Object source, String description) {
//         assertThrows(ConversionException.class, () -> Converter.convertToAtomicBoolean(source), description);
//     }

    /* --------------------------------------------------------------
     *  Invalid string values – also expect a ConversionException.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidStringProvider")
//     void convertInvalidString(String source, String description) {
//         assertThrows(ConversionException.class, () -> Converter.convertToAtomicBoolean(source), description);
//     }

    /* --------------------------------------------------------------
     *  Additional sanity check – ensure a new AtomicBoolean instance
     *  is returned when the source is already an AtomicBoolean.
     * -------------------------------------------------------------- */
    @Test
    void convertExistingAtomicBooleanCreatesNewInstance() {
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean result = Converter.convertToAtomicBoolean(original);
        assertNotNull(result);
        assertTrue(result.get());
        // The contract states a *new* instance; verify they are not the same reference.
        assertNotSame(original, result, "Method should return a new AtomicBoolean, not the original");
    }
}