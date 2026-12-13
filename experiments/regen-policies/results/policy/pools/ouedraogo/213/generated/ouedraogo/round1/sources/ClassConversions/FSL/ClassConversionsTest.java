package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassConversionsTest {

    // Helper method to create a simple Converter instance (converter is not used by ClassConversions)
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toStringReturnsFullyQualifiedNameForRegularClass() {
        String result = ClassConversions.toString(String.class, createConverter());
        assertEquals("java.lang.String", result);
    }

    @Test
    public void toStringReturnsPrimitiveName() {
        String result = ClassConversions.toString(int.class, createConverter());
        assertEquals("int", result);
    }

    @Test
    public void toStringReturnsArrayClassDescriptor() {
        // int[] -> internal name "[I"
        String intArrayResult = ClassConversions.toString(int[].class, createConverter());
        assertEquals("[I", intArrayResult);

        // String[] -> internal name "[Ljava.lang.String;"
        String stringArrayResult = ClassConversions.toString(String[].class, createConverter());
        assertEquals("[Ljava.lang.String;", stringArrayResult);
    }

    @Test
    public void toStringHandlesCustomInnerClass() {
        class LocalClass {}
        String expected = LocalClass.class.getName();
        String actual = ClassConversions.toString(LocalClass.class, createConverter());
        assertEquals(expected, actual);
    }

    @Test
    public void toStringIgnoresConverterArgument_NullConverter() {
        // The converter argument is not used; passing null should not affect the outcome.
        String result = ClassConversions.toString(Double.class, null);
        assertEquals("java.lang.Double", result);
    }

    @Test(expected = NullPointerException.class)
    public void toStringThrowsNullPointerExceptionWhenFromIsNull() {
        // from is null -> cast yields null -> getName() throws NPE
        ClassConversions.toString(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toStringThrowsClassCastExceptionWhenFromIsNotClass() {
        // Passing an object that is not a Class should cause a ClassCastException
        ClassConversions.toString("I am not a Class", createConverter());
    }
}
