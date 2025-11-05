import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * A simple calculator application implemented using Java Swing.
 * This class fulfills the requirements for a basic four-function calculator.
 */
public class SimpleCalculator extends JFrame {

    // 6. Instance Variables
    private double numA = 0;
    private double numB = 0;
    private double numResult = 0;
    private String operator = "";

    // GUI Components
    private JTextField displayField;
    private JLabel operatorLabel;
    private JLabel authorLabel;

    // 3. Compute Method
    /**
     * Computes the result of an arithmetic operation between two numbers.
     * @param num1 The first number.
     * @param num2 The second number.
     * @param op The operator symbol (+, -, *, /).
     * @return The result of the operation. Returns 0 for division by zero.
     */
    private double compute(double num1, double num2, String op) {
        switch (op) {
            case "+":
                return num1 + num2;
            case "-":
                return num1 - num2;
            case "*":
                return num1 * num2;
            case "/":
                // Note: If num2 is 0 and operation is division, return zero
                if (num2 == 0) {
                    return 0;
                }
                return num1 / num2;
            default:
                return 0;
        }
    }

    // Constructor to set up the GUI
    public SimpleCalculator() {
        // 1. JFrame Setup and Layout
        setTitle("Simple Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Text Field and Operator Label Panel (Top)
        JPanel displayPanel = new JPanel(new BorderLayout());
        operatorLabel = new JLabel("", SwingConstants.CENTER);
        operatorLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        operatorLabel.setPreferredSize(new Dimension(30, 0)); // Give it a fixed width

        displayField = new JTextField("0", SwingConstants.RIGHT);
        displayField.setEditable(false);
        displayField.setFont(new Font("SansSerif", Font.PLAIN, 24));
        displayField.setHorizontalAlignment(JTextField.RIGHT);

        displayPanel.add(operatorLabel, BorderLayout.WEST);
        displayPanel.add(displayField, BorderLayout.CENTER);
        add(displayPanel, BorderLayout.NORTH);

        // Buttons Panel (Center) - Using GridBagLayout for a more flexible grid
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(5, 5, 5, 5); // Padding around buttons
        gbc.weightx = 1.0; // Distribute horizontal space
        gbc.weighty = 1.0; // Distribute vertical space

        // Button labels in order of appearance
        String[] buttonLabels = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", ".", "=", "+"
        };

        // Create and place buttons
        int row = 0;
        int col = 0;
        for (String label : buttonLabels) {
            JButton button = new JButton(label);
            button.setFont(new Font("SansSerif", Font.BOLD, 16));
            button.addActionListener(new ButtonClickListener(label));

            // Custom positioning/sizing for the equals button
            if (label.equals("=")) {
                gbc.gridwidth = 1; // Standard width
            } else {
                gbc.gridwidth = 1;
            }

            gbc.gridx = col;
            gbc.gridy = row;
            buttonPanel.add(button, gbc);

            col++;
            if (col == 4) {
                col = 0;
                row++;
            }
        }

        // Add the Clear button (placed in the center panel for simplicity)
        JButton clearButton = new JButton("Clear");
        clearButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        clearButton.addActionListener(new ClearButtonListener());
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 4; // Span across all columns
        buttonPanel.add(clearButton, gbc);

        add(buttonPanel, BorderLayout.CENTER);

        // 2. Author Label (South)
        authorLabel = new JLabel("© Gemini", SwingConstants.CENTER);
        authorLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        add(authorLabel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null); // Center the window
        setVisible(true);
    }

    // Action Listener for number (0-9) and dot (.) buttons
    private class ButtonClickListener implements ActionListener {
        private String label;

        public ButtonClickListener(String label) {
            this.label = label;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            String currentText = displayField.getText();

            if (label.matches("[0-9]")) {
                // 4. Concatenate the number to the text box
                // Check for initial "0" and replace it
                if (currentText.equals("0")) {
                    displayField.setText(label);
                } else {
                    displayField.setText(currentText + label);
                }
            } else if (label.equals(".")) {
                // 5. Stop adding dot if one already exists
                if (!currentText.contains(".")) {
                    displayField.setText(currentText + ".");
                }
            } else if (label.matches("[+\\-*/]")) {
                // 7. Math operator buttons (+ - * /)
                try {
                    // Save the number in the text field to numA
                    numA = Double.parseDouble(currentText);
                    // Put the symbol of the math operation on the label
                    operator = label;
                    operatorLabel.setText(operator);
                    // Reset text field for the next number (numB)
                    displayField.setText("0");
                } catch (NumberFormatException ex) {
                    // Handle case where text field is not a valid number
                    displayField.setText("Error");
                }
            } else if (label.equals("=")) {
                // 8. Equals button logic
                
                // If no operator is set, do nothing or just show numA
                if (operator.isEmpty() || displayField.getText().equals("0")) {
                    return; 
                }
                
                try {
                    // Save the current value of the text field in numB
                    numB = Double.parseDouble(currentText);
                    // Use the compute method and save the result
                    numResult = compute(numA, numB, operator);
                    // Change the value of the text field to numResult
                    // Use String.valueOf to display result, removing trailing .0 if present
                    String resultString = String.valueOf(numResult);
                    if (resultString.endsWith(".0")) {
                        resultString = resultString.substring(0, resultString.length() - 2);
                    }
                    displayField.setText(resultString);
                    
                    // Reset state for potential new calculation
                    numA = numResult; // Result becomes the first number for continuous operation
                    operator = "";
                    operatorLabel.setText("");
                    numB = 0;

                } catch (NumberFormatException ex) {
                    displayField.setText("Error");
                }
            }
        }
    }

    // 9. Action Listener for the Clear button
    private class ClearButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // Reset text field and label
            displayField.setText("0");
            operatorLabel.setText("");

            // Reset variables
            numA = 0;
            numB = 0;
            numResult = 0;
            operator = "";
        }
    }

    // Main method to run the application
    public static void main(String[] args) {
        // Run GUI code on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> new SimpleCalculator());
    }
}

// **Note on Screenshot (Step 11):** // I cannot provide a screenshot of the running application or the code page.
// You will need to compile and run the code above and then take the required screenshots.