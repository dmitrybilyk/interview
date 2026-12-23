package com.conduct.interview._1_bases.java_versions.java8._2_default_methods;

public class DefaultMethodsCheck {
    public static void main(String[] args) {

    }
}

class MyImplementor1 implements MyInterface {
    String m;
    @Override
    public void print() {
//        s = "ddd";
        print2(s);
        MyInterface.staticMethod();
    }

    static void callre() {
    }

//    @Override
//    public void print2() {
//        MyInterface.super.print2();
//        System.out.println(m);
//    }
}

interface MyInterface {
    String s = "ddd";

    void print();

    default void print2(String s) {
        System.out.println(s);
    }

    static void staticMethod() {

    }
}
