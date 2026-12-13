import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MathUtilities_nextPermutation_Test {

    class Person implements Comparable<Person> {

        final int age;

        Person(int age) {
            this.age = age;
        }

        @Override
        public int compareTo(Person o) {
            return Integer.compare(this.age, o.age);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Person) && ((Person) o).age == this.age;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(age);
        }

        @Override
        public String toString() {
            return "Person(" + age + ")";
        }
    }

    class Faulty implements Comparable<Faulty> {

        @Override
        public int compareTo(Faulty o) {
            throw new IllegalStateException("Deliberate failure in compareTo");
        }
    }

    /**
     * Simple comparable class used by some tests.
     */
//     class Person implements Comparable<Person> {

        final int age;

        Person(int age) {
            this.age = age;
        }

        @Override
        public int compareTo(Person o) {
            return Integer.compare(this.age, o.age);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Person) && ((Person) o).age == this.age;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(age);
        }

        @Override
        public String toString() {
            return "Person(" + age + ")";
        }
    }

    /**
     * Comparable that always throws – used to verify exception propagation.
     */
//     class Faulty implements Comparable<Faulty> {

        @Override
        public int compareTo(Faulty o) {
            throw new IllegalStateException("Deliberate failure in compareTo");
        }
    }

//     class Person implements Comparable<Person> {

        final int age;

        Person(int age) {
            this.age = age;
        }

        @Override
        public int compareTo(Person o) {
            return Integer.compare(this.age, o.age);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Person) && ((Person) o).age == this.age;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(age);
        }

        @Override
        public String toString() {
            return "Person(" + age + ")";
        }
    }

//     class Faulty implements Comparable<Faulty> {

        @Override
        public int compareTo(Faulty o) {
            throw new IllegalStateException("Deliberate failure in compareTo");
        }
    }

    /**
     * A class whose compareTo always throws – used to verify exception propagation.
     */
    private static Stream<Arguments> successfulPermutationProvider() {
        return Stream.of(Arguments.of(new ArrayList<>(List.of(1, 2, 3)), true, List.of(1, 3, 2)), Arguments.of(new ArrayList<>(List.of(1, 1, 2)), true, List.of(1, 2, 1)), Arguments.of(new ArrayList<>(List.of(1, 2)), true, List.of(2, 1)), Arguments.of(new ArrayList<>(List.of(-2, -1, 0)), true, List.of(-2, 0, -1)), Arguments.of(new ArrayList<>(List.of("a", "c", "b")), true, List.of("b", "a", "c")), Arguments.of(new ArrayList<>(List.of(2, 3, 1, 0)), true, List.of(3, 0, 1, 2)));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of(new ArrayList<>(List.of(3, 2, 1)), false, List.of(3, 2, 1)), Arguments.of(new ArrayList<>(List.of(42)), false, List.of(42)), Arguments.of(new ArrayList<Integer>(), false, List.of()), Arguments.of(new ArrayList<>(List.of(5, 5, 5)), false, List.of(5, 5, 5)), Arguments.of(new ArrayList<>(List.of("1", "2")), true, List.of("2", "1")));
    }

//     @Test
//     void testNextPermutationSimple() {
//         List<Integer> list = new ArrayList<>(List.of(1, 2, 3));
//         boolean result = MathUtilities.nextPermutation(list);
//         Assertions.assertTrue(result, "Should have a next permutation");
//         Assertions.assertEquals(List.of(1, 3, 2), list, "List should be transformed to the next lexicographic permutation");
//     }

//     @Test
//     void testNextPermutationMultipleCalls() {
//         List<Integer> list = new ArrayList<>(List.of(1, 2, 3));
//         List<List<Integer>> generated = new ArrayList<>();
//         // Collect permutations until the method reports no more
//         while (MathUtilities.nextPermutation(list)) {
//             generated.add(new ArrayList<>(list));
//         }
//         // There are 3! = 6 permutations; the first (original) is not added by the loop
//         Assertions.assertEquals(5, generated.size(), "Should have generated 5 additional permutations (total 6)");
//         // Verify the sequence of permutations is correct
//         List<List<Integer>> expected = List.of(List.of(1, 3, 2), List.of(2, 1, 3), List.of(2, 3, 1), List.of(3, 1, 2), List.of(3, 2, 1));
//         Assertions.assertEquals(expected, generated);
//         // After the last successful call, list should be the highest permutation
//         Assertions.assertEquals(List.of(3, 2, 1), list);
//         // A further call must return false and leave the list unchanged
//         Assertions.assertFalse(MathUtilities.nextPermutation(list));
//         Assertions.assertEquals(List.of(3, 2, 1), list);
//     }

//     @Test
//     void testNextPermutationDescendingReturnsFalse() {
//         List<Integer> list = new ArrayList<>(List.of(3, 2, 1));
//         boolean result = MathUtilities.nextPermutation(list);
//         Assertions.assertFalse(result, "Descending list has no next permutation");
//         Assertions.assertEquals(List.of(3, 2, 1), list, "List must remain unchanged");
//     }

