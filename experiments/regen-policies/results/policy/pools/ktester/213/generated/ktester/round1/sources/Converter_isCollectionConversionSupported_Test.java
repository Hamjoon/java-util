package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.time.DayOfWeek;

class Converter_isCollectionConversionSupported_Test {

    private static Stream<Class<?>> enumSetTargetProvider() {
        return Stream.of(String[].class, ArrayList.class);
    }

    /**
     * Supplies the raw scenarios extracted from the JSON description.
     */
    private static Stream<Arguments> jsonScenarioProvider() {
        return Stream.of(// Invalid source types – quick‑check returns false
        Arguments.of(String.class, List.class, false), // Array source to Collection target – conversion supported
        Arguments.of(String[].class, List.class, true), // Array source to Array target with same component type – conversion not needed
        Arguments.of(Integer[].class, Integer[].class, false), // Array source to Array target with different component type – conversion supported
        Arguments.of(String[].class, Integer[].class, true), // Collection source to Array target – conversion supported
        Arguments.of(ArrayList.class, String[].class, true), // Collection source to Collection target – conversion supported
        Arguments.of(HashSet.class, List.class, true), // Collection source to non‑collection/non‑array target – conversion not supported
        Arguments.of(ArrayList.class, String.class, false), // EnumSet source to Array target – conversion supported
        Arguments.of(EnumSet.class, DayOfWeek[].class, true), // EnumSet source to Collection target – conversion supported
        Arguments.of(EnumSet.class, List.class, true), // EnumSet source to Enum target – conversion supported (creates EnumSet of that Enum)
        Arguments.of(EnumSet.class, DayOfWeek.class, true), // Enum target with array source – conversion supported
        Arguments.of(DayOfWeek[].class, DayOfWeek.class, true), // Enum target with collection source – conversion supported
        Arguments.of(ArrayList.class, DayOfWeek.class, true), // Target is EnumSet – method should throw IllegalArgumentException
        Arguments.of(String[].class, EnumSet.class, IllegalArgumentException.class), Arguments.of(ArrayList.class, EnumSet.class, IllegalArgumentException.class), // Null sourceType argument – should throw NullPointerException
        Arguments.of(null, List.class, NullPointerException.class), // Null target argument – should throw NullPointerException
        Arguments.of(ArrayList.class, null, NullPointerException.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unsupportedSourceTypesReturnFalse() {
        assertFalse(Converter.isCollectionConversionSupported(String.class, List.class));
        assertFalse(Converter.isCollectionConversionSupported(Integer.class, Set.class));
        assertFalse(Converter.isCollectionConversionSupported(Map.class, Collection.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void targetEnumSetThrowsException() {
        // Source must be an array, collection or EnumSet to reach the EnumSet check.
        // array → passes the quick‑check
        Class<?> source = String[].class;
        // EnumSet target triggers the exception
        Class<?> target = EnumSet.class;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Converter.isCollectionConversionSupported(source, target));
        assertTrue(ex.getMessage().contains("To convert to EnumSet"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void targetEnumSupportedWhenSourceIsArrayOrCollection() {
        // array source
        assertTrue(Converter.isCollectionConversionSupported(DayOfWeek[].class, DayOfWeek.class));
        // collection source
        assertTrue(Converter.isCollectionConversionSupported(List.class, DayOfWeek.class));
        // non‑array/collection source should be false (quick‑check fails first)
        assertFalse(Converter.isCollectionConversionSupported(String.class, DayOfWeek.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void enumSetSourceCanConvertToArrayOrCollection() {
        // source is an EnumSet type
        Class<?> source = EnumSet.class;
        // to array
        assertTrue(Converter.isCollectionConversionSupported(source, DayOfWeek[].class));
        // to collection
        assertTrue(Converter.isCollectionConversionSupported(source, List.class));
        // to non‑array/non‑collection → false
        assertFalse(Converter.isCollectionConversionSupported(source, String.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void collectionSourceCanConvertToArrayOrCollection() {
        // any collection type
        Class<?> source = Collection.class;
        // to array
        assertTrue(Converter.isCollectionConversionSupported(source, Integer[].class));
        // to another collection
        assertTrue(Converter.isCollectionConversionSupported(source, Set.class));
        // to non‑array/non‑collection → false
        assertFalse(Converter.isCollectionConversionSupported(source, Map.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void arraySourceToCollectionIsAlwaysTrue() {
        assertTrue(Converter.isCollectionConversionSupported(Integer[].class, List.class));
        assertTrue(Converter.isCollectionConversionSupported(String[].class, Set.class));
    }

    @Test
    void arraySourceToArraySameComponentIsFalse() {
        assertFalse(Converter.isCollectionConversionSupported(Integer[].class, Integer[].class));
        assertFalse(Converter.isCollectionConversionSupported(String[].class, String[].class));
    }

    @Test
    void arraySourceToArrayDifferentComponentIsTrue() {
        assertTrue(Converter.isCollectionConversionSupported(Integer[].class, Long[].class));
        assertTrue(Converter.isCollectionConversionSupported(String[].class, CharSequence[].class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fallbackReturnsFalseWhenLogicReachesEnd() {
        // Use a source that passes the quick‑check but none of the later branches.
        // The only way to hit the final return is theoretically impossible,
        // but we can still assert the method returns false for a clearly invalid combo.
        assertFalse(Converter.isCollectionConversionSupported(EnumSet.class, EnumSet.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void enumSetSourceCanConvertToArrayOrCollectionOrEnum() {
        // source is an EnumSet type
        Class<?> source = EnumSet.class;
        // to array
        assertTrue(Converter.isCollectionConversionSupported(source, DayOfWeek[].class));
        // to collection
        assertTrue(Converter.isCollectionConversionSupported(source, List.class));
        // to enum (creates an EnumSet of that enum)
        assertTrue(Converter.isCollectionConversionSupported(source, DayOfWeek.class));
        // to non‑array/non‑collection/non‑enum → false
        assertFalse(Converter.isCollectionConversionSupported(source, String.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullSourceTypeThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converter.isCollectionConversionSupported(null, List.class));
    }

    @Test
    void nullTargetThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converter.isCollectionConversionSupported(ArrayList.class, null));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: source={0}, target={1} → {2}")
    @MethodSource("jsonScenarioProvider")
    void jsonDrivenScenarios(Class<?> source, Class<?> target, Object expected) {
        if (expected instanceof Boolean) {
            boolean result = Converter.isCollectionConversionSupported(source, target);
            assertEquals(expected, result);
        } else if (expected instanceof Class && ((Class<?>) expected).equals(IllegalArgumentException.class)) {
            assertThrows(IllegalArgumentException.class, () -> Converter.isCollectionConversionSupported(source, target));
        } else if (expected instanceof Class && ((Class<?>) expected).equals(NullPointerException.class)) {
            assertThrows(NullPointerException.class, () -> Converter.isCollectionConversionSupported(source, target));
        } else {
            fail("Unsupported expected type: " + expected);
        }
    }
}
