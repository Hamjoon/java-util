import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.ConcurrentModificationException;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_equals_Test {

//     class BadConcurrentSet extends ConcurrentSet<Integer> {

//         @Override
//         public Iterator<Integer> iterator() {
//             return new Iterator<Integer>() {
// 
//                 private boolean first = true;
// 
//                 @Override
//                 public boolean hasNext() {
//                     if (first) {
//                         first = false;
//                         throw new ConcurrentModificationException("simulated CME");
//                     }
//                     return false;
//                 }
// 
//                 @Override
//                 public Integer next() {
//                     throw new NoSuchElementException();
//                 }
//             };
//         }
    }

    /* --------------------------------------------------------------------- */
//     class BadConcurrentSet extends ConcurrentSet<Integer> {

        @Override
        public Iterator<Integer> iterator() {
            return new Iterator<Integer>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    if (first) {
                        first = false;
                        throw new ConcurrentModificationException("simulated CME");
                    }
                    return false;
                }

                @Override
                public Integer next() {
                    throw new NoSuchElementException();
                }
            };
        }
    }

//     class BadConcurrentSet extends ConcurrentSet<Integer> {

        @Override
        public Iterator<Integer> iterator() {
            return new Iterator<Integer>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    if (first) {
                        first = false;
                        throw new ConcurrentModificationException("simulated CME");
                    }
                    return false;
                }

                @Override
                public Integer next() {
                    throw new NoSuchElementException();
                }
            };
        }
    }

    /**
     * Parameter source for simple true/false expectations where the
     * {@link Set} argument is a mock with custom behaviour.
     */
//     private static Stream<Arguments> provideMockedSetScenarios() {
//         // 1. other set size matches, but contains() always returns true → true
//         Set<Integer> alwaysTrue = mock(Set.class);
//         when(alwaysTrue.size()).thenReturn(2);
//         when(alwaysTrue.contains(any())).thenReturn(true);
//         // 2. other set throws ClassCastException on contains → false
//         Set<Integer> classCast = mock(Set.class);
//         when(classCast.size()).thenReturn(2);
//         when(classCast.contains(any())).thenThrow(ClassCastException.class);
//         // 3. other set throws NullPointerException on contains → false
//         Set<Integer> npeOnContains = mock(Set.class);
//         when(npeOnContains.size()).thenReturn(2);
//         when(npeOnContains.contains(any())).thenThrow(NullPointerException.class);
//         // 4. other set throws IllegalArgumentException on contains → propagates
//         Set<Integer> illegalArg = mock(Set.class);
//         when(illegalArg.size()).thenReturn(2);
//         when(illegalArg.contains(any())).thenThrow(IllegalArgumentException.class);
//         // 5. other set size() throws RuntimeException → propagates
//         Set<Integer> sizeThrows = mock(Set.class);
//         when(sizeThrows.size()).thenThrow(RuntimeException.class);
//         // 6. other set missing one element (same size) → false
//         Set<Integer> missingElement = new HashSet<>(List.of(1, 3));
//         // 7. other set empty, this set empty → true
//         Set<Integer> empty = Collections.emptySet();
//         return Stream.of(Arguments.of(new ConcurrentSet<>(List.of(1, 2)), alwaysTrue, true, "contains always true"), Arguments.of(new ConcurrentSet<>(List.of(1, 2)), classCast, false, "contains throws ClassCastException"), Arguments.of(new ConcurrentSet<>(List.of(1, 2)), npeOnContains, false, "contains throws NullPointerException"), Arguments.of(new ConcurrentSet<>(List.of(1, 2)), illegalArg, IllegalArgumentException.class, "contains throws IllegalArgumentException"), Arguments.of(new ConcurrentSet<>(List.of(1, 2)), sizeThrows, RuntimeException.class, "size() throws RuntimeException"), Arguments.of(new ConcurrentSet<>(List.of(1, 2)), missingElement, false, "same size but missing element"), Arguments.of(new ConcurrentSet<Integer>(), empty, true, "both sets empty"));
//     }

//     @Test
//     @DisplayName("equals should return true when compared with itself")
//     void testEqualsSelf() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         set.add(42);
//         assertTrue(set.equals(set), "A set must be equal to itself");
//     }

//     @Test
//     @DisplayName("equals should return true for another Set with identical elements")
//     void testEqualsIdenticalElementsDifferentSetImplementation() {
//         List<Integer> elements = List.of(1, 2, 3);
//         ConcurrentSet<Integer> concurrentSet = new ConcurrentSet<>(elements);
//         Set<Integer> hashSet = new HashSet<>(elements);
//         assertTrue(concurrentSet.equals(hashSet), "ConcurrentSet should be equal to any Set containing the same elements");
//     }

//     @Test
//     @DisplayName("equals should return false when the other Set has a different size")
//     void testEqualsDifferentSize() {
//         ConcurrentSet<String> set = new ConcurrentSet<>(List.of("a", "b"));
//         Set<String> larger = new HashSet<>(List.of("a", "b", "c"));
//         assertFalse(set.equals(larger), "Sets with different sizes must not be equal");
//     }

