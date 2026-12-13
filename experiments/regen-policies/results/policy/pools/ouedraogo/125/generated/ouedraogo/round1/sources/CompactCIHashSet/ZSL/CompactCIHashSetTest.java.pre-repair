package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.*;

public class CompactCIHashSetTest {

    /** Helper to invoke protected methods via reflection. */
    private static Object invokeProtected(Object target, String methodName, Class<?>... paramTypes) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target);
    }

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testCollectionConstructorCopiesElements() {
        List<String> source = Arrays.asList("One", "Two", "Three");
        CompactCIHashSet<String> set = new CompactCIHashSet<>(source);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(source));
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorNullThrowsException() {
        new CompactCIHashSet<String>(null);
    }

    @Test
    public void testCaseInsensitiveAddContainsRemove() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.add("Apple"));
        // contains should be case‑insensitive
        assertTrue(set.contains("APPLE"));
        // remove using different case
        assertTrue(set.remove("aPPle"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddDuplicateDifferentCaseReturnsFalse() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.add("Banana"));
        // second add with different case is considered duplicate
        assertFalse(set.add("BANANA"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddAllHandlesDuplicatesAndCaseInsensitivity() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        List<String> list = Arrays.asList("Cat", "DOG", "cat", "dog", "Elephant");
        assertTrue(set.addAll(list));
        // "Cat" and "cat" are the same element, same for "DOG"/"dog"
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("CAT", "dog", "ELEPHANT")));
    }

    @Test
    public void testRetainAllIsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        // retain only Apple (different case) and Cherry
        boolean changed = set.retainAll(Arrays.asList("apple", "CHERRY"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("APPLE"));
        assertTrue(set.contains("cherry"));
        assertFalse(set.contains("BANANA"));
    }

    @Test
    public void testRemoveAllIsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        // remove Apple (different case) and banana
        boolean changed = set.removeAll(Arrays.asList("APPLE", "banana"));
        assertTrue(changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("CHERRY"));
        assertFalse(set.contains("apple"));
        assertFalse(set.contains("BANANA"));
    }

    @Test
    public void testIteratorAndClear() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));
        Set<String> iterated = new HashSet<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertEquals(3, iterated.size());
        assertThat(iterated, containsInAnyOrder("One", "Two", "Three"));
        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testToArrayObject() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("Alpha", "Beta"));
        Object[] arr = set.toArray();
        assertEquals(2, arr.length);
        assertThat(Arrays.asList(arr), containsInAnyOrder("Alpha", "Beta"));
    }

    @Test
    public void testToArrayTyped() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("X", "Y"));
        String[] arr = set.toArray(new String[0]);
        assertEquals(2, arr.length);
        assertThat(Arrays.asList(arr), containsInAnyOrder("X", "Y"));
    }

    @Test
    public void testEqualsAndHashCodeCaseInsensitivity() {
        CompactCIHashSet<String> set1 = new CompactCIHashSet<>();
        set1.addAll(Arrays.asList("Dog", "Cat"));
        CompactCIHashSet<String> set2 = new CompactCIHashSet<>();
        set2.addAll(Arrays.asList("dog", "CAT"));
        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());

        // Equality with a regular HashSet should be false because that set is case‑sensitive
        Set<String> hashSet = new HashSet<>(Arrays.asList("dog", "cat"));
        assertNotEquals(set1, hashSet);
    }

    @Test
    public void testToStringContainsElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("Red", "Green", "Blue"));
        String str = set.toString();
        assertNotNull(str);
        // The string representation of a Set contains its elements surrounded by brackets.
        assertThat(str, allOf(containsString("Red"), containsString("Green"), containsString("Blue")));
    }

    @Test
    public void testProtectedMethodsViaReflection() throws Exception {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        // isCaseInsensitive should return true
        Boolean caseInsensitive = (Boolean) invokeProtected(set, "isCaseInsensitive");
        assertTrue(caseInsensitive);

        // getNewSet is deprecated and defined to return null
        Set<?> newSet = (Set<?>) invokeProtected(set, "getNewSet");
        assertNull(newSet);
    }
}
