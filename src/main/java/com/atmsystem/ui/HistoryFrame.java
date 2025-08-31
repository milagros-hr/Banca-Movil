package com.atmsystem.ui;

import com.atmsystem.models.Transaction;
import com.atmsystem.models.User;
import com.atmsystem.services.TransactionService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

public class HistoryFrame extends JFrame {

    public HistoryFrame(User user) {
        setTitle("ATM - Historial de Transacciones");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Obtener transacciones del usuario
        List<Transaction> transactions = TransactionService.getTransactions(user);

        // Columnas
        String[] columnNames = {"Fecha", "Tipo", "Monto"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 👈 hace que la tabla sea de solo lectura
            }
        };

        // Formato de fecha y monto
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        DecimalFormat df = new DecimalFormat("#,##0.00");

        // Llenar la tabla
        for (Transaction t : transactions) {
            Object[] row = {
                    sdf.format(t.getDate()),
                    t.getType(),
                    t.getAmount()
            };
            tableModel.addRow(row);
        }

        JTable table = new JTable(tableModel);

        // Renderer para colorear los montos
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public void setValue(Object value) {
                if (value instanceof Double) {
                    double amount = (Double) value;
                    setText("$ " + df.format(amount));
                    setHorizontalAlignment(SwingConstants.RIGHT);
                    setForeground(amount < 0 ? Color.RED : new Color(0, 128, 0));
                } else {
                    super.setValue(value);
                }
            }
        };

        table.getColumnModel().getColumn(2).setCellRenderer(renderer);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }
}
