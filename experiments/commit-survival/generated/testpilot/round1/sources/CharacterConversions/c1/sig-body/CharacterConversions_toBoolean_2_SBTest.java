package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toBoolean_2_SBTest {

    @Test
    public void testToBoolean() {
        // The Converter argument is not used by the method, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Values that should be interpreted as true.
        Object[] trueValues = new Object[]{
                (char) 1,   // numeric 1 as a char
                't', 'T',   // lower/upper case t
                '1',        // digit one
                'y', 'Y'    // lower/upper case y
        };

        for (Object val : trueValues) {
            assertTrue("Expected true for value: " + val,
                    CharacterConversions.toBoolean(val, mockConverter));
        }

        // Values that should be interpreted as false.
        Object[] falseValues = new Object[]{
                (char) 0,   // numeric 0 as a char
                '0', 'f', 'F', 'n', 'N', 'a', ' ', '\n', '\u0002'
        };

        for (Object val : falseValues) {
            assertFalse("Expected false for value: " + val,
                    CharacterConversions.toBoolean(val, mockConverter));
        }
    }
}
