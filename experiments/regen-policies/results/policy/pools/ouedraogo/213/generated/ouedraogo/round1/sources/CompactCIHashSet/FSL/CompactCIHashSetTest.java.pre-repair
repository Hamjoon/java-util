package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactCIHashSetTest {

    /*** Constructor Tests ***/

    @Test
    public void testEmptyConstructorCreatesEmptySet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("Set should be empty after default construction", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorNullArgumentThrowsNPE() {
        new CompactCIHashSet<String>(null);
    }

    @Test
    public void testCollectionConstructorCopiesElementsCaseInsensitively() {
        List<String> source = Arrays.asList("Alpha", "BETA", "alpha", "Gamma");
        CompactCIHashSet<String> set = new CompactCIHashSet<>(source);
        // "Alpha" and "alpha" are the same case‑insensitive element, so only one should be kept
        assertEquals("Set should contain 3 distinct case‑insensitive elements", 3, set.size());
        assertTrue(set.contains("ALPHA"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));
    }

    /*** Case‑Insensitive Behavior ***/

    @Test
    public void testAddAndContainsAreCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.add("Test"));
        assertFalse("Adding duplicate with different case should return false", set.add("test"));
        assertTrue(set.contains("TEST"));
        assertTrue(set.contains("test"));
        assertTrue(set.contains("TeSt"));
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("RemoveMe");
        assertTrue(set.remove("removeme"));
        assertFalse(set.contains("REMOVEme"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testContainsNullAndAddNull() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertFalse(set.add(null)); // second addition of null should be ignored
        assertEquals(1, set.size());
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
    }

    /*** Bulk Operations ***/

    @Test
    public void testAddAllRespectsCaseInsensitivity() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        List<String> list = Arrays.asList("One", "TWO", "three", "ONE", "two");
        assertTrue(set.addAll(list));
        assertEquals("Only three distinct case‑insensitive values expected", 3, set.size());
        assertTrue(set.containsAll(Arrays.asList("one", "two", "THREE")));
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElementsCaseInsensitively() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("A", "b", "C", "d"));
        assertTrue(set.retainAll(Arrays.asList("a", "D", "e"))); // keep "A" and "d"
        assertEquals(2, set.size());
        assertTrue(set.contains("A"));
        assertTrue(set.contains("d"));
        assertFalse(set.contains("b"));
        assertFalse(set.contains("c"));
    }

    @Test
    public void testRemoveAllRemovesCaseInsensitiveMatches() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("x", "Y", "z"));
        assertTrue(set.removeAll(Arrays.asList("X", "y")));
        assertEquals(1, set.size());
        assertTrue(set.contains("z"));
        assertFalse(set.contains("x"));
        assertFalse(set.contains("Y"));
    }

    /*** Miscellaneous Set Operations ***/

    @Test
    public void testClearEmptiesTheSet() {
        CompactCIHashSet<Integer> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testToArrayProducesCorrectContents() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("alpha", "BETA"));
        Object[] array = set.toArray();
        assertEquals(2, array.length);
        List<String> asList = Arrays.asList((String) array[0], (String) array[1]);
        assertTrue(asList.containsAll(Arrays.asList("alpha", "BETA")));
    }

    @Test
    public void testToTypedArrayProducesCorrectContents() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("one", "two"));
        String[] typed = set.toArray(new String[0]);
        assertEquals(2, typed.length);
        List<String> asList = Arrays.asList(typed);
        assertTrue(asList.containsAll(Arrays.asList("one", "two")));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactCIHashSet<String> set1 = new CompactCIHashSet<>();
        CompactCIHashSet<String> set2 = new CompactCIHashSet<>();
        set1.addAll(Arrays.asList("a", "B"));
        set2.addAll(Arrays.asList("A", "b"));
        assertEquals("Sets with same case‑insensitive elements should be equal", set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    /*** Protected Method Visibility Checks ***/

    @Test
    public void testIsCaseInsensitiveIsTrue() throws Exception {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        // Use reflection to access the protected method
        java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(set);
        assertTrue("isCaseInsensitive should return true for CompactCIHashSet", result);
    }

    @Test
    public void testGetNewSetReturnsNullViaReflection() throws Exception {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("getNewSet");
        m.setAccessible(true);
        Object result = m.invoke(set);
        assertNull("getNewSet is overridden to return null", result);
    }
}
