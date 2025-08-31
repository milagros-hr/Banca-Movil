package com.atmsystem.ui;

import com.atmsystem.models.User;
import com.atmsystem.services.TransactionService;

import javax.swing.*;
import java.awt.*;

public class DepositFrame extends JFrame {

    public DepositFrame(User user) {
        setTitle("ATM - Depósito");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));

        JLabel amountLabel = new JLabel("Monto a depositar:");
        JTextField amountField = new JTextField();
        JButton depositButton = new JButton("Depositar");

        panel.add(amountLabel);
        panel.add(amountField);
        panel.add(new JLabel());
        panel.add(depositButton);

        add(panel);
        setVisible(true);

        // Acción botón
        depositButton.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());

                if (TransactionService.deposit(user, amount)) {
                    JOptionPane.showMessageDialog(this,
                            "Depósito exitoso\nNuevo saldo: $" + user.getBalance());
                    dispose(); // cerrar ventana
                } else {
                    JOptionPane.showMessageDialog(this, "Monto inválido");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingrese un monto válido");
            }
        });
    }
}
