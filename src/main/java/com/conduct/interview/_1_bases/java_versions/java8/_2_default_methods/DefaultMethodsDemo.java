package com.conduct.interview._1_bases.java_versions.java8._2_default_methods;

public class DefaultMethodsDemo {

    interface Animal {
        String name();

        default String describe() {              // default: inherited, may be overridden
            return name() + " is an animal";
        }

        static Animal of(String name) {          // static: Animal.of(...), not inherited
            return () -> name;                   // Animal has one abstract method, so a lambda works
        }
    }

    interface Swimmer {
        default String move() { return "swims"; }
    }

    interface Walker {
        default String move() { return "walks"; }
    }

    // both interfaces have move(): we MUST override it, or this doesn't compile
    static class Duck implements Animal, Swimmer, Walker {
        public String name() { return "Duck"; }

        @Override
        public String move() {
            return Walker.super.move() + " and " + Swimmer.super.move(); // pick explicitly
        }
    }

    static class Fish implements Animal, Swimmer {
        public String name() { return "Fish"; }

        @Override
        public String describe() { return "Fish overrides describe()"; } // class wins
    }

    public static void main(String[] args) {
        System.out.println(Animal.of("Cat").describe()); // Cat is an animal
        Duck duck = new Duck();
        System.out.println(duck.describe());             // Duck is an animal (default)
        System.out.println(duck.move());                 // walks and swims
        System.out.println(new Fish().describe());       // Fish overrides describe()
        System.out.println(new Fish().move());           // swims
    }
}
