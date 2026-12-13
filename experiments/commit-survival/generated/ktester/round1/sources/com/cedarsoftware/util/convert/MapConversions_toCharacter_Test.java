package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toCharacter_Test {

    /**
     * Mocked Converter used by the tests.
     */
    @Mock
    private Converter converter;

    /**
     * The class under test – all methods are static, so no instance is required.
     */
    private static final Class<?> TARGET_CLASS = MapConversions.class;

    /**
     * Mocked Converter used by the original simple tests.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Real converter used for the majority of test cases.
     */
//     private static final Converter REAL_CONVERTER = new DefaultConverter();

    /**
     * Simple {@link Converter} implementation that knows how to convert to
     * {@link Character}.  For any other target type it throws an
     * {@link IllegalArgumentException}.  This is sufficient for the tests in
     * this class.
     */
//     private static class SimpleConverter extends Converter {

        @SuppressWarnings("unchecked")
        public <T> T convert(Object source, Class<T> target) {
            if (target == Character.class) {
                // Delegate to the static MapConversions method, passing this same
                // converter instance so that any nested conversion (e.g. map entry)
                // also works.
                return (T) MapConversions.toCharacter(source, this);
            }
            throw new IllegalArgumentException("Unsupported conversion target: " + target);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to avoid cross‑test interference.
        Mockito.reset(converter);
    }

    /**
     * Calls {@link MapConversions#toCharacter(Object, Converter)} with the supplied
     * {@code from} value and the provided {@code converter}.
     */
    private static Character invokeToCharacter(Object from, Converter converter) {
        return MapConversions.toCharacter(from, converter);
    }

    private static Stream<Arguments> basicTypeHandlingProvider() {
        return Stream.of(// Direct Character instance
        Arguments.of("Direct Character instance should be returned unchanged.", Character.valueOf('A'), REAL_CONVERTER, Character.valueOf('A')), // Single‑character String
        Arguments.of("A single‑character String is converted to the corresponding Character.", "Z", REAL_CONVERTER, Character.valueOf('Z')), // String longer than one character
        Arguments.of("String longer than one character cannot be converted.", "TooLong", REAL_CONVERTER, IllegalArgumentException.class), // Integer code point
        Arguments.of("Integer representing a Unicode code point is converted.", 65, REAL_CONVERTER, Character.valueOf('A')), // Null source
        Arguments.of("Null source value should result in a null return value.", null, REAL_CONVERTER, null), // Map with key "value" and Character entry
        Arguments.of("Map containing the key \"value\" with a Character entry should be converted.", mapOf(MapConversions.VALUE, 'B'), REAL_CONVERTER, Character.valueOf('B')), // Map with key "value" and single‑character String entry
        Arguments.of("Map containing the key \"value\" with a single‑character String entry should be converted.", mapOf(MapConversions.VALUE, "C"), REAL_CONVERTER, Character.valueOf('C')), // Map without a recognised key
        Arguments.of("Map without a recognised key cannot be converted.", mapOf("other", "D"), REAL_CONVERTER, IllegalArgumentException.class), // Null Converter argument
        Arguments.of("A null Converter argument is not allowed.", "E", null, IllegalArgumentException.class));
    }

    private static Stream<Arguments> numericHandlingProvider() {
        return Stream.of(Arguments.of("Short value representing a Unicode code point should be converted.", (short) 66, Character.valueOf('B')), Arguments.of("Long value within the char range should be converted.", 67L, Character.valueOf('C')), Arguments.of("Byte value representing a Unicode code point should be converted.", (byte) 68, Character.valueOf('D')), Arguments.of("Double value that is an exact integer code point should be converted.", 69.0d, Character.valueOf('E')), Arguments.of("Float value that is an exact integer code point should be converted.", 70.0f, Character.valueOf('F')));
    }

    private static Stream<Arguments> numericEdgeCasesProvider() {
        return Stream.of(Arguments.of("Zero code point should be converted to the null character.", 0, Character.valueOf('\u0000')), Arguments.of("Maximum valid char code point should be converted correctly.", 65535, Character.valueOf('\uFFFF')), Arguments.of("Negative code point is out of range and must trigger an exception.", -1, IllegalArgumentException.class), Arguments.of("Code point greater than Character.MAX_VALUE should cause an exception.", 65536, IllegalArgumentException.class));
    }

    private static Stream<Arguments> charSequenceProvider() {
        return Stream.of(Arguments.of("StringBuilder containing a single character should be converted.", new StringBuilder("G"), Character.valueOf('G')), Arguments.of("StringBuilder with length > 1 should raise an exception.", new StringBuilder("HI"), IllegalArgumentException.class), Arguments.of("StringBuffer containing a single character should be converted.", new StringBuffer("J"), Character.valueOf('J')), Arguments.of("Empty StringBuffer cannot be converted and must throw an exception.", new StringBuffer(""), IllegalArgumentException.class));
    }

    private static Stream<Arguments> mapKeyVariationsProvider() {
        return Stream.of(Arguments.of("Map with the alias key \"_v\" should be recognized and converted.", mapOf(MapConversions.V, 'K'), Character.valueOf('K')), Arguments.of("Map with key \"value\" containing an Integer code point should be converted.", mapOf(MapConversions.VALUE, 76), Character.valueOf('L')), Arguments.of("Map with key \"value\" whose associated value is null should result in null.", mapOf(MapConversions.VALUE, null), null), Arguments.of("Map with key \"value\" containing a non‑convertible type must raise an exception.", mapOf(MapConversions.VALUE, Boolean.TRUE), IllegalArgumentException.class));
    }

    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of("Arbitrary Object that is not a recognized source type should trigger exception.", new Object()), Arguments.of("Date instance cannot be converted to a Character and must cause exception.", new Date()), Arguments.of("UUID object is not a valid source for Character conversion and should raise exception.", UUID.randomUUID()));
    }

    private static Map<String, Object> mapOf(Object key, Object value) {
        Map<String, Object> map = new HashMap<>();
        map.put(String.valueOf(key), value);
        return map;
    }

    /**
     * Verify that a map containing a {@code "value"} entry is converted to the
     * corresponding {@link Character}.
     */
    @Test
    void toCharacter_convertsMapValueToCharacter() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put("value", "Z");
        // The Converter is expected to be asked to convert the map entry ("Z") to a Character.
        when(converter.convert("Z", Character.class)).thenReturn('Z');
        // WHEN
        Character result = MapConversions.toCharacter(source, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals('Z', result.charValue(), "The character value should match the map entry");
        verify(converter, times(1)).convert("Z", Character.class);
    }

    /**
     * Verify that passing {@code null} as the source returns {@code null}.
     * The implementation delegates to {@code fromMap} which returns {@code null}
     * for a {@code null} source.
     */
    @Test
    void toCharacter_nullSourceReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Character result = MapConversions.toCharacter(source, converter);
        // THEN
        assertNull(result, "Result should be null when the source map is null");
        verifyNoInteractions(converter);
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("basicTypeHandlingProvider")
//     void toCharacter_basicTypeHandling(String description, Object from, Converter converter, Object expected) {
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             assertThrows((Class<? extends Throwable>) expected, () -> invokeToCharacter(from, conv), description);
//         } else {
//             Character result = invokeToCharacter(from, conv);
//             assertEquals(expected, result, description);
//         }
//     }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericHandlingProvider")
    void toCharacter_numericHandling(String description, Number from, Character expected) {
        Character result = invokeToCharacter(from, REAL_CONVERTER);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericEdgeCasesProvider")
    void toCharacter_numericEdgeCases(String description, Number from, Object expected) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> invokeToCharacter(from, REAL_CONVERTER), description);
        } else {
            Character result = invokeToCharacter(from, REAL_CONVERTER);
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("charSequenceProvider")
    void toCharacter_charSequenceHandling(String description, CharSequence from, Object expected) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> invokeToCharacter(from, REAL_CONVERTER), description);
        } else {
            Character result = invokeToCharacter(from, REAL_CONVERTER);
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mapKeyVariationsProvider")
    void toCharacter_mapKeyVariations(String description, Map<String, Object> map, Object expected) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> invokeToCharacter(map, REAL_CONVERTER), description);
        } else {
            Character result = invokeToCharacter(map, REAL_CONVERTER);
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedSourceProvider")
    void toCharacter_unsupportedSources(String description, Object from) {
        assertThrows(IllegalArgumentException.class, () -> invokeToCharacter(from, REAL_CONVERTER), description);
    }

    @Test
    void toCharacter_emptyStringThrows() {
        assertThrows(IllegalArgumentException.class, () -> invokeToCharacter("", REAL_CONVERTER), "Empty string cannot be converted to a Character and must raise IllegalArgumentException.");
    }
}