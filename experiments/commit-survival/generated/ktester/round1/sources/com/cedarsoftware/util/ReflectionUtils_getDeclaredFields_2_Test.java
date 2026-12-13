import java.lang.reflect.Field;
import java.security.Permission;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReflectionUtils_getDeclaredFields_2_Test {

    class EmptyClass {
    }

//     class EmptyClass {
    }

    /**
     * Simple class with a mix of fields.
     */
    static class MixedFields {

        public int publicField;

        private String privateField;

        protected long protectedField;

        static int staticField;

        transient double transientField;
    }

    /**
     * Class that contains a Groovy‑style metaClass field.
     */
    static class GroovyMeta {

        // should be ignored
        public MetaClass metaClass;

        // should be kept
        public int normalField;
    }

    /**
     * Outer class for inner‑class synthetic field test.
     */
    static class Outer {

        int outerField;

        /**
         * Inner class – compiler generates a synthetic field “this$0”.
         */
        class Inner {

            int innerField;
        }
    }

    /**
     * Inner class – compiler generates a synthetic field “this$0”.
     */
    class Inner {

        int innerField;
    }

    /**
     * Inner class – compiler generates a synthetic field “this$0”.
     */
//     class Inner {

        int innerField;
    }

    /**
     * Class with a single public field.
     */
    static class PublicFieldClass {

        public int publicField;
    }

    /**
     * Class with a single private field.
     */
    static class PrivateFieldClass {

        private int privateField;
    }

    /**
     * Class with a static field only.
     */
    static class StaticFieldClass {

        static int staticField;
    }

    /**
     * Class with a transient field only.
     */
    static class TransientFieldClass {

        transient int transientField;
    }

    /**
     * Class with a Groovy‑style metaClass field (type matches).
     */
    static class GroovyMetaClassFieldClass {

        public MetaClass metaClass;
    }

    /**
     * Class with a synthetic this$ field (any type).
     */
    static class ThisDollarFieldClass {

        public int this$synthetic;
    }

    /**
     * Class with a field named “this$” but of a different type.
     */
    static class ThisDollarDifferentTypeClass {

        public String this$foo;
    }

    /**
     * Class where the field name is “metaClass” but type is not groovy.lang.MetaClass.
     */
    static class MetaClassWrongTypeClass {

        public String metaClass;
    }

    /**
     * Superclass with a public field – used to test inheritance handling.
     */
    static class SuperClass {

        public int inheritedField;
    }

    // no declared fields
    static class SubclassWithInheritedField extends SuperClass {
    }

    /**
     * Class declaring three private, non‑static fields.
     */
    static class MultiplePrivateFieldsClass {

        private int first;

        private int second;

        private int third;
    }

    /**
     * Class with protected and package‑private fields.
     */
    static class ProtectedAndPackageFieldsClass {

        protected int protectedField;

        // default (package‑private) access
        int packageField;
    }

    /**
     * A {@link Collection} implementation that throws a {@link RuntimeException}
     * on the second call to {@link #add(Object)}. Used to verify that
     * {@code ReflectionUtils.getDeclaredFields} aborts processing when an
     * unexpected exception occurs while adding to the supplied collection.
     */
    static class ExceptionThrowingCollection<E> implements Collection<E> {

        private final Collection<E> delegate;

        private final AtomicInteger addCount = new AtomicInteger(0);

        ExceptionThrowingCollection(Collection<E> delegate) {
            this.delegate = delegate;
        }

        @Override
        public boolean add(E e) {
            if (addCount.incrementAndGet() > 1) {
                throw new IllegalStateException("Second add operation forced to fail");
            }
            return delegate.add(e);
        }

        // -----------------------------------------------------------------
        // Boilerplate delegation for the remaining Collection methods.
        // -----------------------------------------------------------------
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }

    /**
     * Minimal placeholder for Groovy's {@code groovy.lang.MetaClass} so that the test
     * code can compile without requiring the Groovy library on the classpath.
     */
    static class MetaClass {
    }

//     class EmptyClass {
    }

    /* no fields */
    private static boolean containsFieldNamed(Collection<Field> fields, String name) {
        return fields.stream().anyMatch(f -> f.getName().equals(name));
    }

