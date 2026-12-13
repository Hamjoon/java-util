package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class CompactCIHashSetTest {

    /* --------------------------------------------------------------------- */
    /* Helper to expose the protected compactSize() method of CompactSet.   */
    private static int getCompactSize(CompactCIHashSet<?> set) {
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("compactSize");
            m.setAccessible(true);
            return (int) m.invoke(set);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access compactSize()", e);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size of new set should be 0", 0, set.size());
    }

    @Test
    public void testConstructorWithCollectionCopiesElements() {
        List<String> src = Arrays.asList("a", "b", "c");
        CompactCIHashSet<String> set = new CompactCIHashSet<>(src);
        assertEquals("Size must match source collection", src.size(), set.size());
        for (String s : src) {
            assertTrue("Set must contain element " + s, set.contains(s));
        }
    }

    @Test
    public void testConstructorWithEmptyCollection() {
        List<String> empty = Collections.emptyList();
        CompactCIHashSet<String> set = new CompactCIHashSet<>(empty);
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        new CompactCIHashSet<String>(null);
    }

    @Test
    public void testAddAndContains() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.add("hello"));
        assertTrue(set.contains("hello"));
        assertFalse(set.contains("world"));
    }

    @Test
    public void testAddDuplicateReturnsFalse() {
        CompactCIHashSet<Integer> set = new CompactCIHashSet<>();
        assertTrue(set.add(42));
        assertFalse("Adding duplicate should return false", set.add(42));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveExistingElement() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("removeMe");
        assertTrue(set.remove("removeMe"));
        assertFalse(set.contains("removeMe"));
        assertEquals(0, set.size());
    }

    @Test
    public void testRemoveNonExistingReturnsFalse() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("present");
        assertFalse(set.remove("absent"));
        assertEquals(1, set.size());
    }

    @Test
    public void testClearEmptiesSet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("one");
        set.add("two");
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testIteratorReturnsAllElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        Set<String> expected = new HashSet<>(Arrays.asList("a", "b", "c"));
        for (String s : expected) {
            set.add(s);
        }
        Set<String> actual = new HashSet<>();
        for (Iterator<String> it = set.iterator(); it.hasNext(); ) {
            actual.add(it.next());
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testCaseInsensitiveBehavior() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("TeSt");
        assertTrue("contains should be case‑insensitive (lower)", set.contains("test"));
        assertTrue("contains should be case‑insensitive (upper)", set.contains("TEST"));
        // remove using different case
        assertTrue(set.remove("tEsT"));
        assertFalse(set.contains("test"));
    }

    @Test
    public void testTransitionToDelegateSetKeepsCaseInsensitivity() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        int compactSize = getCompactSize(set);
        // add distinct strings until we exceed compactSize
        for (int i = 0; i <= compactSize; i++) {
            set.add("key" + i);
        }
        assertTrue("Set size must be > compactSize after additions", set.size() > compactSize);
        // internal delegate should be a CaseInsensitiveSet (its class name contains that string)
        // we reach it via reflection on the private field "set" declared in CompactSet
        try {
            java.lang.reflect.Field f = CompactSet.class.getDeclaredField("set");
            f.setAccessible(true);
            Object delegate = f.get(set);
            assertNotNull("Delegate set should not be null after transition", delegate);
            String className = delegate.getClass().getSimpleName();
            assertTrue("Delegate should be a CaseInsensitiveSet, got: " + className,
                    className.contains("CaseInsensitiveSet"));
            // verify case‑insensitive lookup still works
            assertTrue(set.contains("KEY0"));
        } catch (Exception e) {
            fail("Reflection failed while checking internal delegate: " + e);
        }
    }

    @Test
    public void testAddNullThrowsNPE() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        try {
            set.add(null);
            fail("Adding null should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testSizeAndIsEmpty() {
        CompactCIHashSet<Integer> set = new CompactCIHashSet<>();
        assertTrue(set.isEmpty());
        set.add(1);
        set.add(2);
        assertFalse(set.isEmpty());
        assertEquals(2, set.size());
    }
}
