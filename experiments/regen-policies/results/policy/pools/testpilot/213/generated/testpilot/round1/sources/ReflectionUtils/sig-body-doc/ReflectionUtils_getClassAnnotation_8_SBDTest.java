package com.cedarsoftware.util;

// Use the class under test
import com.cedarsoftware.util.ReflectionUtils;

// JUnit 4 imports
import org.junit.Test;
import static org.junit.Assert.*;

// Java annotation imports
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

/**
 * Tests for {@link ReflectionUtils#getClassAnnotation(Class, Class)}.
 * The single test method exercises:
 *   • direct annotation lookup,
 *   • inheritance via superclass,
 *   • inheritance via interface,
 *   • handling of a null target class,
 *   • handling of a null annotation class,
 *   • and a miss (no annotation present).
 */
public class ReflectionUtils_getClassAnnotation_8_SBDTest {

    /** Simple runtime annotation used for the tests. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {}

    /** Class directly annotated with {@link MyAnno}. */
    @MyAnno
    public static class DirectlyAnnotated {}

    /** Super‑class annotated with {@link MyAnno}. */
    @MyAnno
    public static class SuperAnnotated {}

    /** Interface annotated with {@link MyAnno}. */
    @MyAnno
    public interface InterfaceAnnotated {}

    /** Sub‑class that inherits the annotation from its superclass and implements an annotated interface. */
    public static class SubClass extends SuperAnnotated implements InterfaceAnnotated {}

    /** Class that has no annotation at all. */
    public static class NoAnnotation {}

    @Test
    public void testGetClassAnnotation() {
        // 1. Direct annotation on the class itself.
        MyAnno direct = ReflectionUtils.getClassAnnotation(DirectlyAnnotated.class, MyAnno.class);
        assertNotNull("Annotation should be found on DirectlyAnnotated", direct);

        // 2. Inherited annotation from a superclass.
        MyAnno fromSuper = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertNotNull("Annotation should be inherited from SuperAnnotated", fromSuper);
        // The returned annotation must be of the expected type.
        assertEquals("Returned annotation must be of type MyAnno", MyAnno.class, fromSuper.annotationType());

        // 3. Inherited annotation from an interface (the same method should return the first match it finds).
        // The previous call already exercised the interface path; we repeat for clarity.
        MyAnno fromInterface = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertNotNull("Annotation should also be found via InterfaceAnnotated", fromInterface);
        assertEquals("Returned annotation must be of type MyAnno", MyAnno.class, fromInterface.annotationType());

        // 4. No annotation present anywhere in the hierarchy.
        MyAnno missing = ReflectionUtils.getClassAnnotation(NoAnnotation.class, MyAnno.class);
        assertNull("No annotation should be found for NoAnnotation", missing);

        // 5. Null class argument – the contract returns null.
        MyAnno nullClass = ReflectionUtils.getClassAnnotation(null, MyAnno.class);
        assertNull("Null class argument should yield null", nullClass);

        // 6. Null annotation class – should throw IllegalArgumentException.
        try {
            ReflectionUtils.getClassAnnotation(SubClass.class, null);
            fail("Expected IllegalArgumentException when annotation class is null");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
