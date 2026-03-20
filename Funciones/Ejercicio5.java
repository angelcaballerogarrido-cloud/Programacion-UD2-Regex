public class Ejercicio5 {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Error: Debes introducir una operación matemática");
            return;
        }

        String expresion = "";
        for (int i = 0; i < args.length; i++) {
            expresion = expresion + args[i];
        }
        expresion = expresion.replace(" ", "");
        
        System.out.println("Expresión: " + expresion);
        double resultado = evaluar(expresion);
        System.out.println("Resultado: " + resultado);
    }

    public static double evaluar(String s) {
        if (s.startsWith("(") && s.endsWith(")")) {
            int balance = 0;
            boolean envolvente = true;
            for (int i = 0; i < s.length() - 1; i++) {
                if (s.charAt(i) == '(') balance++;
                if (s.charAt(i) == ')') balance--;
                if (balance == 0) {
                    envolvente = false;
                    break;
                }
            }
            if (envolvente) return evaluar(s.substring(1, s.length() - 1));
        }

        int splitIdx = buscarOperador(s, '+', '-');
        if (splitIdx != -1) {
            double izq = evaluar(s.substring(0, splitIdx));
            double der = evaluar(s.substring(splitIdx + 1));
            if (s.charAt(splitIdx) == '+') return izq + der;
            return izq - der;
        }

        splitIdx = buscarOperador(s, '*', '/');
        if (splitIdx != -1) {
            double izq = evaluar(s.substring(0, splitIdx));
            double der = evaluar(s.substring(splitIdx + 1));
            if (s.charAt(splitIdx) == '*') return izq * der;
            return izq / der;
        }

        return Double.parseDouble(s);
    }

    private static int buscarOperador(String s, char op1, char op2) {
        int balance = 0;
        for (int i = s.length() - 1; i >= 0; i--) {
            char c = s.charAt(i);
            if (c == ')') balance++;
            else if (c == '(') balance--;
            else if (balance == 0 && (c == op1 || c == op2)) {
                return i;
            }
        }
        return -1;
    }
}
