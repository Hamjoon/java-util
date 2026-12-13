package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_asString_1_SBTest {

    @Test
    public void testAsString() {
        // null input should return null
        assertNull(StringConversions.asString(null));

        // Wrapper types should return their string representation
        Integer i = 42;
        assertEquals("42", StringConversions.asString(i));

        // Custom object with overridden toString()
        class Foo {
            @Override
            public String toString() {
                return "FooString";
            }
        }
        Foo foo = new Foo();
        assertEquals("FooString", StringConversions.asString(foo));

        // Mockito mock: stub toString() and verify result
        Object mock = Mockito.mock(Object.class);
        Mockito.when(mock.toString()).thenReturn("mocked");
        String result = StringConversions.asString(mock);
        assertEquals("mocked", result);
        // Note: We deliberately avoid verifying toString() because Mockito
        // does not allow verification of toString() calls.
    }
}
