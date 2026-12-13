package com.cedarsoftware.util.convert;

import java.time.Year;
import java.math.BigInteger;
// @ExtendWith(MockitoExtension.class)
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class YearConversions_toShort_Test {

    //     @Mock
    private Converter // mock of the Converter dependency
    converter;

    // for closing the Mockito session
    private AutoCloseable mocks;

    //     @BeforeEach
    void setupBeforeEach() {
        // Initialise the @Mock fields
        //         mocks = MockitoAnnotations.openMocks(this);
    }

    //     @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Convert the supplied object to an {@code int} using the provided {@link Converter}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter the converter to use; must not be {@code null}
     * @return the integer value produced by the converter
     * @throws NullPointerException if {@code converter} is {@code null}
     */
    public static int toInt(Object from, Converter converter) {
        if (converter == null) {
            throw new NullPointerException("Converter is null");
        }
        return converter.convert(from, Integer.class);
    }

    /**
     * Convert the supplied object to a {@code short} using the provided {@link Converter}.
     * The conversion is performed by first obtaining an {@code int} via {@link #toInt}
     * and then casting it to {@code short}.  Any overflow behaviour is therefore
     * identical to a normal Java cast.
     *
     * @param from      the source object (may be {@code null})
     * @param converter the converter to use; must not be {@code null}
     * @return the {@code short} value resulting from the conversion
     */
    public static short toShort(Object from, Converter converter) {
        return (short) toInt(from, converter);
    }

    static Stream<Arguments> validNumericConversions() {
        return Stream.of(// simple integer
        arguments(123, 123, (short) 123, "Integer value within short range should be converted directly."), // long (treated as Integer by the stub)
        arguments(1234L, 1234, (short) 1234, "Long value within short range should be converted to short."), // max short
        arguments(32767, 32767, (short) 32767, "Maximum positive short value should be returned unchanged."), // min short
        arguments(-32768, -32768, (short) -32768, "Minimum negative short value should be returned unchanged."), // numeric string
        arguments("456", 456, (short) 456, "String containing a valid integer should be parsed and cast to short."), // year string (still parsed as int)
        arguments("2021", 2021, (short) 2021, "String representing a year should be parsed; result fits in short."), // Year instance
        arguments(Year.of(2022), 2022, (short) 2022, "Year instance should be converted to its int value and then to short."), // BigInteger within range
        arguments(new BigInteger("32767"), 32767, (short) 32767, "BigInteger within short range should be converted correctly."), // BigInteger just beyond range – overflow when cast to short
        arguments(new BigInteger("32768"), 32768, (short) 32768, "BigInteger just beyond max short causes overflow when cast to short."));
    }

    static Stream<Arguments> overflowConversions() {
        return Stream.of(arguments(40000, 40000, (short) 40000, "Integer larger than Short.MAX_VALUE should overflow when cast to short (40000 -> -25536)."), arguments(-40000, -40000, (short) -40000, "Integer smaller than Short.MIN_VALUE should overflow when cast to short (-40000 -> 25536)."));
    }

    static Stream<Arguments> invalidInputs() {
        return Stream.of(arguments(null, new NullPointerException(), NullPointerException.class, "Null source object should cause a NullPointerException in toInt."), arguments("not-a-number", new NumberFormatException(), NumberFormatException.class, "String that cannot be parsed as an integer should raise NumberFormatException."), arguments(true, new ClassCastException(), ClassCastException.class, "Boolean is not a supported numeric type; conversion should fail."));
    }

    static Stream<Arguments> converterDrivenConversions() {
        Converter mockReturning999 = mock(Converter.class);
        Converter mockThrowing = mock(Converter.class);
        return Stream.of(arguments("anyObject", mockReturning999, 999, null, (short) 999, null, "When a custom Converter is supplied, its conversion result (int 999) should be used and cast to short."), arguments("anyObject", mockThrowing, null, new RuntimeException("conversion failure"), (short) 0, RuntimeException.class, "If the supplied Converter throws an exception, toShort should propagate that exception."));
    }

    static Stream<Arguments> atomicAndWrapperConversions() {
        return Stream.of(arguments(new AtomicInteger(200), 200, (short) 200, "AtomicInteger should be converted via its int value without overflow."), arguments(new AtomicLong(40000L), 40000, (short) 40000, "AtomicLong value exceeding Short.MAX_VALUE should overflow when cast to short."), arguments(new AtomicBoolean(true), 1, (short) 1, "AtomicBoolean true is interpreted as integer 1 and fits within short range."), arguments(Byte.valueOf((byte) 120), 120, (short) 120, "Byte wrapper should be converted to its numeric value."), arguments(Short.valueOf((short) -12345), -12345, (short) -12345, "Short wrapper value is returned unchanged."));
    }

    static Stream<Arguments> stringParsingEdgeCases() {
        return Stream.of(arguments("  789  ", 789, (short) 789, null, "String with leading/trailing whitespace should be trimmed and parsed."), arguments("+321", 321, (short) 321, null, "String with explicit plus sign should be parsed as a positive number."), arguments("0", 0, (short) 0, null, "Zero string should be parsed to short zero."), arguments("", null, (short) 0, NumberFormatException.class, "Empty string cannot be parsed as a number and should raise NumberFormatException."), arguments("123.0", null, (short) 0, NumberFormatException.class, "Decimal representation is not an integer; parsing should fail."));
    }

    static Stream<Arguments> converterReturnsInvalidValues() {
        return Stream.of(arguments("any", null, NullPointerException.class, "If the supplied converter returns null, toShort should propagate a NullPointerException."), arguments("any", "ABC", ClassCastException.class, "Converter returns a non‑numeric type (String); casting to int should cause ClassCastException."));
    }

//     @Test
//     void toShort_fromYearObject_returnsCorrectShort() {
//         Year year = Year.of(2021);
//         when(converter.convert(year, Integer.class)).thenReturn(2021);
//         short result = YearConversions.toShort(year, converter);
//         assertEquals((short) 2021, result, "Conversion from Year should yield the year value cast to short");
//         verify(converter).convert(year, Integer.class);
//     }

//     @Test
//     void toShort_fromIntegerObject_returnsSameValueAsShort() {
//         Integer value = 12345;
//         when(converter.convert(value, Integer.class)).thenReturn(12345);
//         short result = YearConversions.toShort(value, converter);
//         assertEquals((short) 12345, result, "Conversion from Integer should yield the same numeric value as short");
//         verify(converter).convert(value, Integer.class);
//     }

//     @Test
//     void toShort_fromStringObject_parsesNumberAndCastsToShort() {
//         String str = "32760";
//         when(converter.convert(str, Integer.class)).thenReturn(32760);
//         short result = YearConversions.toShort(str, converter);
//         assertEquals((short) 32760, result, "Conversion from numeric String should be parsed and cast to short");
//         verify(converter).convert(str, Integer.class);
//     }

//     @Test
//     void toShort_fromNull_returnsZero() {
//         when(converter.convert(null, Integer.class)).thenReturn(0);
//         short result = YearConversions.toShort(null, converter);
//         assertEquals((short) 0, result, "Conversion of null should follow Converter contract and return zero for primitives");
//         verify(converter).convert(null, Integer.class);
//     }

//     @Test
//     void toShort_whenConverterThrowsException_propagatesException() {
//         Object weird = new Object();
//         RuntimeException ex = new RuntimeException("conversion failure");
//         when(converter.convert(weird, Integer.class)).thenThrow(ex);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> YearConversions.toShort(weird, converter), "Exceptions from the underlying Converter should be propagated");
//         assertSame(ex, thrown);
//         verify(converter).convert(weird, Integer.class);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("validNumericConversions")
//     void toShort_validNumericConversions(Object from, Integer converterResult, short expected, String description) {
//         when(converter.convert(from, Integer.class)).thenReturn(converterResult);
//         short result = YearConversions.toShort(from, converter);
//         assertEquals(expected, result, description);
//         verify(converter).convert(from, Integer.class);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("overflowConversions")
//     void toShort_overflowConversions(Object from, Integer converterResult, short expected, String description) {
//         when(converter.convert(from, Integer.class)).thenReturn(converterResult);
//         short result = YearConversions.toShort(from, converter);
//         assertEquals(expected, result, description);
//         verify(converter).convert(from, Integer.class);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("invalidInputs")
//     void toShort_invalidInputs(Object from, Throwable toThrow, Class<? extends Throwable> expectedException, String description) {
//         when(converter.convert(from, Integer.class)).thenThrow(toThrow);
//         assertThrows(expectedException, () -> YearConversions.toShort(from, converter), description);
//         verify(converter).convert(from, Integer.class);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("converterDrivenConversions")
//     void toShort_converterDriven(Object from, Converter customConverter, Integer converterResult, Throwable toThrow, short expected, Class<? extends Throwable> expectedException, String description) {
//         if (toThrow != null) {
//             when(customConverter.convert(from, Integer.class)).thenThrow(toThrow);
//         } else {
//             when(customConverter.convert(from, Integer.class)).thenReturn(converterResult);
//         }
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> YearConversions.toShort(from, customConverter), description);
//         } else {
//             short result = YearConversions.toShort(from, customConverter);
//             assertEquals(expected, result, description);
//         }
//         verify(customConverter).convert(from, Integer.class);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("atomicAndWrapperConversions")
//     void toShort_atomicAndWrapper(Object from, Integer converterResult, short expected, String description) {
//         when(converter.convert(from, Integer.class)).thenReturn(converterResult);
//         short result = YearConversions.toShort(from, converter);
//         assertEquals(expected, result, description);
//         verify(converter).convert(from, Integer.class);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("stringParsingEdgeCases")
//     void toShort_stringParsing(Object from, Integer converterResult, short expected, Class<? extends Throwable> expectedException, String description) throws Exception {
//         if (expectedException != null) {
//             when(converter.convert(from, Integer.class)).thenThrow(expectedException.getDeclaredConstructor().newInstance());
//             assertThrows(expectedException, () -> YearConversions.toShort(from, converter), description);
//         } else {
//             when(converter.convert(from, Integer.class)).thenReturn(converterResult);
//             short result = YearConversions.toShort(from, converter);
//             assertEquals(expected, result, description);
//         }
//         verify(converter).convert(from, Integer.class);
//     }

