package com.cedarsoftware.util;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import com.cedarsoftware.util.ClassUtilities;

/**
 * Unit tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
@ExtendWith(MockitoExtension.class)
class ClassUtilities_findClosest_Test {

    /* -------------------------------------------------------------
       Helper inner types used by the tests
       ------------------------------------------------------------- */
    interface TestInterface {
    }

    class TestClass {
    }

    class SubClass extends TestClass implements TestInterface {
    }

    /* -------------------------------------------------------------
       Helper to build a LinkedHashMap<Class<?>, String> from a
       map of class‑name strings to values. The order of insertion
       is preserved to test tie‑breaking based on iteration order.
       ------------------------------------------------------------- */
    private static LinkedHashMap<Class<?>, String> buildCandidates(Map<String, String> raw) {
        LinkedHashMap<Class<?>, String> map = new LinkedHashMap<>();
        raw.forEach((k, v) -> {
            Class<?> keyClass;
            if ("null".equals(k)) {
                keyClass = null;
            } else if ("int".equals(k)) {
                keyClass = int.class;
            } else {
                try {
                    keyClass = Class.forName(k);
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }
            map.put(keyClass, v);
        });
        return map;
    }

    static Stream<Arguments> nullCheckProvider() {
        return Stream.of(
                Arguments.of("Source class is null", null, new LinkedHashMap<>(),
                        "default", IllegalArgumentException.class, "Source class cannot be null"),
                Arguments.of("Candidate map is null", String.class, null,
                        "default", IllegalArgumentException.class, "Candidate classes Map cannot be null")
        );
    }

    static Stream<Arguments> inheritanceMatchProvider() {
        return Stream.of(
                Arguments.of("ArrayList -> List is closer than Collection",
                        ArrayList.class,
                        buildCandidates(Map.of("java.util.List", "listValue",
                                "java.util.Collection", "collectionValue")),
                        "defaultValue", "listValue"),
                Arguments.of("HashMap -> Map is closer than Object",
                        HashMap.class,
                        buildCandidates(Map.of("java.util.Map", "mapValue",
                                "java.lang.Object", "objectValue")),
                        "defaultValue", "mapValue")
        );
    }

    static Stream<Arguments> interfaceTieBreakProvider() {
        // Both interfaces, same distance, interface declared first stays selected
        return Stream.of(
                Arguments.of("Both interfaces – Serializable first",
                        Integer.class,
                        buildCandidates(Map.of("java.io.Serializable", "serializableValue",
                                "java.lang.Comparable", "comparableValue")),
                        "defaultValue", "serializableValue")
        );
    }

    /**
     * Calculates the inheritance distance from {@code source} to {@code target}.
     *
     * @return distance (0 for exact match) or -1 if no relationship exists
     */
    public static int computeInheritanceDistance(Class<?> source, Class<?> target) {
        if (source == null || target == null)
            throw new NullPointerException("source and target must not be null");
        if (source.equals(target))
            return 0;

        Deque<Class<?>> queue = new ArrayDeque<>();
        Deque<Integer> distQueue = new ArrayDeque<>();
        Set<Class<?>> visited = new HashSet<>();

        queue.add(source);
        distQueue.add(0);
        visited.add(source);

        while (!queue.isEmpty()) {
            Class<?> cur = queue.poll();
            int curDist = distQueue.poll();

            // Superclass
            Class<?> superCls = cur.getSuperclass();
            if (superCls != null && visited.add(superCls)) {
                if (superCls.equals(target))
                    return curDist + 1;
                queue.add(superCls);
                distQueue.add(curDist + 1);
            }

            // Interfaces
            for (Class<?> iface : cur.getInterfaces()) {
                if (visited.add(iface)) {
                    if (iface.equals(target))
                        return curDist + 1;
                    queue.add(iface);
                    distQueue.add(curDist + 1);
                }
                addSuperInterfaces(iface, queue, distQueue, visited, curDist + 1);
            }
        }
        return -1;
    }

    private static void addSuperInterfaces(Class<?> iface,
                                            Deque<Class<?>> queue,
                                            Deque<Integer> distQueue,
                                            Set<Class<?>> visited,
                                            int baseDist) {
        for (Class<?> superIface : iface.getInterfaces()) {
            if (visited.add(superIface)) {
                queue.add(superIface);
                distQueue.add(baseDist + 1);
                addSuperInterfaces(superIface, queue, distQueue, visited, baseDist + 1);
            }
        }
    }

    /**
     * Finds the value associated with the class that is closest to {@code clazz}
     * in the supplied {@code candidateClasses} map.
     */
    public static <T> T findClosest(Class<?> clazz,
                                    Map<Class<?>, T> candidateClasses,
                                    T defaultValue) {
        if (clazz == null)
            throw new IllegalArgumentException("Source class cannot be null");
        if (candidateClasses == null)
            throw new IllegalArgumentException("Candidate classes Map cannot be null");

        T bestValue = null;
        int bestDistance = Integer.MAX_VALUE;
        boolean bestIsInterface = true; // dummy initial value

        for (Map.Entry<Class<?>, T> entry : candidateClasses.entrySet()) {
            Class<?> candidateClass = entry.getKey();
            T value = entry.getValue();

            if (candidateClass == null)
                throw new NullPointerException("Candidate class key is null");
            if (value == null)
                continue; // ignore null values

            if (candidateClass.equals(clazz))
                return value; // exact match

            int distance = computeInheritanceDistance(clazz, candidateClass);
            if (distance < 0)
                continue; // not related

            boolean candidateIsInterface = candidateClass.isInterface();

            if (distance < bestDistance) {
                bestDistance = distance;
                bestValue = value;
                bestIsInterface = candidateIsInterface;
            } else if (distance == bestDistance) {
                // Tie‑break: concrete class beats interface
                if (bestIsInterface && !candidateIsInterface) {
                    bestValue = value;
                    bestIsInterface = false;
                }
                // otherwise keep earlier entry
            }
        }
        return bestValue != null ? bestValue : defaultValue;
    }

    /* -------------------------------------------------------------
       Test cases
       ------------------------------------------------------------- */

    @Test
    @DisplayName("findClosest returns exact match when present")
    void testExactMatch() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(String.class, "StringCandidate");
        candidates.put(Object.class, "ObjectCandidate");
        String result = ClassUtilities.findClosest(String.class, candidates, "Default");
        Assertions.assertEquals("StringCandidate", result,
                "When an exact key exists, its value must be returned");
    }

    @Test
    @DisplayName("findClosest prefers concrete class over interface on equal distance")
    void testPreferClassOverInterfaceWhenEqualDistance() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        // Interface first – if tie‑breaking were based on insertion order,
        // the interface would win. Expected behaviour is to prefer the class.
        candidates.put(TestInterface.class, "interfaceValue");
        candidates.put(TestClass.class, "classValue");
        String result = ClassUtilities.findClosest(SubClass.class, candidates, "Default");
        Assertions.assertEquals("classValue", result);
    }

    @Test
    @DisplayName("findClosest returns default when no candidates are compatible")
    void testDefaultWhenNoMatch() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(Integer.class, "int");
        candidates.put(Double.class, "double");
        String result = ClassUtilities.findClosest(String.class, candidates, "DefaultValue");
        Assertions.assertEquals("DefaultValue", result,
                "When no candidate matches, the default value must be returned");
    }

    @Test
    @DisplayName("findClosest throws when source class is null")
    void testNullSourceClass() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(Object.class, "obj");
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> ClassUtilities.findClosest(null, candidates, "Default"));
    }

    @Test
    @DisplayName("findClosest throws when candidate map is null")
    void testNullCandidateMap() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> ClassUtilities.findClosest(String.class, null, "Default"));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullCheckProvider")
    void testNullChecks(String description,
                        Class<?> clazz,
                        Map<Class<?>, String> candidates,
                        String defaultValue,
                        Class<? extends Throwable> expectedException,
                        String expectedMessage) {
        Throwable t = Assertions.assertThrows(expectedException,
                () -> ClassUtilities.findClosest(clazz, candidates, defaultValue));
        Assertions.assertTrue(t.getMessage().contains(expectedMessage),
                "Exception message should contain: " + expectedMessage);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("inheritanceMatchProvider")
    void testInheritanceMatch(String description,
                              Class<?> source,
                              Map<Class<?>, String> candidates,
                              String defaultValue,
                              String expected) {
        String result = ClassUtilities.findClosest(source, candidates, defaultValue);
        Assertions.assertEquals(expected, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("interfaceTieBreakProvider")
    void testTieBreakBothInterfaces(String description,
                                    Class<?> source,
                                    Map<Class<?>, String> candidates,
                                    String defaultValue,
                                    String expected) {
        String result = ClassUtilities.findClosest(source, candidates, defaultValue);
        Assertions.assertEquals(expected, result);
    }

    @Test
    @DisplayName("Same distance – earlier map entry (interface) is kept")
    void testTieBreakSameDistanceInterfaceFirst() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(Serializable.class, "serializableValue");
        candidates.put(Number.class, "numberValue"); // same distance (1) for Integer
        String result = ClassUtilities.findClosest(Integer.class, candidates, "defaultValue");
        Assertions.assertEquals("serializableValue", result);
    }

    @Test
    @DisplayName("Empty candidate map returns default")
    void testEmptyCandidateMap() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        String result = ClassUtilities.findClosest(String.class, candidates, "fallbackValue");
        Assertions.assertEquals("fallbackValue", result);
    }

    @Test
    @DisplayName("Null default is returned when no candidate matches")
    void testNullDefaultValue() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(List.class, "listValue");
        String result = ClassUtilities.findClosest(LocalDate.class, candidates, null);
        Assertions.assertNull(result);
    }

    @Test
    @DisplayName("Null value for exact key is ignored, inheritance match used")
    void testNullValueInMapExactKey() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(Integer.class, null); // exact key with null value
        candidates.put(Number.class, "numberValue");
        String result = ClassUtilities.findClosest(Integer.class, candidates, "defaultValue");
        Assertions.assertEquals("numberValue", result);
    }

//     @Test
//     @DisplayName("Interface source class resolves via its super‑interfaces")
//     void testSourceIsInterface() {
//         Map<Class<?>, String> candidates = new LinkedHashMap<>();
//         candidates.put(Collection.class, "collectionValue");
//         candidates.put(Iterable.class, "iterableValue");
//         String result = ClassUtilities.findClosest(List.class, candidates, "defaultValue");
//         Assertions.assertEquals("collectionValue", result);
//     }

    @Test
    @DisplayName("Primitive source class falls back to default")
    void testPrimitiveSourceClass() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(Integer.class, "wrapperValue");
        String result = ClassUtilities.findClosest(int.class, candidates, "fallbackValue");
        Assertions.assertEquals("fallbackValue", result);
    }

    @Test
    @DisplayName("Null map key triggers NullPointerException")
    void testNullKeyInCandidateMap() {
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(null, "nullKeyValue");
        candidates.put(Object.class, "objectValue");
        Assertions.assertThrows(NullPointerException.class,
                () -> ClassUtilities.findClosest(String.class, candidates, "defaultValue"));
    }
}