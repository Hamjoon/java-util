package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converter_convert2AtomicBoolean_39_SBTest {

    @Test
    public void testConvert2AtomicBoolean() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a mock Converter and replace the static 'instance' field
        // -----------------------------------------------------------------
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);               // remember original

        Converter mockConverter = Mockito.mock(Converter.class);
        // stub for null input – should return an AtomicBoolean(false)
        AtomicBoolean falseResult = new AtomicBoolean(false);
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(AtomicBoolean.class)))
               .thenReturn(falseResult);
        // stub for any non‑null input – return a true AtomicBoolean for verification
        AtomicBoolean trueResult = new AtomicBoolean(true);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(AtomicBoolean.class)))
               .thenReturn(trueResult);

        // inject the mock
        instanceField.set(null, mockConverter);

        try {
            // --------------------------------------------------------------
            // 1. Null input should yield AtomicBoolean(false)
            // --------------------------------------------------------------
            AtomicBoolean resultNull = Converter.convert2AtomicBoolean(null);
            assertNotNull("Result must not be null", resultNull);
            assertFalse("AtomicBoolean should be false for null input", resultNull.get());
            // verify that the mock was called with a null value
            Mockito.verify(mockConverter, Mockito.times(1))
                   .convert(null, AtomicBoolean.class);

            // --------------------------------------------------------------
            // 2. Non‑null input should be delegated to the internal instance
            // --------------------------------------------------------------
            AtomicBoolean result = Converter.convert2AtomicBoolean("any value");
            // verify that the mock's convert method was invoked exactly once for the non‑null case
            Mockito.verify(mockConverter, Mockito.times(1))
                   .convert("any value", AtomicBoolean.class);
            // The result should be the same instance we stubbed (trueResult)
            assertSame("Result should be the stubbed AtomicBoolean", trueResult, result);
        } finally {
            // -----------------------------------------------------------------
            // Restore the original static instance to avoid side‑effects for other tests
            // -----------------------------------------------------------------
            instanceField.set(null, originalInstance);
        }
    }
}
