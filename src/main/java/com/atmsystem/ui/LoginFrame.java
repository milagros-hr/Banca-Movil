package com.atmsystem.ui;

import com.atmsystem.models.User;
import com.atmsystem.services.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final AuthService authService;

    public LoginFrame() {
        authService = new AuthService();

        setTitle("ATM - Login");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        JLabel userLabel = new JLabel("Usuario:");
        JTextField userField = new JTextField();

        JLabel passLabel = new JLabel("Contraseña:");
        JPasswordField passField = new JPasswordField();

        JButton loginButton = new JButton("Ingresar");
        JButton registerButton = new JButton("Registrar");

        panel.add(userLabel);
        panel.add(userField);
        panel.add(passLabel);
        panel.add(passField);
        panel.add(new JLabel()); // espacio vacío
        panel.add(loginButton);
        panel.add(new JLabel()); // espacio vacío
        panel.add(registerButton);

        add(panel);
        setVisible(true);

        // Acción del botón Login
        loginButton.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());

            User user = authService.login(username, password);

            if (user != null) {
                JOptionPane.showMessageDialog(this,
                        "Bienvenido " + user.getUsername() +
                                "\nCuenta: " + user.getAccountNumber() +
                                "\nSaldo: $" + user.getBalance());

                new DashboardFrame(user).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos");
            }
        });

        // Acción del botón Registrar
        registerButton.addActionListener(e -> new RegisterFrame().setVisible(true));
    }
}
