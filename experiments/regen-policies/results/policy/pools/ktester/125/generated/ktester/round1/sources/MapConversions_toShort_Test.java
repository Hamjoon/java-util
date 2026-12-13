package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toShort_Test {

    /**
     * The {@code Converter} instance used for all tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter – the default constructor supplies the
        // standard conversion options.
//         converter = new Converter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required but keeps the pattern clean.
        converter = null;
    }

    /**
     * Supplies the arguments for {@link #toShort_ParameterizedTests}.
     */
    private static Stream<Arguments> toShortTestCases() {
        return Stream.of(// ---- group: toShort conversion tests ---------------------------------
        Arguments.of("Map contains key 'value' with a Short instance – should be returned unchanged.", Map.of("value", (short) 5), Short.valueOf((short) 5), null), Arguments.of("Map contains key 'value' with an Integer – fromMap should coerce the Number to Short.", Map.of("value", 7), Short.valueOf((short) 7), null), Arguments.of("Map does not have 'value' but has the fallback key '_v' with a numeric String – should be parsed to Short.", Map.of("_v", "12"), Short.valueOf((short) 12), null), Arguments.of("Map contains a String representation of a negative number – should be parsed to Short.", Map.of("value", "-3"), Short.valueOf((short) -3), null), Arguments.of("Map contains a non‑numeric String – conversion to Short must fail with NumberFormatException.", Map.of("value", "notANumber"), null, NumberFormatException.class), Arguments.of("Map does not contain any of the recognised keys – fromMap should raise IllegalArgumentException.", Map.of("other", (short) 9), null, IllegalArgumentException.class), Arguments.of("Input is already a Short – toShort should return it directly without map handling.", (short) 15, Short.valueOf((short) 15), null), Arguments.of("Input is a Number (Integer) – should be coerced to Short.", Integer.valueOf(20), Short.valueOf((short) 20), null), Arguments.of("Input is a numeric String – should be parsed to Short.", "25", Short.valueOf((short) 25), null), Arguments.of("Input is a non‑numeric String – conversion must throw NumberFormatException.", "abc", null, NumberFormatException.class), Arguments.of("Null input – toShort should return null without throwing.", null, null, null), Arguments.of("Unsupported type (plain Object) – fromMap should raise IllegalArgumentException.", new Object(), null, IllegalArgumentException.class), // ---- group: additional toShort conversion tests -----------------------
        Arguments.of("Map contains key 'value' with a Long – should be coerced to Short via Number.shortValue().", Map.of("value", 123L), Short.valueOf((short) 123), null), Arguments.of("Map contains key 'value' with a Double – fractional part is discarded when converting to Short.", Map.of("value", 12.9d), Short.valueOf((short) 12), null), // Map.of does not allow null values, so we build this map manually.
        Arguments.of("Map contains the recognised key but its associated value is null – conversion should yield null.", createMapWithNullValue("value"), null, null), Arguments.of("Fallback key '_v' is present with an Integer – should be parsed to Short.", Map.of("_v", 45), Short.valueOf((short) 45), null), Arguments.of("String with an explicit plus sign – numeric parsing should succeed.", "+8", Short.valueOf((short) 8), null), Arguments.of("String containing leading/trailing whitespace – whitespace should be trimmed before parsing.", "  9  ", Short.valueOf((short) 9), null), Arguments.of("String representing a decimal number – parsing to Short must fail with NumberFormatException.", "10.5", null, NumberFormatException.class), Arguments.of("Integer outside the Short range – conversion uses shortValue(), resulting in overflow (wrap‑around).", 40000, Short.valueOf((short) 40000), null), Arguments.of("BigInteger far beyond Short limits – conversion truncates to the low 16 bits, matching Java's short casting behavior.", new BigInteger("12345678901234567890"), Short.valueOf((short) new BigInteger("12345678901234567890").longValue()), null), Arguments.of("Boolean value is not a supported source type – conversion should raise IllegalArgumentException.", true, null, IllegalArgumentException.class), Arguments.of("CharSequence (StringBuilder) containing a numeric value – should be parsed to Short.", new StringBuilder("13"), Short.valueOf((short) 13), null));
    }

    /**
     * Helper that creates a {@code Map<String,Object>} with a single entry whose
     * value is {@code null}.  {@code Map.of(...)} cannot be used because it
     * rejects {@code null} values.
     */
    private static Map<String, Object> createMapWithNullValue(String key) {
        Map<String, Object> map = new HashMap<>();
        map.put(key, null);
        return map;
    }

    /**
     * Verify that a map containing the special key {@code "_v"} with a numeric
     * string value is correctly converted to {@code Short}.
     */
    @Test
    void toShort_FromMapWithSpecialKey_V() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.V, "123");
        Short result = MapConversions.toShort(source, converter);
        assertNotNull(result);
        assertEquals(Short.valueOf((short) 123), result);
    }

    /**
     * Verify that a map containing the generic {@code "value"} key with an
     * {@link Integer} value is correctly converted to {@code Short}.
     */
    @Test
    void toShort_FromMapWithKeyValue() {
        Map<String, Object> source = new HashMap<>();
        source.put("value", 45);
        Short result = MapConversions.toShort(source, converter);
        assertNotNull(result);
        assertEquals(Short.valueOf((short) 45), result);
    }

    /**
     * When the map does not contain any recognised key, the conversion should
     * return {@code null} (the behaviour of {@code fromMap} for missing data).
     */
    @Test
    void toShort_FromMapMissingKeys_ReturnsNull() {
        Map<String, Object> source = new HashMap<>();
        source.put("unrelated", "99");
        Short result = MapConversions.toShort(source, converter);
        assertNull(result);
    }

    /**
     * Passing {@code null} as the source object must yield {@code null} for the
     * wrapper type {@code Short}.
     */
    @Test
    void toShort_NullSource_ReturnsNull() {
        Short result = MapConversions.toShort(null, converter);
        assertNull(result);
    }

    /**
     * A map with a {@code Short} value directly stored under the {@code "_v"}
     * key should be returned unchanged.
     */
    @Test
    void toShort_FromMapWithShortValue() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.V, (short) 7);
        Short result = MapConversions.toShort(source, converter);
        assertNotNull(result);
        assertEquals(Short.valueOf((short) 7), result);
    }

    /**
     * Parameterised test that drives all conversion scenarios described in the
     * supplied JSON test matrix.  Each {@link Arguments} entry contains:
     * <ul>
     *   <li>The {@code from} object to be converted.</li>
     *   <li>The expected {@code Short} result (or {@code null}).</li>
     *   <li>The expected exception type, if any (otherwise {@code null}).</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("toShortTestCases")
    void toShort_ParameterizedTests(String description, Object from, Short expectedValue, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // Expect an exception to be thrown.
            assertThrows(expectedException, () -> MapConversions.toShort(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
        } else {
            // Normal conversion – result may be null or a Short.
            Short result = MapConversions.toShort(from, converter);
            assertEquals(expectedValue, result, () -> "Unexpected conversion result for input: " + from);
        }
    }

    /**
     * When the map does not contain any recognised key, the conversion should
     * raise {@link IllegalArgumentException} (the behaviour of {@code fromMap}
     * for missing data).
     */
    @Test
    void toShort_FromMapMissingKeys_ThrowsException() {
        Map<String, Object> source = new HashMap<>();
        source.put("unrelated", "99");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toShort(source, converter), "Expected IllegalArgumentException when map lacks required keys");
    }
}