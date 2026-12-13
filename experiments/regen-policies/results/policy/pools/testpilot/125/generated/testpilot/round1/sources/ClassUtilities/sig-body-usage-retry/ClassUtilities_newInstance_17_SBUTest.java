package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link ClassUtilities#newInstance(Converter, Class, Collection)}.
 */
public class ClassUtilities_newInstance_17_SBUTest {

    /** Simple class used for successful instantiation tests. */
    public static class TestClass {
        public String str;
        public Integer num;

        public TestClass() {
            this.str = "default";
            this.num = 0;
        }

        public TestClass(String str) {
            this.str = str;
            this.num = 0;
        }

        public TestClass(String str, Integer num) {
            this.str = str;
            this.num = num;
        }
    }

    @Test
    public void testNewInstance() {
        // -----------------------------------------------------------------
        // Arrange – a mock Converter that simply returns the supplied value.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any(Class.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // -----------------------------------------------------------------
        // 1) No‑arg constructor (argument list is empty, not null)
        // -----------------------------------------------------------------
        // Using Collections.emptyList() ensures the utility sees an empty argument
        // collection and correctly selects the zero‑argument constructor.
        Object noArgInstance = ClassUtilities.newInstance(converter, TestClass.class, Collections.emptyList());
        assertTrue(noArgInstance instanceof TestClass);
        TestClass noArg = (TestClass) noArgInstance;
        assertEquals("default", noArg.str);
        assertEquals(Integer.valueOf(0), noArg.num);

        // -----------------------------------------------------------------
        // 2) Single‑arg constructor
        // -----------------------------------------------------------------
        List<Object> oneArg = new ArrayList<>(Arrays.asList("hello"));
        Object oneArgInstance = ClassUtilities.newInstance(converter, TestClass.class, oneArg);
        assertTrue(oneArgInstance instanceof TestClass);
        TestClass one = (TestClass) oneArgInstance;
        assertEquals("hello", one.str);
        assertEquals(Integer.valueOf(0), one.num);

        // -----------------------------------------------------------------
        // 3) Two‑arg constructor (String, Integer)
        // -----------------------------------------------------------------
        List<Object> twoArgs = new ArrayList<>(Arrays.asList("world", 42));
        Object twoArgInstance = ClassUtilities.newInstance(converter, TestClass.class, twoArgs);
        assertTrue(twoArgInstance instanceof TestClass);
        TestClass two = (TestClass) twoArgInstance;
        assertEquals("world", two.str);
        assertEquals(Integer.valueOf(42), two.num);

        // -----------------------------------------------------------------
        // 4) Security check – attempting to instantiate a prohibited class.
        // -----------------------------------------------------------------
        try {
            ClassUtilities.newInstance(converter, ProcessBuilder.class, null);
            fail("Expected IllegalArgumentException for prohibited class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString("For security reasons, json-io does not allow instantiation of"));
        }
    }
}
