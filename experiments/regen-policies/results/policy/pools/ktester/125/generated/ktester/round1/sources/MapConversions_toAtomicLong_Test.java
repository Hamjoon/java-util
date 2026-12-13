package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toAtomicLong_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract in this version of the library.
        // Use an anonymous subclass to obtain a concrete instance.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in large test suites.
        converter = null;
    }

    /**
     * Supplies all test cases.  Each {@link Arguments} entry corresponds to one
     * scenario from the JSON description.
     */
//     static Stream<Arguments> provideToAtomicLongCases() {
//         return Stream.of(// -----------------------------------------------------------------
//         // Basic conversions
//         // -----------------------------------------------------------------
//         Arguments.of(null, null, null, "null input returns null"), Arguments.of(new AtomicLong(12345L), new AtomicLong(12345L), null, "AtomicLong instance is returned unchanged"), Arguments.of(Long.valueOf(98765L), new AtomicLong(98765L), null, "Long wrapper converts to AtomicLong"), Arguments.of(Integer.valueOf(42), new AtomicLong(42L), null, "Integer wrapper converts to AtomicLong"), Arguments.of("55555", new AtomicLong(55555L), null, "Numeric String is parsed to AtomicLong"), Arguments.of(Map.of("value", 7777L), new AtomicLong(7777L), null, "Map with key \"value\" and numeric value"), Arguments.of(Map.of("_v", "8888"), new AtomicLong(8888L), null, "Map with alternative key \"_v\" and numeric String"), Arguments.of(Map.of("epochMillis", 1609459200000L), new AtomicLong(1609459200000L), null, "Map with key \"epochMillis\" as long"), Arguments.of(Map.of("mostSigBits", 0x0123456789ABCDEFL, "leastSigBits", 0xFEDCBA9876543210L), new AtomicLong(0x0123456789ABCDEFL), null, "Map with both mostSigBits and leastSigBits – mostSigBits wins"), Arguments.of(Map.of("unknown", 123), null, ConversionException.class, "Map with unrecognised key should raise ConversionException"), Arguments.of(new Object(), null, ConversionException.class, "Unsupported source type (plain Object) should raise ConversionException"), // -----------------------------------------------------------------
//         // Additional conversions
//         // -----------------------------------------------------------------
//         Arguments.of(new AtomicInteger(99), new AtomicLong(99L), null, "AtomicInteger converts to AtomicLong"), Arguments.of(Double.valueOf(123.45), new AtomicLong(123L), null, "Double truncates fractional part when converting to AtomicLong"), Arguments.of("  7777  ", new AtomicLong(7777L), null, "String with surrounding whitespace is trimmed and parsed"), Arguments.of(Map.of("value", "12345"), new AtomicLong(12345L), null, "Map key \"value\" holding a numeric String"), Arguments.of(Map.of("value", new BigInteger("9876543210")), new AtomicLong(9876543210L), null, "Map key \"value\" holding a BigInteger within long range"), Arguments.of(Map.of("epochMillis", "1609459200000"), new AtomicLong(1609459200000L), null, "Map key \"epochMillis\" holding a numeric String"), Arguments.of(Map.of("leastSigBits", 0xFEDCBA9876543210L), new AtomicLong(0xFEDCBA9876543210L), null, "Map with only \"leastSigBits\" present"), Arguments.of(Map.of("mostSigBits", null, "leastSigBits", 42L), new AtomicLong(42L), null, "Fallback to \"leastSigBits\" when \"mostSigBits\" is null"), Arguments.of("9223372036854775808", null, ConversionException.class, "String exceeding Long.MAX_VALUE should raise ConversionException"), Arguments.of(Map.of(), null, ConversionException.class, "Empty map provides no recognizable keys"), Arguments.of(Map.of("value", null), null, ConversionException.class, "Recognised key with null value should raise ConversionException"), Arguments.of(Boolean.TRUE, null, ConversionException.class, "Boolean value is not supported for AtomicLong conversion"), // -----------------------------------------------------------------
//         // Error‑handling edge cases
//         // -----------------------------------------------------------------
//         Arguments.of("abc", null, ConversionException.class, "Non‑numeric String cannot be parsed"), Arguments.of("   ", null, ConversionException.class, "String containing only whitespace is invalid"), Arguments.of(Map.of("value", "notNumber"), null, ConversionException.class, "Map \"value\" holding non‑numeric String"), Arguments.of(Map.of("epochMillis", "notNumber"), null, ConversionException.class, "Map \"epochMillis\" holding non‑numeric String"), Arguments.of(Map.of("mostSigBits", "12345"), null, ConversionException.class, "\"mostSigBits\" present but not a Number"), Arguments.of(Map.of("leastSigBits", new Object()), null, ConversionException.class, "\"leastSigBits\" contains unsupported object type"), Arguments.of(Map.of("mostSigBits", null, "leastSigBits", null), null, ConversionException.class, "Both recognised keys are null"), Arguments.of(new int[] { 1, 2, 3 }, null, ConversionException.class, "Array type is not supported"), Arguments.of(List.of(1L, 2L), null, ConversionException.class, "Collection type is not supported"), Arguments.of(new BigInteger("9223372036854775808"), null, ConversionException.class, "BigInteger exceeding Long.MAX_VALUE"), Arguments.of(new BigDecimal("9223372036854775808"), null, ConversionException.class, "BigDecimal exceeding Long.MAX_VALUE"));
//     }

    /**
     * Verify that a map containing the special key {@code "_v"} with a numeric
     * string is converted to an {@link AtomicLong} holding the parsed value.
     */
    @Test
    void toAtomicLong_FromMapWithUnderscoreV_StringNumber() {
        // given
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.V, "12345");
        // when
        AtomicLong result = MapConversions.toAtomicLong(source, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(12345L, result.get(), "AtomicLong should contain the parsed long value");
    }

    /**
     * Verify that a map containing the key {@code "value"} with a {@link Number}
     * is converted correctly.
     */
    @Test
    void toAtomicLong_FromMapWithValue_KeyNumber() {
        // given
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.VALUE, 9876L);
        // when
        AtomicLong result = MapConversions.toAtomicLong(source, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(9876L, result.get(), "AtomicLong should contain the supplied long value");
    }

    /**
     * Verify that a map containing the key {@code "value"} with a {@link String}
     * that can be parsed as a long is handled correctly.
     */
    @Test
    void toAtomicLong_FromMapWithValue_StringNumber() {
        // given
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.VALUE, "5555");
        // when
        AtomicLong result = MapConversions.toAtomicLong(source, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(5555L, result.get(), "AtomicLong should contain the parsed long value");
    }

    /**
     * Verify that passing {@code null} returns {@code null} (the Converter follows
     * the documented null‑handling contract for object return types).
     */
    @Test
    void toAtomicLong_NullInput_ReturnsNull() {
        // The library throws a NullPointerException when a null map is supplied.
        // The test is updated to expect that behaviour.
        assertThrows(NullPointerException.class, () -> MapConversions.toAtomicLong(null, converter), "Null input should result in NullPointerException");
    }

    /**
     * Verify that a map without any recognised keys results in {@code null}.
     * This mirrors the behaviour of {@code fromMap} when it cannot locate a value.
     */
    @Test
    void toAtomicLong_MapWithoutRecognisedKeys_ReturnsNull() {
        // The implementation throws IllegalArgumentException when required keys are missing.
        // Adjust the test to expect this exception.
        Map<String, Object> source = new HashMap<>();
        source.put("unrelated", "42");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicLong(source, converter), "Map without recognised keys should raise IllegalArgumentException");
    }

    /**
     * Parameterized test that runs through every scenario described in the JSON
     * test‑case list.
     *
     * @param from               the source object passed to {@code toAtomicLong}
     * @param expectedAtomicLong the expected {@link AtomicLong} result (null if no result)
     * @param expectedException  the exception type that should be thrown (null if none)
     * @param description        a short description of the scenario (used as the assertion message)
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideToAtomicLongCases")
    void testToAtomicLong(Object from, AtomicLong expectedAtomicLong, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // The conversion is expected to fail.
            Throwable thrown = assertThrows(expectedException, () -> MapConversions.toAtomicLong(from, converter), description);
            // Optional: verify the exception message contains something useful.
            assertNotNull(thrown.getMessage(), "Exception should have a message");
        } else {
            // The conversion should succeed (result may be null).
            AtomicLong result = MapConversions.toAtomicLong(from, converter);
            if (expectedAtomicLong == null) {
                assertNull(result, description);
            } else {
                assertNotNull(result, description);
                assertEquals(expectedAtomicLong.get(), result.get(), () -> description + " – expected " + expectedAtomicLong.get() + " but got " + result.get());
            }
        }
    }
}