package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_7_STest {

    @Test
    public void testAddConversion() {
        // -----------------------------------------------------------------
        // 1. Register a conversion from String -> Integer and verify the
        //    registration returns null (no previous conversion).
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<Integer> firstMock = (Convert<Integer>) Mockito.mock(Convert.class);
        Mockito.when(firstMock.convert(Mockito.any(),
                                       Mockito.<Class<Integer>>eq(Integer.class),
                                       Mockito.any()))
               .thenReturn(42);

        Convert<?> previous = Converter.addConversion(String.class, Integer.class, firstMock);
        assertNull("There should be no previous conversion for String->Integer", previous);

        // -----------------------------------------------------------------
        // 2. Use the newly registered conversion via Converter.convert(...)
        // -----------------------------------------------------------------
        Integer result = Converter.convert("any string", Integer.class);
        assertEquals("Converter should delegate to the registered Convert mock", Integer.valueOf(42), result);
        Mockito.verify(firstMock, Mockito.times(1))
               .convert(Mockito.eq("any string"),
                        Mockito.<Class<Integer>>eq(Integer.class),
                        Mockito.any(DefaultConverterOptions.class));

        // -----------------------------------------------------------------
        // 3. Register a second conversion for the same source/target pair.
        //    The call should return the first mock as the previous conversion.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<Integer> secondMock = (Convert<Integer>) Mockito.mock(Convert.class);
        Mockito.when(secondMock.convert(Mockito.any(),
                                        Mockito.<Class<Integer>>eq(Integer.class),
                                        Mockito.any()))
               .thenReturn(100);

        Convert<?> previous2 = Converter.addConversion(String.class, Integer.class, secondMock);
        assertSame("The previous conversion should be the first mock", firstMock, previous2);

        // -----------------------------------------------------------------
        // 4. Verify that the new conversion is now used.
        // -----------------------------------------------------------------
        Integer result2 = Converter.convert("another string", Integer.class);
        assertEquals("Converter should now use the second Convert mock", Integer.valueOf(100), result2);
        Mockito.verify(secondMock, Mockito.times(1))
               .convert(Mockito.eq("another string"),
                        Mockito.<Class<Integer>>eq(Integer.class),
                        Mockito.any(DefaultConverterOptions.class));

        // -----------------------------------------------------------------
        // 5. Clean‑up: restore the original state (remove the test conversion).
        // -----------------------------------------------------------------
        Converter.addConversion(String.class, Integer.class, null);
    }
}
