/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package calculator;

/**
 *
 * @author hp
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Stack;

public class CalculatorGUI
{
    JFrame frame;
    JTextField inputField;
    JPanel buttonPanel;
    String[] buttonLabels = 
    {
            "7","8","9","/","^",
            "4","5","6","*","(",
            "1","2","3","-","0",
            ".","+","C","DEL",")",
            "="
    };
    
    public CalculatorGUI()
    {
        frame=new JFrame ("Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 500);
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null);
        
        inputField = new JTextField();
        inputField.setFont(new Font("Arial", Font.PLAIN, 24));
        inputField.setHorizontalAlignment(JTextField.RIGHT);
        frame.add(inputField, BorderLayout.NORTH);
        
        
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 5, 5, 5));
        
        
        for (String label : buttonLabels) 
        {
            JButton button = new JButton(label);
            button.setFont(new Font("Arial", Font.BOLD, 18));
            button.addActionListener(new ButtonHandler());
            buttonPanel.add(button);
        }

        frame.add(buttonPanel, BorderLayout.CENTER);

        frame.setVisible(true);
        


    }
    
    
    private class ButtonHandler implements ActionListener 
    {
        @Override
        public void actionPerformed(ActionEvent e) 
        {
            JButton btn = (JButton)e.getSource();
            String text = btn.getText();

            if(text.equals("C")) 
            {
                inputField.setText("");
            } 
            else if(text.equals("DEL")) 
            {
                String current = inputField.getText();
                if(current.length() > 0) 
                {
                    inputField.setText(current.substring(0, current.length()-1));
                }
            } 
            else if(text.equals("=")) 
            {
                String expr = inputField.getText();
                try 
                {
                    double result = evaluate(expr.replaceAll("\\s+",""));
                    inputField.setText(String.valueOf(result));
                } 
                catch(Exception ex) 
                {
                    inputField.setText("Error!");
                }
            } 
            else
            {
                inputField.setText(inputField.getText() + text);
            }
        }
    }
    
    private int precedence(char op) 
    {
        if(op == '+' || op == '-') return 1;
        if(op == '*' || op == '/') return 2;
        if(op == '^') return 3;
        return 0;
    }
    
    private double applyOp(double a, double b, char op)
    {
        switch(op)
        {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return a / b;
            case '^': return Math.pow(a, b);
        }
        return 0;
    }
    
    private double evaluate(String expression)
    {
        
        // 5 * 3 / 2 ^ 1 + 1 - 2
        // 15 / 2 + 1 - 2
        // 7.5 + 1 - 2 = 6.5
        //operators : [5*3 / 2^1 + 1 - 2]
        //values: []
        Stack<Double>values=new Stack<>();
        Stack<Character>operators=new Stack<>();
        
        int i=0;
        while(i < expression.length())
        {
            char c = expression.charAt(i);
            if(c == ' ')
            {
                i++;
                continue;
            }
            else if (Character.isDigit(c) || c == '.')
            {
                StringBuilder sb = new StringBuilder();
                while(i < expression.length() && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.'))
                {
                    sb.append(expression.charAt(i++));
                    
                }
                values.push(Double.parseDouble(sb.toString()));
            }
            else if (c == '(')
            {
                operators.push(c);
                i++;
            }
            else if (c == ')')
            {
                while(!operators.isEmpty() && operators.peek() != '(') 
                {
                    double b = values.pop();
                    double a = values.pop();
                    char op = operators.pop();
                    values.push(applyOp(a, b, op));
                }
                operators.pop();
                i++;
            }
            else if(c == '+' || c == '-' || c == '*' || c == '/' || c == '^')
            {
                while(!operators.isEmpty() &&  precedence(operators.peek()) >= precedence(c))
                {
                    double b = values.pop();
                    double a = values.pop();
                    char op = operators.pop();
                    values.push(applyOp(a, b, op));
                }
                operators.push(c);
                i++;
            }
            else 
            {
                throw new RuntimeException("Invalid character: " + c);
            }
        }
        
         while(!operators.isEmpty()) 
         {
            double b = values.pop();
            double a = values.pop();
            char op = operators.pop();
            values.push(applyOp(a, b, op));
        }

        return values.pop();
    }
    
    
    
}
