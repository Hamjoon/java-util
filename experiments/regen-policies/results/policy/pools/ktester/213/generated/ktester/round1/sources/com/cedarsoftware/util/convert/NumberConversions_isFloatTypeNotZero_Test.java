import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_isFloatTypeNotZero_Test {

    /**
     * Shared {@link Converter} instance used by all test cases.
     */
//     private static Converter converter;

    /**
     * Real converter used for identity / default conversion scenarios.
     */
//     private static Converter realConverter;

    class CheckedConversionException extends Exception {

        CheckedConversionException(String msg) {
            super(msg);
        }
    }

    /**
     * Simple holder for parameterized‑test data.
     */
    private static final class TestCase {

        final Object from;

//         final Converter converter;

        final boolean expected;

        final String description;

//         TestCase(Object from, Converter converter, boolean expected, String description) {
            this.from = from;
            this.converter = converter;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

//     class CheckedConversionException extends Exception {

        CheckedConversionException(String msg) {
            super(msg);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions has a public no‑arg constructor; using the default options.
//         converter = new Converter(new ConverterOptions());
//         realConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
        realConverter = null;
    }

    /* ------------------------------- Zero numeric values ------------------------------- */
    private static Stream<TestCase> zeroNumericProvider() {
        return Stream.of(new TestCase(0, realConverter, false, "Integer zero should be converted to double 0.0, resulting in false."), new TestCase(0.0, realConverter, false, "Double zero should be converted to double 0.0, resulting in false."), new TestCase(0.0F, realConverter, false, "Float zero should be converted to double 0.0, resulting in false."), new TestCase(new BigDecimal("0"), realConverter, false, "BigDecimal zero should be converted to double 0.0, resulting in false."), new TestCase("0", realConverter, false, "String \"0\" should be parsed to double 0.0, resulting in false."));
    }

    /* ------------------------------- Non‑zero numeric values ------------------------------- */
    private static Stream<TestCase> nonZeroNumericProvider() {
        return Stream.of(new TestCase(1, realConverter, true, "Integer 1 should be converted to double 1.0, which is not zero."), new TestCase(-5, realConverter, true, "Negative integer -5 converts to double -5.0, not zero."), new TestCase(1234567890123456789L, realConverter, true, "Long value far beyond int range converts to a non‑zero double."), new TestCase(new BigDecimal("0.0001"), realConverter, true, "Small positive BigDecimal should become a non‑zero double."), new TestCase(new BigInteger("-42"), realConverter, true, "Negative BigInteger converts to a non‑zero double."), new TestCase("3.14", realConverter, true, "String representation of a float should parse to double 3.14, not zero."));
    }

    /* ------------------------------- Special floating‑point values ------------------------------- */
    private static Stream<TestCase> specialFloatProvider() {
        return Stream.of(new TestCase(Double.NaN, realConverter, true, "NaN compared to zero yields true because NaN != 0."), new TestCase(Float.NaN, realConverter, true, "Float NaN is also not equal to zero after conversion."), new TestCase(Double.POSITIVE_INFINITY, realConverter, true, "Positive infinity is not zero."), new TestCase(Float.NEGATIVE_INFINITY, realConverter, true, "Negative infinity (float) is not zero."));
    }

    /* ------------------------------- Null and invalid inputs ------------------------------- */
    private static Stream<TestCase> nullAndInvalidProvider() {
        return Stream.of(new TestCase(null, realConverter, false, "Null input is treated as zero by toDouble, resulting in false."), new TestCase("not a number", realConverter, false, "Non‑numeric string cannot be parsed; toDouble returns 0, so result is false."), new TestCase(new Object(), realConverter, false, "Unsupported object type yields 0.0 conversion, resulting in false."));
    }

//     @Test
//     void integerFiveIsNotZero() {
//         assertTrue(NumberConversions.isFloatTypeNotZero(5, converter), "Integer 5 should be considered non‑zero");
//     }

//     @Test
//     void doublePositiveIsNotZero() {
//         assertTrue(NumberConversions.isFloatTypeNotZero(3.14, converter), "Double 3.14 should be considered non‑zero");
//     }

//     @Test
//     void floatPositiveIsNotZero() {
//         assertTrue(NumberConversions.isFloatTypeNotZero(2.5F, converter), "Float 2.5 should be considered non‑zero");
//     }

//     @Test
//     void bigDecimalNonZeroIsNotZero() {
//         BigDecimal bd = new BigDecimal("0.0001");
//         assertTrue(NumberConversions.isFloatTypeNotZero(bd, converter), "Non‑zero BigDecimal should be considered non‑zero");
//     }

//     @Test
//     void numericStringIsNotZero() {
//         assertTrue(NumberConversions.isFloatTypeNotZero("7.89", converter), "String \"7.89\" should be converted to a non‑zero double");
//     }

//     @Test
//     void integerZeroIsZero() {
//         assertFalse(NumberConversions.isFloatTypeNotZero(0, converter), "Integer 0 should be considered zero");
//     }

//     @Test
//     void doubleZeroIsZero() {
//         assertFalse(NumberConversions.isFloatTypeNotZero(0.0, converter), "Double 0.0 should be considered zero");
//     }

//     @Test
//     void floatZeroIsZero() {
//         assertFalse(NumberConversions.isFloatTypeNotZero(0.0F, converter), "Float 0.0f should be considered zero");
//     }

//     @Test
//     void bigDecimalZeroIsZero() {
//         BigDecimal zero = BigDecimal.ZERO;
//         assertFalse(NumberConversions.isFloatTypeNotZero(zero, converter), "BigDecimal.ZERO should be considered zero");
//     }

//     @Test
//     void numericStringZeroIsZero() {
//         assertFalse(NumberConversions.isFloatTypeNotZero("0", converter), "String \"0\" should be converted to zero");
//     }

//     @Test
//     void nullIsZero() {
//         assertFalse(NumberConversions.isFloatTypeNotZero(null, converter), "null should be treated as zero for numeric conversion");
//     }

//     @ParameterizedTest(name = "[Zero] {index}: {0}")
//     @MethodSource("zeroNumericProvider")
//     void testZeroNumericValues(TestCase tc) {
//         boolean result = NumberConversions.isFloatTypeNotZero(tc.from, tc.converter);
//         assertEquals(tc.expected, result, tc.description);
//     }

//     @ParameterizedTest(name = "[NonZero] {index}: {0}")
//     @MethodSource("nonZeroNumericProvider")
//     void testNonZeroNumericValues(TestCase tc) {
//         boolean result = NumberConversions.isFloatTypeNotZero(tc.from, tc.converter);
//         assertEquals(tc.expected, result, tc.description);
//     }

//     @ParameterizedTest(name = "[Special] {index}: {0}")
//     @MethodSource("specialFloatProvider")
//     void testSpecialFloatingPointValues(TestCase tc) {
//         boolean result = NumberConversions.isFloatTypeNotZero(tc.from, tc.converter);
//         assertEquals(tc.expected, result, tc.description);
//     }

//     @ParameterizedTest(name = "[Invalid] {index}: {0}")
//     @MethodSource("nullAndInvalidProvider")
//     void testNullAndInvalidInputs(TestCase tc) {
//         boolean result = NumberConversions.isFloatTypeNotZero(tc.from, tc.converter);
//         assertEquals(tc.expected, result, tc.description);
//     }

//     @Test
//     void customConverterMultiplyByTwo_nonZero() {
//         // Converter that multiplies any numeric input by two before conversion.
//         Converter multiplyByTwo = mock(Converter.class);
//         when(multiplyByTwo.convert(eq(5), eq(Double.class))).thenReturn(10.0);
//         when(multiplyByTwo.convert(eq(0), eq(Double.class))).thenReturn(0.0);
//         assertTrue(NumberConversions.isFloatTypeNotZero(5, multiplyByTwo), "Custom converter doubles the value (5 → 10), which is not zero.");
//         assertFalse(NumberConversions.isFloatTypeNotZero(0, multiplyByTwo), "Zero remains zero after custom conversion, still false.");
//     }

//     @Test
//     void customConverterStringMinusOne_behaviour() {
//         // Converter that parses a string to double and subtracts one.
//         Converter stringMinusOne = mock(Converter.class);
//         when(stringMinusOne.convert(eq("7.5"), eq(Double.class))).thenReturn(6.5);
//         when(stringMinusOne.convert(eq("1.0"), eq(Double.class))).thenReturn(0.0);
//         assertTrue(NumberConversions.isFloatTypeNotZero("7.5", stringMinusOne), "Converter parses string to double and subtracts 1 (7.5 → 6.5), non‑zero.");
//         assertFalse(NumberConversions.isFloatTypeNotZero("1.0", stringMinusOne), "Converter parses \"1.0\" to 1.0 and subtracts 1 → 0.0, resulting in false.");
//     }

//     @Test
//     void converterThrowsRuntimeException_isPropagated() {
//         Converter exceptionThrower = mock(Converter.class);
//         when(exceptionThrower.convert(any(), eq(Double.class))).thenThrow(new RuntimeException("boom"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> NumberConversions.isFloatTypeNotZero(42, exceptionThrower), "The supplied Converter throws a RuntimeException; it should propagate.");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void converterThrowsCheckedConversionException_isPropagated() {
//         // Simulate a checked exception coming from the converter.
//         class CheckedConversionException extends Exception {
// 
//             CheckedConversionException(String msg) {
//                 super(msg);
//             }
//         }
//         Converter checkedExceptionThrower = mock(Converter.class);
//         when(checkedExceptionThrower.convert(any(), eq(Double.class))).thenThrow(new CheckedConversionException("checked boom"));
//         Exception ex = assertThrows(RuntimeException.class, () -> NumberConversions.isFloatTypeNotZero("123", checkedExceptionThrower), "Checked ConversionException should surface (wrapped) as RuntimeException.");
//         assertTrue(ex.getCause() instanceof CheckedConversionException);
//     }

//     @Test
//     void uuidUnsupportedSource_causesClassCastException() {
//         UUID uuid = new UUID(0L, 0L);
//         // Using the real default converter – the internal toDouble will attempt a cast and fail.
//         assertThrows(ClassCastException.class, () -> NumberConversions.isFloatTypeNotZero(uuid, NumberConversions_isFloatTypeNotZero_Test.realConverter), "UUID is not a type that toDouble can handle; should throw ClassCastException.");
//     }

//     @Test
//     void malformedString_causesNumberFormatException() {
//         // Real converter will attempt to parse the string and fail.
//         assertThrows(NumberFormatException.class, () -> NumberConversions.isFloatTypeNotZero("12.34.56", NumberConversions_isFloatTypeNotZero_Test.realConverter), "Malformed numeric string should trigger NumberFormatException.");
//         assertThrows(NumberFormatException.class, () -> NumberConversions.isFloatTypeNotZero("-", NumberConversions_isFloatTypeNotZero_Test.realConverter), "String containing only a sign cannot be parsed, resulting in NumberFormatException.");
//     }

//     @Test
//     void nullConverterArgument_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.isFloatTypeNotZero(5, null), "Passing a null Converter should result in NullPointerException.");
//     }
}