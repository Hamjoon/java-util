package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_containsValue_Test {

    /* --------------------------------------------------------------------- */
    private NavigableMap<String, Integer> realMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    /**
     * Simple POJO used for equality‑based tests.
     */
    private static final class Person {

        final String name;

        Person(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Person) && Objects.equals(name, ((Person) o).name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // start each test with the map un‑sealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // a simple mutable backing map – the real implementation of ConcurrentNavigableMapNullSafe
        // is not required for the containsValue contract, a plain TreeMap works fine.
        realMap = new java.util.TreeMap<>();
        realMap.put("one", 1);
        realMap.put("two", 2);
        // include a null value to verify null handling (key must be non‑null for TreeMap)
        realMap.put("nullKey", null);
        sealableMap = new SealableNavigableMap<>(realMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – helps the GC in long test suites
        realMap = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    private static Stream<Arguments> provideContainsValueSimpleCases() {
        return // value, expectedResult, description
        Stream.// value, expectedResult, description
        of(Arguments.of("apple", true, "The underlying map contains the value \"apple\"; containsValue should return true."), Arguments.of("orange", false, "The underlying map does not contain the value \"orange\"; containsValue should return false."), Arguments.of(null, true, "The underlying map has a null value associated with a key; containsValue(null) should return true."));
    }

    @Test
    void containsValue_returnsTrueWhenValueExists() {
        assertTrue(sealableMap.containsValue(1), "Map should report that value 1 exists");
        assertTrue(sealableMap.containsValue(null), "Map should report that a null value exists");
    }

    @Test
    void containsValue_returnsFalseWhenValueDoesNotExist() {
        assertFalse(sealableMap.containsValue(99), "Map should report that value 99 does not exist");
        assertFalse(sealableMap.containsValue("string"), "Map should report that a non‑matching type does not exist");
    }

    @Test
    void containsValue_isUnaffectedBySealedState() {
        // verify behaviour while un‑sealed
        assertTrue(sealableMap.containsValue(2));
        // now seal the map – containsValue must still delegate to the underlying map
        sealed = true;
        assertTrue(sealableMap.containsValue(2));
        assertFalse(sealableMap.containsValue(42));
    }

    @Test
    void containsValue_delegatesToUnderlyingMap(@Mock NavigableMap<String, Integer> mockMap) {
        // Arrange – mock returns a known result
        when(mockMap.containsValue(123)).thenReturn(true);
        when(mockMap.containsValue(999)).thenReturn(false);
        SealableNavigableMap<String, Integer> mapUnderTest = new SealableNavigableMap<>(mockMap, sealedSupplier);
        // Act & Assert
        assertTrue(mapUnderTest.containsValue(123), "Should return true as delegated map returns true");
        assertFalse(mapUnderTest.containsValue(999), "Should return false as delegated map returns false");
        // Verify that the underlying map's method was called exactly once for each argument
        verify(mockMap, times(1)).containsValue(123);
        verify(mockMap, times(1)).containsValue(999);
        verifyNoMoreInteractions(mockMap);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideContainsValueSimpleCases")
    void containsValue_simpleParameterized(String value, boolean expected, String description) {
        // Arrange a map that contains "apple" and a null value
        NavigableMap<String, String> backing = new TreeMap<>();
        backing.put("a", "apple");
        backing.put("b", null);
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(backing, () -> false);
        // Act
        boolean result = map.containsValue(value);
        // Assert
        assertEquals(expected, result, description);
    }

    @Test
    void containsValue_nullWhenAbsent() {
        // Map without any null values
        NavigableMap<String, String> backing = new TreeMap<>();
        backing.put("x", "xray");
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(backing, () -> false);
        assertFalse(map.containsValue(null), "The underlying map does not contain any null values; containsValue(null) should return false.");
    }

    @Test
    void containsValue_onEmptyMap() {
        NavigableMap<String, String> empty = new TreeMap<>();
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(empty, () -> false);
        assertFalse(map.containsValue("any"), "The map is empty; any call to containsValue should return false.");
    }

    @Test
    void containsValue_duplicateValues() {
        NavigableMap<String, String> backing = new TreeMap<>();
        backing.put("k1", "duplicate");
        backing.put("k2", "duplicate");
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(backing, () -> false);
        assertTrue(map.containsValue("duplicate"), "The map contains the same value \"duplicate\" for multiple keys; containsValue should return true for that value.");
    }

    @Test
    void containsValue_wrongType() {
        NavigableMap<String, String> backing = new TreeMap<>();
        backing.put("one", "one");
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(backing, () -> false);
        assertFalse(map.containsValue(123), "The map stores only String values; querying an Integer (123) should return false.");
    }

    @Test
    void containsValue_distinctStringInstance() {
        // new String("apple") is a distinct instance but equals() works
        NavigableMap<String, String> backing = new TreeMap<>();
        backing.put("k", new String("apple"));
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(backing, () -> false);
        assertTrue(map.containsValue("apple"), "Distinct String instance should be considered equal.");
    }

    @Test
    void containsValue_personEqualityPositive() {
        NavigableMap<String, Person> backing = new TreeMap<>();
        backing.put("p1", new Person("John"));
        SealableNavigableMap<String, Person> map = new SealableNavigableMap<>(backing, () -> false);
        assertTrue(map.containsValue(new Person("John")), "Different Person instance with same name should be found.");
    }

    @Test
    void containsValue_personEqualityNegative() {
        NavigableMap<String, Person> backing = new TreeMap<>();
        backing.put("p1", new Person("John"));
        SealableNavigableMap<String, Person> map = new SealableNavigableMap<>(backing, () -> false);
        assertFalse(map.containsValue(new Person("Jane")), "Person with different name should not be found.");
    }

    @Test
    void containsValue_doubleNaN() {
        NavigableMap<String, Double> backing = new TreeMap<>();
        backing.put("nan", Double.NaN);
        SealableNavigableMap<String, Double> map = new SealableNavigableMap<>(backing, () -> false);
        assertTrue(map.containsValue(Double.NaN), "Double.NaN should be considered equal to itself.");
    }

    @Test
    void containsValue_negativeZeroVsZero() {
        NavigableMap<String, Double> backing = new TreeMap<>();
        backing.put("negZero", -0.0);
        SealableNavigableMap<String, Double> map = new SealableNavigableMap<>(backing, () -> false);
        assertFalse(map.containsValue(0.0), "0.0 should not match -0.0 according to Double.equals.");
    }

    @Test
    void containsValue_afterRemoval() {
        NavigableMap<String, String> backing = new TreeMap<>();
        backing.put("key", "temp");
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(backing, () -> false);
        // remove the entry and verify the value disappears
        backing.remove("key");
        assertFalse(map.containsValue("temp"), "After removal, containsValue should return false.");
    }

    @Test
    void containsValue_afterClear() {
        NavigableMap<String, String> backing = new TreeMap<>();
        backing.put("a", "alpha");
        backing.put("b", "beta");
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(backing, () -> false);
        backing.clear();
        assertFalse(map.containsValue("any"), "After clear, any containsValue call must return false.");
    }

    @Test
    void containsValue_exception_nullUnderlyingMap() throws Exception {
        // Construct a normal instance then use reflection to null out the delegate field.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(new TreeMap<>(), () -> false);
        Field f = SealableNavigableMap.class.getDeclaredField("navMap");
        f.setAccessible(true);
        f.set(map, null);
        assertThrows(NullPointerException.class, () -> map.containsValue(1), "Calling containsValue when internal navMap is null should throw NPE");
    }

    @Test
    void containsValue_exception_customRuntime() {
        // Custom map that throws IllegalStateException from containsValue
        NavigableMap<String, String> throwingMap = new TreeMap<>() {

            @Override
            public boolean containsValue(Object value) {
                throw new IllegalStateException("forced");
            }
        };
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(throwingMap, () -> false);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.containsValue("any"), "Expected the custom IllegalStateException to propagate.");
        assertEquals("forced", ex.getMessage());
    }

    @Test
    void containsValue_exception_concurrentModification() {
        // Simulate CME by using a map that throws during iteration.
        NavigableMap<String, String> cmeMap = new TreeMap<>() {

            @Override
            public boolean containsValue(Object value) {
                throw new ConcurrentModificationException("simulated");
            }
        };
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(cmeMap, () -> false);
        assertThrows(ConcurrentModificationException.class, () -> map.containsValue("trigger"), "Simulated ConcurrentModificationException should be propagated.");
    }
}
