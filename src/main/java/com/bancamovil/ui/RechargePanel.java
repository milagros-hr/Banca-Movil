package com.bancamovil.ui;

import com.bancamovil.dao.AccountDAO;
import com.bancamovil.dao.TransactionDAO;
import com.bancamovil.models.Account;
import com.bancamovil.models.Transaction;
import com.bancamovil.models.Transaction.TipoTransaccion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

public class RechargePanel extends JPanel {
    private DashboardFrame dashboard;
    private Account cuenta;
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    
    private JTextField txtMonto;
    
    // Paleta de colores mejorada
    private static final Color BG_PRIMARY = new Color(15, 23, 42);           // Azul oscuro profundo
    private static final Color BG_SECONDARY = new Color(30, 41, 59);         // Azul medio
    private static final Color BG_CARD = new Color(51, 65, 85);              // Card más claro
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);      // Blanco casi puro
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);    // Gris azulado
    private static final Color ACCENT_GREEN = new Color(16, 185, 129);       // Verde moderno
    private static final Color ACCENT_GREEN_HOVER = new Color(5, 150, 105);  // Verde hover
    private static final Color ACCENT_BLUE = new Color(59, 130, 246);        // Azul acento
    private static final Color INPUT_BG = new Color(30, 41, 59);             // Fondo inputs
    private static final Color INPUT_BORDER = new Color(71, 85, 105);        // Borde inputs
    private static final Color CANCEL_BG = new Color(71, 85, 105);           // Botón cancelar
    
    public RechargePanel(DashboardFrame dashboard, Account cuenta) {
        this.dashboard = dashboard;
        this.cuenta = cuenta;
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        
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
        
        JLabel iconLabel = new JLabel("💳");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        
        JLabel titleLabel = new JLabel("Recargar Saldo");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_PRIMARY);
        
        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);

        // Info de cuenta con mejor diseño
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(BG_SECONDARY);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(INPUT_BORDER, 1),
            new EmptyBorder(15, 20, 15, 20)
        ));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        JLabel lblCuentaTitle = new JLabel("Cuenta destino");
        lblCuentaTitle.setFont(new Font("Inter", Font.PLAIN, 12));
        lblCuentaTitle.setForeground(TEXT_SECONDARY);
        
        JLabel lblCuentaNum = new JLabel(cuenta.getNumeroCuenta());
        lblCuentaNum.setFont(new Font("Inter", Font.BOLD, 16));
        lblCuentaNum.setForeground(TEXT_PRIMARY);
        
        JLabel lblSaldo = new JLabel("Saldo actual: " + cuenta.getMoneda() + " " + cuenta.getSaldoFormateado());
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

        txtMonto = createStyledTextField();
        JPanel montoPanel = createInputPanel("Monto a recargar", txtMonto, "Ingrese el monto en " + cuenta.getMoneda());
        
        formCard.add(montoPanel);
        
        // Botones con mejor estilo
        JButton btnRecargar = createPrimaryButton("Confirmar Recarga", "✓");
        btnRecargar.addActionListener(e -> ejecutarRecarga());
        
        JButton btnCancelar = createSecondaryButton("Cancelar", "✕");
        btnCancelar.addActionListener(e -> dashboard.mostrarDashboardHome());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.add(btnRecargar);
        buttonPanel.add(btnCancelar);
        
        // Agregar todo al panel
        add(headerPanel);
        add(Box.createRigidArea(new Dimension(0, 25)));
        add(infoPanel);
        add(Box.createRigidArea(new Dimension(0, 25)));
        add(formCard);
        add(Box.createRigidArea(new Dimension(0, 30)));
        add(buttonPanel);
        add(Box.createVerticalGlue());
    }
    
    private void ejecutarRecarga() {
        try {
            BigDecimal monto = new BigDecimal(txtMonto.getText().trim());
            
            if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "El monto de la recarga debe ser positivo.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int confirmacion = JOptionPane.showConfirmDialog(this,
                String.format("¿Confirma la recarga de %s %.2f a su cuenta?", cuenta.getMoneda(), monto),
                "Confirmar Recarga", JOptionPane.YES_NO_OPTION);
            
            if (confirmacion != JOptionPane.YES_OPTION) {
                return;
            }
            
            // 1. Ejecutar Depósito (Recarga)
            boolean exito = accountDAO.depositar(cuenta.getId(), monto);
            
            if (exito) {
                // 2. Registrar Transacción
                Transaction transaccion = new Transaction(TipoTransaccion.RECARGA, monto, "Recarga de saldo propia");
                transaccion.setCuentaDestinoId(cuenta.getId());
                transactionDAO.registrar(transaccion);
                
                JOptionPane.showMessageDialog(this, "¡Recarga realizada exitosamente!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                
                dashboard.actualizarDatos();     
                dashboard.mostrarDashboardHome();
            } else {
                JOptionPane.showMessageDialog(this, "Error al procesar la recarga.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto numérico válido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // === MÉTODOS DE ESTILO MEJORADOS ===
    
    private JPanel createInputPanel(String label, JComponent field, String placeholder) {  
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        // Label corregido: alineado + negrita + color claro
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Inter", Font.BOLD, 14));  // NEGRITA como PayServices
        lbl.setForeground(new Color(220, 225, 235));    // Gris claro para fondos oscuros
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 2, 0, 0));     // Alineación igual a combos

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
                    BorderFactory.createLineBorder(ACCENT_BLUE, 2, true),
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
        btn.setBackground(ACCENT_GREEN);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 28, 12, 28));
        
        // Efecto hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_GREEN_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_GREEN);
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