package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.NavigableSet;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#first()}.
 */
public class ConcurrentNavigableSetNullSafe_first_17_SBTest {

    @Test
    public void testFirst() throws Exception {
        // --------------------------------------------------------------------
        // 1. Normal (non‑null) element case
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        NavigableSet<String> mockSet = (NavigableSet<String>) Mockito.mock(NavigableSet.class);
        Mockito.when(mockSet.first()).thenReturn("alpha");

        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>(mockSet);
        String result = wrapper.first();

        assertThat("first() should return the element supplied by the internal set", result, is("alpha"));

        // --------------------------------------------------------------------
        // 2. Null element case – the internal set returns the internal NULL mask
        // --------------------------------------------------------------------
        // Obtain the private static NULL sentinel used by the class to mask null values.
        Field nullField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("NULL");
        nullField.setAccessible(true);
        Object nullMask = nullField.get(null);   // static field, so instance is null

        // Stub the internal set to return the mask instead of a real element.
        // The cast is unchecked but safe for the purpose of this test.
        Mockito.when(mockSet.first()).thenReturn((String) nullMask);

        // The wrapper should translate the mask back to a real null.
        String nullResult = wrapper.first();

        assertThat("first() should translate the internal NULL mask back to null", nullResult, nullValue());
    }
}
