package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // null input should return Short zero (as defined by the implementation)
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort(null, null));

        // Number input should be converted via shortValue()
        Short fromInt = StringConversions.toShort(Integer.valueOf(123), null);
        assertEquals(Short.valueOf((short) 123), fromInt);

        // String that represents a valid short should be parsed
        Short fromString = StringConversions.toShort("456", null);
        assertEquals(Short.valueOf((short) 456), fromString);

        // String that cannot be parsed should yield null
        Short fromBadString = StringConversions.toShort("notANumber", null);
        assertNull(fromBadString);

        // For an arbitrary object, the provided Converter should be used
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObj, Short.class))
               .thenReturn(Short.valueOf((short) 789));

        Short fromCustom = StringConversions.toShort(customObj, mockConverter);
        assertEquals(Short.valueOf((short) 789), fromCustom);
        Mockito.verify(mockConverter).convert(customObj, Short.class);
    }
}