//     @Test
//     void shouldCollectPublicAndNonPublicInstanceFields() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(MixedFields.class, fields);
//         // Expected fields: public, private, protected (static & transient are ignored)
//         assertEquals(3, fields.size(), "Should collect exactly three instance fields");
//         assertTrue(containsFieldNamed(fields, "publicField"));
//         assertTrue(containsFieldNamed(fields, "privateField"));
//         assertTrue(containsFieldNamed(fields, "protectedField"));
//     }

//     @Test
//     void shouldMakeNonPublicFieldsAccessible() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(MixedFields.class, fields);
//         // Find the private field and verify it is accessible
//         Field privateField = fields.stream().filter(f -> f.getName().equals("privateField")).findFirst().orElseThrow(() -> new AssertionError("privateField not found"));
//         // Since JDK 9 the preferred check is canAccess(null)
//         assertTrue(privateField.canAccess(null), "privateField should be made accessible by getDeclaredFields");
//     }

//     @Test
//     void shouldSkipStaticAndTransientFields() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(MixedFields.class, fields);
//         assertFalse(containsFieldNamed(fields, "staticField"), "Static fields must be ignored");
//         assertFalse(containsFieldNamed(fields, "transientField"), "Transient fields must be ignored");
//     }

//     @Test
//     void shouldSkipGroovyMetaClassField() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(GroovyMeta.class, fields);
//         assertFalse(containsFieldNamed(fields, "metaClass"), "Groovy metaClass field must be ignored");
//         assertTrue(containsFieldNamed(fields, "normalField"), "Other fields must be collected");
//     }

//     @Test
//     void shouldSkipSyntheticThisDollarFieldInInnerClass() {
//         // Obtain the inner class type
//         Class<?> innerClass = Outer.Inner.class;
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(innerClass, fields);
//         // The synthetic field is named something like "this$0"
//         boolean hasSynthetic = fields.stream().anyMatch(f -> f.getName().startsWith("this$"));
//         assertFalse(hasSynthetic, "Synthetic this$ fields must be ignored");
//         // The legitimate inner field should be present
//         assertTrue(containsFieldNamed(fields, "innerField"), "Inner class's own field must be collected");
//     }

//     @Test
//     void shouldHandleClassWithNoDeclaredFieldsGracefully() {
//         class EmptyClass {
//         }
//         Collection<Field> fields = new ArrayList<>();
//         // Should not throw any exception
//         assertDoesNotThrow(() -> ReflectionUtils.getDeclaredFields(EmptyClass.class, fields));
//         assertTrue(fields.isEmpty(), "Empty class should result in an empty collection");
//     }

//     @Test
//     void shouldCollectSinglePublicField() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(PublicFieldClass.class, fields);
//         assertEquals(1, fields.size());
//         assertTrue(containsFieldNamed(fields, "publicField"));
//     }

//     @Test
//     void shouldCollectSinglePrivateFieldAndMakeItAccessible() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(PrivateFieldClass.class, fields);
//         assertEquals(1, fields.size());
//         Field f = fields.iterator().next();
//         assertEquals("privateField", f.getName());
//         assertTrue(f.canAccess(null), "privateField should be accessible");
//     }

//     @Test
//     void shouldSkipStaticFieldCompletely() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(StaticFieldClass.class, fields);
//         assertTrue(fields.isEmpty(), "Static fields must be ignored");
//     }

//     @Test
//     void shouldSkipTransientFieldCompletely() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(TransientFieldClass.class, fields);
//         assertTrue(fields.isEmpty(), "Transient fields must be ignored");
//     }

//     @Test
//     void shouldSkipGroovyMetaClassFieldWhenTypeMatches() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(GroovyMetaClassFieldClass.class, fields);
//         assertTrue(fields.isEmpty(), "Groovy metaClass field with matching type must be ignored");
//     }

//     @Test
//     void shouldSkipSyntheticThisDollarFieldRegardlessOfType() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(ThisDollarFieldClass.class, fields);
//         assertTrue(fields.isEmpty(), "Fields whose name starts with this$ must be ignored");
//     }

//     @Test
//     void shouldSkipThisDollarFieldEvenWhenTypeIsDifferent() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(ThisDollarDifferentTypeClass.class, fields);
//         assertTrue(fields.isEmpty(), "Fields whose name starts with this$ must be ignored irrespective of type");
//     }

