package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#add(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_add_22_SBTest {

    @Test
    public void testAdd() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a mock for the internal set and inject it into the
        // wrapper instance via reflection. The internalSet field is declared
        // final, so we must also clear the FINAL modifier before assigning.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Set<Object> mockInternalSet = Mockito.mock(Set.class);
        // By default return true for the first add, false for the second.
        Mockito.when(mockInternalSet.add(Mockito.any())).thenReturn(true);

        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();

        Field internalSetField = ConcurrentNavigableSetNullSafe.class
                .getDeclaredField("internalSet");
        internalSetField.setAccessible(true);

        // Remove the final modifier so we can set the mock.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(internalSetField,
                internalSetField.getModifiers() & ~Modifier.FINAL);

        internalSetField.set(wrapper, mockInternalSet);

        // --------------------------------------------------------------------
        // Act – add a null element.
        // --------------------------------------------------------------------
        boolean nullResult = wrapper.add(null);

        // --------------------------------------------------------------------
        // Assert – the wrapper should return the value from the internal set
        // and must have called add() with the masked‑null placeholder (i.e.
        // a non‑null object).
        // --------------------------------------------------------------------
        assertTrue("add(null) should return true as mocked", nullResult);
        ArgumentCaptor<Object> nullCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockInternalSet).add(nullCaptor.capture());
        Object capturedNull = nullCaptor.getValue();
        assertNotNull("The internal set must receive a non‑null placeholder for null",
                capturedNull);
        assertThat(capturedNull, Matchers.notNullValue());

        // --------------------------------------------------------------------
        // Act – add a non‑null element.
        // --------------------------------------------------------------------
        Mockito.reset(mockInternalSet);
        Mockito.when(mockInternalSet.add(Mockito.any())).thenReturn(false);
        boolean nonNullResult = wrapper.add("hello");

        // --------------------------------------------------------------------
        // Assert – the wrapper should forward the exact element and return the
        // value supplied by the internal set.
        // --------------------------------------------------------------------
        assertFalse("add(non‑null) should return false as mocked", nonNullResult);
        Mockito.verify(mockInternalSet).add("hello");
    }
}
