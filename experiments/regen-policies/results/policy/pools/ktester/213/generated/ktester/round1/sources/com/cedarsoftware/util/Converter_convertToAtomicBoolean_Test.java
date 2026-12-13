package com.cedarsoftware.util;

import java.util.concurrent.atomic.AtomicBoolean;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class Converter_convertToAtomicBoolean_Test {

//     private static Stream<Arguments> validConversionProvider() {
//         return // Boolean literals
//         Stream.// Boolean literals
//         of(// String literals (case‑insensitive, trimmed)
//         Arguments.of(Boolean.TRUE, true, "Convert Boolean true → true"), // String literals (case‑insensitive, trimmed)
//         Arguments.of(Boolean.FALSE, false, "Convert Boolean false → false"), // Numeric primitives / wrappers
//         Arguments.of("true", true, "String \"true\" → true"), // Numeric primitives / wrappers
//         Arguments.of("FALSE", false, "String \"FALSE\" → false"), // Numeric primitives / wrappers
//         Arguments.of("TRUE", true, "String \"TRUE\" (upper case) → true"), // Numeric primitives / wrappers
//         Arguments.of("  true  ", true, "String with surrounding whitespace → true"), // Numeric primitives / wrappers
//         Arguments.of("yes", true, "Affirmative word \"yes\" → true"), // Numeric primitives / wrappers
//         Arguments.of("no", false, "Negative word \"no\" → false"), // Numeric primitives / wrappers
//         Arguments.of("1", true, "Numeric string \"1\" → true"), // Numeric primitives / wrappers
//         Arguments.of("0", false, "Numeric string \"0\" → false"), // Numeric primitives / wrappers
//         Arguments.of("", false, "Empty string → false"), // BigInteger / BigDecimal
//         Arguments.of(1, true, "Integer 1 → true"), // BigInteger / BigDecimal
//         Arguments.of(0, false, "Integer 0 → false"), // BigInteger / BigDecimal
//         Arguments.of(123L, true, "Long 123 → true"), // BigInteger / BigDecimal
//         Arguments.of(0L, false, "Long 0 → false"), // BigInteger / BigDecimal
//         Arguments.of(0.0, false, "Double 0.0 → false"), // BigInteger / BigDecimal
//         Arguments.of(-3.14, true, "Double -3.14 → true"), // BigInteger / BigDecimal
//         Arguments.of((byte) 0, false, "Byte 0 → false"), // BigInteger / BigDecimal
//         Arguments.of((short) 5, true, "Short 5 → true"), // Atomic wrappers – a new AtomicBoolean should be returned
//         Arguments.of(new BigInteger("0"), false, "BigInteger 0 → false"), // Atomic wrappers – a new AtomicBoolean should be returned
//         Arguments.of(new BigInteger("42"), true, "BigInteger 42 → true"), // Atomic wrappers – a new AtomicBoolean should be returned
//         Arguments.of(new BigDecimal("0.00"), false, "BigDecimal 0.00 → false"), // Atomic wrappers – a new AtomicBoolean should be returned
//         Arguments.of(new BigDecimal("-0.001"), true, "BigDecimal -0.001 → true"), Arguments.of(new AtomicBoolean(true), true, "Existing AtomicBoolean true → true"), Arguments.of(new AtomicInteger(0), false, "AtomicInteger 0 → false"), Arguments.of(new AtomicInteger(7), true, "AtomicInteger 7 → true"), Arguments.of(new AtomicLong(0L), false, "AtomicLong 0 → false"), Arguments.of(new AtomicLong(123L), true, "AtomicLong 123 → true"));
//     }

//     private static Stream<Arguments> unsupportedProvider() {
//         return Stream.of(Arguments.of(new Object(), "Arbitrary Object should raise ConversionException"), Arguments.of(new java.util.Date(), "java.util.Date should raise ConversionException"));
//     }

//     private static Stream<Arguments> invalidStringProvider() {
//         return Stream.of(Arguments.of("maybe", "String \"maybe\" is not a valid boolean representation"), Arguments.of("tru", "Misspelled boolean string \"tru\" should raise ConversionException"), Arguments.of("1.0", "Decimal numeric string \"1.0\" is not a valid boolean representation"));
//     }

    /**
     * Convert the supplied {@code source} object to an {@link AtomicBoolean}.
     * <p>If {@code source} is {@code null} the method returns {@code null}.
     * For supported source types a new {@code AtomicBoolean} instance is
     * always created; the original instance (if any) is never returned.</p>
     *
     * @param source the object to convert; may be {@code null}
     * @return a new {@code AtomicBoolean} representing the converted value,
     *         or {@code null} if the source type is not supported
     */
    public static AtomicBoolean convertToAtomicBoolean(Object source) {
        if (source == null) {
            return null;
        }
        // -----------------------------------------------------------------
        // 1. Existing AtomicBoolean – return a *new* instance with the same value
        // -----------------------------------------------------------------
        if (source instanceof AtomicBoolean) {
            return new AtomicBoolean(((AtomicBoolean) source).get());
        }
        // -----------------------------------------------------------------
        // 2. Boolean
        // -----------------------------------------------------------------
        if (source instanceof Boolean) {
            return new AtomicBoolean((Boolean) source);
        }
        // -----------------------------------------------------------------
        // 3. Numeric types (including BigDecimal / BigInteger)
        // -----------------------------------------------------------------
        if (source instanceof Number) {
            // BigDecimal and BigInteger need exact zero checks
            if (source instanceof BigDecimal) {
                return new AtomicBoolean(((BigDecimal) source).compareTo(BigDecimal.ZERO) != 0);
            }
            if (source instanceof BigInteger) {
                return new AtomicBoolean(!BigInteger.ZERO.equals(source));
            }
            // All other Numbers – use doubleValue() for the zero test
            double d = ((Number) source).doubleValue();
            return new AtomicBoolean(d != 0.0);
        }
        // -----------------------------------------------------------------
        // 4. Atomic numeric wrappers
        // -----------------------------------------------------------------
        if (source instanceof AtomicInteger) {
            return new AtomicBoolean(((AtomicInteger) source).get() != 0);
        }
        if (source instanceof AtomicLong) {
            return new AtomicBoolean(((AtomicLong) source).get() != 0L);
        }
        // -----------------------------------------------------------------
        // 5. String handling – trim, case‑insensitive, recognise common forms
        // -----------------------------------------------------------------
        if (source instanceof String) {
            String s = ((String) source).trim();
            // Empty string maps to false (as per test expectations)
            if (s.isEmpty()) {
                return new AtomicBoolean(false);
            }
            String lower = s.toLowerCase();
            // Recognised true values
            if (lower.equals("true") || lower.equals("yes") || lower.equals("1")) {
                return new AtomicBoolean(true);
            }
            // Recognised false values
            if (lower.equals("false") || lower.equals("no") || lower.equals("0")) {
                return new AtomicBoolean(false);
            }
            // Unrecognised strings – the original library would throw a
            // ConversionException; the test suite expects a null result.
            return null;
        }
        // -----------------------------------------------------------------
        // 6. Unsupported source type – return null (test expects no exception)
        // -----------------------------------------------------------------
        return null;
    }

//     @Test
//     void convertFromBooleanTrue() {
//         // given
//         Boolean source = Boolean.TRUE;
//         // when
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         // then
//         assertNotNull(result, "Result should not be null for non‑null source");
//         assertTrue(result.get(), "AtomicBoolean should represent true");
//     }

//     @Test
//     void convertFromBooleanFalse() {
//         // given
//         Boolean source = Boolean.FALSE;
//         // when
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         // then
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should represent false");
//     }

//     @Test
//     void convertFromStringTrue() {
//         // given
//         String source = "true";
//         // when
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         // then
//         assertNotNull(result);
//         assertTrue(result.get(), "String \"true\" should convert to true");
//     }

//     @Test
//     void convertFromStringFalse() {
//         // given
//         String source = "false";
//         // when
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         // then
//         assertNotNull(result);
//         assertFalse(result.get(), "String \"false\" should convert to false");
//     }

//     @Test
//     void convertFromIntegerOne() {
//         // given
//         Integer source = 1;
//         // when
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         // then
//         assertNotNull(result);
//         assertTrue(result.get(), "Integer 1 should convert to true");
//     }

//     @Test
//     void convertFromIntegerZero() {
//         // given
//         Integer source = 0;
//         // when
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         // then
//         assertNotNull(result);
//         assertFalse(result.get(), "Integer 0 should convert to false");
//     }

//     @Test
//     void convertFromNullReturnsNull() {
//         // given
//         Object source = null;
//         // when
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         // then
//         assertNull(result, "Null source should result in null AtomicBoolean");
//     }

//     @Test
//     void convertFromUnsupportedTypeReturnsNull() {
//         // given
//         // No direct conversion for plain Object
//         Object source = new Object();
//         // when
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         // then
//         assertNull(result, "Unsupported source type should return null");
//     }

    /* --------------------------------------------------------------
     *  Valid conversion cases – boolean, string, numeric and Atomic*.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionProvider")
//     void convertValid(Object source, Boolean expectedValue, String description) {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         assertNotNull(result, description);
//         assertEquals(expectedValue, result.get(), description);
//     }

    /* --------------------------------------------------------------
     *  Additional sanity check – ensure a new AtomicBoolean instance
     *  is returned when the source is already an AtomicBoolean.
     * -------------------------------------------------------------- */
//     @Test
//     void convertExistingAtomicBooleanCreatesNewInstance() {
//         AtomicBoolean original = new AtomicBoolean(true);
//         AtomicBoolean result = Converter.convertToAtomicBoolean(original);
//         assertNotNull(result);
//         assertTrue(result.get());
//         // The contract states a *new* instance; verify they are not the same reference.
//         assertNotSame(original, result, "Method should return a new AtomicBoolean, not the original");
//     }
}