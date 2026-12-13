import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;
// import com.cedarsoftware.util.convert.NumberConversions;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toAtomicLong_Test {

    private Converter converter;

    /**
     * Simple custom type used in a custom‑converter test.
     */
    class FancyNumber {

        final int value;

        FancyNumber(int v) {
            this.value = v;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter can be instantiated with its no‑arg constructor.
//         converter = new Converter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC and make sure no state leaks between tests.
        converter = null;
    }

    private static Stream<Arguments> basicNumericProvider() {
        return Stream.of(Arguments.of(123L, 123L), Arguments.of(456, 456L), Arguments.of("789", 789L), Arguments.of(new BigInteger("1234567890123"), 1234567890123L), Arguments.of(12.34, 12L));
    }

    private static Stream<Arguments> numericWrapperProvider() {
        return Stream.of(Arguments.of(((byte) 42), 42L), Arguments.of(((short) -32768), -32768L), Arguments.of(new BigDecimal("9876543210.999"), 9876543210L), Arguments.of(new BigDecimal("-12345.678"), -12345L), Arguments.of(new BigInteger("9223372036854775807"), Long.MAX_VALUE));
    }

    private static Stream<Arguments> stringParsingProvider() {
        return Stream.of(Arguments.of("   321   ", 321L), Arguments.of("+777", 777L), Arguments.of("-999", -999L), Arguments.of("123.99", 123L));
    }

    private static Stream<Arguments> temporalProvider() {
        return Stream.of(Arguments.of(Instant.ofEpochMilli(1600000000000L), 1600000000000L), Arguments.of(Date.from(Instant.ofEpochSecond(12345L)), 12345000L), Arguments.of(LocalDate.of(2020, 5, 15), 20200515L), Arguments.of(LocalDateTime.of(2021, 12, 31, 23, 59, 59), 20211231235959L), Arguments.of(Year.of(1999), 1999L));
    }

    private static Stream<Arguments> booleanCharProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, 1L), Arguments.of(Boolean.FALSE, 0L), Arguments.of('A', (long) 'A'));
    }

//     @Test
//     void toAtomicLong_fromLong() {
//         Long source = 123L;
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(123L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromString() {
//         String source = "456";
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(456L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromDouble() {
//         Double source = 78.9;
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         // The underlying toLong conversion truncates the fractional part.
//         assertEquals(78L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromAtomicLong() {
//         AtomicLong source = new AtomicLong(555L);
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(555L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromNull() {
//         AtomicLong result = NumberConversions.toAtomicLong(null, converter);
//         assertNotNull(result);
//         // Null is treated as 0 for numeric primitives.
//         assertEquals(0L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromBooleanTrue() {
//         Boolean source = Boolean.TRUE;
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         // true → 1
//         assertEquals(1L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromBooleanFalse() {
//         Boolean source = Boolean.FALSE;
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         // false → 0
//         assertEquals(0L, result.get());
//     }

    /* -------------------------------------------------------------
     Basic numeric types
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: from={0} → {1}")
//     @MethodSource("basicNumericProvider")
//     void toAtomicLong_basicNumeric(Object source, long expected) {
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    /* -------------------------------------------------------------
     Null and default handling
    -------------------------------------------------------------
     */
//     @Test
//     void toAtomicLong_nullSource() {
//         AtomicLong result = NumberConversions.toAtomicLong(null, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.get());
//     }

    /* -------------------------------------------------------------
     Edge cases for numeric wrappers
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: from={0} → {1}")
//     @MethodSource("numericWrapperProvider")
//     void toAtomicLong_numericWrappers(Object source, long expected) {
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

//     @Test
//     void toAtomicLong_bigIntegerOverflow() {
//         // Long.MAX_VALUE + 1
//         BigInteger tooBig = new BigInteger("9223372036854775808");
//         assertThrows(ArithmeticException.class, () -> NumberConversions.toAtomicLong(tooBig, converter));
//     }

    /* -------------------------------------------------------------
     String parsing edge cases
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: from=\"{0}\" → {1}")
//     @MethodSource("stringParsingProvider")
//     void toAtomicLong_stringParsing(String source, long expected) {
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

//     @Test
//     void toAtomicLong_stringEmpty() {
//         assertThrows(NumberFormatException.class, () -> NumberConversions.toAtomicLong("", converter));
//     }

//     @Test
//     void toAtomicLong_stringNonNumeric() {
//         assertThrows(NumberFormatException.class, () -> NumberConversions.toAtomicLong("not-a-number", converter));
//     }

    /* -------------------------------------------------------------
     Temporal and date types
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: from={0} → {1}")
//     @MethodSource("temporalProvider")
//     void toAtomicLong_temporal(Object source, long expected) {
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    /* -------------------------------------------------------------
     Boolean and character handling
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: from={0} → {1}")
//     @MethodSource("booleanCharProvider")
//     void toAtomicLong_booleanAndChar(Object source, long expected) {
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    /* -------------------------------------------------------------
     Custom Converter usage
    -------------------------------------------------------------
     */
//     @Test
//     void toAtomicLong_customConverter() {
//         // Arrange a dummy source type
//         FancyNumber source = new FancyNumber(42);
//         // Mock a Converter that multiplies the value by 100 and returns a Long
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(4200L);
//         AtomicLong result = NumberConversions.toAtomicLong(source, mockConverter);
//         assertNotNull(result);
//         assertEquals(4200L, result.get());
//     }

    /* -------------------------------------------------------------
     Overflow numeric types
    -------------------------------------------------------------
     */
//     @Test
//     void toAtomicLong_bigIntegerUnderflow() {
//         // Long.MIN_VALUE - 1
//         BigInteger tooSmall = new BigInteger("-9223372036854775809");
//         assertThrows(ArithmeticException.class, () -> NumberConversions.toAtomicLong(tooSmall, converter));
//     }

//     @Test
//     void toAtomicLong_bigDecimalUnderflow() {
//         BigDecimal tooSmall = new BigDecimal("-9223372036854775809");
//         assertThrows(ArithmeticException.class, () -> NumberConversions.toAtomicLong(tooSmall, converter));
//     }

//     @Test
//     void toAtomicLong_stringOverflow() {
//         assertThrows(NumberFormatException.class, () -> NumberConversions.toAtomicLong("9223372036854775808", converter));
//     }

    /* -------------------------------------------------------------
     Unsupported source type
    -------------------------------------------------------------
     */
//     @Test
//     void toAtomicLong_unsupportedSource() {
//         Object source = new Object();
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toAtomicLong(source, converter));
//     }

    /* -------------------------------------------------------------
     Special floating‑point values
    -------------------------------------------------------------
     */
//     @Test
//     void toAtomicLong_nan() {
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toAtomicLong(Double.NaN, converter));
//     }

//     @Test
//     void toAtomicLong_infinity() {
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toAtomicLong(Float.POSITIVE_INFINITY, converter));
//     }

    /* -------------------------------------------------------------
     Converter‑induced exception
    -------------------------------------------------------------
     */
//     @Test
//     void toAtomicLong_converterThrows() {
//         // Mock a Converter that throws a RuntimeException for any conversion attempt
//         Converter failingConverter = mock(Converter.class);
//         when(failingConverter.convert(any(), eq(Long.class))).thenThrow(new RuntimeException("conversion failed"));
//         assertThrows(RuntimeException.class, () -> NumberConversions.toAtomicLong("123", failingConverter));
//     }
}