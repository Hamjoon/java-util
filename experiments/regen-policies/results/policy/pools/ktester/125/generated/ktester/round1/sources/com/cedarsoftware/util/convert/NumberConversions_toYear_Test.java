package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Year;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toYear_Test {

    // Converter is required by the signature but not used by the method.
    private Converter converter;

    /**
     * Number subclass whose {@code shortValue()} throws {@link IllegalStateException}.
     */
    private static final class FaultyNumberIllegalState extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            return 0f;
        }

        @Override
        public double doubleValue() {
            return 0d;
        }

        @Override
        public short shortValue() {
            throw new IllegalStateException("shortValue failure");
        }

        @Override
        public byte byteValue() {
            return 0;
        }
    }

    /**
     * Number subclass whose {@code shortValue()} throws {@link ArithmeticException}.
     */
    private static final class FaultyNumberArithmetic extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            return 0f;
        }

        @Override
        public double doubleValue() {
            return 0d;
        }

        @Override
        public short shortValue() {
            throw new ArithmeticException("shortValue arithmetic error");
        }

        @Override
        public byte byteValue() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

//     static Stream<Arguments> validNumberConversions() {
//         Year result = NumberConversions.toYear(from, converter);
//         assertEquals(expected, result, description);
//     }

//     static Stream<Arguments> invalidSourceTypes() {
//         assertThrows(expectedException, () -> NumberConversions.toYear(from, converter), description);
//     }

//     static Stream<Arguments> shortBoundaryValues() {
//         Year result = NumberConversions.toYear(from, converter);
//         assertEquals(expected, result, description);
//     }

//     static Stream<Arguments> overflowWrapBehavior() {
//         Year result = NumberConversions.toYear(from, converter);
//         assertEquals(expected, result, description);
//     }

//     static Stream<Arguments> specialFloatingValues() {
//         Year result = NumberConversions.toYear(from, converter);
//         assertEquals(expected, result, description);
//     }

//     static Stream<Arguments> otherNumberSubclasses() {
//         Year result = NumberConversions.toYear(from, converter);
//         assertEquals(expected, result, description);
//     }

    static Stream<Arguments> faultyNumberCases() {
        return Stream.of(arguments(new FaultyNumberIllegalState(), IllegalStateException.class, "Number implementation whose shortValue() throws IllegalStateException should propagate that exception."), arguments(new FaultyNumberArithmetic(), ArithmeticException.class, "Number implementation whose shortValue() throws ArithmeticException should propagate that exception."));
    }

    @Test
    void toYear_fromInteger_returnsCorrectYear() {
        Integer source = 2023;
        Year result = NumberConversions.toYear(source, converter);
        assertEquals(Year.of(2023), result);
    }

    @Test
    void toYear_fromShort_returnsCorrectYear() {
        Short source = 1999;
        Year result = NumberConversions.toYear(source, converter);
        assertEquals(Year.of(1999), result);
    }

    @Test
    void toYear_fromLong_returnsCorrectYear() {
        Long source = 1985L;
        Year result = NumberConversions.toYear(source, converter);
        assertEquals(Year.of(1985), result);
    }

    @Test
    void toYear_fromDouble_truncatesFractionalPart() {
        Double source = 2022.987;
        Year result = NumberConversions.toYear(source, converter);
        // shortValue() truncates toward zero, so 2022.987 becomes 2022.
        assertEquals(Year.of(2022), result);
    }

    @Test
    void toYear_fromBigDecimal_truncatesFractionalPart() {
        BigDecimal source = new BigDecimal("2005.75");
        Year result = NumberConversions.toYear(source, converter);
        assertEquals(Year.of(2005), result);
    }

    @Test
    void toYear_fromBigInteger_returnsCorrectYear() {
        BigInteger source = new BigInteger("1970");
        Year result = NumberConversions.toYear(source, converter);
        assertEquals(Year.of(1970), result);
    }

    @Test
    void toYear_fromByte_returnsCorrectYear() {
        Byte source = (byte) 1965;
        Year result = NumberConversions.toYear(source, converter);
        assertEquals(Year.of(1965), result);
    }

    @Test
    void toYear_nonNumber_throwsClassCastException() {
        Object source = "not a number";
        assertThrows(ClassCastException.class, () -> NumberConversions.toYear(source, converter));
    }

    @Test
    void toYear_null_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toYear(null, converter));
    }

    /* -------------------------------------------------------------
     *  Valid Number conversions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validNumberConversions")
    void validNumberConversions(Object from, Year expected, String description) {
        Year result = NumberConversions.toYear(from, converter);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Invalid source type
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidSourceTypes")
    void invalidSourceTypes(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toYear(from, converter), description);
    }

    /* -------------------------------------------------------------
     *  Null source object
     * ------------------------------------------------------------- */
    @Test
    void nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toYear(null, converter), "Null 'from' leads to a NullPointerException when shortValue() is invoked on a null Number.");
    }

    /* -------------------------------------------------------------
     *  Short boundary values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("shortBoundaryValues")
    void shortBoundaryValues(Object from, Year expected, String description) {
        Year result = NumberConversions.toYear(from, converter);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Overflow wrap behavior
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("overflowWrapBehavior")
    void overflowWrapBehavior(Object from, Year expected, String description) {
        Year result = NumberConversions.toYear(from, converter);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Special floating values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("specialFloatingValues")
    void specialFloatingValues(Object from, Year expected, String description) {
        Year result = NumberConversions.toYear(from, converter);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Other Number subclasses
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("otherNumberSubclasses")
    void otherNumberSubclasses(Object from, Year expected, String description) {
        Year result = NumberConversions.toYear(from, converter);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Non‑null Converter handling
     * ------------------------------------------------------------- */
//     @Test
//     void nonNullConverter_isIgnored() {
//         // Use a distinct Converter instance to prove that it is not consulted.
//         Converter dummy = new Converter(new ConverterOptions());
//         Year result = NumberConversions.toYear(2022, dummy);
//         assertEquals(Year.of(2022), result, "Method ignores the converter; a non‑null dummy converter does not affect the result.");
//     }

    /* -------------------------------------------------------------
     *  Custom Number subclass throwing exception
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("faultyNumberCases")
    void faultyNumberThrowsException(Number faultyNumber, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toYear(faultyNumber, converter), description);
    }
}