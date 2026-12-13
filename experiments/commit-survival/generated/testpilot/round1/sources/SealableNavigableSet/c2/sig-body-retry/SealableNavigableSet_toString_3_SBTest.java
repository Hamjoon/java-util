package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests the {@code toString()} implementation of {@link SealableNavigableSet}.
 * The method should delegate to the underlying {@link NavigableSet}'s {@code toString()}.
 */
public class SealableNavigableSet_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create a backing NavigableSet with a known ordering and contents.
        NavigableSet<String> backing = new TreeSet<>();
        backing.add("apple");
        backing.add("banana");
        backing.add("cherry");

        // Wrap the backing set with SealableNavigableSet.
        SealableNavigableSet<String> sealableSet = new SealableNavigableSet<String>(backing);

        // The expected string is the backing set's toString().
        String expected = backing.toString();

        // The actual string comes from the SealableNavigableSet.
        String actual = sealableSet.toString();

        // Verify that the two strings are identical.
        assertEquals("SealableNavigableSet.toString() should delegate to the underlying set",
                     expected, actual);
    }
}
