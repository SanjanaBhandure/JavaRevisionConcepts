package org.company.java8;

public class AnonymousAndLambda {
    public static void main(String[] args) {
        //streams

        //Java 8 ---> minimal code, functional Programming
        //Java 8 ----> Lambda expressions, stream, Date and Time API

        //TODO Anonymous class
        /* An anonymous class is basically a class that doesn’t have a name and is defined at the point of use, often used to override methods of a class or an interface on the fly
         * Basically any interface that can be written as anonymous class*/
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                System.out.println("Running in an anonymous class!");
            }
        };
        runnable.run();

        //TODO Lambda Expression
        /* It is an anonymous function that has (no return type, no access modifier, no name)
        *  It is specifically designed for functional interface that has only one abstract method*/
        Thread t1 = new Thread(() -> {
            System.out.println("My Thread");
        });

        Runnable r = () -> System.out.println("Running in a lambda!");
        r.run();
        MathOperation addition = (a, b) ->  a + b;
        MathOperation substraction = (a, b) -> a - b;
        System.out.println(addition.operate(2, 5));
    }

}
interface MathOperation{
    int operate(int a, int b);
}

