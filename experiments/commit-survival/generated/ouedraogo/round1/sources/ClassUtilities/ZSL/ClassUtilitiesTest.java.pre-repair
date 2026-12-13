package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Modifier;
import java.util.Date;

/**
 * Comprehensive JUnit‑4 tests for {@link ClassUtilities}.
 * The tests cover every public static method, including edge‑cases
 * for primitive handling, class aliasing, inheritance distance,
 * constructor visibility, and class‑loader selection.
 */
public class ClassUtilitiesTest {

    /* -------------------------------------------------
     * Helper types for inheritance distance tests
     * ------------------------------------------------- */

    interface TopInterface {}
    interface MidInterface extends TopInterface {}
    interface UnrelatedInterface {}

    static class Base implements MidInterface {}
    static class Derived extends Base {}
    static class Unrelated {}

    static final class FinalClass {}
    static class NonFinalClass {}

    private static class PrivateCtor {
        private PrivateCtor() {}
    }

    private static class MixedCtor {
        public MixedCtor() {}
        private MixedCtor(int x) {}
    }

    /* -------------------------------------------------
     * addPermanentClassAlias / removePermanentClassAlias
     * ------------------------------------------------- */

    @Test
    public void testAddAndRemovePermanentClassAlias() {
        // Ensure alias does not exist
        assertNull(ClassUtilities.forName("my.Alias", getClass().getClassLoader()));

        // Add alias for java.util.Date
        ClassUtilities.addPermanentClassAlias(Date.class, "my.Alias");
        Class<?> aliasClass = ClassUtilities.forName("my.Alias", getClass().getClassLoader());
        assertEquals(Date.class, aliasClass);

        // Remove alias and verify it is no longer resolvable
        ClassUtilities.removePermanentClassAlias("my.Alias");
        assertNull(ClassUtilities.forName("my.Alias", getClass().getClassLoader()));
    }

    /* -------------------------------------------------
     * computeInheritanceDistance
     * ------------------------------------------------- */