//     @Test
//     @DisplayName("equals should return false when an element is missing in the other Set")
//     void testEqualsMissingElement() {
//         ConcurrentSet<String> set = new ConcurrentSet<>(List.of("x", "y"));
//         Set<String> other = new HashSet<>(List.of("x", "y", "z"));
//         assertFalse(set.equals(other), "If the other Set contains an element that this Set does not, equality must be false");
//     }

//     @Test
//     @DisplayName("equals should return false when the argument is not a Set")
//     void testEqualsNonSetArgument() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         set.add(1);
//         String notASet = "I am not a set";
//         assertFalse(set.equals(notASet), "equals must return false when the argument is not an instance of Set");
//     }

//     @Test
//     @DisplayName("equals should correctly handle null elements")
//     void testEqualsWithNullElements() {
//         ConcurrentSet<String> set = new ConcurrentSet<>(List.of("a", null, "b"));
//         Set<String> other = new HashSet<>(List.of(null, "a", "b"));
//         assertTrue(set.equals(other), "Sets containing null elements should be comparable and equal when contents match");
//     }

//     @Test
//     @DisplayName("equals should return false when iteration over this set throws NullPointerException")
//     void testEqualsHandlesNullPointerExceptionDuringIteration() {
//         // The set contains a null element; passing null as the argument forces a NPE inside equals.
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         set.add(null);
//         assertFalse(set.equals(null), "equals must return false when the supplied object is null (caught by the try/catch)");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("provideMockedSetScenarios")
//     void testEqualsWithVariousMockedSets(ConcurrentSet<Integer> subject, Set<Integer> other, Object expected, String description) {
//         if (expected instanceof Boolean) {
//             boolean exp = ((Boolean) expected);
//             assertEquals(exp, subject.equals(other), "Scenario: " + description);
//         } else if (expected instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> subject.equals(other), "Scenario: " + description);
//         }
//     }

//     @Test
//     @DisplayName("equals should return false when the other Set is null")
//     void testEqualsArgumentIsNull() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>(List.of(1, 2));
//         assertFalse(set.equals(null), "equals must return false for a null argument");
//     }

//     @Test
//     @DisplayName("equals should return false when this set contains null but other set does not")
//     void testEqualsMissingNullInOther() {
//         ConcurrentSet<String> thisSet = new ConcurrentSet<>(List.of("a", null));
//         Set<String> other = new HashSet<>(List.of("a", "b"));
//         assertFalse(thisSet.equals(other), "If this set contains null but the other set does not, equality must be false");
//     }

//     @Test
//     @DisplayName("equals should propagate ConcurrentModificationException thrown while iterating this set")
//     void testEqualsThisSetIterationThrowsCME() {
//         // Subclass ConcurrentSet to inject a faulty iterator that throws CME on first call.
//         class BadConcurrentSet extends ConcurrentSet<Integer> {
// 
//             @Override
//             public Iterator<Integer> iterator() {
//                 return new Iterator<Integer>() {
// 
//                     private boolean first = true;
// 
//                     @Override
//                     public boolean hasNext() {
//                         if (first) {
//                             first = false;
//                             throw new ConcurrentModificationException("simulated CME");
//                         }
//                         return false;
//                     }
// 
//                     @Override
//                     public Integer next() {
//                         throw new NoSuchElementException();
//                     }
//                 };
//             }
//         }
//         ConcurrentSet<Integer> badSet = new BadConcurrentSet();
//         // element is irrelevant; iterator will throw before using it
//         badSet.add(1);
//         Set<Integer> other = new HashSet<>(List.of(1));
//         assertThrows(ConcurrentModificationException.class, () -> badSet.equals(other), "equals should let ConcurrentModificationException propagate");
//     }

//     @Test
//     @DisplayName("equals should return true when both sets are empty")
//     void testEqualsBothEmpty() {
//         ConcurrentSet<Integer> emptyConcurrent = new ConcurrentSet<>();
//         Set<Integer> emptyHashSet = new HashSet<>();
//         assertTrue(emptyConcurrent.equals(emptyHashSet), "Two empty sets must be equal");
//     }

//     @Test
//     @DisplayName("equals should return true when other set implements contains() always true")
//     void testEqualsOtherSetContainsAlwaysTrue() {
//         // Size matches but contains() is bogus – equals should still return true per contract.
//         Set<Integer> alwaysTrue = mock(Set.class);
//         when(alwaysTrue.size()).thenReturn(3);
//         when(alwaysTrue.contains(any())).thenReturn(true);
//         ConcurrentSet<Integer> subject = new ConcurrentSet<>(List.of(10, 20, 30));
//         assertTrue(subject.equals(alwaysTrue), "When sizes match and other.contains() always returns true, equals must be true");
//     }
}