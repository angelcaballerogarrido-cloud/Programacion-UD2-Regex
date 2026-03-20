public class Ejercicio2 {

    public static void main(String[] args) {
        int a = 3;
        int b = 4;
        System.out.println("Multiplicación de factoriales (iterativo) de " + a + "! y " + b + "!: " + multiplicarFactorialesIterativo(a, b));
        System.out.println("Multiplicación de factoriales (recursivo) de " + a + "! y " + b + "!: " + multiplicarFactorialesRecursivo(a, b));
    }

    public static int multiplicar(int a, int b) {
        int resultado = 0;
        for (int i = 0; i < Math.abs(b); i++) {
            resultado += a;
        }
        return b < 0 ? -resultado : resultado;
    }

    public static int factorialIterativo(int n) {
        int res = 1;
        for (int i = 2; i <= n; i++) {
            res = multiplicar(res, i);
        }
        return res;
    }

    public static int factorialRecursivo(int n) {
        if (n <= 1) return 1;
        return multiplicar(n, factorialRecursivo(n - 1));
    }

    public static int multiplicarFactorialesIterativo(int a, int b) {
        return multiplicar(factorialIterativo(a), factorialIterativo(b));
    }

    public static int multiplicarFactorialesRecursivo(int a, int b) {
        return multiplicar(factorialRecursivo(a), factorialRecursivo(b));
    }
}
