package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class Converter_addConversion_9_SBTest {

    @Test
    public void testAddConversion() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – clear the internal USER_DB map so the test is isolated.
        // -----------------------------------------------------------------
        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> userDb = (Map<Object, Object>) userDbField.get(null);
        userDb.clear();

        // Converter now requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // -----------------------------------------------------------------
        // Act – add a conversion using primitive types.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<Object> mockConversion = (Convert<Object>) Mockito.mock(Convert.class);
        Convert<?> firstResult = converter.addConversion(int.class, double.class, mockConversion);

        // -----------------------------------------------------------------
        // Assert – the first addition should return null (no previous entry)
        // and the internal map should store the conversion under wrapper types.
        // -----------------------------------------------------------------
        assertNull("First addition should return null because no previous conversion existed", firstResult);

        // Verify that the key stored uses wrapper classes (Integer, Double)
        Class<?> sourceKey = ClassUtilities.toPrimitiveWrapperClass(int.class);
        Class<?> targetKey = ClassUtilities.toPrimitiveWrapperClass(double.class);
        Object expectedKey = Converter.pair(sourceKey, targetKey);
        assertTrue("USER_DB should contain the newly added conversion", userDb.containsKey(expectedKey));
        assertSame("Stored conversion should be the mock we added", mockConversion, userDb.get(expectedKey));

        // -----------------------------------------------------------------
        // Act – add another conversion for the same logical types but using
        // the wrapper classes directly. This should replace the previous entry
        // and return the previous conversion.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<Object> secondMock = (Convert<Object>) Mockito.mock(Convert.class);
        Convert<?> secondResult = converter.addConversion(Integer.class, Double.class, secondMock);

        // -----------------------------------------------------------------
        // Assert – the second addition should return the first mock conversion.
        // -----------------------------------------------------------------
        assertSame("Second addition should return the previously stored conversion",
                mockConversion, secondResult);

        // Ensure the map now holds the second conversion.
        assertSame("After replacement, the map should contain the second mock conversion",
                secondMock, userDb.get(expectedKey));
    }
}
