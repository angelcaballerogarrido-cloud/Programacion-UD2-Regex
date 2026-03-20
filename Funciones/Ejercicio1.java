public class Ejercicio1 {

    public static void main(String[] args) {
        int a = 5;
        int b = 4;
        System.out.println("Multiplicación iterativa de " + a + " * " + b + ": " + multiplicarIterativo(a, b));
        System.out.println("Multiplicación recursiva de " + a + " * " + b + ": " + multiplicarRecursivo(a, b));
    }

    public static int multiplicarIterativo(int a, int b) {
        int resultado = 0;
        int absB = Math.abs(b);
        for (int i = 0; i < absB; i++) {
            resultado += a;
        }
        return b < 0 ? -resultado : resultado;
    }

    public static int multiplicarRecursivo(int a, int b) {
        if (b == 0) {
            return 0;
        }
        if (b > 0) {
            return a + multiplicarRecursivo(a, b - 1);
        } else {
            return -multiplicarRecursivo(a, -b);
        }
    }
}
