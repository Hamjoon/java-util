package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toString(Object, Converter)}.
 */
public class StringConversions_toString_44_STest {

    @Test
    public void testToString() {
        // 1. Null input should be rendered as null (the method returns null, not the literal "null")
        assertNull("Expected null when converting a null value", StringConversions.toString(null, null));

        // 2. A plain String should be returned unchanged, even when a converter is supplied
        String plain = "hello world";
        assertEquals(plain, StringConversions.toString(plain, null));

        // 3. When a Converter is supplied it must be used for the conversion.
        //    Create a dummy object whose toString() would normally be something else.
        Object dummy = new Object() {
            @Override public String toString() {
                return "DummyObject";
            }
        };

        // Mock a Converter that pretends to convert any object to the fixed string "converted".
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(dummy), Mockito.eq(String.class)))
               .thenReturn("converted");

        // Verify that StringConversions delegates to the supplied Converter.
        assertEquals("converted", StringConversions.toString(dummy, mockConverter));

        // 4. Verify that the mock was actually invoked – this ensures the delegation really happened.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(dummy), Mockito.eq(String.class));
    }
}
