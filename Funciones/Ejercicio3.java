public class Ejercicio3 {

    public static void main(String[] args) {
        int n = 50;
        System.out.println("Fibonacci menores que " + n + " (recursivo):");
        imprimirFibonacciRecursivo(0, 1, n);
        System.out.println("\nFibonacci menores que " + n + " (iterativo):");
        imprimirFibonacciIterativo(n);
        System.out.println();
    }

    public static void imprimirFibonacciRecursivo(int a, int b, int n) {
        if (a < n) {
            System.out.print(a + " ");
            imprimirFibonacciRecursivo(b, a + b, n);
        }
    }

    public static void imprimirFibonacciIterativo(int n) {
        int a = 0;
        int b = 1;
        
        while (a < n) {
            System.out.print(a + " ");
            int siguiente = a + b;
            a = b;
            b = siguiente;
        }
    }
}
