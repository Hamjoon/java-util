package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.List;
import java.util.Set;
import java.util.EnumSet;
import java.util.UUID;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.TreeMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_isDirectConversionSupported_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is an interface with default methods; an empty
        // anonymous implementation gives us the default configuration.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    static Stream<Arguments> directConversionInMapProvider() {
        return Stream.of(
                Arguments.of("String → Integer is a built‑in conversion and should be reported as supported",
                        String.class, Integer.class, true)
        );
    }

    static Stream<Arguments> collectionConversionProvider() {
        return Stream.of(
                Arguments.of("List → Set conversion is handled by collection conversion logic",
                        List.class, Set.class, true)
        );
    }

    static Stream<Arguments> arrayToArrayProvider() {
        return Stream.of(
                Arguments.of("String[] → Integer[] : component conversion (String → Integer) is supported",
                        String[].class, Integer[].class, true),
                Arguments.of("String[] → LocalDate[] : component conversion (String → LocalDate) is NOT supported",
                        String[].class, LocalDate[].class, false)
        );
    }

    static Stream<Arguments> nullArgumentsProvider() {
        return Stream.of(
                Arguments.of(null, Integer.class),
                Arguments.of(String.class, null),
                Arguments.of(null, null)
        );
    }

    @Test
    void directConversionDefinedInMap_isSupported() {
        // String → Integer is a classic built‑in conversion.
        assertTrue(converter.isDirectConversionSupported(String.class, Integer.class),
                "String → Integer should be reported as directly supported");
    }

    @Test
    void collectionConversionSupported_isSupported() {
        // List → Set conversion is handled by the collection conversion logic.
        assertTrue(converter.isDirectConversionSupported(List.class, Set.class),
                "List → Set should be reported as directly supported via collection conversion");
    }

    @Test
    void arrayToArrayComponentConversionSupported_isSupported() {
        // String[] → Integer[] : component conversion (String → Integer) is supported,
        // therefore the whole array conversion should be reported as supported.
        assertTrue(converter.isDirectConversionSupported(String[].class, Integer[].class),
                "String[] → Integer[] should be supported because component conversion is supported");
    }

    @Test
    void arrayToArrayComponentConversionNotSupported_isNotSupported() {
        // Thread[] → String[] : Thread has no built‑in conversion to String,
        // so the recursive check must return false.
        assertFalse(converter.isDirectConversionSupported(Thread[].class, String[].class),
                "Thread[] → String[] should NOT be supported because component conversion fails");
    }

    @Test
    void noConversionPath_isNotSupported() {
        // An arbitrary class that has no known conversion to another arbitrary class.
        assertFalse(converter.isDirectConversionSupported(Thread.class, UUID.class),
                "Thread → UUID should not be reported as directly supported");
    }

    /* -------------------------------------------------------
       3. Array‑to‑array conversion (component conversion supported / not supported)
       ------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("arrayToArrayProvider")
    void arrayToArrayComponentConversion_isSupported(String description, Class<?> source, Class<?> target, boolean expected) {
        assertEquals(expected, converter.isDirectConversionSupported(source, target), description);
    }

    /* -------------------------------------------------------
       5. Null arguments handling – expect NPE
       ------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] source={0}, target={1}")
    @MethodSource("nullArgumentsProvider")
    void nullArguments_shouldThrowNPE(Class<?> source, Class<?> target) {
        assertThrows(NullPointerException.class,
                () -> converter.isDirectConversionSupported(source, target),
                "Expected NullPointerException for null arguments");
    }

    /* -------------------------------------------------------
       6. Identity conversion (same source and target) – should be false
       ------------------------------------------------------- */
    @Test
    void identityConversion_sameType_isNotSupported() {
        assertFalse(converter.isDirectConversionSupported(Integer.class, Integer.class),
                "Identity conversion (Integer → Integer) should return false");
    }

    /* -------------------------------------------------------
       7. Array → Collection conversion
       ------------------------------------------------------- */
    @Test
    void arrayToCollectionConversion_isSupported() {
        assertTrue(converter.isDirectConversionSupported(String[].class, List.class),
                "Array → Collection (String[] → List) should be supported");
    }

    /* -------------------------------------------------------
       8. Collection → Array conversion
       ------------------------------------------------------- */
    @Test
    void collectionToArrayConversion_isSupported() {
        assertTrue(converter.isDirectConversionSupported(Set.class, Integer[].class),
                "Collection → Array (Set → Integer[]) should be supported");
    }

    /* -------------------------------------------------------
       9. Multi‑dimensional array conversion – supported component conversion
       ------------------------------------------------------- */
    @Test
    void multiDimensionalArraySupported_isSupported() {
        assertTrue(converter.isDirectConversionSupported(String[][].class, Integer[][].class),
                "String[][] → Integer[][] should be supported (recursive component conversion)");
    }

    /* -------------------------------------------------------
      10. Multi‑dimensional array conversion – unsupported component conversion
      ------------------------------------------------------- */
    @Test
    void multiDimensionalArrayNotSupported_isNotSupported() {
        assertFalse(converter.isDirectConversionSupported(String[][].class, LocalDate[][].class),
                "String[][] → LocalDate[][] should NOT be supported (component conversion fails)");
    }

    /* -------------------------------------------------------
      11. Primitive array → wrapper array conversion (unsupported)
      ------------------------------------------------------- */
    @Test
    void primitiveArrayToWrapperArray_isNotSupported() {
        assertFalse(converter.isDirectConversionSupported(int[].class, Integer[].class),
                "int[] → Integer[] should NOT be supported (no direct primitive‑to‑wrapper conversion)");
    }

    /* -------------------------------------------------------
      12. Reverse collection conversion (Set → List)
      ------------------------------------------------------- */
    @Test
    void reverseCollectionConversion_isSupported() {
        assertTrue(converter.isDirectConversionSupported(Set.class, List.class),
                "Set → List should be supported by collection conversion logic");
    }

    /* -------------------------------------------------------
      13. EnumSet → Set conversion
      ------------------------------------------------------- */
    @Test
    void enumSetToSetConversion_isSupported() {
        // EnumSet is a concrete class; we only need the raw type for the check.
        assertTrue(converter.isDirectConversionSupported(EnumSet.class, Set.class),
                "EnumSet → Set should be supported");
    }

    /* -------------------------------------------------------
      14. Map conversion not supported
      ------------------------------------------------------- */
    @Test
    void mapToMapConversion_isNotSupported() {
        assertFalse(converter.isDirectConversionSupported(HashMap.class, TreeMap.class),
                "HashMap → TreeMap should NOT be supported as a direct conversion");
    }
}