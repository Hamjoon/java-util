package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.*;

public class ClassUtilities_newInstance_17_SBTest {

    /** Simple POJO with a two‑argument constructor used to verify argument matching. */
    public static class SimpleClass {
        private final String text;
        private final int number;

        public SimpleClass(String text, int number) {
            this.text = text;
            this.number = number;
        }

        public String getText() {
            return text;
        }

        public int getNumber() {
            return number;
        }
    }

    /** Outer class with a non‑static inner class – used to verify the inner‑class handling logic. */
    public static class Outer {
        private final String outerValue = "outer";

        public class Inner {
            public String getOuterValue() {
                // Access the synthetic outer reference
                return Outer.this.outerValue;
            }
        }
    }

    @Test
    public void testNewInstance() throws Exception {
        // --------------------------------------------------------------------
        // 1️⃣  Test normal instantiation with matching arguments
        // --------------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        // The real Converter is not needed – we simply echo the supplied value.
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        List<Object> args = Arrays.asList("hello", 42);
        Object simpleObj = ClassUtilities.newInstance(converter, SimpleClass.class, args);
        assertTrue("Returned object should be a SimpleClass", simpleObj instanceof SimpleClass);
        SimpleClass sc = (SimpleClass) simpleObj;
        assertEquals("hello", sc.getText());
        assertEquals(42, sc.getNumber());

        // --------------------------------------------------------------------
        // 2️⃣  Test instantiation of a non‑static inner class (no explicit args)
        // --------------------------------------------------------------------
        Object innerObj = ClassUtilities.newInstance(converter, Outer.Inner.class, Collections.emptyList());
        assertTrue("Returned object should be an Outer.Inner", innerObj instanceof Outer.Inner);
        Outer.Inner inner = (Outer.Inner) innerObj;
        // Verify that the inner instance correctly references its enclosing Outer instance.
        assertEquals("outer", inner.getOuterValue());

        // --------------------------------------------------------------------
        // 3️⃣  Verify that the successful‑constructor cache is populated.
        // --------------------------------------------------------------------
        // The cache is package‑private; we can only indirectly verify that a second call
        // succeeds without throwing, which would fail if the cache held a bad constructor.
        Object secondSimple = ClassUtilities.newInstance(converter, SimpleClass.class, args);
        assertNotNull("Second instantiation should also succeed", secondSimple);
        assertTrue(secondSimple instanceof SimpleClass);
    }
}
