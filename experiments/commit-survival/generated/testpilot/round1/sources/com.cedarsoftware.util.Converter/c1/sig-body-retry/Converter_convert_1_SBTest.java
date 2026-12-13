package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class Converter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // String → Integer
        Integer intResult = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // Integer → String
        String strResult = Converter.convert(456, String.class);
        assertEquals("456", strResult);

        // String → Boolean
        Boolean boolResult = Converter.convert("true", Boolean.class);
        assertTrue(boolResult);

        // List → Set (duplicate elements should be removed)
        List<Integer> sourceList = Arrays.asList(1, 2, 2, 3);
        // Use a concrete Set implementation (HashSet) because Converter cannot instantiate an interface.
        Set<Integer> setResult = Converter.convert(sourceList, HashSet.class);
        assertThat(setResult, Matchers.containsInAnyOrder(1, 2, 3));

        // Null handling – converting null should return null for reference types
        Object nullResult = Converter.convert(null, Object.class);
        assertNull(nullResult);
    }
}