//     @Test
//     void shouldCollectMetaClassFieldWhenTypeIsNotGroovyMetaClass() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(MetaClassWrongTypeClass.class, fields);
//         assertEquals(1, fields.size());
//         assertTrue(containsFieldNamed(fields, "metaClass"));
//     }

//     @Test
//     void shouldIgnoreInheritedFields() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(SubclassWithInheritedField.class, fields);
//         assertTrue(fields.isEmpty(), "Only declared fields are considered; inherited fields must be ignored");
//     }

//     @Test
//     void shouldCollectMultiplePrivateFields() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(MultiplePrivateFieldsClass.class, fields);
//         assertEquals(3, fields.size());
//         assertTrue(containsFieldNamed(fields, "first"));
//         assertTrue(containsFieldNamed(fields, "second"));
//         assertTrue(containsFieldNamed(fields, "third"));
//     }

//     @Test
//     void shouldCollectProtectedAndPackagePrivateFields() {
//         Collection<Field> fields = new ArrayList<>();
//         ReflectionUtils.getDeclaredFields(ProtectedAndPackageFieldsClass.class, fields);
//         assertEquals(2, fields.size());
//         assertTrue(containsFieldNamed(fields, "protectedField"));
//         assertTrue(containsFieldNamed(fields, "packageField"));
//     }

//     @Test
//     void shouldHandleNullCollectionArgumentGracefully() {
//         // The method should swallow the NullPointerException that occurs when trying to add to a null collection.
//         assertDoesNotThrow(() -> ReflectionUtils.getDeclaredFields(PublicFieldClass.class, null), "Method must not propagate NullPointerException when collection is null");
//     }

//     @Test
//     void shouldHandleUnmodifiableCollectionWithoutThrowing() {
//         Collection<Field> unmodifiable = Collections.unmodifiableCollection(new ArrayList<>());
//         // No exception should be propagated; the collection stays empty.
//         assertDoesNotThrow(() -> ReflectionUtils.getDeclaredFields(PublicFieldClass.class, unmodifiable));
//         assertTrue(unmodifiable.isEmpty(), "Unmodifiable collection must remain empty after call");
//     }

//     @Test
//     void shouldHandleNullClassArgumentGracefully() {
//         Collection<Field> fields = new ArrayList<>();
//         // Passing null as the class should be caught inside the method.
//         assertDoesNotThrow(() -> ReflectionUtils.getDeclaredFields(null, fields));
//         assertTrue(fields.isEmpty(), "When class argument is null, result collection must stay empty");
//     }

//     @Test
//     void shouldProceedWhenSetAccessibleThrowsSecurityException() {
//         // Install a SecurityManager that denies suppressAccessChecks permission.
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 if ("suppressAccessChecks".equals(perm.getName())) {
//                     throw new SecurityException("Access denied by test SecurityManager");
//                 }
//             }
//         });
//         try {
//             Collection<Field> fields = new ArrayList<>();
//             // PrivateFieldClass has a private field; setAccessible will throw, but the field must still be added.
//             ReflectionUtils.getDeclaredFields(PrivateFieldClass.class, fields);
//             assertEquals(1, fields.size());
//             assertTrue(containsFieldNamed(fields, "privateField"));
//         } finally {
//             // Restore the original SecurityManager to avoid side‑effects on other tests.
//             System.setSecurityManager(original);
//         }
//     }

//     @Test
//     void shouldAddFirstFieldThenAbortWhenCollectionThrowsOnSecondAdd() {
//         ExceptionThrowingCollection<Field> throwingCollection = new ExceptionThrowingCollection<>(new ArrayList<>());
//         ReflectionUtils.getDeclaredFields(MultiplePrivateFieldsClass.class, throwingCollection);
//         // Only the first field should have been added before the exception was thrown.
//         assertEquals(1, throwingCollection.size(), "Only the first field should be present");
//         // Verify that the field added is indeed one of the expected ones.
//         Field onlyField = throwingCollection.iterator().next();
//         assertTrue(Set.of("first", "second", "third").contains(onlyField.getName()));
//     }
}