package com.atmsystem.ui;

import com.atmsystem.models.User;
import com.atmsystem.services.TransactionService;

import javax.swing.*;
import java.awt.*;

public class WithdrawFrame extends JFrame {

    public WithdrawFrame(User user) {
        setTitle("ATM - Retiro");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));

        JLabel amountLabel = new JLabel("Monto a retirar:");
        JTextField amountField = new JTextField();
        JButton withdrawButton = new JButton("Retirar");

        panel.add(amountLabel);
        panel.add(amountField);
        panel.add(new JLabel());
        panel.add(withdrawButton);

        add(panel);
        setVisible(true);

        // Acción botón Retirar
        withdrawButton.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());

                if (TransactionService.withdraw(user, amount)) {
                    JOptionPane.showMessageDialog(this,
                            "Retiro exitoso\nSaldo actual: $" + user.getBalance());
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Saldo insuficiente o monto inválido");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Ingrese un monto válido");
            }
        });
    }
}
