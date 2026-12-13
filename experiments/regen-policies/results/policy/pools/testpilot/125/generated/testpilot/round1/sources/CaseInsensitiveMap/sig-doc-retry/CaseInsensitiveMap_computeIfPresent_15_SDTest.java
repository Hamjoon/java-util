package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.function.BiFunction;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfPresent(Object, java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_computeIfPresent_15_SDTest {

    @Test
    public void testComputeIfPresent() {
        // --------------------------------------------------------------------
        // 1. Normal update – key present (different case) and function returns a value
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);                     // original key with mixed case

        // Capture the key that the remapping function receives
        AtomicReference<String> capturedKey = new AtomicReference<>();
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> updater = Mockito.mock(BiFunction.class);
        Mockito.when(updater.apply(Mockito.anyString(), Mockito.anyInt()))
               .thenAnswer(invocation -> {
                   capturedKey.set(invocation.getArgument(0)); // the key passed to the function
                   Integer current = invocation.getArgument(1);
                   return current + 5;                         // new value
               });

        Integer result = map.computeIfPresent("keyone", updater); // lower‑case lookup

        // Verify that the function was invoked once and with the lookup key (case‑insensitive)
        Mockito.verify(updater, Mockito.times(1)).apply(Mockito.anyString(), Mockito.anyInt());
        // The implementation passes the key supplied to computeIfPresent, not the stored key.
        assertEquals("keyone", capturedKey.get());

        // Verify the returned value and that the map now contains the updated entry
        assertEquals(Integer.valueOf(6), result);
        assertEquals(Integer.valueOf(6), map.get("KeyOne"));
        assertTrue(map.containsKey("keyone")); // case‑insensitive lookup still works

        // --------------------------------------------------------------------
        // 2. Removal – function returns null, entry should be removed
        // --------------------------------------------------------------------
        map.put("Another", 2);
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> remover = Mockito.mock(BiFunction.class);
        Mockito.when(remover.apply(Mockito.anyString(), Mockito.anyInt()))
               .thenReturn(null); // signal removal

        Integer removalResult = map.computeIfPresent("ANOTHER", remover); // different case

        // Function should have been called once
        Mockito.verify(remover, Mockito.times(1)).apply(Mockito.anyString(), Mockito.anyInt());

        // Result is null and the entry is gone
        assertNull(removalResult);
        assertFalse(map.containsKey("Another"));
        assertFalse(map.containsKey("another"));

        // --------------------------------------------------------------------
        // 3. Absent key – function must not be invoked and result is null
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> absentFn = Mockito.mock(BiFunction.class);

        Integer absentResult = map.computeIfPresent("missingKey", absentFn);

        // Function should never be called
        Mockito.verifyNoInteractions(absentFn);

        // Result is null and map unchanged
        assertNull(absentResult);
        assertEquals(1, map.size()); // only "KeyOne" remains
    }
}
