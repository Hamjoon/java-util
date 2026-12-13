package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class ClassConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // 1️⃣ Null source should yield null (no NPE)
        assertNull(ClassConversions.toString(null, null));

        // 2️⃣ Without a Converter the method should fall back to the object's own toString()
        MyObj obj = new MyObj();
        assertEquals("MyObj", ClassConversions.toString(obj, null));

        // 3️⃣ With a Converter the method must delegate to the Converter and return its result
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(obj, String.class)).thenReturn("converted");
        String converted = ClassConversions.toString(obj, mockConverter);
        assertEquals("converted", converted);
        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(obj, String.class);
    }

    // Simple POJO used for testing the fallback to Object#toString()
    static class MyObj {
        @Override
        public String toString() {
            return "MyObj";
        }
    }
}
