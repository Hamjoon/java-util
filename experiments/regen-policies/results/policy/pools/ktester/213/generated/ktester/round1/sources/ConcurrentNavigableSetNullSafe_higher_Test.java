package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_higher_Test {

    /**
     * The set used in the majority of the tests – natural ordering.
     */
    private NavigableSet<String> naturalSet;

    /**
     * A set constructed with a length‑based comparator – used for comparator‑specific tests.
     */
    private NavigableSet<String> lengthComparatorSet;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to guarantee isolation.
        naturalSet = new ConcurrentNavigableSetNullSafe<>();
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        lengthComparatorSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to aid garbage collection; not strictly required but keeps the pattern symmetrical.
        naturalSet.clear();
        lengthComparatorSet.clear();
    }

    private static Stream<Arguments> emptySetProvider() {
        return Stream.of(Arguments.of(new ConcurrentNavigableSetNullSafe<String>(), "any", null), Arguments.of(new ConcurrentNavigableSetNullSafe<String>(), null, null));
    }

    @Test
    void higher_NaturalOrder_StandardElements() {
        // given
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add("cherry");
        // null is allowed and is ordered after all non‑null values
        naturalSet.add(null);
        // when / then
        assertEquals("cherry", naturalSet.higher("banana"), "higher('banana') should return the next element in natural order");
        assertNull(naturalSet.higher("cherry"), "higher('cherry') should be null because it is the greatest element");
        assertNull(naturalSet.higher(null), "higher(null) should be null because null is the greatest element");
    }

    @Test
    void higher_NaturalOrder_ElementNotPresent() {
        // given
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add(null);
        // when / then
        assertEquals("apple", naturalSet.higher("aardvark"), "higher('aardvark') should return the smallest element greater than the argument");
        assertNull(naturalSet.higher("zoo"), "higher('zoo') should be null because no element is greater");
    }

    @Test
    void higher_NaturalOrder_EmptySet() {
        // given – an empty set (already created in @BeforeEach)
        // when / then
        assertNull(naturalSet.higher("any"), "higher on an empty set must return null");
        assertNull(naturalSet.higher(null), "higher(null) on an empty set must also return null");
    }

    @Test
    void higher_LengthComparator_StandardElements() {
        // given
        // length 4
        lengthComparatorSet.add("kiwi");
        // length 5
        lengthComparatorSet.add("apple");
        // length 6
        lengthComparatorSet.add("banana");
        // length 0 (sentinel)
        lengthComparatorSet.add(null);
        // when / then
        assertEquals("apple", lengthComparatorSet.higher("kiwi"), "higher('kiwi') should return the next longer string");
        assertNull(lengthComparatorSet.higher("banana"), "higher('banana') should be null because it is the longest element");
        assertEquals("kiwi", lengthComparatorSet.higher(null), "higher(null) should return the shortest non‑null element");
    }

    @Test
    void higher_LengthComparator_ElementNotPresent() {
        // given
        // length 1
        lengthComparatorSet.add("a");
        // length 4
        lengthComparatorSet.add("abcd");
        // length 0
        lengthComparatorSet.add(null);
        // when / then
        assertEquals("a", lengthComparatorSet.higher(""), "higher('') (length 0) should return the first element with length > 0");
        assertNull(lengthComparatorSet.higher("zzzzzz"), "higher('zzzzzz') should be null because no element is longer");
    }

    @Test
    void higher_LengthComparator_EmptySet() {
        // given – an empty comparator‑based set
        // when / then
        assertNull(lengthComparatorSet.higher("any"), "higher on an empty comparator set must return null");
        assertNull(lengthComparatorSet.higher(null), "higher(null) on an empty comparator set must also return null");
    }

    @Test
    void higher_TypicalNonNullElementWithHigherPresent() {
        naturalSet.addAll(Arrays.asList("a", "b", "c", "d"));
        assertEquals("c", naturalSet.higher("b"), "higher('b') should return the next greater element 'c'");
    }

    @Test
    void higher_TypicalNonNullElementWithNoHigher() {
        naturalSet.addAll(Arrays.asList("a", "b", "c", "d"));
        assertNull(naturalSet.higher("d"), "higher('d') should return null because there is no element greater than 'd'");
    }

    @Test
    void higher_NullArgumentWhenSetContainsNullAndOtherElements() {
        naturalSet.add(null);
        naturalSet.add("a");
        naturalSet.add("b");
        // According to the contract, null is masked and considered less than any real element.
        assertEquals("a", naturalSet.higher(null), "higher(null) should return the smallest non‑null element 'a'");
    }

    @Test
    void higher_NullArgumentWhenSetDoesNotContainNull() {
        naturalSet.addAll(Arrays.asList("a", "b"));
        assertEquals("a", naturalSet.higher(null), "higher(null) should return the first element 'a' because masked null is the lowest");
    }

    @Test
    void higher_ElementNotPresentButHigherExists() {
        naturalSet.addAll(Arrays.asList("a", "c", "d"));
        assertEquals("c", naturalSet.higher("b0"), "higher('b0') should return the next greater element 'c'");
    }

    @Test
    void higher_ElementNotPresentAndNoHigher() {
        naturalSet.addAll(Arrays.asList("a", "b", "c"));
        assertNull(naturalSet.higher("z"), "higher('z') should return null because it exceeds all elements");
    }

    @Test
    void higher_ReverseComparator_NonNullElement() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        // natural order, but comparator reverses it
        reverseSet.addAll(Arrays.asList("d", "c", "b", "a"));
        // In reverse order, the element higher than "b" is "a"
        assertEquals("a", reverseSet.higher("b"), "higher('b') with reverse comparator should return 'a'");
    }

    @Test
    void higher_ReverseComparator_NullArgument() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        reverseSet.addAll(Arrays.asList("d", "c", "b", "a"));
        reverseSet.add(null);
        // Null is masked to a sentinel that is considered less than any real element.
        // In reverse order the greatest element is "d", therefore higher(null) -> "d".
        assertEquals("d", reverseSet.higher(null), "higher(null) with reverse comparator should return the greatest element 'd'");
    }

    @Test
    void higher_CaseInsensitiveComparator_MixedCase() {
        NavigableSet<String> ciSet = new ConcurrentNavigableSetNullSafe<>(String.CASE_INSENSITIVE_ORDER);
        ciSet.addAll(Arrays.asList("apple", "Banana", "Cherry"));
        assertEquals("Banana", ciSet.higher("apple"), "higher('apple') with case‑insensitive order should return 'Banana'");
        assertEquals("Cherry", ciSet.higher("BANANA"), "higher('BANANA') should return 'Cherry' ignoring case");
        assertNull(ciSet.higher("cherry"), "higher('cherry') should be null because it is the greatest under case‑insensitive order");
    }

    @Test
    void higher_IntegerSet_NaturalOrder() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 3, 5));
        assertEquals(3, intSet.higher(2), "higher(2) should return 3");
        assertNull(intSet.higher(5), "higher(5) should be null because 5 is the greatest");
        assertEquals(1, intSet.higher(null), "higher(null) should return the first integer 1");
    }

    @Test
    void higher_ClassCastException_NaturalOrder_IntegerArgument() {
        naturalSet.addAll(Arrays.asList("a", "b"));
        // Use raw type to bypass compile‑time generic checks; the ClassCastException is expected at runtime.
        assertThrows(ClassCastException.class, () -> ((NavigableSet) naturalSet).higher((Object) 1), "Calling higher(1) on a String set should throw ClassCastException");
    }

    @Test
    void higher_ClassCastException_NaturalOrder_BooleanArgument() {
        naturalSet.addAll(Arrays.asList("a", "b"));
        // Use raw type to bypass compile‑time generic checks.
        assertThrows(ClassCastException.class, () -> ((NavigableSet) naturalSet).higher((Object) true), "Calling higher(true) on a String set should throw ClassCastException");
    }

    @Test
    void higher_ClassCastException_CustomComparator_IntegerArgument() {
        Comparator<String> strictStringComparator = (o1, o2) -> ((String) o1).compareTo((String) o2);
        NavigableSet<String> strictSet = new ConcurrentNavigableSetNullSafe<>(strictStringComparator);
        strictSet.addAll(Arrays.asList("x", "y"));
        // Use raw type to bypass compile‑time generic checks.
        assertThrows(ClassCastException.class, () -> ((NavigableSet) strictSet).higher((Object) 42), "Comparator expecting String should throw ClassCastException for Integer argument");
    }

    @Test
    void higher_ClassCastException_CustomComparator_NullArgument() throws Exception {
        Comparator<String> strictStringComparator = (o1, o2) -> ((String) o1).compareTo((String) o2);
        ConcurrentNavigableSetNullSafe<String> strictSet = new ConcurrentNavigableSetNullSafe<>(strictStringComparator);
        strictSet.addAll(Arrays.asList("x", "y"));
        // Even though null is masked, the sentinel is not a String, causing a cast failure.
        assertThrows(ClassCastException.class, () -> strictSet.higher(null), "Even with null argument, custom comparator should throw ClassCastException");
    }

    @Test
    void higher_NullPointerException_InternalSetNull_NonNullArgument() throws Exception {
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        // Populate to ensure the instance is otherwise functional.
        broken.add("any");
        // Use reflection to nullify the private field.
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(broken, null);
        assertThrows(NullPointerException.class, () -> broken.higher("any"), "When internalSet is null, higher should throw NullPointerException");
    }

    @Test
    void higher_NullPointerException_InternalSetNull_NullArgument() throws Exception {
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        broken.add("any");
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(broken, null);
        assertThrows(NullPointerException.class, () -> broken.higher(null), "When internalSet is null, higher(null) should throw NullPointerException");
    }

    @Test
    void higher_SingleElementSet_NaturalOrder() {
        naturalSet.add("b");
        assertEquals("b", naturalSet.higher("a"), "higher('a') should return the sole element 'b'");
        assertNull(naturalSet.higher("b"), "higher('b') should be null because there is no greater element");
        assertNull(naturalSet.higher("c"), "higher('c') should be null because it exceeds the only element");
    }

    @Test
    void higher_OnlyNullElementSet() {
        naturalSet.add(null);
        assertNull(naturalSet.higher(null), "higher(null) on a set that only contains a masked null should return null");
        assertNull(naturalSet.higher("a"), "higher('a') on a set that only contains null should return null");
    }

    @Test
    void higher_SetWithNullAndOtherElements_NonNullArgument() {
        naturalSet.add(null);
        naturalSet.addAll(Arrays.asList("a", "b"));
        assertEquals("b", naturalSet.higher("a"), "higher('a') should skip the masked null and return 'b'");
        assertNull(naturalSet.higher("b"), "higher('b') should be null because there is no element greater than 'b'");
    }

    @ParameterizedTest
    @MethodSource("emptySetProvider")
    void higher_EmptySet_ReturnsNull(NavigableSet<String> set, String input, String expected) {
        assertEquals(expected, set.higher(input), "higher on an empty set must always return null");
    }
}
