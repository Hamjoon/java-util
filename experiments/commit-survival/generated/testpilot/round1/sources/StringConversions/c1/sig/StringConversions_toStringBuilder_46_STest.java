package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toStringBuilder(Object, Converter)}.
 */
public class StringConversions_toStringBuilder_46_STest {

    /** Simple POJO with a predictable {@code toString()} implementation. */
    private static final class Dummy {
        @Override
        public String toString() {
            return "Dummy";
        }
    }

    @Test
    public void testToStringBuilder() {
        // Arrange – a mock Converter that should never be invoked for a plain object.
        Converter converter = Mockito.mock(Converter.class);
        Dummy dummy = new Dummy();

        // Act – convert the dummy object to a StringBuilder.
        StringBuilder sb = StringConversions.toStringBuilder(dummy, converter);

        // Assert – the result must be non‑null and contain exactly the dummy's toString().
        assertNotNull("The returned StringBuilder must not be null", sb);
        assertEquals("The StringBuilder should contain the object's toString()", "Dummy", sb.toString());

        // Verify – the mock Converter must not have been interacted with.
        Mockito.verifyNoInteractions(converter);
    }
}
