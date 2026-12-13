package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.ClassValueMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Converter_addConversion_10_SBTest {

    @Test
    public void testAddConversion() throws Exception {
        // --------------------------------------------------------------------
        // Prepare mocks for the Convert functional interface
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter.Convert<Object> firstConvert = (Converter.Convert<Object>) Mockito.mock(Converter.Convert.class);
        @SuppressWarnings("unchecked")
        Converter.Convert<Object> secondConvert = (Converter.Convert<Object>) Mockito.mock(Converter.Convert.class);

        // --------------------------------------------------------------------
        // Access the private static USER_DB map inside Converter
        // --------------------------------------------------------------------
        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValueMap<Object, Object> userDb = (ClassValueMap<Object, Object>) userDbField.get(null);

        // --------------------------------------------------------------------
        // Access the private static pair method used as the map key
        // --------------------------------------------------------------------
        Method pairMethod = Converter.class.getDeclaredMethod("pair", Class.class, Class.class);
        pairMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // 1. Add a conversion for wrapper types and verify it is stored and returns null
        // --------------------------------------------------------------------
        Class<?> sourceWrapper = String.class;
        Class<?> targetWrapper = Integer.class;

        Object previous = Converter.addConversion(sourceWrapper, targetWrapper, firstConvert);
        assertNull("First addition should return null (no previous conversion)", previous);

        Object keyWrapper = pairMethod.invoke(null, sourceWrapper, targetWrapper);
        assertSame("Stored conversion should be the first mock", firstConvert, userDb.get(keyWrapper));

        // --------------------------------------------------------------------
        // 2. Add a second conversion for the same types and verify the previous is returned
        // --------------------------------------------------------------------
        previous = Converter.addConversion(sourceWrapper, targetWrapper, secondConvert);
        assertSame("Second addition should return the first conversion", firstConvert, previous);

        assertSame("Stored conversion should now be the second mock", secondConvert, userDb.get(keyWrapper));

        // --------------------------------------------------------------------
        // 3. Verify primitive handling – primitives are converted to their wrapper classes
        // --------------------------------------------------------------------
        Class<?> sourcePrimitive = int.class;
        Class<?> targetPrimitive = int.class;

        // Clear any previous entry for int/int (should be none)
        Converter.addConversion(sourcePrimitive, targetPrimitive, firstConvert); // first add

        // The key inside the map must use wrapper classes (Integer.class)
        Class<?> sourceWrapped = ClassUtilities.toPrimitiveWrapperClass(sourcePrimitive);
        Class<?> targetWrapped = ClassUtilities.toPrimitiveWrapperClass(targetPrimitive);
        Object keyPrimitive = pairMethod.invoke(null, sourceWrapped, targetWrapped);

        assertSame("Conversion added for primitive types should be stored under wrapper key",
                firstConvert, userDb.get(keyPrimitive));
    }
}
