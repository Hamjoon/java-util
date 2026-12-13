package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convert(Object, Class)}.
 */
public class Converter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // String → Integer
        Integer intResult = Converter.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), intResult);
        assertThat(intResult, Matchers.instanceOf(Integer.class));

        // String → Boolean
        Boolean boolResult = Converter.convert("true", Boolean.class);
        assertTrue(boolResult);
        assertThat(boolResult, Matchers.instanceOf(Boolean.class));

        // Null handling – converting null to any reference type should yield null
        String nullResult = Converter.convert(null, String.class);
        assertNull(nullResult);

        // Primitive type conversion – String → int (primitive)
        int primitiveInt = Converter.convert("7", int.class);
        assertEquals(7, primitiveInt);
    }
}
