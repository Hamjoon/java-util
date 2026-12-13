package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_addConversion_6_SBUTest {

    @Test
    public void testAddConversion() {
        // ----- arrange -------------------------------------------------------
        // a simple target type for the conversion
        class CustomType {
            final String value;
            CustomType(String v) { this.value = v; }

            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof CustomType)) return false;
                CustomType that = (CustomType) o;
                return value.equals(that.value);
            }

            @Override
            public int hashCode() {
                return value.hashCode();
            }

            @Override
            public String toString() {
                return "CustomType{" + "value='" + value + '\'' + '}';
            }
        }

        // a conversion lambda that creates a CustomType from a String
        Convert<CustomType> conversionLambda = (from, conv) -> new CustomType((String) from);

        // ----- act -----------------------------------------------------------
        // register the conversion
        Convert<?> returned = Converter.addConversion(String.class, CustomType.class, conversionLambda);

        // ----- assert --------------------------------------------------------
        // the returned Convert instance should be the same object we passed in
        assertSame("addConversion should return the same Convert instance that was supplied",
                conversionLambda, returned);

        // after registration, the Converter should be able to convert a String to CustomType
        CustomType expected = new CustomType("hello world");
        // the Converter instance is a singleton; use it to perform the conversion
        CustomType actual = Converter.instance.convert("hello world", CustomType.class);
        assertEquals("Converter should use the newly added conversion to produce the expected result",
                expected, actual);
    }
}
