package com.ashu.ashucalculator;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;

public class MainActivity extends AppCompatActivity {

    TextView resultTv, solutionTv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        resultTv = findViewById(R.id.result_tv);
        solutionTv = findViewById(R.id.solution_tv);

        // Numbers
        assign(R.id.button_0, "0");
        assign(R.id.button_1, "1");
        assign(R.id.button_2, "2");
        assign(R.id.button_3, "3");
        assign(R.id.button_4, "4");
        assign(R.id.button_5, "5");
        assign(R.id.button_6, "6");
        assign(R.id.button_7, "7");
        assign(R.id.button_8, "8");
        assign(R.id.button_9, "9");

        // Operators
        assign(R.id.button_plus, "+");
        assign(R.id.button_minus, "-");
        assign(R.id.button_multiply, "*");
        assign(R.id.button_divide, "/");
        assign(R.id.button_dot, ".");
        assign(R.id.button_open_bracket, "(");
        assign(R.id.button_close_bracket, ")");

        // Special buttons
        MaterialButton btnEqual = findViewById(R.id.button_equal);
        MaterialButton btnClear = findViewById(R.id.button_c);
        MaterialButton btnAC = findViewById(R.id.button_ac);

        // Equal (=)
        btnEqual.setOnClickListener(v -> {
            String expression = solutionTv.getText().toString();

            if (!isValidExpression(expression)) {
                resultTv.setText("Invalid");
                return;
            }

            String result = calculate(expression);
            resultTv.setText(result);
        });

        // Backspace (C)
        btnClear.setOnClickListener(v -> {
            String data = solutionTv.getText().toString();
            if (!data.isEmpty()) {
                solutionTv.setText(data.substring(0, data.length() - 1));
            }
        });

        // All Clear (AC)
        btnAC.setOnClickListener(v -> {
            solutionTv.setText("");
            resultTv.setText("0");
        });
    }

    // Assign button click
    void assign(int id, String value) {
        MaterialButton button = findViewById(id);
        button.setOnClickListener(v -> {
            solutionTv.append(value);
        });
    }

    // =========================
    // 🔒 SAFE CALCULATION
    // =========================
    String calculate(String expression) {

        if (expression == null || expression.trim().isEmpty()) {
            return "0";
        }

        Context rhino = Context.enter();
        rhino.setOptimizationLevel(-1);

        try {
            Scriptable scope = rhino.initStandardObjects();
            Object result = rhino.evaluateString(scope, expression, "JavaScript", 1, null);

            String res = result.toString();

            // Handle special math results
            if (res.equals("Infinity") || res.equals("-Infinity")) {
                return "Divide by 0";
            }

            if (res.equals("NaN")) {
                return "Error";
            }

            return res;

        } catch (ArithmeticException e) {
            return "Math Error";

        } catch (Exception e) {
            return "Error";

        } finally {
            Context.exit(); // prevent memory leak
        }
    }

    // =========================
    // 🧠 VALIDATION FUNCTION
    // =========================
    boolean isValidExpression(String exp) {

        if (exp == null || exp.isEmpty()) return false;

        // Invalid patterns
        if (exp.contains("++") || exp.contains("--") ||
                exp.contains("**") || exp.contains("//") ||
                exp.contains("..")) {
            return false;
        }

        // Cannot start with operator (except minus)
        if (exp.startsWith("+") || exp.startsWith("*") || exp.startsWith("/")) {
            return false;
        }

        // Balanced brackets check
        int count = 0;
        for (char c : exp.toCharArray()) {
            if (c == '(') count++;
            if (c == ')') count--;
            if (count < 0) return false;
        }

        return count == 0;
    }
}