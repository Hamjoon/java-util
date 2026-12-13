package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_computeIfPresent_15_SBUTest {

    @Test
    public void testComputeIfPresent() {
        // --------------------------------------------------------------------
        // 1. Basic case‑insensitive update
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("TeSt", 1);                     // original entry, mixed case

        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> incByTen = Mockito.mock(BiFunction.class);
        Mockito.when(incByTen.apply(Mockito.anyString(), Mockito.anyInt()))
               .thenAnswer(invocation -> {
                   Integer oldVal = invocation.getArgument(1);
                   return oldVal + 10;
               });

        Integer updated = map.computeIfPresent("test", incByTen); // different case
        assertEquals(Integer.valueOf(11), updated);
        // map must now contain the new value, still reachable with any case
        assertEquals(Integer.valueOf(11), map.get("TEST"));
        // the BiFunction must have been called once with the key supplied to computeIfPresent
        Mockito.verify(incByTen, Mockito.times(1))
               .apply(Mockito.eq("test"), Mockito.eq(1));

        // --------------------------------------------------------------------
        // 2. computeIfPresent on a missing key must do nothing and return null
        // --------------------------------------------------------------------
        Mockito.reset(incByTen); // clear previous interactions
        Integer missing = map.computeIfPresent("absent", incByTen);
        assertNull(missing);
        // the remapping function must not be invoked for a missing key
        Mockito.verify(incByTen, Mockito.never())
               .apply(Mockito.anyString(), Mockito.any());

        // --------------------------------------------------------------------
        // 3. Returning null from the remapping function removes the entry
        // --------------------------------------------------------------------
        map.put("RemoveMe", 5);
        BiFunction<String, Integer, Integer> remover = (k, v) -> null;
        Integer removed = map.computeIfPresent("removeme", remover);
        assertNull(removed);
        assertFalse("Entry should be removed when remapping function returns null",
                    map.containsKey("RemoveMe"));
    }
}
