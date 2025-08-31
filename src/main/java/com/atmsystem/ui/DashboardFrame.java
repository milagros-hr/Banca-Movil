package com.atmsystem.ui;

import com.atmsystem.models.User;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private User user;
    private JLabel balanceLabel; // 👈 atributo global

    public DashboardFrame(User user) {
        this.user = user;

        setTitle("ATM - Dashboard");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Layout principal
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));

        JLabel welcomeLabel = new JLabel("Bienvenido, " + user.getUsername(), SwingConstants.CENTER);
        JLabel accountLabel = new JLabel("Cuenta: " + user.getAccountNumber(), SwingConstants.CENTER);
        balanceLabel = new JLabel("Saldo: $" + user.getBalance(), SwingConstants.CENTER);

        JButton depositButton = new JButton("Depositar");
        JButton withdrawButton = new JButton("Retirar");
        JButton transferButton = new JButton("Transferir");
        JButton historyButton = new JButton("Historial");
        JButton logoutButton = new JButton("Salir");

        panel.add(welcomeLabel);
        panel.add(accountLabel);
        panel.add(balanceLabel);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        buttonPanel.add(depositButton);
        buttonPanel.add(withdrawButton);
        buttonPanel.add(transferButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(logoutButton);

        add(panel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        setVisible(true);

        // Eventos
        depositButton.addActionListener(e -> openChildWindow(new DepositFrame(user)));
        withdrawButton.addActionListener(e -> openChildWindow(new WithdrawFrame(user)));
        transferButton.addActionListener(e -> openChildWindow(new TransferFrame(user)));
        historyButton.addActionListener(e -> new HistoryFrame(user));
        logoutButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Sesión cerrada");
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    // 👇 método para refrescar el saldo
    public void refreshBalance() {
        balanceLabel.setText("Saldo: $" + user.getBalance());
    }

    // 👇 helper: abre ventana hija y refresca al cerrarla
    private void openChildWindow(JFrame frame) {
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refreshBalance();
            }
        });
    }
}
