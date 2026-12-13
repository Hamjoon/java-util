package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class YearConversions_toAtomicInteger_Test {

    private static Converter converter;

    @Mock
    private Converter // used for the “converter throws” test
    mockThrowingConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Converter with default options – this gives us the
        // full set of built‑in conversions required by YearConversions.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        converter = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSuccessfulConversions() {
        return // Integer
        Stream.// Integer
        of(// Long within int range
        arguments(123, 123), // numeric String
        arguments(Long.valueOf(Integer.MAX_VALUE), Integer.MAX_VALUE), // Year instance
        arguments("456", 456), // BigInteger within range
        arguments(Year.of(2025), 2025), // AtomicInteger input
        arguments(BigInteger.valueOf(789L), 789), // Boolean true
        arguments(new AtomicInteger(321), 321), // Boolean false
        arguments(true, 1), arguments(false, 0));
    }

    @Test
    void toAtomicInteger_fromYear_returnsYearValue() {
        // given
        Year year = Year.of(2023);
        // when
        AtomicInteger result = YearConversions.toAtomicInteger(year, converter);
        // then
        assertNotNull(result, "Resulting AtomicInteger should not be null");
        assertEquals(2023, result.get(), "AtomicInteger should contain the year value");
    }

    @Test
    void toAtomicInteger_fromStringNumber_returnsParsedValue() {
        // given
        String number = "42";
        // when
        AtomicInteger result = YearConversions.toAtomicInteger(number, converter);
        // then
        assertEquals(42, result.get(), "String representing a number should be parsed to that int");
    }

    @Test
    void toAtomicInteger_fromInteger_returnsSameValue() {
        // given
        Integer intValue = 7;
        // when
        AtomicInteger result = YearConversions.toAtomicInteger(intValue, converter);
        // then
        assertEquals(7, result.get(), "Integer input should be converted directly to AtomicInteger");
    }

    @Test
    void toAtomicInteger_fromNull_returnsZero() {
        // given
        Object nullValue = null;
        // when
        AtomicInteger result = YearConversions.toAtomicInteger(nullValue, converter);
        // then
        assertEquals(0, result.get(), "Null input should produce an AtomicInteger with value 0");
    }

    @ParameterizedTest(name = "{index}: from={0} => expected={1}")
    @MethodSource("provideSuccessfulConversions")
    void toAtomicInteger_successfulConversions(Object from, int expected) {
        AtomicInteger result = YearConversions.toAtomicInteger(from, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), () -> "Conversion of " + from + " should yield AtomicInteger(" + expected + ")");
    }

    @Test
    void toAtomicInteger_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> YearConversions.toAtomicInteger(null, converter), "Null source should cause NullPointerException");
    }

    @Test
    void toAtomicInteger_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> YearConversions.toAtomicInteger(10, null), "Null converter should cause NullPointerException");
    }

    @Test
    void toAtomicInteger_longOutOfRange_throwsArithmeticException() {
        assertThrows(ArithmeticException.class, () -> YearConversions.toAtomicInteger(Long.MAX_VALUE, converter), "Long value larger than Integer.MAX_VALUE should overflow");
    }

    @Test
    void toAtomicInteger_bigIntegerOutOfRange_throwsArithmeticException() {
        BigInteger tooBig = BigInteger.valueOf(Long.MAX_VALUE);
        assertThrows(ArithmeticException.class, () -> YearConversions.toAtomicInteger(tooBig, converter), "BigInteger larger than Integer.MAX_VALUE should overflow");
    }

    @Test
    void toAtomicInteger_nonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> YearConversions.toAtomicInteger("abc123", converter), "Non‑numeric string should cause NumberFormatException");
    }

    @Test
    void toAtomicInteger_doubleWithFraction_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> YearConversions.toAtomicInteger(12.34, converter), "Double with fractional part cannot be converted to int");
    }

//     @Test
//     void toAtomicInteger_converterThrowsConversionException_propagates() {
//         // Arrange: mock converter to throw ConversionException for any conversion request
//         when(mockThrowingConverter.convert(any(), eq(Integer.class))).thenThrow(new ConversionException("mock conversion failure"));
//         // Act & Assert
//         assertThrows(ConversionException.class, () -> YearConversions.toAtomicInteger(55, mockThrowingConverter), "ConversionException from the supplied Converter should propagate");
//     }
}