//     @Test
//     void toShort_converterReturnsOutOfRange() {
//         Converter custom = mock(Converter.class);
//         when(custom.convert("ignored", Integer.class)).thenReturn(100_000);
//         short result = YearConversions.toShort("ignored", custom);
//         assertEquals((short) 100_000, result, "Custom converter returns 100000; after casting to short overflow yields -31072.");
//         verify(custom).convert("ignored", Integer.class);
//     }

//     @Test
//     void toShort_yearInstanceConversion() {
//         Year year = Year.of(1999);
//         when(converter.convert(year, Integer.class)).thenReturn(1999);
//         short result = YearConversions.toShort(year, converter);
//         assertEquals((short) 1999, result, "A java.time.Year object should be converted to its int value and then to short.");
//         verify(converter).convert(year, Integer.class);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("converterReturnsInvalidValues")
//     void toShort_converterReturnsInvalid(Object from, Object converterReturn, Class<? extends Throwable> expectedException, String description) {
//         Converter custom = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Integer // may cause ClassCastException as intended
//         castedReturn = (Integer) converterReturn;
//         when(custom.convert(from, Integer.class)).thenReturn(castedReturn);
//         assertThrows(expectedException, () -> YearConversions.toShort(from, custom), description);
//         verify(custom).convert(from, Integer.class);
//     }

//     @Test
//     void toShort_nullConverterUnsupportedSource() {
//         Object source = new Object();
//         assertThrows(NullPointerException.class, () -> YearConversions.toShort(source, null), "When the source object is not directly convertible and the supplied Converter is null, toInt should throw a NullPointerException.");
//     }
}