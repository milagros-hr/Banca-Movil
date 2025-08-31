package com.atmsystem.ui;

import com.atmsystem.models.User;
import com.atmsystem.services.UserService;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class RegisterFrame extends JFrame {

    public RegisterFrame() {
        setTitle("ATM - Registro");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        JLabel userLabel = new JLabel("Usuario:");
        JTextField userField = new JTextField();

        JLabel passLabel = new JLabel("Contraseña:");
        JPasswordField passField = new JPasswordField();

        JLabel balanceLabel = new JLabel("Saldo inicial:");
        JTextField balanceField = new JTextField();

        JButton registerButton = new JButton("Registrar");

        panel.add(userLabel);
        panel.add(userField);
        panel.add(passLabel);
        panel.add(passField);
        panel.add(balanceLabel);
        panel.add(balanceField);
        panel.add(new JLabel());
        panel.add(registerButton);

        add(panel);
        setVisible(true);

        // Acción del botón
        registerButton.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            double balance;

            try {
                balance = Double.parseDouble(balanceField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Saldo inválido");
                return;
            }

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos");
                return;
            }

            // Generar cuenta de 20 dígitos (CCI Perú simulado)
            String accountNumber = generateAccountNumber();

            // ✅ Ahora usamos el constructor con los 4 parámetros
            User newUser = new User(username, password, accountNumber, balance);

            UserService.addUser(newUser);

            JOptionPane.showMessageDialog(this,
                    "Usuario registrado con éxito\nCuenta: " + accountNumber);

            dispose();
        });
    }

    // Generador de número de cuenta (20 dígitos)
    private String generateAccountNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            sb.append(random.nextInt(10)); // dígito aleatorio 0-9
        }
        return sb.toString();
    }
}
