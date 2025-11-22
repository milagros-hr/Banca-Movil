package com.bancamovil.ui;

import com.bancamovil.dao.AccountDAO;
import com.bancamovil.models.Account;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Objects;

public class TransferPanel extends JPanel {
    private DashboardFrame dashboard;
    private Account cuentaOrigen;
    private AccountDAO accountDAO;
    
    private JTextField txtCuentaDestino, txtMonto, txtDescripcion;
    
    // Paleta de colores mejorada
    private static final Color BG_PRIMARY = new Color(15, 23, 42);
    private static final Color BG_SECONDARY = new Color(30, 41, 59);
    private static final Color BG_CARD = new Color(51, 65, 85);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color ACCENT_PURPLE = new Color(139, 92, 246);
    private static final Color ACCENT_PURPLE_HOVER = new Color(124, 58, 237);
    private static final Color ACCENT_BLUE = new Color(59, 130, 246);
    private static final Color INPUT_BG = new Color(30, 41, 59);
    private static final Color INPUT_BORDER = new Color(71, 85, 105);
    private static final Color CANCEL_BG = new Color(71, 85, 105);
    private static final Color WARNING_ORANGE = new Color(251, 146, 60);

    public TransferPanel(DashboardFrame dashboard, Account cuentaOrigen) {
        this.dashboard = dashboard;
        this.cuentaOrigen = cuentaOrigen;
        this.accountDAO = new AccountDAO();
        
        initComponents();
    }

