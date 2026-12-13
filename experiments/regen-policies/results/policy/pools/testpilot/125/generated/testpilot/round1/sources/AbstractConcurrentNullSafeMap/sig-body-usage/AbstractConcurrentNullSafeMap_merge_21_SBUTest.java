package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#merge(Object, Object, BiFunction)}.
 */
public class AbstractConcurrentNullSafeMap_merge_21_SBUTest {

    @Test
    public void testMerge() {
        // --------------------------------------------------------------------
        // 1. Merge when the key is absent – the supplied value should become the
        //    new mapping and be returned.
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();
        Integer absentResult = map.merge("absent", 10, Integer::sum);
        assertEquals(Integer.valueOf(10), absentResult);
        assertEquals(Integer.valueOf(10), map.get("absent"));

        // --------------------------------------------------------------------
        // 2. Merge when the key is present – the remapping function should be
        //    applied to the existing and supplied values.
        // --------------------------------------------------------------------
        map.put("present", 5);
        Integer presentResult = map.merge("present", 7, Integer::sum);
        assertEquals(Integer.valueOf(12), presentResult);
        assertEquals(Integer.valueOf(12), map.get("present"));

        // --------------------------------------------------------------------
        // 3. Merge where the remapping function returns null – the entry must be
        //    removed and null returned.
        // --------------------------------------------------------------------
        map.put("remove", 3);
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockRemap = (BiFunction<Integer, Integer, Integer>) Mockito.mock(BiFunction.class);
        Mockito.when(mockRemap.apply(Mockito.anyInt(), Mockito.anyInt())).thenReturn(null);

        Integer removeResult = map.merge("remove", 4, mockRemap);
        assertNull("merge should return null when remapping function returns null", removeResult);
        assertNull("key should be removed from the map when remapping returns null", map.get("remove"));
        Mockito.verify(mockRemap).apply(3, 4);

        // --------------------------------------------------------------------
        // 4. Verify that a null value argument is rejected (as required by the
        //    implementation – it calls Objects.requireNonNull(value)).
        // --------------------------------------------------------------------
        try {
            map.merge("nullValue", null, Integer::sum);
            fail("Expected NullPointerException when merging a null value");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // --------------------------------------------------------------------
        // 5. Verify that a null remapping function is rejected.
        // --------------------------------------------------------------------
        try {
            map.merge("nullRemap", 1, null);
            fail("Expected NullPointerException when merging with a null remapping function");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