//     @Test
//     void testNextPermutationSingleElement() {
//         List<Integer> list = new ArrayList<>(List.of(42));
//         boolean result = MathUtilities.nextPermutation(list);
//         Assertions.assertFalse(result, "Single‑element list has no next permutation");
//         Assertions.assertEquals(List.of(42), list);
//     }

//     @Test
//     void testNextPermutationEmptyList() {
//         List<Integer> list = new ArrayList<>();
//         boolean result = MathUtilities.nextPermutation(list);
//         Assertions.assertFalse(result, "Empty list has no next permutation");
//         Assertions.assertTrue(list.isEmpty(), "List should stay empty");
//     }

//     @Test
//     void testNextPermutationWithStrings() {
//         List<String> list = new ArrayList<>(List.of("a", "c", "b"));
//         boolean result = MathUtilities.nextPermutation(list);
//         Assertions.assertTrue(result);
//         Assertions.assertEquals(List.of("b", "a", "c"), list);
//     }

//     @Test
//     void testNextPermutationWithCustomComparable() {
//         // Simple comparable wrapper (re‑declared locally to avoid interference with the outer Person)
//         class Person implements Comparable<Person> {
// 
//             final int age;
// 
//             Person(int age) {
//                 this.age = age;
//             }
// 
//             @Override
//             public int compareTo(Person o) {
//                 return Integer.compare(this.age, o.age);
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 return (o instanceof Person) && ((Person) o).age == this.age;
//             }
// 
//             @Override
//             public int hashCode() {
//                 return Integer.hashCode(age);
//             }
// 
//             @Override
//             public String toString() {
//                 return "Person(" + age + ")";
//             }
//         }
//         List<Person> list = new ArrayList<>(List.of(new Person(1), new Person(2), new Person(3)));
//         boolean result = MathUtilities.nextPermutation(list);
//         Assertions.assertTrue(result);
//         List<Person> expected = List.of(new Person(1), new Person(3), new Person(2));
//         Assertions.assertEquals(expected, list);
//     }

//     @ParameterizedTest(name = "[{index}] nextPermutation on {0} → expected {2}")
//     @MethodSource("successfulPermutationProvider")
//     void testNextPermutationSuccessful(List<?> original, boolean expectedResult, List<?> expectedList) {
//         @SuppressWarnings("unchecked")
//         List<Comparable<Object>> list = (List<Comparable<Object>>) original;
//         boolean result = MathUtilities.nextPermutation(list);
//         Assertions.assertEquals(expectedResult, result, "Result flag mismatch");
//         Assertions.assertEquals(expectedList, list, "List mutation mismatch");
//     }

//     @ParameterizedTest(name = "[{index}] edge case on {0}")
//     @MethodSource("edgeCaseProvider")
//     void testNextPermutationEdgeCases(List<?> original, boolean expectedResult, List<?> expectedList) {
//         @SuppressWarnings("unchecked")
//         List<Comparable<Object>> list = (List<Comparable<Object>>) original;
//         boolean result = MathUtilities.nextPermutation(list);
//         Assertions.assertEquals(expectedResult, result, "Result flag mismatch for edge case");
//         Assertions.assertEquals(expectedList, list, "List state mismatch for edge case");
//     }

//     @Test
//     void testNextPermutationNullListThrowsNPE() {
//         List<Integer> nullList = null;
//         Assertions.assertThrows(NullPointerException.class, () -> MathUtilities.nextPermutation(nullList), "Passing null should result in NullPointerException");
//     }

//     @Test
//     void testNextPermutationListWithNullElementThrowsNPE() {
//         List<Integer> list = new ArrayList<>(Arrays.asList(1, null, 2));
//         Assertions.assertThrows(NullPointerException.class, () -> MathUtilities.nextPermutation(list), "Null element inside list should cause NullPointerException");
//     }

//     @Test
//     void testNextPermutationHeterogeneousTypesThrowsClassCastException() {
//         // List<Integer> and String are not mutually comparable
//         List list = new ArrayList<>();
//         list.add(1);
//         list.add("a");
//         Assertions.assertThrows(ClassCastException.class, () -> MathUtilities.nextPermutation(list), "Heterogeneous Comparable types should trigger ClassCastException");
//     }

//     @Test
//     void testNextPermutationUnmodifiableListThrowsUnsupportedOperationException() {
//         List<Integer> modifiable = new ArrayList<>(List.of(1, 2, 3));
//         List<Integer> unmodifiable = Collections.unmodifiableList(modifiable);
//         Assertions.assertThrows(UnsupportedOperationException.class, () -> MathUtilities.nextPermutation(unmodifiable), "Attempting to permute an unmodifiable list should throw UnsupportedOperationException");
//     }

//     @Test
//     void testNextPermutationFaultyComparablePropagatesException() {
//         class Faulty implements Comparable<Faulty> {
// 
//             @Override
//             public int compareTo(Faulty o) {
//                 throw new IllegalStateException("Deliberate failure in compareTo");
//             }
//         }
//         List<Faulty> list = new ArrayList<>(List.of(new Faulty(), new Faulty()));
//         IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> MathUtilities.nextPermutation(list), "Exception from compareTo should propagate");
//         Assertions.assertEquals("Deliberate failure in compareTo", ex.getMessage());
//     }
}