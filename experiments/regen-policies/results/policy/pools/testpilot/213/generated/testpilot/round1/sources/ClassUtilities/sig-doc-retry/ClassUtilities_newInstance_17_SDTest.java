package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.*;

public class ClassUtilities_newInstance_17_SDTest {

    /** Simple class with several constructors to exercise the selection logic. */
    static class Sample {
        int i;
        String s;

        Sample() {
            this.i = -1;
            this.s = "default";
        }

        Sample(String s) {
            this.i = -2;
            this.s = s;
        }

        Sample(int i, String s) {
            this.i = i;
            this.s = s;
        }
    }

    @Test
    public void testNewInstance() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter that supplies default values for
        // primitive arguments when the supplied value is null.
        // ------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);

        // When a null is to be converted to a primitive int, return 0.
        Mockito.when(converter.convert(Mockito.isNull(), Mockito.eq(int.class)))
               .thenReturn(0);
        Mockito.when(converter.convert(Mockito.isNull(), Mockito.eq(Integer.TYPE)))
               .thenReturn(0);

        // For any other conversion just return the original value (identity).
        Mockito.when(converter.convert(Mockito.any(), Mockito.any(Class.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // ------------------------------------------------------------
        // 1. No arguments – should invoke the no‑arg constructor.
        // ------------------------------------------------------------
        // NOTE: ClassUtilities treats a null argument list as “no arguments”.
        // Passing an empty list can be interpreted as a list of zero arguments,
        // which some implementations may match to a constructor with reference
        // parameters (e.g., the String constructor with a null value). Using
        // null ensures the no‑arg constructor is selected.
        Object o1 = ClassUtilities.newInstance(converter, Sample.class, null);
        assertTrue(o1 instanceof Sample);
        Sample s1 = (Sample) o1;
        assertEquals(-1, s1.i);
        assertEquals("default", s1.s);

        // ------------------------------------------------------------
        // 2. Single String argument – should pick the (String) constructor.
        // ------------------------------------------------------------
        Object o2 = ClassUtilities.newInstance(converter, Sample.class,
                Collections.singletonList("test"));
        assertTrue(o2 instanceof Sample);
        Sample s2 = (Sample) o2;
        assertEquals(-2, s2.i);
        assertEquals("test", s2.s);

        // ------------------------------------------------------------
        // 3. Null int + non‑null String – should use the (int, String)
        //    constructor, with the null int converted to 0 by the mock.
        // ------------------------------------------------------------
        List<Object> args = Arrays.asList(null, "hello");
        Object o3 = ClassUtilities.newInstance(converter, Sample.class, args);
        assertTrue(o3 instanceof Sample);
        Sample s3 = (Sample) o3;
        assertEquals(0, s3.i);          // verified conversion of null → 0
        assertEquals("hello", s3.s);
    }
}
