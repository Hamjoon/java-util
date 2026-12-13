package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_merge_17_SBUTest {

    @Test
    public void testMerge() {
        // -------------------------------------------------
        // 1) Merge when the key is absent – remapping function must NOT be invoked
        // -------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockFn = Mockito.mock(BiFunction.class);
        // define a simple sum behaviour for the mock (won't be used in this branch)
        Mockito.when(mockFn.apply(Mockito.anyInt(), Mockito.anyInt()))
               .thenAnswer(invocation -> {
                   Integer a = invocation.getArgument(0);
                   Integer b = invocation.getArgument(1);
                   return a + b;
               });

        Integer absentResult = map.merge("AbsentKey", 10, mockFn);
        assertEquals(Integer.valueOf(10), absentResult);
        // key lookup is case‑insensitive
        assertEquals(Integer.valueOf(10), map.get("absentkey"));
        // verify that the remapping function was never called
        Mockito.verify(mockFn, Mockito.never()).apply(Mockito.anyInt(), Mockito.anyInt());

        // -------------------------------------------------
        // 2) Merge when the key already exists – remapping function must be invoked
        // -------------------------------------------------
        map.put("ExistingKey", 5);

        // reset the mock to clear previous interactions
        Mockito.reset(mockFn);
        // same sum behaviour for the present‑key case
        Mockito.when(mockFn.apply(Mockito.anyInt(), Mockito.anyInt()))
               .thenAnswer(invocation -> {
                   Integer a = invocation.getArgument(0);
                   Integer b = invocation.getArgument(1);
                   return a + b;
               });

        Integer presentResult = map.merge("existingkey", 7, mockFn);
        // 5 (existing) + 7 (new) = 12
        assertEquals(Integer.valueOf(12), presentResult);
        // case‑insensitive lookup returns the merged value
        assertEquals(Integer.valueOf(12), map.get("EXISTINGKEY"));
        // verify that the remapping function was called exactly once with the expected arguments
        Mockito.verify(mockFn, Mockito.times(1)).apply(5, 7);
    }
}
