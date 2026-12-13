package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.NavigableSet;

/**
 * Tests the {@code remove(Object)} method of {@link SealableNavigableSet}.
 *
 * The test verifies two behaviours in a single @Test method:
 * <ul>
 *   <li>When the set is not sealed, {@code remove} delegates to the underlying {@link NavigableSet}
 *       and returns the result from that delegate.</li>
 *   <li>When the set is sealed, {@code remove} throws an {@link IllegalStateException}.</li>
 * </ul>
 */
public class SealableNavigableSet_remove_29_SBTest {

    @Test
    public void testRemove() {
        // ----- Arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        NavigableSet<String> mockNavSet = (NavigableSet<String>) Mockito.mock(NavigableSet.class);
        // Define behaviour of the mock: removing "key" returns true, any other value returns false.
        Mockito.when(mockNavSet.remove("key")).thenReturn(true);
        Mockito.when(mockNavSet.remove(Mockito.anyString())).thenReturn(false);
        // Create the SealableNavigableSet wrapping the mock.
        SealableNavigableSet<String> sealableSet = new SealableNavigableSet<>(mockNavSet);

        // ----- Act & Assert (unsealed) ---------------------------------------
        // Removing a present element should return true and delegate to the mock.
        boolean removed = sealableSet.remove("key");
        assertTrue("Expected remove to return true for existing element", removed);
        // Verify that the underlying set's remove method was invoked exactly once with "key".
        Mockito.verify(mockNavSet, Mockito.times(1)).remove("key");

        // Removing a non‑present element should return false.
        boolean notRemoved = sealableSet.remove("absent");
        assertFalse("Expected remove to return false for absent element", notRemoved);
        Mockito.verify(mockNavSet, Mockito.times(1)).remove("absent");

        // ----- Act & Assert (sealed) -----------------------------------------
        // Seal the set – the Sealable interface defines a seal() method.
        sealableSet.seal();

        // After sealing, any attempt to remove must throw IllegalStateException.
        try {
            sealableSet.remove("key");
            fail("Expected IllegalStateException when removing from a sealed set");
        } catch (IllegalStateException e) {
            // Expected exception – optionally assert the message contains "sealed".
            assertThat(e.getMessage(), containsString("sealed"));
        }

        // Ensure no further interaction with the underlying set after the exception.
        Mockito.verifyNoMoreInteractions(mockNavSet);
    }
}
