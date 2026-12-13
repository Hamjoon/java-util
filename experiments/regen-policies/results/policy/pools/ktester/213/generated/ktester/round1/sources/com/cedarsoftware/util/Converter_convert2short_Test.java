import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert2short_Test {

    /**
     * Simple placeholder class used in some tests.
     */
    static class Foo {
    }

//     private static Stream<Arguments> numericPrimitivesProvider() {
//         // int within range, long within range, double truncated toward zero, zero
//         return Stream.of(Arguments.of(123, (short) 123), Arguments.of(32000L, (short) 32000), Arguments.of(12.9, (short) 12), Arguments.of(0, (short) 0));
//     }

//     private static Stream<Arguments> numericWrappersProvider() {
//         return Stream.of(Arguments.of(Byte.valueOf((byte) 10), (short) 10), Arguments.of(Short.valueOf((short) -123), (short) -123), Arguments.of(Short.valueOf(Short.MAX_VALUE), Short.MAX_VALUE));
//     }

//     private static Stream<Arguments> stringParsingProvider() {
//         // non‑numeric string – expect NumberFormatException
//         return Stream.of(Arguments.of("456", (short) 456), Arguments.of("  78 ", (short) 78), Arguments.of("-300", (short) -300), Arguments.of("abc", NumberFormatException.class));
//     }

//     private static Stream<Arguments> booleanProvider() {
//         return Stream.of(Arguments.of(Boolean.TRUE, (short) 1), Arguments.of(Boolean.FALSE, (short) 0));
//     }

//     private static Stream<Arguments> characterProvider() {
//         // Unicode code point of 'A' (65) and '5' (53)
//         return Stream.of(Arguments.of('A', (short) 65), Arguments.of('5', (short) 53));
//     }

//     private static Stream<Arguments> bigNumberProvider() {
//         // Various BigDecimal / BigInteger cases
//         return Stream.of(Arguments.of(new BigDecimal("12345"), (short) 12345), Arguments.of(new BigDecimal("40000"), ArithmeticException.class), Arguments.of(new BigDecimal("123.45"), ArithmeticException.class), Arguments.of(new BigInteger("20000"), (short) 20000), Arguments.of(new BigInteger("50000"), ArithmeticException.class));
//     }

//     private static Stream<Arguments> overflowProvider() {
//         return Stream.of(Arguments.of(40000, ArithmeticException.class), Arguments.of(-40000, ArithmeticException.class));
//     }

//     private static Stream<Arguments> floatingSpecialProvider() {
//         return Stream.of(Arguments.of(Double.NaN, IllegalArgumentException.class), Arguments.of(Float.NaN, IllegalArgumentException.class), Arguments.of(Double.POSITIVE_INFINITY, ArithmeticException.class), Arguments.of(Float.NEGATIVE_INFINITY, ArithmeticException.class));
//     }

//     private static Stream<Arguments> unsupportedTypesProvider() {
//         return Stream.of(Arguments.of(new Object()), Arguments.of(UUID.randomUUID()), Arguments.of(LocalDate.now()), Arguments.of(LocalDateTime.now()), Arguments.of(ZonedDateTime.now()), Arguments.of(Instant.now()), Arguments.of(new Date()), Arguments.of(List.of(1, 2, 3)), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(CharBuffer.wrap("123")), Arguments.of((ByteBuffer) ByteBuffer.allocate(2).putShort((short) 5).flip()), Arguments.of(DayOfWeek.MONDAY));
//     }

//     private static Stream<Arguments> stringOverflowProvider() {
//         return Stream.of(Arguments.of("40000", ArithmeticException.class), Arguments.of("-40000", ArithmeticException.class));
//     }

//     @Test
//     void convertNullReturnsZero() {
//         short result = Converter.convert2short(null);
//         assertEquals(0, result, "Converting null should return 0");
//     }

//     @Test
//     void convertFromIntegerWrapper() {
//         assertEquals((short) 10, Converter.convert2short(Integer.valueOf(10)));
//         assertEquals((short) -32768, Converter.convert2short(Integer.valueOf(-32768)));
//     }

//     @Test
//     void convertFromLongWrapper() {
//         assertEquals((short) 300, Converter.convert2short(Long.valueOf(300L)));
//     }

//     @Test
//     void convertFromDoubleWrapper() {
//         assertEquals((short) 12, Converter.convert2short(Double.valueOf(12.9)));
//         assertEquals((short) -5, Converter.convert2short(Double.valueOf(-5.7)));
//     }

//     @Test
//     void convertFromBoolean() {
//         assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
//         assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));
//     }

//     @Test
//     void convertFromCharacter() {
//         assertEquals((short) 'A', Converter.convert2short(Character.valueOf('A')));
//         assertEquals((short) '\u0000', Converter.convert2short(Character.valueOf('\u0000')));
//     }

//     @Test
//     void convertFromBigDecimal() {
//         // The test expects truncation of the fractional part
//         assertEquals((short) 123, Converter.convert2short(new BigDecimal("123.45")));
//     }

//     @Test
//     void convertFromBigInteger() {
//         assertEquals((short) 255, Converter.convert2short(new BigInteger("255")));
//     }

//     @Test
//     void convertFromByteArray() {
//         byte[] bytes = new byte[] { 0x1, 0x2 };
//         assertEquals((short) 1, Converter.convert2short(bytes));
//     }

//     @Test
//     void convertFromUnsupportedTypeThrowsException() {
//         Foo foo = new Foo();
//         assertThrows(RuntimeException.class, () -> Converter.convert2short(foo), "Converting an unsupported type should result in a runtime exception");
//     }

//     @ParameterizedTest(name = "[{index}] fromInstance={0} → expected={1}")
//     @MethodSource("numericPrimitivesProvider")
//     void convertNumericPrimitives(Object fromInstance, short expected) {
//         assertEquals(expected, Converter.convert2short(fromInstance));
//     }

//     @ParameterizedTest(name = "[{index}] wrapper={0} → expected={1}")
//     @MethodSource("numericWrappersProvider")
//     void convertNumericWrappers(Object fromInstance, short expected) {
//         assertEquals(expected, Converter.convert2short(fromInstance));
//     }

//     @ParameterizedTest(name = "[{index}] bigNumber={0}")
//     @MethodSource("bigNumberProvider")
//     void convertFromBigNumbers(Object fromInstance, Object expected) {
//         if (expected instanceof Class) {
//             assertThrows((Class<?>) expected, () -> Converter.convert2short(fromInstance));
//         } else {
//             assertEquals(expected, Converter.convert2short(fromInstance));
//         }
//     }

//     @ParameterizedTest(name = "[{index}] overflow={0}")
//     @MethodSource("overflowProvider")
//     void convertOverflowCases(Object fromInstance, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> Converter.convert2short(fromInstance));
//     }

//     @ParameterizedTest(name = "[{index}] specialFloat={0}")
//     @MethodSource("floatingSpecialProvider")
//     void convertFloatingSpecialValues(Object fromInstance, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> Converter.convert2short(fromInstance));
//     }

//     @ParameterizedTest(name = "[{index}] unsupported={0}")
//     @MethodSource("unsupportedTypesProvider")
//     void convertUnsupportedTypes(Object fromInstance) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2short(fromInstance), "Unsupported source type should raise IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "[{index}] overflowString=\"{0}\"")
//     @MethodSource("stringOverflowProvider")
//     void convertStringOverflow(String input, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> Converter.convert2short(input));
//     }

//     @ParameterizedTest(name = "[{index}] string={0}")
//     @MethodSource("stringParsingProvider")
//     void convertStringParsing(Object fromInstance, Object expected) {
//         if (expected instanceof Class) {
//             assertThrows((Class<?>) expected, () -> Converter.convert2short(fromInstance));
//         } else {
//             assertEquals(expected, Converter.convert2short(fromInstance));
//         }
//     }

//     @ParameterizedTest(name = "[{index}] bool={0} → expected={1}")
//     @MethodSource("booleanProvider")
//     void convertBoolean(Object fromInstance, short expected) {
//         assertEquals(expected, Converter.convert2short(fromInstance));
//     }

//     @ParameterizedTest(name = "[{index}] char={0} → expected={1}")
//     @MethodSource("characterProvider")
//     void convertCharacter(Object fromInstance, short expected) {
//         assertEquals(expected, Converter.convert2short(fromInstance));
//     }
}