    private void initComponents() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(BG_PRIMARY);
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Header con icono y título
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel iconLabel = new JLabel("💸");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        
        JLabel titleLabel = new JLabel("Realizar Transferencia");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_PRIMARY);
        
        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);
        
        // Info de cuenta origen con mejor diseño
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(BG_SECONDARY);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(INPUT_BORDER, 1),
            new EmptyBorder(15, 20, 15, 20)
        ));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        JLabel lblCuentaTitle = new JLabel("Cuenta origen");
        lblCuentaTitle.setFont(new Font("Inter", Font.PLAIN, 12));
        lblCuentaTitle.setForeground(TEXT_SECONDARY);
        
        JLabel lblCuentaNum = new JLabel(cuentaOrigen.getNumeroCuenta());
        lblCuentaNum.setFont(new Font("Inter", Font.BOLD, 16));
        lblCuentaNum.setForeground(TEXT_PRIMARY);
        
        JLabel lblSaldo = new JLabel("Saldo disponible: " + cuentaOrigen.getMoneda() + " " + cuentaOrigen.getSaldoFormateado());
        lblSaldo.setFont(new Font("Inter", Font.PLAIN, 14));
        lblSaldo.setForeground(ACCENT_BLUE);
        
        JPanel infoContent = new JPanel();
        infoContent.setLayout(new BoxLayout(infoContent, BoxLayout.Y_AXIS));
        infoContent.setOpaque(false);
        infoContent.add(lblCuentaTitle);
        infoContent.add(Box.createRigidArea(new Dimension(0, 5)));
        infoContent.add(lblCuentaNum);
        infoContent.add(Box.createRigidArea(new Dimension(0, 5)));
        infoContent.add(lblSaldo);
        
        infoPanel.add(infoContent, BorderLayout.CENTER);

        // Card del formulario
        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(BG_CARD);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(INPUT_BORDER, 1),
            new EmptyBorder(30, 30, 30, 30)
        ));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtCuentaDestino = createStyledTextField();
        txtMonto = createStyledTextField();
        txtDescripcion = createStyledTextField();

        JPanel destinoPanel = createInputPanel("Número de cuenta destino", txtCuentaDestino, "Ej: 191-12345678-9-01");
        JPanel montoPanel = createInputPanel("Monto a transferir", txtMonto, "Ingrese el monto en " + cuentaOrigen.getMoneda());
        JPanel descripcionPanel = createInputPanel("Descripción", txtDescripcion, "Opcional - Ej: Pago por servicio");
        
        formCard.add(destinoPanel);
        formCard.add(Box.createRigidArea(new Dimension(0, 20)));
        formCard.add(montoPanel);
        formCard.add(Box.createRigidArea(new Dimension(0, 20)));
        formCard.add(descripcionPanel);
        
        // Advertencia de seguridad
        JPanel warningPanel = new JPanel(new BorderLayout(10, 0));
        warningPanel.setBackground(new Color(120, 53, 15, 30));
        warningPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(WARNING_ORANGE, 1),
            new EmptyBorder(12, 15, 12, 15)
        ));
        warningPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        warningPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        
        JLabel warningIcon = new JLabel("⚠️");
        warningIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        
        JLabel warningText = new JLabel("Verifica bien los datos antes de confirmar. Las transferencias son irreversibles.");
        warningText.setFont(new Font("Inter", Font.PLAIN, 12));
        warningText.setForeground(WARNING_ORANGE);
        
        warningPanel.add(warningIcon, BorderLayout.WEST);
        warningPanel.add(warningText, BorderLayout.CENTER);
        
        // Botones con mejor estilo
        JButton btnTransferir = createPrimaryButton("Confirmar Transferencia", "→");
        btnTransferir.addActionListener(e -> ejecutarTransferencia());
        
        JButton btnCancelar = createSecondaryButton("Cancelar", "✕");
        btnCancelar.addActionListener(e -> dashboard.mostrarDashboardHome());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.add(btnTransferir);
        buttonPanel.add(btnCancelar);

        // Agregar todo al panel
        add(headerPanel);
        add(Box.createRigidArea(new Dimension(0, 25)));
        add(infoPanel);
        add(Box.createRigidArea(new Dimension(0, 25)));
        add(formCard);
        add(Box.createRigidArea(new Dimension(0, 20)));
        add(warningPanel);
        add(Box.createRigidArea(new Dimension(0, 30)));
        add(buttonPanel);
        add(Box.createVerticalGlue());
    }
    
    private void ejecutarTransferencia() {
        try {
            BigDecimal monto = new BigDecimal(txtMonto.getText().trim());
            String numDestino = txtCuentaDestino.getText().trim();
            String descripcion = txtDescripcion.getText().trim().isEmpty() 
                ? "Transferencia a " + numDestino 
                : txtDescripcion.getText().trim();

            if (monto.compareTo(BigDecimal.ZERO) <= 0 || numDestino.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese una cuenta destino y un monto válido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (monto.compareTo(cuentaOrigen.getSaldo()) > 0) {
                 JOptionPane.showMessageDialog(this, "Saldo insuficiente en la cuenta de origen.", "Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }
            
            // Validar que no se transfiera a sí mismo
            if (Objects.equals(cuentaOrigen.getNumeroCuenta(), numDestino)) {
                 JOptionPane.showMessageDialog(this, "No puedes transferir a la misma cuenta de origen.", "Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }

            // 1. Obtener Cuenta Destino
            Account cuentaDestino = accountDAO.obtenerPorNumero(numDestino);
            if (cuentaDestino == null) {
                 JOptionPane.showMessageDialog(this, "Error: Cuenta destino no encontrada.", "Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }

            // Confirmación con detalles
            String mensaje = String.format(
                "¿Confirmar transferencia?\n\n" +
                "De: %s\n" +
                "Para: %s\n" +
                "Monto: %s %.2f\n" +
                "Concepto: %s",
                cuentaOrigen.getNumeroCuenta(),
                numDestino,
                cuentaOrigen.getMoneda(),
                monto,
                descripcion
            );
            
            int confirmacion = JOptionPane.showConfirmDialog(this, mensaje, "Confirmar Transferencia", JOptionPane.YES_NO_OPTION);
            
            if (confirmacion != JOptionPane.YES_OPTION) {
                return;
            }

            // ✅ SOLUCIÓN: AccountDAO.transferir() ahora acepta la descripción
            // y registra la transacción internamente, NO duplicamos el registro
            boolean exito = accountDAO.transferir(
                cuentaOrigen.getId(), 
                cuentaDestino.getId(), 
                monto,
                descripcion  // ← Pasamos la descripción
            );

            if (exito) {
                JOptionPane.showMessageDialog(this, 
                    "¡Transferencia de " + cuentaOrigen.getMoneda() + " " + monto + " realizada exitosamente!", 
                    "Éxito", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                dashboard.actualizarDatos();    
                dashboard.mostrarDashboardHome();
            } else {
                JOptionPane.showMessageDialog(this, "Fallo al procesar la transferencia.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto numérico válido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en el sistema: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // === MÉTODOS DE ESTILO MEJORADOS ===
    
    private JPanel createInputPanel(String label, JComponent field, String placeholder) {  
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        // Label corregido: alineado + negrita + padding
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Inter", Font.BOLD, 14));   // Igual que PayServices
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 2, 0, 0));      // Alineación exacta 

        // Placeholder (tooltip)
        if (placeholder != null && field instanceof JTextField) {
            ((JTextField) field).setToolTipText(placeholder);
        }

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(lbl);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(field);

        return panel;
    }

    
    private JTextField createStyledTextField() { 
        JTextField field = new JTextField();
        field.setFont(new Font("Inter", Font.PLAIN, 15));
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(INPUT_BORDER, 1, true),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        
        // Efecto focus
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_PURPLE, 2, true),
                    BorderFactory.createEmptyBorder(11, 14, 11, 14)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(INPUT_BORDER, 1, true),
                    BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }
        });
        
        return field;
    }
    
    private JButton createPrimaryButton(String text, String icon) {
        JButton btn = new JButton(icon + "  " + text);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT_PURPLE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 28, 12, 28));
        
        // Efecto hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_PURPLE_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_PURPLE);
            }
        });
        
        return btn;
    }
    
    private JButton createSecondaryButton(String text, String icon) {
        JButton btn = new JButton(icon + "  " + text);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(CANCEL_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 28, 12, 28));
        
        // Efecto hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(INPUT_BORDER.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(CANCEL_BG);
            }
        });
        
        return btn;
    }
}