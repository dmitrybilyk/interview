package com.conduct.interview._1_bases.java_versions.java8._1_lambdas;

public class LambdaCheck {

    public static void main(String[] args) {
       SomeObject1 someObject1 = new SomeObject1();
       someObject1.caller("some string");
    }
}
class SomeObject1 {
    SomeObject someObject = new SomeObject();
    void caller(String s) {
        MySupplier<String, String> supplier = someObject::toUpperCase3;

        supplier.doSomething("my result");
    }
}

class SomeObject {
    String toUpperCase3(String s) {
        return s + s + s;
    }
}

class LambdaCheck2 {
    static String toUpperCase2(String s) {
        return s + s;
    }
}


interface MySupplier<T, S> {
    abstract S doSomething(T t);
}
