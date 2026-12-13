package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NumberConversions_toAtomicLong_17_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Simple numeric conversion – Integer
        AtomicLong fromInt = NumberConversions.toAtomicLong(Integer.valueOf(42), null);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicLong value from Integer is wrong", 42L, fromInt.get());

        // 2. Simple numeric conversion – Double (truncates toward zero)
        AtomicLong fromDouble = NumberConversions.toAtomicLong(Double.valueOf(12.9), null);
        assertNotNull("Conversion from Double should not be null", fromDouble);
        assertEquals("AtomicLong value from Double is wrong", 12L, fromDouble.get());

        // 3. String conversion – valid numeric string (using a Converter)
        String numericString = "12345";
        @SuppressWarnings("unchecked")
        Converter<String> stringConverter = mock(Converter.class);
        when(stringConverter.convert(eq(numericString), eq(Long.class))).thenReturn(12345L);
        AtomicLong fromString = NumberConversions.toAtomicLong(numericString, stringConverter);
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicLong value from String is wrong", 12345L, fromString.get());
        verify(stringConverter, times(1)).convert(eq(numericString), eq(Long.class));

        // 4. Null input should return null
        AtomicLong fromNull = NumberConversions.toAtomicLong(null, null);
        assertNull("Conversion from null should return null", fromNull);

        // 5. Conversion using a custom Converter for an unsupported type
        class Foo {
            final int value;
            Foo(int v) { this.value = v; }
        }
        Foo foo = new Foo(777);
        @SuppressWarnings("unchecked")
        Converter<Foo> fooConverter = mock(Converter.class);
        // Simulate the converter returning a Long when asked to convert Foo → Long
        when(fooConverter.convert(eq(foo), eq(Long.class))).thenReturn(777L);

        AtomicLong fromFoo = NumberConversions.toAtomicLong(foo, fooConverter);
        assertNotNull("Conversion from Foo via Converter should not be null", fromFoo);
        assertEquals("AtomicLong value from Foo via Converter is wrong", 777L, fromFoo.get());

        // Verify that the mock was actually invoked
        verify(fooConverter, times(1)).convert(eq(foo), eq(Long.class));
    }
}
