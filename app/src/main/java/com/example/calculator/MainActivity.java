package com.example.calculator;

import android.annotation.SuppressLint;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText displayInput;
    private TextView textOperation;
    private TextView textStatus;
    private GridLayout gridBasic;
    private GridLayout gridEngineering;

    private String currentInput = "";
    private boolean resetOnNextInput = false;
    private boolean isDegreeMode = true;
    private double memoryValue = 0;
    private static final int MAX_INPUT_LENGTH = 30;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeComponents();
        setupEventListeners();
        updateStatus("SYSTEM_READY");
        updateKeyboardLayout();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updateKeyboardLayout();
    }

    private void initializeComponents() {
        displayInput = findViewById(R.id.display_input);
        textOperation = findViewById(R.id.text_operation);
        textStatus = findViewById(R.id.text_status);
        gridBasic = findViewById(R.id.grid_basic);
        gridEngineering = findViewById(R.id.grid_engineering);

        displayInput.setSingleLine(true);
        displayInput.setHorizontallyScrolling(true);
        displayInput.setText("0");
        textOperation.setText("> _");
    }

    private void updateKeyboardLayout() {
        int orientation = getResources().getConfiguration().orientation;

        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            gridBasic.setVisibility(View.GONE);
            gridEngineering.setVisibility(View.VISIBLE);
            updateStatus("ENGINEERING_MODE");
        } else {
            gridBasic.setVisibility(View.VISIBLE);
            gridEngineering.setVisibility(View.GONE);
            updateStatus("BASIC_MODE");
        }
    }

    private void setupEventListeners() {
        setupBasicButtons();
        setupEngineeringButtons();
    }

    private void setupBasicButtons() {
        // Numbers
        int[] numberIds = {R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9};

        for (int id : numberIds) {
            findViewById(id).setOnClickListener(v -> handleNumberInput(((Button) v).getText().toString()));
        }

        // Basic operations
        findViewById(R.id.btn_add).setOnClickListener(v -> handleOperation("+"));
        findViewById(R.id.btn_subtract).setOnClickListener(v -> handleOperation("-"));
        findViewById(R.id.btn_multiply).setOnClickListener(v -> handleOperation("×"));
        findViewById(R.id.btn_divide).setOnClickListener(v -> handleOperation("/"));
        findViewById(R.id.btn_decimal).setOnClickListener(v -> handleDecimalPoint());
        findViewById(R.id.btn_equals).setOnClickListener(v -> calculateResult());

        // Functions
        findViewById(R.id.btn_clear).setOnClickListener(v -> clearAll());
        findViewById(R.id.btn_backspace).setOnClickListener(v -> handleBackspace());
        findViewById(R.id.btn_root).setOnClickListener(v -> handleSquareRoot());
        findViewById(R.id.btn_percent).setOnClickListener(v -> handlePercentage());
    }

    private void setupEngineeringButtons() {
        // Numbers (engineering)
        int[] engNumberIds = {R.id.btn_0_eng, R.id.btn_1_eng, R.id.btn_2_eng, R.id.btn_3_eng,
                R.id.btn_4_eng, R.id.btn_5_eng, R.id.btn_6_eng, R.id.btn_7_eng,
                R.id.btn_8_eng, R.id.btn_9_eng};

        for (int id : engNumberIds) {
            findViewById(id).setOnClickListener(v -> handleNumberInput(((Button) v).getText().toString()));
        }

        // Engineering operations
        findViewById(R.id.btn_add_eng).setOnClickListener(v -> handleOperation("+"));
        findViewById(R.id.btn_subtract_eng).setOnClickListener(v -> handleOperation("-"));
        findViewById(R.id.btn_multiply_eng).setOnClickListener(v -> handleOperation("×"));
        findViewById(R.id.btn_divide_eng).setOnClickListener(v -> handleOperation("/"));
        findViewById(R.id.btn_decimal_eng).setOnClickListener(v -> handleDecimalPoint());
        findViewById(R.id.btn_equals_eng).setOnClickListener(v -> calculateResult());

        // Clear and backspace
        findViewById(R.id.btn_clear_eng).setOnClickListener(v -> clearAll());
        findViewById(R.id.btn_backspace_eng).setOnClickListener(v -> handleBackspace());

        // Trigonometric functions
        findViewById(R.id.btn_sin).setOnClickListener(v -> handleTrigFunction("sin"));
        findViewById(R.id.btn_cos).setOnClickListener(v -> handleTrigFunction("cos"));
        findViewById(R.id.btn_tan).setOnClickListener(v -> handleTrigFunction("tan"));
        findViewById(R.id.btn_asin).setOnClickListener(v -> handleTrigFunction("asin"));
        findViewById(R.id.btn_acos).setOnClickListener(v -> handleTrigFunction("acos"));
        findViewById(R.id.btn_atan).setOnClickListener(v -> handleTrigFunction("atan"));

        // Logarithms and exponents
        findViewById(R.id.btn_log).setOnClickListener(v -> handleFunction("log"));
        findViewById(R.id.btn_ln).setOnClickListener(v -> handleFunction("ln"));
        findViewById(R.id.btn_power).setOnClickListener(v -> handleOperation("^"));
        findViewById(R.id.btn_root_eng).setOnClickListener(v -> handleSquareRoot());
        findViewById(R.id.btn_exp).setOnClickListener(v -> handleFunction("exp"));

        // Constants
        findViewById(R.id.btn_pi).setOnClickListener(v -> handleConstant("π"));
        findViewById(R.id.btn_e).setOnClickListener(v -> handleConstant("e"));

        // Other functions
        findViewById(R.id.btn_factorial).setOnClickListener(v -> handleFunction("factorial"));
        findViewById(R.id.btn_abs).setOnClickListener(v -> handleFunction("abs"));
        findViewById(R.id.btn_mod).setOnClickListener(v -> handleOperation("mod"));
        findViewById(R.id.btn_plus_minus).setOnClickListener(v -> handlePlusMinus());

        // Brackets
        findViewById(R.id.btn_open_bracket).setOnClickListener(v -> handleOperation("("));
        findViewById(R.id.btn_close_bracket).setOnClickListener(v -> handleOperation(")"));

        // Angle modes
        findViewById(R.id.btn_deg).setOnClickListener(v -> switchToDegrees());
        findViewById(R.id.btn_rad).setOnClickListener(v -> switchToRadians());

        // Memory functions
        findViewById(R.id.btn_mem_add).setOnClickListener(v -> handleMemory("M+"));
        findViewById(R.id.btn_mem_recall).setOnClickListener(v -> handleMemory("MR"));
        findViewById(R.id.btn_mem_clear).setOnClickListener(v -> handleMemory("MC"));

        // Number systems
        findViewById(R.id.btn_hex).setOnClickListener(v -> handleNumberSystem("HEX"));
        findViewById(R.id.btn_bin).setOnClickListener(v -> handleNumberSystem("BIN"));

        // Percentage
        findViewById(R.id.btn_percent_eng).setOnClickListener(v -> handlePercentage());
    }

    @SuppressLint("SetTextI18n")
    private void handleNumberInput(String number) {
        if (currentInput.length() >= MAX_INPUT_LENGTH) {
            updateStatus("ERROR: MAX_LENGTH_EXCEEDED");
            return;
        }

        if (resetOnNextInput || currentInput.equals("0")) {
            currentInput = number;
            resetOnNextInput = false;
        } else {
            currentInput += number;
        }

        updateDisplay();
        updatePreview();
        updateStatus("INPUT: " + currentInput);
    }

    private void handleOperation(String operation) {
        if (currentInput.length() >= MAX_INPUT_LENGTH) {
            updateStatus("ERROR: MAX_LENGTH_EXCEEDED");
            return;
        }

        if (currentInput.isEmpty()) {
            currentInput = "0";
        }

        // Replace operation symbols
        String opSymbol = operation;
        if (operation.equals("×")) opSymbol = "*";
        if (operation.equals("mod")) opSymbol = "%";

        // Handle consecutive operators
        if (isLastCharOperator()) {
            currentInput = currentInput.substring(0, currentInput.length() - 1) + opSymbol;
        } else {
            currentInput += opSymbol;
        }

        resetOnNextInput = false;
        updateDisplay();
        updatePreview();
        updateStatus("OPERATION: " + operation);
    }

    private void handleDecimalPoint() {
        if (currentInput.length() >= MAX_INPUT_LENGTH) {
            updateStatus("ERROR: MAX_LENGTH_EXCEEDED");
            return;
        }

        if (resetOnNextInput || currentInput.isEmpty()) {
            currentInput = "0.";
            resetOnNextInput = false;
        } else if (isLastCharOperator()) {
            currentInput += "0.";
        } else if (!hasDecimalInCurrentNumber()) {
            currentInput += ".";
        }

        updateDisplay();
        updateStatus("DECIMAL_ADDED");
    }

    private void handleTrigFunction(String function) {
        try {
            double value = evaluateCurrentInput();
            double result = 0;

            switch (function) {
                case "sin":
                    result = isDegreeMode ? Math.sin(Math.toRadians(value)) : Math.sin(value);
                    break;
                case "cos":
                    result = isDegreeMode ? Math.cos(Math.toRadians(value)) : Math.cos(value);
                    break;
                case "tan":
                    result = isDegreeMode ? Math.tan(Math.toRadians(value)) : Math.tan(value);
                    break;
                case "asin":
                    result = Math.asin(value);
                    result = isDegreeMode ? Math.toDegrees(result) : result;
                    break;
                case "acos":
                    result = Math.acos(value);
                    result = isDegreeMode ? Math.toDegrees(result) : result;
                    break;
                case "atan":
                    result = Math.atan(value);
                    result = isDegreeMode ? Math.toDegrees(result) : result;
                    break;
            }

            displayResult(result, function + "(" + value + ")");
        } catch (Exception e) {
            handleCalculationError("MATH_ERROR");
        }
    }

    private void handleFunction(String function) {
        try {
            double value = evaluateCurrentInput();
            double result = 0;

            switch (function) {
                case "log":
                    if (value <= 0) throw new IllegalArgumentException();
                    result = Math.log10(value);
                    break;
                case "ln":
                    if (value <= 0) throw new IllegalArgumentException();
                    result = Math.log(value);
                    break;
                case "exp": result = Math.exp(value); break;
                case "abs": result = Math.abs(value); break;
                case "factorial":
                    if (value < 0 || value != Math.floor(value)) throw new IllegalArgumentException();
                    result = factorial((int)value);
                    break;
            }

            displayResult(result, function + "(" + value + ")");
        } catch (Exception e) {
            handleCalculationError("MATH_ERROR");
        }
    }

    private void handleConstant(String constant) {
        String value = constant.equals("π") ? String.valueOf(Math.PI) : String.valueOf(Math.E);

        if (resetOnNextInput || currentInput.isEmpty() || currentInput.equals("0")) {
            currentInput = value;
            resetOnNextInput = false;
        } else {
            currentInput += value;
        }

        updateDisplay();
        updatePreview();
        updateStatus("CONSTANT: " + constant);
    }

    private void handleSquareRoot() {
        try {
            double value = evaluateCurrentInput();
            if (value < 0) {
                handleCalculationError("INVALID_ROOT");
                return;
            }
            double result = Math.sqrt(value);
            displayResult(result, "√(" + value + ")");
        } catch (Exception e) {
            handleCalculationError("MATH_ERROR");
        }
    }

    private void handlePercentage() {
        try {
            double value = evaluateCurrentInput();
            double result = value / 100.0;
            displayResult(result, value + "%");
        } catch (Exception e) {
            handleCalculationError("CALC_ERROR");
        }
    }

    private void handlePlusMinus() {
        if (currentInput.isEmpty()) {
            currentInput = "-";
        } else if (currentInput.equals("0")) {
            currentInput = "-";
        } else {
            try {
                double value = evaluateCurrentInput();
                currentInput = String.valueOf(-value);
            } catch (Exception e) {
                // If evaluation fails, just toggle minus sign
                if (currentInput.startsWith("-")) {
                    currentInput = currentInput.substring(1);
                } else {
                    currentInput = "-" + currentInput;
                }
            }
        }
        updateDisplay();
        updatePreview();
    }

    private void handleMemory(String operation) {
        try {
            switch (operation) {
                case "M+":
                    memoryValue += evaluateCurrentInput();
                    updateStatus("MEMORY_ADDED: " + memoryValue);
                    break;
                case "MR":
                    if (resetOnNextInput || currentInput.isEmpty()) {
                        currentInput = String.valueOf(memoryValue);
                    } else {
                        currentInput += memoryValue;
                    }
                    updateDisplay();
                    updateStatus("MEMORY_RECALL: " + memoryValue);
                    break;
                case "MC":
                    memoryValue = 0;
                    updateStatus("MEMORY_CLEARED");
                    break;
            }
        } catch (Exception e) {
            updateStatus("MEMORY_ERROR");
        }
    }

    private void handleNumberSystem(String system) {
        try {
            double value = evaluateCurrentInput();
            int intValue = (int) value;
            String result = "";

            switch (system) {
                case "HEX": result = Integer.toHexString(intValue).toUpperCase(); break;
                case "BIN": result = Integer.toBinaryString(intValue); break;
            }

            displayInput.setText(result);
            textOperation.setText("> " + system + "(" + value + ")");
            currentInput = result;
            resetOnNextInput = true;
            updateStatus(system + ": " + result);
        } catch (Exception e) {
            handleCalculationError("CONVERSION_ERROR");
        }
    }

    @SuppressLint("SetTextI18n")
    private void calculateResult() {
        if (currentInput.isEmpty() || isLastCharOperator()) {
            updateStatus("ERROR: INVALID_EXPRESSION");
            return;
        }

        try {
            double result = evaluateCurrentInput();
            displayResult(result, currentInput);
        } catch (Exception e) {
            handleCalculationError("SYNTAX_ERROR");
        }
    }

    private void displayResult(double result, String operation) {
        String resultText = formatResult(result);
        textOperation.setText("> " + operation);
        displayInput.setText(resultText);
        currentInput = resultText;
        resetOnNextInput = true;
        updateStatus("RESULT: " + resultText);
    }

    private void handleBackspace() {
        if (!currentInput.isEmpty()) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            if (currentInput.isEmpty()) {
                currentInput = "0";
                resetOnNextInput = true;
            }
            updateDisplay();
            updatePreview();
            updateStatus("BACKSPACE");
        }
    }

    private void clearAll() {
        currentInput = "";
        displayInput.setText("0");
        textOperation.setText("> _");
        resetOnNextInput = false;
        updateStatus("SYSTEM_CLEARED");
    }

    @SuppressLint("SetTextI18n")
    private void handleCalculationError(String errorType) {
        displayInput.setText("ERROR");
        textOperation.setText("> " + errorType);
        currentInput = "";
        resetOnNextInput = true;
        updateStatus("CALC_ERROR: " + errorType);
    }

    private void switchToDegrees() {
        isDegreeMode = true;
        updateStatus("DEGREES");
    }

    private void switchToRadians() {
        isDegreeMode = false;
        updateStatus("RADIANS");
    }

    private double evaluateCurrentInput() throws Exception {
        if (currentInput.isEmpty()) throw new Exception("Empty input");

        // Replace display symbols with calculation symbols
        String expression = currentInput
                .replace("×", "*")
                .replace("÷", "/")
                .replace("π", String.valueOf(Math.PI))
                .replace("e", String.valueOf(Math.E));

        return evaluateExpression(expression);
    }

    private double evaluateExpression(String expression) throws Exception {
        try {
            return new Object() {
                int pos = -1, ch;

                void nextChar() {
                    ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
                }

                boolean eat(int charToEat) {
                    while (ch == ' ') nextChar();
                    if (ch == charToEat) {
                        nextChar();
                        return true;
                    }
                    return false;
                }

                double parse() {
                    nextChar();
                    double x = parseExpression();
                    if (pos < expression.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                    return x;
                }

                double parseExpression() {
                    double x = parseTerm();
                    for (;;) {
                        if (eat('+')) x += parseTerm();
                        else if (eat('-')) x -= parseTerm();
                        else return x;
                    }
                }

                double parseTerm() {
                    double x = parseFactor();
                    for (;;) {
                        if (eat('*')) x *= parseFactor();
                        else if (eat('/')) {
                            double divisor = parseFactor();
                            if (divisor == 0) throw new RuntimeException("Division by zero");
                            x /= divisor;
                        }
                        else if (eat('%')) {
                            double divisor = parseFactor();
                            if (divisor == 0) throw new RuntimeException("Mod by zero");
                            x %= divisor;
                        }
                        else if (eat('^')) x = Math.pow(x, parseFactor());
                        else return x;
                    }
                }

                double parseFactor() {
                    if (eat('+')) return parseFactor();
                    if (eat('-')) return -parseFactor();

                    double x;
                    int startPos = this.pos;

                    if (eat('(')) {
                        x = parseExpression();
                        if (!eat(')')) throw new RuntimeException("Missing ')'");
                    } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                        while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                        x = Double.parseDouble(expression.substring(startPos, this.pos));
                    } else {
                        throw new RuntimeException("Unexpected: " + (char)ch);
                    }

                    return x;
                }
            }.parse();
        } catch (Exception e) {
            throw new Exception("Evaluation error: " + e.getMessage());
        }
    }

    private double factorial(int n) {
        if (n < 0) throw new IllegalArgumentException("Negative factorial");
        if (n == 0) return 1;
        double result = 1;
        for (int i = 1; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    private void updateDisplay() {
        String displayText = currentInput.isEmpty() ? "0" : currentInput;
        if (displayText.length() > MAX_INPUT_LENGTH) {
            displayText = displayText.substring(0, MAX_INPUT_LENGTH) + "...";
        }
        displayInput.setText(displayText);
    }

    @SuppressLint("SetTextI18n")
    private void updatePreview() {
        if (currentInput.isEmpty() || isLastCharOperator()) {
            textOperation.setText("> _");
            return;
        }

        try {
            double result = evaluateCurrentInput();
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                textOperation.setText("> MATH_ERROR");
            } else {
                textOperation.setText("> = " + formatResult(result));
            }
        } catch (Exception e) {
            textOperation.setText("> SYNTAX_ERROR");
        }
    }

    private void updateStatus(String status) {
        textStatus.setText("[STATUS: " + status + "]");
    }

    private boolean isLastCharOperator() {
        if (currentInput.isEmpty()) return false;
        char lastChar = currentInput.charAt(currentInput.length() - 1);
        return "+-×/^%".indexOf(lastChar) != -1;
    }

    private boolean hasDecimalInCurrentNumber() {
        for (int i = currentInput.length() - 1; i >= 0; i--) {
            char c = currentInput.charAt(i);
            if (c == '.') return true;
            if ("+-×/^%".indexOf(c) != -1) break;
        }
        return false;
    }

    private String formatResult(double result) {
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            return "ERROR";
        }

        // Исправленная строка - используем result вместо value
        if (Math.abs(result) > 1e10 || (Math.abs(result) < 1e-6 && result != 0)) {
            return String.format(Locale.US, "%.6e", result);
        }

        if (result == (long) result) {
            return String.valueOf((long) result);
        }

        // Try different decimal formats to find one that fits
        String[] formats = {"%.10f", "%.8f", "%.6f", "%.4f", "%.2f"};
        for (String format : formats) {
            String formatted = String.format(Locale.US, format, result);
            formatted = formatted.replaceAll("0+$", "").replaceAll("\\.$", "");
            if (formatted.length() <= MAX_INPUT_LENGTH) {
                return formatted;
            }
        }

        return String.format(Locale.US, "%.6e", result);
    }
}