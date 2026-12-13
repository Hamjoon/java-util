package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DeepEquals_deepEquals_Test {

    /* --------------------------------------------------------------------- */
    static class CustomEquals {

        int id;

        String data;

        CustomEquals(int id, String data) {
            this.id = id;
            this.data = data;
        }

        // Deliberately wrong equals – returns false even when fields match
        @Override
        public boolean equals(Object o) {
            return false;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, data);
        }
    }

    static class Node {

        String name;

        Node next;

        Node(String name) {
            this.name = name;
        }

        /**
         * Cycle A: A → B → C → A
         */
        static Node cycleA() {
            Node a = new Node("A");
            Node b = new Node("B");
            Node c = new Node("C");
            a.next = b;
            b.next = c;
            c.next = a;
            return a;
        }

        /**
         * Cycle B: same shape as A but leaf node has different name
         */
        static Node cycleB() {
            Node a = new Node("A");
            Node b = new Node("B");
            // different name
            Node c = new Node("X");
            a.next = b;
            b.next = c;
            c.next = a;
            return a;
        }
    }

    // --------------------------------------------------------------------- //
    static class Person {

        String name;

        int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    // --------------------------------------------------------------------- //
    static class WeirdEquals {

        int id;

        WeirdEquals(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            // deliberately always true
            return true;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    // --------------------------------------------------------------------- //
    static class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Intentional failure in equals()");
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void deepEquals_PrimitiveAndWrapperValues_AreEqual() {
        // int vs Integer
        assertTrue(DeepEquals.deepEquals(5, Integer.valueOf(5)));
        // long vs Integer (numeric value equality)
        assertTrue(DeepEquals.deepEquals(Long.valueOf(10L), Integer.valueOf(10)));
        // double vs Long (numeric value equality)
        assertTrue(DeepEquals.deepEquals(Double.valueOf(3.14), Long.valueOf(3L)));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void deepEquals_StringAndNumber_WithOptionEnabled_AreEqual() {
        Map<String, Object> options = new HashMap<>();
        // option name from the API doc
        options.put("stringsCanMatchNumbers", true);
        assertTrue(DeepEquals.deepEquals("123", Integer.valueOf(123), options));
        assertTrue(DeepEquals.deepEquals("45.6", Double.valueOf(45.6), options));
    }

    @Test
    void deepEquals_StringAndNumber_WithOptionDisabled_AreNotEqual() {
        Map<String, Object> options = new HashMap<>();
        options.put("stringsCanMatchNumbers", false);
        assertFalse(DeepEquals.deepEquals("123", Integer.valueOf(123), options));
        assertFalse(DeepEquals.deepEquals("45.6", Double.valueOf(45.6), options));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void deepEquals_ListsWithSameContent_AreEqual() {
        List<Object> list1 = Arrays.asList(1, "two", 3L);
        List<Object> list2 = new ArrayList<>();
        list2.add(Integer.valueOf(1));
        list2.add(new String("two"));
        list2.add(Long.valueOf(3L));
        assertTrue(DeepEquals.deepEquals(list1, list2));
    }

    @Test
    void deepEquals_ListsWithDifferentOrder_AreNotEqual() {
        List<Object> list1 = Arrays.asList(1, 2, 3);
        List<Object> list2 = Arrays.asList(3, 2, 1);
        assertFalse(DeepEquals.deepEquals(list1, list2));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void deepEquals_MapsWithSameEntries_AreEqual() {
        Map<String, Object> map1 = new HashMap<>();
        map1.put("a", 1);
        map1.put("b", "two");
        map1.put("c", Arrays.asList(3, 4));
        Map<String, Object> map2 = new LinkedHashMap<>();
        map2.put("a", Integer.valueOf(1));
        map2.put("b", new String("two"));
        map2.put("c", Arrays.asList(Integer.valueOf(3), Integer.valueOf(4)));
        assertTrue(DeepEquals.deepEquals(map1, map2));
    }

    @Test
    void deepEquals_MapsWithDifferentValues_AreNotEqual() {
        Map<String, Object> map1 = Map.of("x", 10);
        Map<String, Object> map2 = Map.of("x", 20);
        assertFalse(DeepEquals.deepEquals(map1, map2));
    }

    @Test
    void deepEquals_CyclicGraphsWithSameStructure_AreEqual() {
        // Build first cycle: A -> B -> C -> A
        Node a1 = new Node("A");
        Node b1 = new Node("B");
        Node c1 = new Node("C");
        a1.next = b1;
        b1.next = c1;
        c1.next = a1;
        // Build second cycle with distinct instances but same data
        Node a2 = new Node("A");
        Node b2 = new Node("B");
        Node c2 = new Node("C");
        a2.next = b2;
        b2.next = c2;
        c2.next = a2;
        assertTrue(DeepEquals.deepEquals(a1, a2));
    }

    @Test
    void deepEquals_CyclicGraphsWithDifferentData_AreNotEqual() {
        Node a1 = new Node("A");
        Node b1 = new Node("B");
        a1.next = b1;
        // two‑node cycle
        b1.next = a1;
        Node a2 = new Node("A");
        // different name
        Node b2 = new Node("X");
        a2.next = b2;
        b2.next = a2;
        assertFalse(DeepEquals.deepEquals(a1, a2));
    }

    @Test
    void deepEquals_WithIgnoreCustomEqualsOption_UsesFieldComparison() {
        CustomEquals o1 = new CustomEquals(1, "foo");
        CustomEquals o2 = new CustomEquals(1, "foo");
        // Without the option, DeepEquals would call the overridden equals (which returns false)
        assertFalse(DeepEquals.deepEquals(o1, o2));
        // With the option, DeepEquals should ignore the custom equals and compare fields
        Map<String, Object> options = new HashMap<>();
        options.put(DeepEquals.IGNORE_CUSTOM_EQUALS, true);
        assertTrue(DeepEquals.deepEquals(o1, o2, options));
    }

    @Test
    void deepEquals_WithoutIgnoreCustomEqualsOption_RespectsCustomEquals() {
        CustomEquals o1 = new CustomEquals(1, "foo");
        CustomEquals o2 = new CustomEquals(1, "foo");
        // Default behaviour respects the overridden equals (which is intentionally false)
        assertFalse(DeepEquals.deepEquals(o1, o2));
    }

    // --------------------------------------------------------------------- //
    @Test
    void deepEquals_NullBothArguments_ReturnsTrue() {
        assertTrue(DeepEquals.deepEquals(null, null));
    }

    @Test
    void deepEquals_OneNullOneNonNull_ReturnsFalse() {
        assertFalse(DeepEquals.deepEquals(null, "some string"));
        assertFalse(DeepEquals.deepEquals("some string", null));
    }

    // --------------------------------------------------------------------- //
    @Test
    void deepEquals_IntegerObjectsSameValue_AreEqual() {
        assertTrue(DeepEquals.deepEquals(Integer.valueOf(5), Integer.valueOf(5)));
    }

    @Test
    void deepEquals_IntegerAndLongSameNumericValue_AreNotEqualByDefault() {
        // According to the JSON spec this should be false when no option is set
        assertFalse(DeepEquals.deepEquals(Integer.valueOf(5), Long.valueOf(5L)));
    }

    @Test
    void deepEquals_DoubleAndIntegerSameNumericValue_AreNotEqualByDefault() {
        assertFalse(DeepEquals.deepEquals(Double.valueOf(5.0), Integer.valueOf(5)));
    }

    // --------------------------------------------------------------------- //
    @Test
    void deepEquals_PrimitiveIntArraysIdentical_AreEqual() {
        int[] a = new int[] { 1, 2, 3 };
        int[] b = new int[] { 1, 2, 3 };
        assertTrue(DeepEquals.deepEquals(a, b));
    }

    @Test
    void deepEquals_PrimitiveIntArraysDifferentOrder_AreNotEqual() {
        int[] a = new int[] { 1, 2, 3 };
        int[] b = new int[] { 3, 2, 1 };
        assertFalse(DeepEquals.deepEquals(a, b));
    }

    @Test
    void deepEquals_NestedObjectArrays_AreEqual() {
        Object[] a = new Object[] { "a", new int[] { 1, 2 } };
        Object[] b = new Object[] { "a", new int[] { 1, 2 } };
        assertTrue(DeepEquals.deepEquals(a, b));
    }

    @Test
    void deepEquals_PrimitiveIntArrayVsIntegerArray_AreNotEqual() {
        int[] a = new int[] { 1, 2, 3 };
        Integer[] b = new Integer[] { 1, 2, 3 };
        assertFalse(DeepEquals.deepEquals(a, b));
    }

    // --------------------------------------------------------------------- //
    @Test
    void deepEquals_NestedLists_AreEqual() {
        List<Object> a = List.of(1, List.of(2, 3));
        List<Object> b = List.of(1, List.of(2, 3));
        assertTrue(DeepEquals.deepEquals(a, b));
    }

    // --------------------------------------------------------------------- //
    @Test
    void deepEquals_SetsWithSameElementsDifferentOrder_AreEqual() {
        Set<Integer> a = new HashSet<>(List.of(1, 2, 3));
        Set<Integer> b = new HashSet<>(List.of(3, 2, 1));
        assertTrue(DeepEquals.deepEquals(a, b));
    }

    @Test
    void deepEquals_SetsWithDifferentElements_AreNotEqual() {
        Set<Integer> a = new HashSet<>(List.of(1, 2, 3));
        Set<Integer> b = new HashSet<>(List.of(1, 2, 4));
        assertFalse(DeepEquals.deepEquals(a, b));
    }

    // --------------------------------------------------------------------- //
    @Test
    void deepEquals_MapsWithDifferingValue_AreNotEqual() {
        Map<String, Integer> a = Map.of("x", 1, "y", 2);
        Map<String, Integer> b = Map.of("x", 1, "y", 3);
        assertFalse(DeepEquals.deepEquals(a, b));
    }

    @Test
    void deepEquals_PersonObjectsEqualByCustomEquals() {
        Person p1 = new Person("Bob", 30);
        Person p2 = new Person("Bob", 30);
        assertTrue(DeepEquals.deepEquals(p1, p2));
    }

    @Test
    void deepEquals_PersonObjectsDifferentAge_AreNotEqual() {
        Person p1 = new Person("Bob", 30);
        Person p2 = new Person("Bob", 31);
        assertFalse(DeepEquals.deepEquals(p1, p2));
    }

    @Test
    void deepEquals_WeirdEquals_DefaultRespectsCustomEquals() {
        WeirdEquals w1 = new WeirdEquals(1);
        WeirdEquals w2 = new WeirdEquals(2);
        // default behaviour should call equals() which returns true
        assertTrue(DeepEquals.deepEquals(w1, w2));
    }

    @Test
    void deepEquals_WeirdEquals_IgnoreCustomEquals_UsesFieldComparison() {
        WeirdEquals w1 = new WeirdEquals(1);
        WeirdEquals w2 = new WeirdEquals(2);
        Map<String, Object> options = new HashMap<>();
        options.put(DeepEquals.IGNORE_CUSTOM_EQUALS, true);
        // field values differ, so deepEquals must return false
        assertFalse(DeepEquals.deepEquals(w1, w2, options));
    }

    // --------------------------------------------------------------------- //
    @Test
    void deepEquals_CyclicGraphsDifferentLeaf_AreNotEqual() {
        // leaf "C"
        Node a = Node.cycleA();
        // leaf "X"
        Node b = Node.cycleB();
        assertFalse(DeepEquals.deepEquals(a, b));
    }

    // --------------------------------------------------------------------- //
    @Test
    void deepEquals_NullOptionsMap_ThrowsNullPointerException() {
        Map<String, Object> nullMap = null;
        assertThrows(NullPointerException.class, () -> DeepEquals.deepEquals(Integer.valueOf(5), Integer.valueOf(5), nullMap));
    }

    // --------------------------------------------------------------------- //
    @Test
    void deepEquals_InvalidOptionTypeForIgnoreCustomEquals_ThrowsClassCastException() {
        Map<String, Object> options = new HashMap<>();
        // wrong type
        options.put(DeepEquals.IGNORE_CUSTOM_EQUALS, "yes");
        assertThrows(ClassCastException.class, () -> DeepEquals.deepEquals(Integer.valueOf(5), Integer.valueOf(5), options));
    }

    @Test
    void deepEquals_InvalidOptionTypeForStringNumberMatching_ThrowsClassCastException() {
        Map<String, Object> options = new HashMap<>();
        // should be Boolean
        options.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, 1);
        assertThrows(ClassCastException.class, () -> DeepEquals.deepEquals("123", Integer.valueOf(123), options));
    }

    @Test
    void deepEquals_BadEquals_PropagatesRuntimeException() {
        BadEquals a = new BadEquals();
        BadEquals b = new BadEquals();
        assertThrows(RuntimeException.class, () -> DeepEquals.deepEquals(a, b));
    }
}
