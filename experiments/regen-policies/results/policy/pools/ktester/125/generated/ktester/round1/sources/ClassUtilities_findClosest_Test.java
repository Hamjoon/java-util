package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.*;

class ClassUtilities_findClosest_Test {

    /**
     * Convert a textual representation of a class into a {@link Class} object.
     * Supports fully‑qualified class names, primitive names (e.g. "int") and the
     * special literal "null" which maps to {@code null}.
     */
    private static Class<?> classFrom(String name) {
        if (name == null) {
            return null;
        }
        switch(name) {
            case "byte":
                return byte.class;
            case "short":
                return short.class;
            case "int":
                return int.class;
            case "long":
                return long.class;
            case "float":
                return float.class;
            case "double":
                return double.class;
            case "char":
                return char.class;
            case "boolean":
                return boolean.class;
            case "void":
                return void.class;
            default:
                try {
                    return Class.forName(name);
                } catch (ClassNotFoundException e) {
                    throw new IllegalArgumentException("Unable to load class: " + name, e);
                }
        }
    }

    /**
     * Build a {@code Map<Class<?>, String>} from a JSON‑like map where the key is a
     * string representation of a class (or the literal "null").
     */
    private static Map<Class<?>, String> buildCandidateMap(Map<String, String> raw) {
        Map<Class<?>, String> map = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : raw.entrySet()) {
            Class<?> key = classFrom(e.getKey());
            map.put(key, e.getValue());
        }
        return map;
    }

    static Stream<Arguments> noCompatibleCandidatesProvider() {
        return Stream.of(// unrelated candidates, non‑null default
        Arguments.of(String.class, buildCandidateMap(Map.of("java.lang.Integer", "intVal", "java.lang.Double", "doubleVal")), "default", "default"), // unrelated candidates, null default
        Arguments.of(String.class, buildCandidateMap(Map.of("java.lang.Integer", "intVal")), null, null));
    }

    @Test
    @DisplayName("Direct match returns the associated value immediately")
    void testFindClosest_DirectMatch() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(Number.class, "number");
        candidates.put(Integer.class, "integer");
        candidates.put(Double.class, "double");
        // clazz is exactly Integer.class – should return the value for Integer
        String result = ClassUtilities.findClosest(Integer.class, candidates, "default");
        assertEquals("integer", result, "Direct match should return the exact candidate value");
    }

    @Test
    @DisplayName("Closest superclass / interface is selected when no direct match")
    void testFindClosest_InheritanceDistance() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(Number.class, "number");
        candidates.put(Comparable.class, "comparable");
        candidates.put(Object.class, "object");
        // Integer extends Number and implements Comparable<Integer>
        // Both Number and Comparable are one step away; Object is two steps away.
        // The method should pick the candidate with the smallest distance.
        String result = ClassUtilities.findClosest(Integer.class, candidates, "default");
        // The tie‑breaker prefers the candidate that shouldPreferNewCandidate deems better.
        // In the current implementation Number is preferred over Comparable.
        assertEquals("number", result, "Closest superclass (Number) should be chosen over other candidates");
    }

    @Test
    @DisplayName("When no candidate is assignable, default value is returned")
    void testFindClosest_NoAssignableCandidateReturnsDefault() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(String.class, "string");
        candidates.put(java.util.List.class, "list");
        // Integer does not extend String nor implement List
        String result = ClassUtilities.findClosest(Integer.class, candidates, "default");
        assertEquals("default", result, "When no candidate matches, the default value must be returned");
    }

    @Test
    @DisplayName("Null arguments produce NullPointerException")
    void testFindClosest_NullArguments() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(Object.class, "object");
        assertThrows(NullPointerException.class, () -> ClassUtilities.findClosest(null, candidates, "default"), "Null target class should cause NPE");
        assertThrows(NullPointerException.class, () -> ClassUtilities.findClosest(Object.class, null, "default"), "Null candidate map should cause NPE");
    }

    @Test
    @DisplayName("Tie‑breaking prefers a more specific candidate when distances are equal")
    void testFindClosest_TieBreakingPrefersMoreSpecific() {
        // Two interfaces are both one step away from ArrayList
        // java.util.List is a sub‑interface of java.util.Collection
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(java.util.Collection.class, "collection");
        candidates.put(java.util.List.class, "list");
        // ArrayList implements List (which extends Collection)
        String result = ClassUtilities.findClosest(java.util.ArrayList.class, candidates, "default");
        // The implementation prefers the more specific interface (List) over its super‑interface (Collection)
        assertEquals("list", result, "When distances are equal, the more specific candidate should win");
    }

    /* ------------------------------------------------------------
     *  1. Null arguments validation
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Null target class → NullPointerException with correct message")
    void testFindClosest_nullClazz() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(Object.class, "object");
        NullPointerException npe = assertThrows(NullPointerException.class, () -> ClassUtilities.findClosest(null, candidates, "default"));
        assertEquals("Class cannot be null", npe.getMessage());
    }

    @Test
    @DisplayName("Null candidate map → NullPointerException with correct message")
    void testFindClosest_nullCandidateMap() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> ClassUtilities.findClosest(String.class, null, "default"));
        assertEquals("CandidateClasses classes map cannot be null", npe.getMessage());
    }

    /* ------------------------------------------------------------
     *  2. Direct match shortcut
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Exact class key returns its associated value immediately")
    void testFindClosest_directMatch() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(String.class, "directMatch");
        String result = ClassUtilities.findClosest(String.class, candidates, "default");
        assertEquals("directMatch", result);
    }

    /* ------------------------------------------------------------
     *  3. No compatible candidates – return default (including null default)
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "{index}: default={2}")
    @MethodSource("noCompatibleCandidatesProvider")
    @DisplayName("When no candidate is assignable, the default (including null) is returned")
    void testFindClosest_noCompatibleCandidates(Class<?> clazz, Map<Class<?>, String> candidates, Object defaultValue, Object expected) {
        // The map stores String values, so the default must be a String (or null).
        String result = ClassUtilities.findClosest(clazz, candidates, (String) defaultValue);
        assertEquals(expected, result);
    }

    /* ------------------------------------------------------------
     *  4. Single compatible candidate – distance wins
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Only one compatible candidate wins")
    void testFindClosest_singleCompatible() {
        Map<Class<?>, String> candidates = buildCandidateMap(Map.of("java.util.List", "listVal"));
        String result = ClassUtilities.findClosest(ArrayList.class, candidates, "default");
        assertEquals("listVal", result);
    }

    /* ------------------------------------------------------------
     *  5. Multiple candidates – choose smallest distance
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Select candidate with smallest inheritance distance")
    void testFindClosest_smallestDistance() {
        Map<Class<?>, String> candidates = buildCandidateMap(Map.of("java.lang.Number", "numberVal", "java.lang.Object", "objectVal"));
        String result = ClassUtilities.findClosest(Integer.class, candidates, "default");
        assertEquals("numberVal", result);
    }

    /* ------------------------------------------------------------
     *  6. Tie‑breaking – more specific candidate wins
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Tie – more specific interface wins (shouldPreferNewCandidate true)")
    void testFindClosest_tieMoreSpecific() {
        Map<Class<?>, String> candidates = buildCandidateMap(Map.of("java.util.Collection", "colVal", "java.util.List", "listVal"));
        String result = ClassUtilities.findClosest(ArrayList.class, candidates, "default");
        assertEquals("listVal", result);
    }

    /* ------------------------------------------------------------
     *  7. Tie‑breaking – less specific candidate ignored
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Tie – less specific candidate does not replace the current best")
    void testFindClosest_tieLessSpecific() {
        // Order reversed compared to the previous test: List first, then Collection
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(classFrom("java.util.List"), "listVal");
        candidates.put(classFrom("java.util.Collection"), "colVal");
        String result = ClassUtilities.findClosest(ArrayList.class, candidates, "default");
        assertEquals("listVal", result);
    }

    /* ------------------------------------------------------------
     *  8. Empty candidate map
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Empty candidate map returns default")
    void testFindClosest_emptyMap() {
        Map<Class<?>, String> empty = Collections.emptyMap();
        String result = ClassUtilities.findClosest(String.class, empty, "default");
        assertEquals("default", result);
    }

    /* ------------------------------------------------------------
     *  9. Subclass candidate is ignored (candidate is subclass of target)
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Candidate that is a subclass of the target is ignored")
    void testFindClosest_subclassIgnored() {
        Map<Class<?>, String> candidates = buildCandidateMap(Map.of("java.lang.Integer", "intVal"));
        String result = ClassUtilities.findClosest(Number.class, candidates, "default");
        assertEquals("default", result);
    }

    /* ------------------------------------------------------------
     * 10. Primitive vs wrapper – primitive target
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Primitive target does not match wrapper candidate")
    void testFindClosest_primitiveTarget() {
        Map<Class<?>, String> candidates = buildCandidateMap(Map.of("java.lang.Integer", "wrapperVal"));
        String result = ClassUtilities.findClosest(int.class, candidates, "default");
        assertEquals("default", result);
    }

    /* ------------------------------------------------------------
     * 11. Primitive vs wrapper – wrapper target
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Wrapper target does not match primitive candidate")
    void testFindClosest_wrapperTarget() {
        Map<Class<?>, String> candidates = buildCandidateMap(Map.of("int", "primitiveVal"));
        String result = ClassUtilities.findClosest(Integer.class, candidates, "default");
        assertEquals("default", result);
    }

    /* ------------------------------------------------------------
     * 12. Multiple same‑distance unrelated candidates – first wins
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("When distances are equal and neither is more specific, first entry wins")
    void testFindClosest_firstWinsOnEqualDistance() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(classFrom("java.util.RandomAccess"), "raVal");
        candidates.put(classFrom("java.util.List"), "listVal");
        String result = ClassUtilities.findClosest(ArrayList.class, candidates, "default");
        assertEquals("raVal", result);
    }

    /* ------------------------------------------------------------
     * 13. Interface target – choose nearest super‑interface
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Interface target selects nearest super‑interface")
    void testFindClosest_interfaceTarget() {
        Map<Class<?>, String> candidates = buildCandidateMap(Map.of("java.util.Collection", "colVal", "java.lang.Iterable", "iterVal"));
        String result = ClassUtilities.findClosest(List.class, candidates, "default");
        assertEquals("colVal", result);
    }

    /* ------------------------------------------------------------
     * 14. Candidate is more specific sub‑interface – ignored
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Candidate that is a sub‑interface of the target is ignored")
    void testFindClosest_subInterfaceIgnored() {
        Map<Class<?>, String> candidates = buildCandidateMap(Map.of("java.util.List", "listVal"));
        String result = ClassUtilities.findClosest(Collection.class, candidates, "default");
        assertEquals("default", result);
    }

    /* ------------------------------------------------------------
     * 15. Null key in candidate map
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Map entry with null key causes NullPointerException")
    void testFindClosest_nullKeyInMap() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        // explicit null key
        candidates.put(null, "nullKeyValue");
        NullPointerException npe = assertThrows(NullPointerException.class, () -> ClassUtilities.findClosest(String.class, candidates, "default"));
        // The exact message depends on the internal implementation; we only assert the type.
        assertNotNull(npe.getMessage());
    }

    /* ------------------------------------------------------------
     *  Existing tests from the starter file (kept for completeness)
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("Direct match returns the associated value immediately (starter test)")
    void testFindClosest_DirectMatch_Starter() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(Number.class, "number");
        candidates.put(Integer.class, "integer");
        candidates.put(Double.class, "double");
        String result = ClassUtilities.findClosest(Integer.class, candidates, "default");
        assertEquals("integer", result, "Direct match should return the exact candidate value");
    }

    @Test
    @DisplayName("Closest superclass / interface is selected when no direct match (starter test)")
    void testFindClosest_InheritanceDistance_Starter() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(Number.class, "number");
        candidates.put(Comparable.class, "comparable");
        candidates.put(Object.class, "object");
        String result = ClassUtilities.findClosest(Integer.class, candidates, "default");
        assertEquals("number", result, "Closest superclass (Number) should be chosen over other candidates");
    }

    @Test
    @DisplayName("When no candidate is assignable, default value is returned (starter test)")
    void testFindClosest_NoAssignableCandidateReturnsDefault_Starter() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(String.class, "string");
        candidates.put(java.util.List.class, "list");
        String result = ClassUtilities.findClosest(Integer.class, candidates, "default");
        assertEquals("default", result, "When no candidate matches, the default value must be returned");
    }

    @Test
    @DisplayName("Tie‑breaking prefers a more specific candidate when distances are equal (starter test)")
    void testFindClosest_TieBreakingPrefersMoreSpecific_Starter() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(java.util.Collection.class, "collection");
        candidates.put(java.util.List.class, "list");
        String result = ClassUtilities.findClosest(java.util.ArrayList.class, candidates, "default");
        assertEquals("list", result, "When distances are equal, the more specific candidate should win");
    }
}
