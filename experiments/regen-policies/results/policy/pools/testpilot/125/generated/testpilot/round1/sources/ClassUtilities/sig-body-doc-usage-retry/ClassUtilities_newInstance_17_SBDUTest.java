package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class ClassUtilities_newInstance_17_SBDUTest {

    // Simple class with a public constructor to verify correct instantiation
    public static class Sample {
        public String str;
        public int num;

        public Sample() {
            this.str = "default";
            this.num = -1;
        }

        public Sample(String str, int num) {
            this.str = str;
            this.num = num;
        }
    }

    @Test
    public void testNewInstance() {
        // Mock Converter – we need it to return the original argument unchanged
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // -------------------------------------------------
        // 1. Successful instantiation with constructor args
        // -------------------------------------------------
        List<Object> args = Arrays.asList("hello", 123);
        Object created = ClassUtilities.newInstance(converter, Sample.class, args);
        assertTrue("Instance should be of type Sample", created instanceof Sample);
        Sample sample = (Sample) created;
        assertEquals("hello", sample.str);
        assertEquals(123, sample.num);

        // -------------------------------------------------
        // 2. Security‑sensitive class should be rejected
        // -------------------------------------------------
        try {
            ClassUtilities.newInstance(converter, ProcessBuilder.class, null);
            fail("Expected IllegalArgumentException for security‑sensitive class");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the security restriction
            assertThat(e.getMessage(), containsString("json-io does not allow instantiation"));
        }
    }
}
