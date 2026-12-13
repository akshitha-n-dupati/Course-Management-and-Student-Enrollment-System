package phase1_linear;

/**
 * PHASE 1 - Applying stack for simple expression handling (basic level)
 *   1. isBalanced("((3+4)")  -> checks brackets using a stack
 *   2. evaluate("(3+4)*2")   -> 14.0, using two stacks (values and operators)
 * Both use our own CourseStack, not java.util.Stack.
 */
public class ExpressionEvaluator {

    /** Returns true if every ( [ { has a matching closer in the right order. */
    public static boolean isBalanced(String expr) {
        CourseStack stack = new CourseStack();
        for (char c : expr.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') {
                stack.push(c);
            } else if (c == ')' || c == ']' || c == '}') {
                if (stack.isEmpty()) return false;
                char open = (Character) stack.pop();
                if ((c == ')' && open != '(') || (c == ']' && open != '[')
                        || (c == '}' && open != '{')) return false;
            }
        }
        return stack.isEmpty();
    }

    /** Evaluates + - * / and ( ) on numbers. Throws IllegalArgumentException if invalid. */
    public static double evaluate(String expr) {
        if (expr == null || expr.trim().isEmpty())
            throw new IllegalArgumentException("Expression is empty");
        if (!isBalanced(expr))
            throw new IllegalArgumentException("Brackets are not balanced");

        CourseStack values = new CourseStack();
        CourseStack ops = new CourseStack();
        String s = expr.replaceAll("\\s+", "");
        boolean expectNumber = true;   // true at start, after '(' and after an operator

        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                int start = i;
                while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) i++;
                try {
                    values.push(Double.parseDouble(s.substring(start, i)));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Bad number: " + s.substring(start, i));
                }
                expectNumber = false;
                continue;
            }

            if (c == '(') {
                ops.push(c);
                expectNumber = true;
            } else if (c == ')') {
                while (!ops.isEmpty() && (Character) ops.peek() != '(') applyTop(values, ops);
                ops.pop();   // discard '('
                expectNumber = false;
            } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                if (expectNumber) {
                    if (c == '-') values.push(0.0);          // unary minus: -5 becomes 0-5
                    else throw new IllegalArgumentException("Unexpected operator '" + c + "'");
                }
                while (!ops.isEmpty() && (Character) ops.peek() != '('
                        && precedence((Character) ops.peek()) >= precedence(c)) {
                    applyTop(values, ops);
                }
                ops.push(c);
                expectNumber = true;
            } else {
                throw new IllegalArgumentException("Invalid character '" + c + "'");
            }
            i++;
        }

        while (!ops.isEmpty()) applyTop(values, ops);
        if (values.size() != 1) throw new IllegalArgumentException("Invalid expression");
        return (Double) values.pop();
    }

    private static int precedence(char op) {
        return (op == '*' || op == '/') ? 2 : 1;
    }

    /** Pops one operator and two values, computes, pushes the result back. */
    private static void applyTop(CourseStack values, CourseStack ops) {
        char op = (Character) ops.pop();
        if (values.size() < 2) throw new IllegalArgumentException("Invalid expression");
        double b = (Double) values.pop();
        double a = (Double) values.pop();
        switch (op) {
            case '+': values.push(a + b); break;
            case '-': values.push(a - b); break;
            case '*': values.push(a * b); break;
            case '/':
                if (b == 0) throw new IllegalArgumentException("Division by zero");
                values.push(a / b);
                break;
            default: throw new IllegalArgumentException("Invalid expression");
        }
    }
}
