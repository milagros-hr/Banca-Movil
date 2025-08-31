package com.atmsystem.ui;

import com.atmsystem.models.User;
import com.atmsystem.services.TransactionService;
import com.atmsystem.services.UserService;

import javax.swing.*;
import java.awt.*;

public class TransferFrame extends JFrame {

    public TransferFrame(User user) {
        setTitle("ATM - Transferencia");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));

        JLabel accountLabel = new JLabel("Cuenta destino:");
        JTextField accountField = new JTextField();

        JLabel amountLabel = new JLabel("Monto a transferir:");
        JTextField amountField = new JTextField();

        JButton transferButton = new JButton("Transferir");

        panel.add(accountLabel);
        panel.add(accountField);
        panel.add(amountLabel);
        panel.add(amountField);
        panel.add(new JLabel());
        panel.add(transferButton);

        add(panel);
        setVisible(true);

        // Acción botón Transferir
        transferButton.addActionListener(e -> {
            String targetAccount = accountField.getText().trim();
            double amount;

            try {
                amount = Double.parseDouble(amountField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Monto inválido");
                return;
            }

            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "El monto debe ser positivo");
                return;
            }

            if (targetAccount.equals(user.getAccountNumber())) {
                JOptionPane.showMessageDialog(this, "No puedes transferirte a ti mismo");
                return;
            }

            // Buscar usuario destino. Esto es necesario para validar la existencia de la cuenta.
            User targetUser = UserService.findByAccountNumber(targetAccount);
            if (targetUser == null) {
                JOptionPane.showMessageDialog(this, "Cuenta destino no encontrada");
                return;
            }

            // Realizar transferencia atómica en la base de datos.
            boolean ok = TransactionService.transfer(user, targetAccount, amount);

            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "Transferencia exitosa\nNuevo saldo: $" + user.getBalance());
                dispose(); // cerrar ventana
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo realizar la transferencia");
            }
        });
    }
}
