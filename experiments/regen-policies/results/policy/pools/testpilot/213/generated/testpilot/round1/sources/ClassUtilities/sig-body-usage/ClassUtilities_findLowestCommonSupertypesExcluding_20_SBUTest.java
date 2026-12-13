package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypesExcluding_20_SBUTest {

    // Simple class hierarchy for testing
    static class Animal {}
    static class Mammal extends Animal {}
    static class Reptile extends Animal {}
    static class Dog extends Mammal {}
    static class Snake extends Reptile {}

    // Interfaces for additional scenarios
    interface Pet {}
    interface Wild {}
    static class DogPet extends Dog implements Pet {}
    static class SnakeWild extends Snake implements Wild {}
    static class CatPetWild extends Mammal implements Pet, Wild {}

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // 1. Both arguments null → empty set
        assertTrue(ClassUtilities.findLowestCommonSupertypesExcluding(null, null, Collections.emptySet()).isEmpty());

        // 2. One argument null → empty set
        assertTrue(ClassUtilities.findLowestCommonSupertypesExcluding(Dog.class, null, Collections.emptySet()).isEmpty());
        assertTrue(ClassUtilities.findLowestCommonSupertypesExcluding(null, Snake.class, Collections.emptySet()).isEmpty());

        // 3. Same class, not excluded → singleton set containing that class
        Set<Class<?>> resultSame = ClassUtilities.findLowestCommonSupertypesExcluding(Dog.class, Dog.class, Collections.emptySet());
        assertEquals(Collections.singleton(Dog.class), resultSame);

        // 4. Same class, excluded → empty set
        Set<Class<?>> excludedDog = Collections.singleton(Dog.class);
        assertTrue(ClassUtilities.findLowestCommonSupertypesExcluding(Dog.class, Dog.class, excludedDog).isEmpty());

        // 5. Different classes with a common superclass (Animal) → lowest common is Animal
        Set<Class<?>> expectedAnimal = Collections.singleton(Animal.class);
        Set<Class<?>> actualAnimal = ClassUtilities.findLowestCommonSupertypesExcluding(Dog.class, Snake.class, Collections.emptySet());
        assertEquals(expectedAnimal, actualAnimal);

        // 6. Excluding the lowest common superclass (Animal) → next lowest is Object
        Set<Class<?>> excludedAnimal = Collections.singleton(Animal.class);
        Set<Class<?>> actualObject = ClassUtilities.findLowestCommonSupertypesExcluding(Dog.class, Snake.class, excludedAnimal);
        assertEquals(Collections.singleton(Object.class), actualObject);

        // 7. Classes that share only Object (no other common supertype) → result is Object
        Set<Class<?>> resultOnlyObject = ClassUtilities.findLowestCommonSupertypesExcluding(DogPet.class, SnakeWild.class, Collections.emptySet());
        assertEquals(Collections.singleton(Object.class), resultOnlyObject);

        // 8. Classes that share an interface (Pet) in addition to Object → lowest common is Pet
        Set<Class<?>> expectedPet = Collections.singleton(Pet.class);
        Set<Class<?>> actualPet = ClassUtilities.findLowestCommonSupertypesExcluding(DogPet.class, CatPetWild.class, Collections.emptySet());
        assertEquals(expectedPet, actualPet);

        // 9. Excluding the shared interface (Pet) → fallback to Object
        Set<Class<?>> excludedPet = Collections.singleton(Pet.class);
        Set<Class<?>> actualObjectAfterExcludingPet = ClassUtilities.findLowestCommonSupertypesExcluding(DogPet.class, CatPetWild.class, excludedPet);
        assertEquals(Collections.singleton(Object.class), actualObjectAfterExcludingPet);

        // 10. Excluding multiple types (Pet and Object) → empty set
        Set<Class<?>> excludedPetAndObject = new HashSet<>();
        excludedPetAndObject.add(Pet.class);
        excludedPetAndObject.add(Object.class);
        assertTrue(ClassUtilities.findLowestCommonSupertypesExcluding(DogPet.class, CatPetWild.class, excludedPetAndObject).isEmpty());
    }
}
