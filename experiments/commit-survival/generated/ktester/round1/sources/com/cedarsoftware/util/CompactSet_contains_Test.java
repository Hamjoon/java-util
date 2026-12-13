import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class CompactSet_contains_Test {

//     private CompactSet<String> set;

    class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Deliberate exception from equals");
        }
    }

//     class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Deliberate exception from equals");
        }
    }

    /**
     * Subclass that forces case‑insensitive mode.
     */
//     static class CaseInsensitiveCompactSet extends CompactSet<String> {

//         @Override
//         protected boolean isCaseInsensitive() {
//             return true;
//         }
    }

//     class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Deliberate exception from equals");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
//         set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        set = null;
    }

    /**
     * Helper to set the private field {@code val} via reflection.
     */
//     private void setInternalVal(Object newVal) throws Exception {
//         Field f = CompactSet.class.getDeclaredField("val");
//         f.setAccessible(true);
//         f.set(set, newVal);
//     }

    @Test
    void containsReturnsFalseWhenSetIsEmpty() {
        assertFalse(set.contains("anything"), "contains() should return false for an empty CompactSet");
    }

    @Test
    void containsFindsElementWhenStoredInArrayBacking() {
        // add fewer elements than the default compactSize (80) so the backing is an Object[]
        set.add("alpha");
        set.add("beta");
        assertTrue(set.contains("alpha"), "contains() should find an element stored in the array backing");
        assertTrue(set.contains("beta"), "contains() should find a second element stored in the array backing");
        assertFalse(set.contains("gamma"), "contains() should return false for a non‑present element");
    }

    @Test
    void containsFindsElementWhenStoredInSetBacking() {
        // Populate the CompactSet with more elements than the default compactSize (80)
        // to force a transition to a Set backing.
        for (int i = 0; i < 85; i++) {
            set.add("item-" + i);
        }
        // Verify that a few known items are reported as present
        assertTrue(set.contains("item-0"));
        assertTrue(set.contains("item-42"));
        assertTrue(set.contains("item-84"));
        // Verify a missing element is reported as absent
        assertFalse(set.contains("item-999"));
    }

    @Test
    void containsHandlesNullElement() {
        set.add(null);
        assertTrue(set.contains(null), "contains() should return true for a stored null element");
        assertFalse(set.contains("notNull"), "contains() should still return false for non‑null elements");
    }

//     @Test
//     void containsWorksWhenConstructedFromCollection() {
//         Collection<String> source = new HashSet<>();
//         source.add("one");
//         source.add("two");
//         source.add("three");
//         CompactSet<String> fromCollection = new CompactSet<>(source);
//         assertTrue(fromCollection.contains("one"));
//         assertTrue(fromCollection.contains("two"));
//         assertTrue(fromCollection.contains("three"));
//         assertFalse(fromCollection.contains("four"));
//     }

    @ParameterizedTest(name = "Array storage contains({0}) → {1}")
    @CsvSource({ "'apple', true", "'cherry', false" })
    void containsArrayStorage(String item, boolean expected) throws Exception {
        // Simulate internal Object[] storage with "apple" and "banana"
        Object[] backing = new Object[] { "apple", "banana" };
        setInternalVal(backing);
        if (expected) {
            assertTrue(set.contains(item), "Expected true for item: " + item);
        } else {
            assertFalse(set.contains(item), "Expected false for item: " + item);
        }
    }

    @Test
    void containsEmptySetNullItem() {
        // Empty set already created in @BeforeEach
        assertFalse(set.contains(null), "contains(null) on an empty CompactSet should be false");
    }

    @Test
    void containsSetStorageTrue() throws Exception {
        // Simulate Set backing containing "orange"
        Set<String> backing = new HashSet<>(Arrays.asList("orange", "apple"));
        setInternalVal(backing);
        assertTrue(set.contains("orange"));
    }

    @Test
    void containsSetStorageFalse() throws Exception {
        // Simulate Set backing that does NOT contain "pear"
        Set<String> backing = new HashSet<>(Arrays.asList("apple", "orange"));
        setInternalVal(backing);
        assertFalse(set.contains("pear"));
    }

    @Test
    void containsSetStorageNullItemTrue() throws Exception {
        Set<String> backing = new HashSet<>(Arrays.asList("first", null, "third"));
        setInternalVal(backing);
        assertTrue(set.contains(null));
    }

    @Test
    void containsSetStorageNullItemFalse() throws Exception {
        Set<String> backing = new HashSet<>(Arrays.asList("first", "second"));
        setInternalVal(backing);
        assertFalse(set.contains(null));
    }

    @Test
    void containsArrayStorageNullItemTrue() throws Exception {
        Object[] backing = new Object[] { "alpha", null, "beta" };
        setInternalVal(backing);
        assertTrue(set.contains(null));
    }

    @Test
    void containsArrayStorageNullItemFalse() throws Exception {
        Object[] backing = new Object[] { "alpha", "beta" };
        setInternalVal(backing);
        assertFalse(set.contains(null));
    }

//     @Test
//     void containsCaseInsensitiveMatching() {
//         CompactSet<String> ciSet = new CaseInsensitiveCompactSet();
//         // stored in lower‑case (or original case)
//         ciSet.add("test");
//         assertTrue(ciSet.contains("TeSt"), "Case‑insensitive match should succeed");
//         assertFalse(ciSet.contains("different"), "Different string should not match even in case‑insensitive mode");
//     }

    @Test
    void containsArrayCompareItemsThrowsNullPointerException() throws Exception {
        // Backing array with a non‑null element; calling contains(null) will cause compareItems to invoke null.equals(...)
        Object[] backing = new Object[] { "nonNull" };
        setInternalVal(backing);
        assertThrows(NullPointerException.class, () -> set.contains(null), "NullPointerException should propagate when item is null and compareItems calls item.equals(entry)");
    }

    @Test
    void containsArrayCompareItemsThrowsRuntimeException() throws Exception {
        // Entry whose equals method throws RuntimeException
        class BadEquals {

            @Override
            public boolean equals(Object o) {
                throw new RuntimeException("Deliberate exception from equals");
            }
        }
        Object[] backing = new Object[] { new BadEquals() };
        setInternalVal(backing);
        // The item itself can be any non‑null object; compareItems will call item.equals(entry) which triggers BadEquals.equals
        assertThrows(RuntimeException.class, () -> set.contains("trigger"), "RuntimeException from entry.equals should propagate");
    }

    @Test
    void containsSetUnderlyingThrowsClassCastException() throws Exception {
        // TreeSet<String> will throw ClassCastException when contains is called with a non‑String
        Set<String> treeSet = new TreeSet<>(Arrays.asList("a", "b"));
        setInternalVal(treeSet);
        assertThrows(ClassCastException.class, () -> set.contains(123), "ClassCastException from underlying Set.contains should propagate");
    }

    @Test
    void containsSetUnderlyingThrowsUnsupportedOperationException() throws Exception {
        // Custom Set that always throws UOE on contains
        Set<String> throwingSet = new AbstractSet<String>() {

            @Override
            public Iterator<String> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean contains(Object o) {
                throw new UnsupportedOperationException("contains not supported");
            }
        };
        setInternalVal(throwingSet);
        assertThrows(UnsupportedOperationException.class, () -> set.contains("any"), "UnsupportedOperationException from underlying Set.contains should propagate");
    }
}