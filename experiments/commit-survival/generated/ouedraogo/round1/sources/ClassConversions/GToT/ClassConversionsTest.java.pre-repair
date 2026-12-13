package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ClassConversionsTest {

    /*** BASIC USAGE ***/
    @Test
    public void basic_toString_returnsClassName() {
        Converter conv = new Converter(new ConverterOptions());
        String result = ClassConversions.toString(String.class, conv);
        assertEquals("java.lang.String", result);
    }

    /*** EDGE CASES & EXCEPTIONS ***/

    // 1. from == null → NullPointerException
    @Test(expected = NullPointerException.class)
    public void toString_nullFrom_throwsNPE() {
        Converter conv = new Converter(new ConverterOptions());
        ClassConversions.toString(null, conv);
    }

    // 2. from not a Class → ClassCastException
    @Test(expected = ClassCastException.class)
    public void toString_nonClassFrom_throwsClassCastException() {
        Converter conv = new Converter(new ConverterOptions());
        ClassConversions.toString(Integer.valueOf(42), conv);
    }

    // 3. converter == null (converter is unused)
    @Test
    public void toString_nullConverter_works() {
        String result = ClassConversions.toString(Double.class, null);
        assertEquals("java.lang.Double", result);
    }

    // 4. primitive class
    @Test
    public void toString_primitiveClass_returnsPrimitiveName() {
        Converter conv = new Converter(new ConverterOptions());
        String result = ClassConversions.toString(int.class, conv);
        assertEquals("int", result);
    }

    // 5. array class
    @Test
    public void toString_arrayClass_returnsArrayDescriptor() {
        Converter conv = new Converter(new ConverterOptions());
        String result = ClassConversions.toString(String[].class, conv);
        assertEquals("[Ljava.lang.String;", result);
    }

    // 6. inner class – verify binary name contains `$`
    @Test
    public void toString_innerClass_returnsBinaryName() {
        class Outer { class Inner {} }
        Converter conv = new Converter(new ConverterOptions());
        String result = ClassConversions.toString(Outer.Inner.class, conv);
        // Binary name should be something like "com.cedarsoftware.util.convert.ClassConversionsTest$1Outer$Inner"
        assertThat(result, containsString("$Inner"));
    }

    /*** ADDITIONAL CONFIRMATION THAT CONVERTER IS IGNORED ***/
    @Test
    public void toString_converterParameterIsIgnored() {
        // Use a mock to prove the method never calls any Converter method
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        String result = ClassConversions.toString(Long.class, mockConverter);
        assertEquals("java.lang.Long", result);
        // Verify that no interaction with the mock occurred
        org.mockito.Mockito.verifyZeroInteractions(mockConverter);
    }
}
