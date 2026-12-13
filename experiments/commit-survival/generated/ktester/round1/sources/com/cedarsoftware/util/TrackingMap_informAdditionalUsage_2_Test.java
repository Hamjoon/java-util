package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_informAdditionalUsage_2_Test {

    private TrackingMap<String, Integer> primaryMap;
    private TrackingMap<String, Integer> secondaryMap;
    private Map<String, Integer> primaryBacking;
    private Map<String, Integer> secondaryBacking;

    @BeforeEach
    void setupBeforeEach() {
        primaryBacking = new HashMap<>();
        secondaryBacking = new HashMap<>();
        primaryBacking.put("A", 1);
        primaryBacking.put("B", 2);
        secondaryBacking.put("C", 3);
        secondaryBacking.put("D", 4);
        primaryMap = new TrackingMap<>(primaryBacking);
        secondaryMap = new TrackingMap<>(secondaryBacking);
    }

    @AfterEach
    void teardownAfterEach() {
        primaryMap = null;
        secondaryMap = null;
        primaryBacking = null;
        secondaryBacking = null;
    }

    private static Stream<Arguments> provideAddingKeysFromAnotherTrackingMap() {
        return Stream.of(
                Arguments.of("Both target and additional empty",
                        Collections.emptySet(),
                        Collections.emptySet(),
                        Collections.emptySet(),
                        false,
                        false),

                Arguments.of("Target empty, additional has alpha,beta",
                        Collections.emptySet(),
                        new HashSet<>(Arrays.asList("alpha", "beta")),
                        new HashSet<>(Arrays.asList("alpha", "beta")),
                        false,
                        false),

                Arguments.of("Target alpha,beta; additional gamma,delta",
                        new HashSet<>(Arrays.asList("alpha", "beta")),
                        new HashSet<>(Arrays.asList("gamma", "delta")),
                        new HashSet<>(Arrays.asList("alpha", "beta", "gamma", "delta")),
                        false,
                        false),

                Arguments.of("Target alpha,beta; additional beta,epsilon",
                        new HashSet<>(Arrays.asList("alpha", "beta")),
                        new HashSet<>(Arrays.asList("beta", "epsilon")),
                        new HashSet<>(Arrays.asList("alpha", "beta", "epsilon")),
                        false,
                        false),

                Arguments.of("Self‑merge should be no‑op",
                        new HashSet<>(Arrays.asList("alpha", "beta", "epsilon")),
                        Collections.emptySet(),
                        new HashSet<>(Arrays.asList("alpha", "beta", "epsilon")),
                        true,
                        false),

                Arguments.of("Defensive copy – additional mutated after merge",
                        new HashSet<>(Arrays.asList("alpha", "beta", "epsilon")),
                        new HashSet<>(Arrays.asList("zeta")),
                        new HashSet<>(Arrays.asList("alpha", "beta", "epsilon")),
                        false,
                        true)
        );
    }

    @Test
    void testInformAdditionalUsageMergesReadKeys() {
        Collection<String> primaryRead = Arrays.asList("A", "B");
        Collection<String> secondaryRead = Arrays.asList("C", "D");
        primaryMap.informAdditionalUsage(primaryRead);
        secondaryMap.informAdditionalUsage(secondaryRead);
        primaryMap.informAdditionalUsage(secondaryMap);
        Set<String> expected = new HashSet<>(Arrays.asList("A", "B", "C", "D"));
        assertEquals(expected, primaryMap.keysUsed());
        assertEquals(new HashSet<>(secondaryRead), secondaryMap.keysUsed());
    }

    @Test
    void testInformAdditionalUsageWithEmptyAdditional() {
        primaryMap.informAdditionalUsage(Arrays.asList("X", "Y"));
        primaryMap.informAdditionalUsage(secondaryMap);
        Set<String> expected = new HashSet<>(Arrays.asList("X", "Y"));
        assertEquals(expected, primaryMap.keysUsed());
    }

    @Test
    void testInformAdditionalUsageSelfMergeIsNoOp() {
        primaryMap.informAdditionalUsage(Arrays.asList("M", "N"));
        primaryMap.informAdditionalUsage(primaryMap);
        Set<String> expected = new HashSet<>(Arrays.asList("M", "N"));
        assertEquals(expected, primaryMap.keysUsed());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideAddingKeysFromAnotherTrackingMap")
    void testAddingKeysFromAnotherTrackingMap(String description,
                                               Set<String> targetInitial,
                                               Set<String> additionalInitial,
                                               Set<String> expected,
                                               boolean sameInstance,
                                               boolean addAfterCall) {
        TrackingMap<String, Integer> target = new TrackingMap<>(new HashMap<>());
        target.informAdditionalUsage(targetInitial);
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(additionalInitial);
        if (sameInstance) {
            additional = target;
        }
        target.informAdditionalUsage(additional);
        if (addAfterCall) {
            additional.informAdditionalUsage(Collections.singleton("zeta"));
        }
        assertEquals(expected, target.keysUsed(), description);
    }

    @Test
    void testNullAdditionalArgument() {
        assertThrows(NullPointerException.class,
                () -> primaryMap.informAdditionalUsage((TrackingMap<String, Integer>) null));
    }

    @Test
    void testAdditionalMapContainsNullKey() {
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList(null, "omega"));
        primaryMap.informAdditionalUsage(additional);
        Set<String> expected = new HashSet<>(Arrays.asList(null, "omega"));
        assertEquals(expected, primaryMap.keysUsed());
    }

    @Test
    void testMultipleSequentialInformAdditionalUsageCalls() {
        TrackingMap<String, Integer> first = new TrackingMap<>(new HashMap<>());
        first.informAdditionalUsage(Arrays.asList("a", "b"));
        TrackingMap<String, Integer> second = new TrackingMap<>(new HashMap<>());
        second.informAdditionalUsage(Arrays.asList("b", "c", "d"));
        primaryMap.informAdditionalUsage(first);
        primaryMap.informAdditionalUsage(second);
        Set<String> expected = new HashSet<>(Arrays.asList("a", "b", "c", "d"));
        assertEquals(expected, primaryMap.keysUsed());
    }

    @Test
    void testInformUsageDoesNotModifyAdditionalMap() {
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList("x", "y"));
        Set<String> before = new HashSet<>(additional.keysUsed());
        primaryMap.informAdditionalUsage(additional);
        assertEquals(before, additional.keysUsed());
    }

    @Test
    void testUsingNonStringKeyTypes() {
        TrackingMap<Integer, String> target = new TrackingMap<>(new HashMap<>());
        TrackingMap<Integer, String> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList(1, 2, 3));
        target.informAdditionalUsage(additional);
        Set<Integer> expected = new HashSet<>(Arrays.asList(1, 2, 3));
        assertEquals(expected, target.keysUsed());
    }

    @Test
    void testTargetAlreadyContainsAllKeysFromAdditional() {
        primaryMap.informAdditionalUsage(Arrays.asList("alpha", "beta"));
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList("alpha", "beta"));
        primaryMap.informAdditionalUsage(additional);
        Set<String> expected = new HashSet<>(Arrays.asList("alpha", "beta"));
        assertEquals(expected, primaryMap.keysUsed());
    }

    @Test
    void testEmptyAdditionalMapAfterTargetHasKeys() {
        primaryMap.informAdditionalUsage(Arrays.asList("m", "n"));
        TrackingMap<String, Integer> emptyAdditional = new TrackingMap<>(new HashMap<>());
        primaryMap.informAdditionalUsage(emptyAdditional);
        Set<String> expected = new HashSet<>(Arrays.asList("m", "n"));
        assertEquals(expected, primaryMap.keysUsed());
    }

    @Test
    void testTypeMismatchBetweenTargetAndAdditionalMap() {
        TrackingMap<String, Object> target = new TrackingMap<>(new HashMap<>());
        TrackingMap<Integer, String> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList(1, 2));
        assertThrows(ClassCastException.class, () -> {
            @SuppressWarnings("unchecked")
            TrackingMap rawTarget = (TrackingMap) target;
            rawTarget.informAdditionalUsage(additional);
        });
    }

    @Test
    void testAdditionalMapWithNullInternalReadKeysSet() throws Exception {
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(additional, null);
        assertThrows(NullPointerException.class, () -> primaryMap.informAdditionalUsage(additional));
    }

    @Test
    void testTargetMapWithUnmodifiableReadKeysSet() throws Exception {
        TrackingMap<String, Integer> target = new TrackingMap<>(new HashMap<>());
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        Set<String> unmodifiable = Collections.unmodifiableSet(new HashSet<>());
        readKeysField.set(target, unmodifiable);
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList("x"));
        assertThrows(UnsupportedOperationException.class, () -> target.informAdditionalUsage(additional));
    }
}