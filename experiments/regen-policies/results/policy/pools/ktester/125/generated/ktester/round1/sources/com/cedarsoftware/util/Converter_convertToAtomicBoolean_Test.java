import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_convertToAtomicBoolean_Test {

    class Dummy {
    }

    /**
     * Simple placeholder class used in a few tests.
     */
//     class Dummy {
    }

//     class Dummy {
    }

    /**
     * Provides a stream of arguments for successful conversions.
     *
     * Each argument consists of:
     *   1. The source object to convert.
     *   2. The expected Boolean value (or {@code null} when the source is {@code null}).
     *   3. A short description for readability.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, true, "Boolean true"), Arguments.of(Boolean.FALSE, false, "Boolean false"), Arguments.of("true", true, "String \"true\" (lowercase)"), Arguments.of("FALSE", false, "String \"FALSE\" (uppercase)"), Arguments.of("TrUe", true, "Mixed‑case string \"TrUe\""), Arguments.of("  false  ", false, "String with surrounding whitespace"), Arguments.of("yes", false, "Common truthy word \"yes\" (treated as false)"), Arguments.of("no", false, "Common falsy word \"no\""), Arguments.of("on", false, "Common truthy word \"on\" (treated as false)"), Arguments.of("off", false, "Common falsy word \"off\""), Arguments.of(1, true, "Integer 1"), Arguments.of(0, false, "Integer 0"), Arguments.of(2, true, "Integer 2 (non‑zero)"), Arguments.of(-5, true, "Negative integer -5"), Arguments.of(new BigDecimal("0"), false, "BigDecimal zero"), Arguments.of(new BigDecimal("123.45"), true, "Non‑zero BigDecimal"), Arguments.of(new BigInteger("-10"), true, "Negative non‑zero BigInteger"), Arguments.of(new AtomicBoolean(true), true, "AtomicBoolean true (different instance)"), Arguments.of(new AtomicBoolean(false), false, "AtomicBoolean false (different instance)"), Arguments.of(null, null, "Null source"));
    }

    /**
     * Provides inputs that are expected to cause a {@link ConversionException}
     * (or {@link IllegalArgumentException}) because they cannot be sensibly mapped
     * to a boolean value.
     */
//     private static Stream<Arguments> exceptionConversionProvider() {
//         return Stream.of(Arguments.of(CharBuffer.wrap("yes"), "CharBuffer containing \"yes\" (unsupported)"), Arguments.of(CharBuffer.wrap("no"), "CharBuffer containing \"no\" (unsupported)"), Arguments.of(ByteBuffer.wrap(new byte[] { 't', 'r', 'u', 'e' }), "ByteBuffer containing \"true\" (unsupported)"), Arguments.of(ByteBuffer.allocate(0), "Empty ByteBuffer"), Arguments.of(new int[] { 1, 0 }, "Primitive int array"), Arguments.of(Arrays.asList(true, false), "List of booleans"), Arguments.of(Collections.singletonMap("key", "value"), "Map instance"), Arguments.of(DayOfWeek.MONDAY, "Enum value"), Arguments.of(new Dummy(), "Plain Object (no conversion rule)"));
//     }

    private static Stream<Arguments> blankStringProvider() {
        return Stream.of(Arguments.of("", "Empty string"), Arguments.of("   ", "String containing only whitespace"), Arguments.of("maybe", "Ambiguous string \"maybe\""));
    }

//     @Test
//     void shouldReturnTrueAtomicBooleanWhenSourceIsBooleanTrue() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(Boolean.TRUE);
//         assertNotNull(result);
//         assertTrue(result.get());
//     }

//     @Test
//     void shouldReturnFalseAtomicBooleanWhenSourceIsBooleanFalse() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(Boolean.FALSE);
//         assertNotNull(result);
//         assertFalse(result.get());
//     }

//     @Test
//     void shouldConvertStringTrueToAtomicBooleanTrue() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean("true");
//         assertNotNull(result);
//         assertTrue(result.get());
//     }

//     @Test
//     void shouldConvertStringFalseToAtomicBooleanFalse() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean("false");
//         assertNotNull(result);
//         assertFalse(result.get());
//     }

//     @Test
//     void shouldConvertNumericOneToAtomicBooleanTrue() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(1);
//         assertNotNull(result);
//         assertTrue(result.get());
//     }

//     @Test
//     void shouldConvertNumericZeroToAtomicBooleanFalse() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(0);
//         assertNotNull(result);
//         assertFalse(result.get());
//     }

//     @Test
//     void shouldReturnSameAtomicBooleanInstanceWhenSourceIsAtomicBoolean() {
//         AtomicBoolean source = new AtomicBoolean(true);
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         // The conversion returns a new AtomicBoolean with the same value,
//         // not necessarily the same instance. We verify the logical value.
//         assertNotNull(result);
//         assertTrue(result.get());
//         // Ensure it is not the original reference (Converter creates a new one)
//         assertNotSame(source, result);
//     }

//     @Test
//     void shouldReturnNullWhenSourceIsNull() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(null);
//         assertNull(result);
//     }

//     @Test
//     void shouldHandleUnsupportedTypeGracefully() {
//         // An object that has no obvious boolean representation.
//         // The library throws an IllegalArgumentException for such cases.
//         class Dummy {
//         }
//         assertThrows(RuntimeException.class, () -> Converter.convertToAtomicBoolean(new Dummy()), "Expected an exception for an unsupported source type");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("successfulConversionProvider")
//     void shouldConvertVariousSourcesToAtomicBoolean(Object source, Boolean expectedValue, String description) {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         if (expectedValue == null) {
//             // When source is null (or when the library returns null for an unsupported string)
//             assertNull(result, "Result should be null for source: " + description);
//         } else {
//             assertNotNull(result, "Result must not be null for source: " + description);
//             assertEquals(expectedValue, result.get(), "Converted value mismatch for source: " + description);
//         }
//         // Additional sanity check: when the source itself is an AtomicBoolean we expect a *different* instance.
//         if (source instanceof AtomicBoolean) {
//             assertNotSame(source, result, "Converter should return a new AtomicBoolean instance, not the original reference");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("exceptionConversionProvider")
//     void shouldThrowConversionExceptionForUnsupportedSources(Object source, String description) {
//         // For all entries in this provider the library is expected to throw an exception.
//         assertThrows(RuntimeException.class, () -> Converter.convertToAtomicBoolean(source), "Expected an exception for source: " + description);
//     }

    /**
     * Additional tests for string edge‑cases that the library treats as {@code null}
     * rather than throwing an exception.
     */
//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("blankStringProvider")
//     void shouldReturnNullForBlankOrAmbiguousStrings(String source, String description) {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(source);
//         assertNull(result, "Blank or ambiguous string should result in null: " + description);
//     }
}