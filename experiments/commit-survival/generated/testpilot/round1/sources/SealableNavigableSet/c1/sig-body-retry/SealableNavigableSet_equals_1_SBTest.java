package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#equals(Object)}.
 */
public class SealableNavigableSet_equals_1_SBTest {

    @Test
    public void testEquals() {
        // 1. Same instance must be equal.
        NavigableSet<String> backing = new TreeSet<>();
        backing.add("alpha");
        SealableNavigableSet<String> set = new SealableNavigableSet<String>(backing);
        assertTrue("SealableNavigableSet should be equal to itself", set.equals(set));

        // 2. Delegation to the underlying NavigableSet – equal content.
        NavigableSet<String> sameContent = new TreeSet<>();
        sameContent.add("alpha");
        assertTrue("SealableNavigableSet should be equal to another set with same elements",
                set.equals(sameContent));

        // 3. Delegation – different content.
        NavigableSet<String> differentContent = new TreeSet<>();
        differentContent.add("beta");
        assertFalse("SealableNavigableSet should not be equal to a set with different elements",
                set.equals(differentContent));

        // 4. Delegation verification using a Mockito mock.
        @SuppressWarnings("unchecked")
        NavigableSet<String> mockNavSet = Mockito.mock(NavigableSet.class);
        // Force the mock to return true for any equals call.
        Mockito.when(mockNavSet.equals(Mockito.any())).thenReturn(true);

        SealableNavigableSet<String> wrapperWithMock = new SealableNavigableSet<String>(mockNavSet);
        Object someObject = new Object();

        assertTrue("SealableNavigableSet should return the result from the underlying set's equals",
                wrapperWithMock.equals(someObject));

        // Verify that the underlying set's equals method was actually invoked with the same argument.
        Mockito.verify(mockNavSet).equals(someObject);
    }
}
