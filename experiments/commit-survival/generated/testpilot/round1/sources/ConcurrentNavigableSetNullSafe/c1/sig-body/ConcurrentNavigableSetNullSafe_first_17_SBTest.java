package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.ConcurrentNavigableSet;
import java.lang.reflect.Field;

/**
 * Tests the {@code first()} method of {@link ConcurrentNavigableSetNullSafe}.
 * The test verifies that:
 * <ul>
 *   <li>When the underlying set returns the internal {@code NULL} sentinel, {@code first()}
 *       correctly unmasks it to {@code null}.</li>
 *   <li>When the underlying set returns a regular element, {@code first()} returns that element unchanged.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_first_17_SBTest {

    @Test
    public void testFirst() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a mock for the internal ConcurrentNavigableSet
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSet<Object> mockInternal = Mockito.mock(ConcurrentNavigableSet.class);

        // Create the wrapper instance using any real set (it will be replaced by the mock)
        ConcurrentNavigableSetNullSafe<Object> wrapper =
                new ConcurrentNavigableSetNullSafe<>(new java.util.concurrent.ConcurrentSkipListSet<>());

        // Inject the mock into the private field "internalSet"
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(wrapper, mockInternal);

        // Retrieve the private static sentinel used to mask null values
        Field nullSentinelField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("NULL");
        nullSentinelField.setAccessible(true);
        final Object NULL_SENTINEL = nullSentinelField.get(null);

        // --------------------------------------------------------------------
        // Act & Assert – first() should unmask the sentinel to null
        // --------------------------------------------------------------------
        Mockito.when(mockInternal.first()).thenReturn(NULL_SENTINEL, "hello");
        // First call: underlying set returns the sentinel → wrapper should return null
        assertNull("first() should return null when the underlying set's first element is the null sentinel",
                wrapper.first());

        // --------------------------------------------------------------------
        // Act & Assert – first() should return a normal element unchanged
        // --------------------------------------------------------------------
        assertEquals("first() should return the actual element when it is not the null sentinel",
                "hello", wrapper.first());

        // Verify that the mock was called exactly twice
        Mockito.verify(mockInternal, Mockito.times(2)).first();
    }
}
