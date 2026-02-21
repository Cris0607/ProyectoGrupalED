import java.util.Stack;

public class CalculoAgregado {
    private String id;
    private String nombre;
    private String expresionInfija; //tokens separados por espacios

    public CalculoAgregado(String id, String nombre, String expresionInfija) {
        this.id = id;
        this.nombre = nombre;
        this.expresionInfija = expresionInfija;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getExpresionInfija() { return expresionInfija; }

    public boolean involucraActividad(String actividadId) {
        String[] t = expresionInfija.trim().split("\\s+");
        for (String s : t) if (s.equals(actividadId)) return true;
        return false;
    }

    public String toPostfix() {
        //Shunting-yard (soporta + - * / y paréntesis)
        String[] tokens = expresionInfija.trim().split("\\s+");
        Stack<String> op = new Stack<>();
        StringBuilder out = new StringBuilder();

        for (String tok : tokens) {
            if (tok.isEmpty()) continue;

            if (esNumero(tok) || esIdent(tok)) {
                out.append(tok).append(" ");
            } else if (tok.equals("(")) {
                op.push(tok);
            } else if (tok.equals(")")) {
                while (!op.isEmpty() && !op.peek().equals("(")) {
                    out.append(op.pop()).append(" ");
                }
                if (!op.isEmpty() && op.peek().equals("(")) op.pop();
            } else if (esOperador(tok)) {
                while (!op.isEmpty() && esOperador(op.peek()) && prioridad(op.peek()) >= prioridad(tok)) {
                    out.append(op.pop()).append(" ");
                }
                op.push(tok);
            }
        }

        while (!op.isEmpty()) out.append(op.pop()).append(" ");
        return out.toString().trim();
    }

    public Double evaluarParaEstudiante(String postfix, Curso curso, String estudianteId) {
        String[] tokens = postfix.trim().split("\\s+");
        Stack<Double> st = new Stack<>();

        for (String tok : tokens) {
            if (tok.isEmpty()) continue;

            if (esNumero(tok)) {
                st.push(Double.parseDouble(tok));
            } else if (esIdent(tok)) {
                Double n = curso.obtenerNotaActividad(estudianteId, tok);
                if (n == null) return null; // faltan calificaciones
                st.push(n);
            } else if (esOperador(tok)) {
                if (st.size() < 2) return null;
                double b = st.pop();
                double a = st.pop();
                double r;
                switch (tok) {
                    case "+": r = a + b; break;
                    case "-": r = a - b; break;
                    case "*": r = a * b; break;
                    case "/": r = b == 0 ? 0 : a / b; break;
                    default: return null;
                }
                st.push(r);
            }
        }

        if (st.size() != 1) return null;
        return st.pop();
    }

    private boolean esOperador(String s) {
        return s.equals("+") || s.equals("-") || s.equals("*") || s.equals("/");
    }

    private int prioridad(String op) {
        if (op.equals("*") || op.equals("/")) return 2;
        if (op.equals("+") || op.equals("-")) return 1;
        return 0;
    }

    private boolean esNumero(String s) {
        try { Double.parseDouble(s); return true; }
        catch(Exception e) { return false; }
    }

    private boolean esIdent(String s) {
        //Identificador de actividad: letras/números/guion bajo
        return s.matches("[A-Za-z0-9_]+") && !esOperador(s) && !s.equals("(") && !s.equals(")");
    }

    @Override
    public String toString() {
        return id + " - " + nombre + " :: " + expresionInfija;
    }
}