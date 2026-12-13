package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ClassConversions}.
 *
 * The class under test contains a single static method:
 *
 * <pre>
 * static String toString(Object from, Converter converter)
 * </pre>
 *
 * This method:
 * <ul>
 *   <li>expects {@code from} to be a {@link Class} instance,</li>
 *   <li>casts it to {@code Class<?>},</li>
 *   <li>returns {@code Class#getName()}.</li>
 * </ul>
 *
 * The {@code Converter} argument is not used, but we still pass a real instance
 * to verify that the method does not depend on it (i.e., no NPE when a valid
 * converter is supplied).  The tests cover:
 * <ol>
 *   <li>Typical usage with a regular class.</li>
 *   <li>Primitive type classes.</li>
 *   <li>Array type classes.</li>
 *   <li>Inner (static) class.</li>
 *   <li>Anonymous class.</li>
 *   <li>Null {@code from} argument – expecting {@link NullPointerException}.</li>
 *   <li>Incorrect type for {@code from} – expecting {@link ClassCastException}.</li>
 *   <li>Null {@code converter} argument – should not affect the outcome.</li>
 * </ol>
 *
 * No mocking frameworks are used; all objects are created via their public
 * constructors as required by the problem statement.
 */
public class ClassConversionsTest {

    /** Helper to create a minimal {@link Converter} instance. */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor (as per the provided API).
        return new Converter(new ConverterOptions());
    }

    /** 1. Regular class – {@link String}. */
    @Test
    public void testToString_WithRegularClass_ReturnsFullyQualifiedName() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(String.class, converter);
        assertEquals("java.lang.String", result);
    }

    /** 2. Primitive type – {@code int}. */
    @Test
    public void testToString_WithPrimitiveClass_ReturnsPrimitiveName() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(int.class, converter);
        assertEquals("int", result);
    }

    /** 3. Array type – {@code String[]}. */
    @Test
    public void testToString_WithArrayClass_ReturnsArrayDescriptor() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(String[].class, converter);
        // Class.getName() for a one‑dimensional object array uses the "[L...;" syntax.
        assertEquals("[Ljava.lang.String;", result);
    }

    /** 4. Static inner class – {@link InnerClass}. */
    @Test
    public void testToString_WithStaticInnerClass_ReturnsQualifiedName() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(OuterClass.InnerClass.class, converter);
        assertEquals("com.cedarsoftware.util.convert.ClassConversionsTest$OuterClass$InnerClass", result);
    }

    /** 5. Anonymous class – should return a name containing "$". */
    @Test
    public void testToString_WithAnonymousClass_ReturnsNameContainingDollar() {
        Converter converter = createConverter();
        Object anon = new Object() {
            // anonymous subclass
        };
        String result = ClassConversions.toString(anon.getClass(), converter);
        // The exact name includes a numeric identifier, but it always contains a "$".
        assertTrue("Anonymous class name should contain '$'", result.contains("$"));
    }

    /** 6. Null {@code from} argument – expect NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void testToString_WithNullFrom_ThrowsNullPointerException() {
        Converter converter = createConverter();
        // The cast succeeds (null can be cast), but the subsequent call to getName() throws NPE.
        ClassConversions.toString(null, converter);
    }

    /** 7. Incorrect type for {@code from} – expect ClassCastException. */
    @Test(expected = ClassCastException.class)
    public void testToString_WithNonClassFrom_ThrowsClassCastException() {
        Converter converter = createConverter();
        // Passing a String (which is not a Class instance) triggers a ClassCastException on the cast.
        ClassConversions.toString("not a Class", converter);
    }

    /** 8. Null {@code converter} argument – method should still succeed because the argument is unused. */
    @Test
    public void testToString_WithNullConverter_ReturnsClassName() {
        // The method does not dereference the converter; passing null must not cause NPE.
        String result = ClassConversions.toString(Double.class, null);
        assertEquals("java.lang.Double", result);
    }

    /** -------------------------------------------------------------------------
     *  Supporting types used only for the inner‑class test.
     * -------------------------------------------------------------------------
     */
    static class OuterClass {
        static class InnerClass {
            // empty – used solely for name verification
        }
    }
}
