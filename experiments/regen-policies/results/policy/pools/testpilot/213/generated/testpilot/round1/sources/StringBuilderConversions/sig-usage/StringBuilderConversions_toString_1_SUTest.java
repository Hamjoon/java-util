package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringBuilderConversions#toString(Object, Converter)}.
 */
public class StringBuilderConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // -----------------------------------------------------------------
        // 1. Verify that a CharSequence (String) is returned unchanged and the
        //    converter is NOT invoked.
        // -----------------------------------------------------------------
        Converter converterForString = Mockito.mock(Converter.class);
        String sourceString = "plain string";

        String resultString = StringBuilderConversions.toString(sourceString, converterForString);
        assertEquals("plain string", resultString);
        // No conversion should have been attempted for a String.
        Mockito.verify(converterForString, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(String.class));

        // -----------------------------------------------------------------
        // 2. Verify that a StringBuilder is converted via its toString() and
        //    the converter is NOT invoked.
        // -----------------------------------------------------------------
        Converter converterForBuilder = Mockito.mock(Converter.class);
        StringBuilder sourceBuilder = new StringBuilder("builder content");

        String resultBuilder = StringBuilderConversions.toString(sourceBuilder, converterForBuilder);
        assertEquals("builder content", resultBuilder);
        // No conversion should have been attempted for a StringBuilder.
        Mockito.verify(converterForBuilder, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(String.class));

        // -----------------------------------------------------------------
        // 3. Verify that a non‑CharSequence object is delegated to the Converter.
        // -----------------------------------------------------------------
        Converter converterForObject = Mockito.mock(Converter.class);
        Object customObject = new Object();
        Mockito.when(converterForObject.convert(customObject, String.class))
               .thenReturn("converted value");

        String resultCustom = StringBuilderConversions.toString(customObject, converterForObject);
        assertEquals("converted value", resultCustom);
        // The converter must have been called exactly once with the custom object.
        Mockito.verify(converterForObject, Mockito.times(1))
               .convert(customObject, String.class);
    }
}
