package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_createArray_4_SBDUTest {

    @Test
    public void testCreateArray() {
        // Test with a String array
        String[] strings = ArrayUtilities.createArray("alpha", "beta", "gamma");
        assertNotNull(strings);
        assertEquals(3, strings.length);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, strings);
        // The returned array should be the same instance that the var‑args compiler created
        // (i.e., no copy is performed)
        String[] expectedReference = {"alpha", "beta", "gamma"};
        // The compiler creates a new array for the var‑args; we can only assert that the
        // returned array is the same object that was passed to the method via reflection.
        // To do that we invoke the method via reflection and compare references.
        try {
            java.lang.reflect.Method m = ArrayUtilities.class.getMethod("createArray", Object[].class);
            Object[] varArgs = new Object[]{"alpha", "beta", "gamma"};
            // The method returns the same array instance it receives, which is an Object[]
            Object[] reflected = (Object[]) m.invoke(null, (Object) varArgs);
            assertSame("createArray should return the exact var‑args array instance", varArgs, reflected);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // Test with Integer array, including a null element
        Integer[] numbers = ArrayUtilities.createArray(1, null, 3);
        assertNotNull(numbers);
        assertEquals(3, numbers.length);
        assertArrayEquals(new Integer[]{1, null, 3}, numbers);

        // Test with a custom type
        class Person {
            final String name;
            Person(String name) { this.name = name; }
            @Override public boolean equals(Object o) {
                return (o instanceof Person) && ((Person) o).name.equals(this.name);
            }
            @Override public int hashCode() { return name.hashCode(); }
        }
        Person p1 = new Person("Alice");
        Person p2 = new Person("Bob");
        Person[] people = ArrayUtilities.createArray(p1, p2);
        assertArrayEquals(new Person[]{p1, p2}, people);

        // Test that passing a null var‑args array throws NullPointerException
        try {
            ArrayUtilities.createArray((String[]) null);
            fail("Expected NullPointerException when passing null var‑args array");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
