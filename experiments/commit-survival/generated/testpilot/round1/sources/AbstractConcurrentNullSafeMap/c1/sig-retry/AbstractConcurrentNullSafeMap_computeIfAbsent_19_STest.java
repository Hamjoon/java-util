package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#computeIfAbsent(Object, java.util.function.Function)}.
 */
public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_STest {

    @Test
    public void testComputeIfAbsent() {
        // Create a concrete instance of the abstract class, supplying a backing ConcurrentMap
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>((ConcurrentHashMap<String, Integer>) new ConcurrentHashMap<>()) {};

        // Populate the map with a known entry
        map.put("existing", 10);

        // Mock a mapping function
        @SuppressWarnings("unchecked")
        Function<String, Integer> mappingFunction = Mockito.mock(Function.class);
        // Define behavior for a new key
        Mockito.when(mappingFunction.apply("newKey")).thenReturn(42);
        // Define behavior for an existing key (should never be called)
        Mockito.when(mappingFunction.apply("existing")).thenReturn(99);

        // 1. computeIfAbsent for a missing key should invoke the function and store the result
        Integer resultNew = map.computeIfAbsent("newKey", mappingFunction);
        assertThat("Result for new key should be the value returned by the mapping function", resultNew, is(42));
        assertThat("Map should now contain the new key with the computed value", map.get("newKey"), is(42));
        // Verify that the function was called exactly once for the new key
        Mockito.verify(mappingFunction, Mockito.times(1)).apply("newKey");

        // 2. computeIfAbsent for an existing key should NOT invoke the function and should return the existing value
        Integer resultExisting = map.computeIfAbsent("existing", mappingFunction);
        assertThat("Result for existing key should be the previously stored value", resultExisting, is(10));
        assertThat("Map should still contain the original value for the existing key", map.get("existing"), is(10));
        // Verify that the function was never called for the existing key
        Mockito.verify(mappingFunction, Mockito.never()).apply("existing");

        // 3. Ensure no additional unexpected interactions with the mock
        Mockito.verifyNoMoreInteractions(mappingFunction);
    }
}