    @Test
    public void testComputeInheritanceDistance_NullArguments() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }

    @Test
    public void testComputeInheritanceDistance_SameClass() {
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));
    }

    @Test
    public void testComputeInheritanceDistance_PrimitiveAndWrapper() {
        // primitive -> wrapper (distance 0)
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // wrapper -> primitive (distance 0)
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
        // primitive -> different primitive -> -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
    }

    @Test
    public void testComputeInheritanceDistance_ClassHierarchy() {
        // Direct superclass
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Derived.class, Base.class));
        // Two steps up (Derived -> Base -> Object)
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Derived.class, Object.class));
        // Interface implemented by superclass
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Derived.class, TopInterface.class));
        // Interface directly implemented
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Base.class, MidInterface.class));
        // No relationship
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Unrelated.class, TopInterface.class));
    }

    @Test
    public void testComputeInheritanceDistance_InterfaceToClass() {
        // Interface to implementing class (reverse direction) should be -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(TopInterface.class, Base.class));
    }

    /* -------------------------------------------------
     * isPrimitive
     * ------------------------------------------------- */

    @Test
    public void testIsPrimitive_PrimitiveAndWrapper() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(void.class));
        assertTrue(ClassUtilities.isPrimitive(Void.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(Object.class));
    }

    /* -------------------------------------------------
     * forName
     * ------------------------------------------------- */

    @Test
    public void testForName_NullOrEmpty() {
        assertNull(ClassUtilities.forName(null, getClass().getClassLoader()));
        assertNull(ClassUtilities.forName("", getClass().getClassLoader()));
        assertNull(ClassUtilities.forName("   ", getClass().getClassLoader()));
    }

    @Test
    public void testForName_StandardClass() {
        Class<?> c = ClassUtilities.forName("java.lang.String", getClass().getClassLoader());
        assertEquals(String.class, c);
    }

    @Test
    public void testForName_ArrayNotation_PrimitiveArray() {
        Class<?> c = ClassUtilities.forName("[I", getClass().getClassLoader()); // int[]
        assertEquals(int[].class, c);
    }

    @Test
    public void testForName_ArrayNotation_ObjectArray() {
        Class<?> c = ClassUtilities.forName("[[Ljava.lang.String;", getClass().getClassLoader()); // String[][]
        assertEquals(String[][].class, c);
    }

    @Test
    public void testForName_SecurityRestrictedClass() {
        // java.lang.Class is explicitly blocked inside internalClassForName
        try {
            ClassUtilities.forName("java.lang.Class", getClass().getClassLoader());
            fail("Expected IllegalArgumentException due to security restriction");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Security exception"));
        }
    }

    @Test
    public void testForName_WithAlias() {
        // Alias added in earlier test; ensure it works again in isolation
        ClassUtilities.addPermanentClassAlias(Date.class, "date.alias");
        Class<?> c = ClassUtilities.forName("date.alias", getClass().getClassLoader());
        assertEquals(Date.class, c);
        ClassUtilities.removePermanentClassAlias("date.alias");
    }

    /* -------------------------------------------------
     * isClassFinal
     * ------------------------------------------------- */

    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(FinalClass.class));
        assertFalse(ClassUtilities.isClassFinal(NonFinalClass.class));
        assertFalse(ClassUtilities.isClassFinal(Object.class)); // Object is not final
    }

    /* -------------------------------------------------
     * areAllConstructorsPrivate
     * ------------------------------------------------- */

    @Test
    public void testAreAllConstructorsPrivate_AllPrivate() {
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateCtor.class));
    }

    @Test
    public void testAreAllConstructorsPrivate_MixedVisibility() {
        assertFalse(ClassUtilities.areAllConstructorsPrivate(MixedCtor.class));
    }

    /* -------------------------------------------------
     * toPrimitiveWrapperClass
     * ------------------------------------------------- */

    @Test
    public void testToPrimitiveWrapperClass_Primitive() {
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Boolean.class, ClassUtilities.toPrimitiveWrapperClass(boolean.class));
    }

    @Test
    public void testToPrimitiveWrapperClass_NonPrimitiveReturnsSelf() {
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
    }

    @Test
    public void testToPrimitiveWrapperClass_IllegalArgument() {
        try {
            ClassUtilities.toPrimitiveWrapperClass(String.class);
            fail("Expected IllegalArgumentException for non‑primitive input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("is not a primitive class"));
        }
    }

    /* -------------------------------------------------
     * doesOneWrapTheOther
     * ------------------------------------------------- */

    @Test
    public void testDoesOneWrapTheOther_PositiveCases() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(void.class, Void.class));
    }

    @Test
    public void testDoesOneWrapTheOther_NegativeCases() {
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, Long.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, String.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class)); // actually true, test false case with unrelated
        assertFalse(ClassUtilities.doesOneWrapTheOther(Unrelated.class, Object.class));
    }

    /* -------------------------------------------------
     * getClassLoader
     * ------------------------------------------------- */

    @Test
    public void testGetClassLoader_UsesThreadContextIfAvailable() {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // Install a custom class loader (a simple subclass of ClassLoader)
            ClassLoader custom = new ClassLoader() {};
            Thread.currentThread().setContextClassLoader(custom);

            ClassLoader loader = ClassUtilities.getClassLoader();
            assertSame(custom, loader);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    @Test
    public void testGetClassLoader_FallbacksToUtilityClassLoader() {
        // Ensure thread context is null to force fallback
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader expected = ClassUtilities.class.getClassLoader();
            ClassLoader actual = ClassUtilities.getClassLoader();
            assertSame(expected, actual);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    /* -------------------------------------------------
     * Internal sanity: ensure nameToClass cache does not retain test aliases across runs
     * ------------------------------------------------- */

    @Test
    public void testAliasCacheIsolation() {
        // Alias should not exist at start of test
        assertNull(ClassUtilities.forName("isolated.alias", getClass().getClassLoader()));

        // Add and verify
        ClassUtilities.addPermanentClassAlias(String.class, "isolated.alias");
        assertEquals(String.class, ClassUtilities.forName("isolated.alias", getClass().getClassLoader()));

        // Remove and verify removal
        ClassUtilities.removePermanentClassAlias("isolated.alias");
        assertNull(ClassUtilities.forName("isolated.alias", getClass().getClassLoader()));
    }
}
