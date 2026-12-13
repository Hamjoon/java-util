package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * JUnit 4 test suite for {@link CompactCIHashSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors.</li>
 *   <li>All public methods inherited from {@link CompactSet}.</li>
 *   <li>Case‑insensitive behaviour (core purpose of this subclass).</li>
 *   <li>Edge cases such as null arguments, duplicate values with different case, empty collections, etc.</li>
 * </ul>
 *
 * The test class deliberately avoids any mocking – real objects are created via the public API only.
 */
public class CompactCIHashSetTest {

    /* ---------------------------------------------------------------------- */
    /* 1.  Public constructors                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertNotNull(set);
        assertTrue("Set should be empty after default construction", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
    }

    @Test
    public void testConstructorWithCollectionCopiesElements() {
        Collection<String> source = Arrays.asList("Apple", "Banana", "Cherry");
        CompactCIHashSet<String> set = new CompactCIHashSet<>(source);
        assertEquals("Size should match source collection size", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set should contain element '" + s + "'", set.contains(s));
        }
    }

    @Test
    public void testConstructorWithNullCollectionThrowsNPE() {
        try {
            new CompactCIHashSet<String>((Collection<String>) null);
            fail("Expected NullPointerException when passing null collection to constructor");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testConstructorWithEmptyCollectionCreatesEmptySet() {
        CompactCIHashSet<Integer> set = new CompactCIHashSet<>(Collections.emptyList());
        assertTrue("Set should be empty when constructed with an empty collection", set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ---------------------------------------------------------------------- */
    /* 2.  Basic Set operations (inherited from CompactSet)                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAndContains_CaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.add("Apple"));
        assertTrue("Should contain 'Apple' exactly as added", set.contains("Apple"));
        assertTrue("Should contain 'apple' (different case) due to case‑insensitivity", set.contains("apple"));
        assertTrue("Should contain 'APPLE' (different case) due to case‑insensitivity", set.contains("APPLE"));
    }

    @Test
    public void testAddDuplicateDifferentCaseDoesNotIncreaseSize() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.add("Banana"));
        assertFalse("Adding duplicate with different case should return false", set.add("BANANA"));
        assertEquals("Size should remain 1 after duplicate add", 1, set.size());
    }

    @Test
    public void testRemove_CaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("Cherry");
        assertTrue("Remove should succeed with exact case", set.remove("Cherry"));
        assertTrue(set.isEmpty());

        set.add("Date");
        assertTrue("Remove should succeed with different case", set.remove("date"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testClearEmptiesSet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("Elderberry", "Fig", "Grape"));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testContainsAll() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("Honeydew", "Ilama", "Jackfruit"));
        List<String> sameElementsDifferentCase = Arrays.asList("honeyDEW", "ILAMA", "jackFRUIT");
        assertTrue("containsAll should be true for case‑insensitive matching", set.containsAll(sameElementsDifferentCase));
    }

    @Test
    public void testAddAll_CaseInsensitiveAndDuplicates() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        List<String> toAdd = Arrays.asList("Kiwi", "Lemon", "Mango", "kiwi", "LEMON");
        assertTrue("addAll should return true when new elements are added", set.addAll(toAdd));
        assertEquals("Duplicates with different case should not increase size", 3, set.size());
        assertTrue(set.contains("KIWI"));
        assertTrue(set.contains("lemon"));
        assertTrue(set.contains("MANGO"));
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElements_CaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("Nectarine", "Olive", "Papaya"));
        List<String> retain = Arrays.asList("nectarine", "PAPAYA");
        assertTrue("retainAll should return true when the set is modified", set.retainAll(retain));
        assertEquals(2, set.size());
        assertTrue(set.contains("NECTARINE"));
        assertTrue(set.contains("papaya"));
        assertFalse(set.contains("Olive"));
    }

    @Test
    public void testRemoveAll_CaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("Quince", "Raspberry", "Strawberry"));
        List<String> toRemove = Arrays.asList("QUINCE", "raspberry");
        assertTrue("removeAll should return true when elements are removed", set.removeAll(toRemove));
        assertEquals(1, set.size());
        assertTrue(set.contains("strawberry"));
        assertFalse(set.contains("Quince"));
    }

    @Test
    public void testIteratorTraversesAllElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        List<String> elements = Arrays.asList("Tomato", "UgliFruit", "Vanilla");
        set.addAll(elements);
        Iterator<String> it = set.iterator();
        int count = 0;
        while (it.hasNext()) {
            String val = it.next();
            assertTrue("Iterator returned unexpected element", elements.contains(val));
            count++;
        }
        assertEquals("Iterator should have visited exactly all elements", elements.size(), count);
    }

    @Test
    public void testToArrayReturnsAllElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        List<String> elements = Arrays.asList("Watermelon", "Xigua", "Yam");
        set.addAll(elements);
        Object[] array = set.toArray();
        assertEquals("Array length should match set size", elements.size(), array.length);
        for (Object o : array) {
            assertTrue("Array contains unexpected element", elements.contains(o));
        }
    }

    @Test
    public void testToArrayWithTypedArray() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        List<String> elements = Arrays.asList("Zucchini", "Apple", "Banana");
        set.addAll(elements);
        String[] typed = set.toArray(new String[0]);
        assertEquals("Typed array length should match set size", elements.size(), typed.length);
        for (String s : typed) {
            assertTrue("Typed array contains unexpected element", elements.contains(s));
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactCIHashSet<String> set1 = new CompactCIHashSet<>();
        CompactCIHashSet<String> set2 = new CompactCIHashSet<>();
        set1.addAll(Arrays.asList("Alpha", "Beta"));
        set2.addAll(Arrays.asList("ALPHA", "beta")); // different cases

        assertTrue("Sets with same logical elements should be equal", set1.equals(set2));
        assertEquals("Equal sets must have same hashCode", set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testToStringContainsElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("One", "Two"));
        String s = set.toString();
        assertThat("toString should contain element 'One'", s, containsString("One"));
        assertThat("toString should contain element 'Two'", s, containsString("Two"));
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  Edge‑case and exception handling                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddNullElement() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        try {
            set.add(null);
            // The behaviour of CompactSet regarding null is not documented here.
            // If null is accepted, the size should increase; otherwise an exception is expected.
            // We'll assert that the set now contains null.
            assertTrue("Set should contain null after adding it", set.contains(null));
        } catch (NullPointerException | IllegalArgumentException e) {
            // Acceptable alternative – the implementation may reject null.
        }
    }

    @Test
    public void testContainsNullReturnsFalseOrThrows() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("NonNull");
        try {
            boolean result = set.contains(null);
            // If implementation permits null, result should be false because we never added it.
            assertFalse("contains(null) should be false when null not present", result);
        } catch (NullPointerException e) {
            // Acceptable – some collections throw NPE for null argument.
        }
    }

    @Test
    public void testRemoveNullElement() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("SomeValue");
        try {
            boolean removed = set.remove(null);
            // If null is not present, remove should return false.
            assertFalse("remove(null) should return false when null not present", removed);
        } catch (NullPointerException e) {
            // Acceptable – implementation may reject null.
        }
    }

    @Test
    public void testAddAllWithNullCollectionThrowsNPE() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        try {
            set.addAll(null);
            fail("Expected NullPointerException when addAll is passed a null collection");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testRetainAllWithNullCollectionThrowsNPE() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("value");
        try {
            set.retainAll(null);
            fail("Expected NullPointerException when retainAll is passed a null collection");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testRemoveAllWithNullCollectionThrowsNPE() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("value");
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when removeAll is passed a null collection");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testContainsAllWithNullCollectionThrowsNPE() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("value");
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when containsAll is passed a null collection");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
