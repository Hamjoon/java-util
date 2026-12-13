package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import com.cedarsoftware.util.convert.Converter.ConversionPair;
import java.util.Date;

// kept to match the provided template; not used here
@ExtendWith(MockitoExtension.class)
class Converter_pair_Test {

    /**
     * Helper that uses reflection to obtain the (package‑private) {@code source}
     * field of {@link ConversionPair}.  The test suite is allowed to use
     * reflection for verification purposes as long as it does not invoke
     * private methods of the class under test.
     */
    private static Class<?> getSourceClass(ConversionPair pair) {
        try {
            var field = ConversionPair.class.getDeclaredField("source");
            field.setAccessible(true);
            return (Class<?>) field.get(pair);
        } catch (Exception e) {
            throw new AssertionError("Unable to access source field of ConversionPair", e);
        }
    }

    /**
     * Helper that uses reflection to obtain the (package‑private) {@code target}
     * field of {@link ConversionPair}.
     */
    private static Class<?> getTargetClass(ConversionPair pair) {
        try {
            var field = ConversionPair.class.getDeclaredField("target");
            field.setAccessible(true);
            return (Class<?>) field.get(pair);
        } catch (Exception e) {
            throw new AssertionError("Unable to access target field of ConversionPair", e);
        }
    }

    /**
     * Supplies all test cases from the JSON description.  Each {@link Arguments}
     * consists of:
     * <ul>
     *   <li>source class (may be {@code null})</li>
     *   <li>target class (may be {@code null})</li>
     *   <li>boolean indicating whether a {@link NullPointerException} is expected</li>
     *   <li>human‑readable description (used only for the test name)</li>
     * </ul>
     */
    static Stream<Arguments> pairTestCases() {
        return Stream.of(// ----- basic functionality and edge cases -----
        Arguments.of(String.class, Integer.class, false, "Typical use‑case: two different, non‑null reference types"), Arguments.of(String.class, String.class, false, "Both arguments are the same class"), Arguments.of(int.class, double.class, false, "Primitive type arguments are accepted"), Arguments.of(null, Boolean.class, true, "Source argument is null"), Arguments.of(Date.class, null, true, "Target argument is null"), Arguments.of(null, null, true, "Both arguments are null"), // ----- additional type combinations -----
        Arguments.of(java.util.List.class, java.util.Collection.class, false, "Source is an interface, target is a super‑interface"), Arguments.of(java.time.DayOfWeek.class, Enum.class, false, "Source is an enum, target is Enum.class"), Arguments.of(java.lang.Override.class, java.lang.annotation.Annotation.class, false, "Source is an annotation type, target is Annotation interface"), Arguments.of(Integer.class, int.class, false, "Source wrapper, target primitive"), Arguments.of(int[].class, Object.class, false, "Source is a primitive array, target is Object"), Arguments.of(String[][].class, Object.class, false, "Source is a multi‑dimensional reference array, target is Object"), Arguments.of(void.class, Void.class, false, "Source is void primitive, target is Void wrapper"), Arguments.of(java.util.HashMap.class, java.util.Map.class, false, "Source concrete, target interface it implements"), Arguments.of(String.class, String.class, false, "Repeated case with identical reference type"));
    }

    @Test
    void pairCreatesNonNullConversionPair() {
        ConversionPair cp = Converter.pair(String.class, Integer.class);
        assertNotNull(cp, "pair should never return null");
    }

    @Test
    void pairEqualityAndHashCode() {
        ConversionPair first = Converter.pair(Long.class, Double.class);
        ConversionPair second = Converter.pair(Long.class, Double.class);
        // Different instances
        assertNotSame(first, second, "Two calls should produce distinct objects");
        // Equality contract
        assertEquals(first, second, "Pairs with identical source/target must be equal");
        assertEquals(first.hashCode(), second.hashCode(), "Equal pairs must have identical hash codes");
    }

    @Test
    void pairWorksAsMapKey() {
        Map<ConversionPair, String> map = new HashMap<>();
        ConversionPair key1 = Converter.pair(Boolean.class, String.class);
        map.put(key1, "boolean-to-string");
        // Retrieve with a *new* but equal pair
        ConversionPair key2 = Converter.pair(Boolean.class, String.class);
        assertEquals("boolean-to-string", map.get(key2), "ConversionPair must be usable as a map key (equals/hashCode)");
    }

    @Test
    void pairPreservesPrimitiveTypes() {
        // Primitive source, wrapper target
        ConversionPair primitivePair = Converter.pair(int.class, Integer.class);
        ConversionPair recreatedPair = Converter.pair(int.class, Integer.class);
        assertEquals(primitivePair, recreatedPair, "Primitive source class must be preserved exactly");
        assertEquals(int.class, getSourceClass(primitivePair), "Source class should be the primitive int.class");
        assertEquals(Integer.class, getTargetClass(primitivePair), "Target class should be Integer.class");
    }

    @Test
    void pairRejectsNullSource() {
        assertThrows(NullPointerException.class, () -> Converter.pair(null, String.class), "Null source class should cause NPE");
    }

    @Test
    void pairRejectsNullTarget() {
        assertThrows(NullPointerException.class, () -> Converter.pair(String.class, null), "Null target class should cause NPE");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("pairTestCases")
    void pairBehaviour(Class<?> source, Class<?> target, boolean expectNPE, String description) {
        if (expectNPE) {
            // Expect a NullPointerException when either argument is null
            assertThrows(NullPointerException.class, () -> Converter.pair(source, target), "Expected NPE for case: " + description);
        } else {
            // Normal (non‑exception) path
            ConversionPair pair = Converter.pair(source, target);
            assertNotNull(pair, "pair should not be null for case: " + description);
            assertEquals(source, getSourceClass(pair), "Source class mismatch for case: " + description);
            assertEquals(target, getTargetClass(pair), "Target class mismatch for case: " + description);
        }
    }
}