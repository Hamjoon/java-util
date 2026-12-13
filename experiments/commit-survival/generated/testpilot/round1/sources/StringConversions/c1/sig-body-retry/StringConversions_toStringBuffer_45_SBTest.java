package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toStringBuffer(Object, Converter)}.
 */
public class StringConversions_toStringBuffer_45_SBTest {

    // Simple POJO whose toString we can indirectly verify via a separate method
    static class TestObject {
        // Method that will be called from toString()
        String value() {
            return "test";
        }

        @Override
        public String toString() {
            return value();
        }
    }

    @Test
    public void testToStringBuffer() {
        // 1. Null input should return null (converter is irrelevant)
        assertNull("Null source must produce null result",
                StringConversions.toStringBuffer(null, null));

        // 2. Non‑null input should produce a StringBuffer containing the object's toString()
        TestObject realObj = new TestObject();
        TestObject spyObj = Mockito.spy(realObj);

        StringBuffer sb = StringConversions.toStringBuffer(spyObj, null);
        assertNotNull("Resulting StringBuffer must not be null", sb);
        assertEquals("StringBuffer should contain the object's toString()", "test", sb.toString());

        // Verify that value() (indirectly called by toString()) was invoked exactly once
        Mockito.verify(spyObj, Mockito.times(1)).value();

        // 3. The Converter argument is ignored – passing a mock should not cause any interaction
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuffer sb2 = StringConversions.toStringBuffer(spyObj, mockConverter);
        assertEquals("StringBuffer should still contain the object's toString()", "test", sb2.toString());

        // No methods on the converter should have been called
        Mockito.verifyNoInteractions(mockConverter);
    }
}
