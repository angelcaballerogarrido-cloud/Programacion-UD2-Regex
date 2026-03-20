public class Ejercicio4 {

    public static void main(String[] args) {
        System.out.println("División (24 / 4) iterativa: " + divide(24, 4));
        System.out.println("División (100 / 5 / 2) iterativa: " + divide(100, 5, 2));
        System.out.println("División (24 / 4) recursiva: " + divideRecursivo(24, 4));
        System.out.println("División (100 / 5 / 2) recursiva: " + divideRecursivo(100, 5, 2));
    }

    public static int divide(int a, int b) {
        if (b == 0) {
            System.out.println("Error: No se puede dividir por cero");
            return 0;
        }

        int cociente = 0;
        int absA = Math.abs(a);
        int absB = Math.abs(b);
        
        while (absA >= absB) {
            absA -= absB;
            cociente++;
        }
        
        if (a > 0 && b > 0) return cociente;
        if (a < 0 && b < 0) return cociente;
        if (a == 0) return 0;
        
        return -cociente;
    }

    public static int divide(int a, int b, int c) {
        return divide(divide(a, b), c);
    }

    public static int divideRecursivo(int a, int b) {
        if (b == 0) {
            System.out.println("Error: No se puede dividir por cero");
            return 0;
        }

        int signo;
        if ((a > 0 && b > 0) || (a < 0 && b < 0)) {
            signo = 1;
        } else {
            signo = -1;
        }

        int resultadoAbsoluto = divideRecursivoHelper(Math.abs(a), Math.abs(b));
        
        if (signo == 1) {
            return resultadoAbsoluto;
        } else {
            return -resultadoAbsoluto;
        }
    }

    private static int divideRecursivoHelper(int a, int b) {
        if (a < b) return 0;
        return 1 + divideRecursivoHelper(a - b, b);
    }

    public static int divideRecursivo(int a, int b, int c) {
        int primerResultado = divideRecursivo(a, b);
        return divideRecursivo(primerResultado, c);
    }
}
