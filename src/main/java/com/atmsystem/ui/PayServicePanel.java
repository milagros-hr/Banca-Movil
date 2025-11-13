package com.atmsystem.ui;

import com.atmsystem.dao.AccountDAO;
import com.atmsystem.dao.TransactionDAO;
import com.atmsystem.models.Account;
import com.atmsystem.models.Transaction;
import com.atmsystem.models.Transaction.TipoTransaccion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

public class PayServicePanel extends JPanel {
    private DashboardFrame dashboard;
    private Account cuenta;
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    
    private JComboBox<String> comboServicio;
    private JTextField txtCodigo;
    private JTextField txtMonto;
    
    // 🎨 COLORES MEJORADOS - ALTA VISIBILIDAD 🎨
    private static final Color BG_LIGHT = new Color(255, 255, 255); // Fondo blanco
    private static final Color TEXT_DARK = new Color(30, 41, 59); // Texto oscuro
    private static final Color TEXT_GRAY = new Color(100, 116, 139); // Texto gris
    private static final Color INPUT_BG = new Color(248, 250, 252); // Fondo inputs claro
    private static final Color BORDER_COLOR = new Color(226, 232, 240); // Borde suave
    private static final Color PRIMARY = new Color(99, 102, 241); // Azul para botón principal
    private static final Color DANGER = new Color(239, 68, 68); // Rojo para cancelar
    
    private final String[] servicios = {
        "💡 Luz del Sur",
        "💧 SEDAPAL - Agua",
        "📱 Movistar - Teléfono",
        "🌐 Claro - Internet",
        "📺 Movistar - Cable"
    };
    
    public PayServicePanel(DashboardFrame dashboard, Account cuenta) {
        this.dashboard = dashboard;
        this.cuenta = cuenta;
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(BG_LIGHT);
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // === TÍTULO ===
        JLabel titleLabel = new JLabel("💳 Pago de Servicios");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // === INFO DE CUENTA ===
        JLabel lblCuenta = new JLabel("Pagando desde: " + cuenta.getNumeroCuenta() + " | Saldo: " + cuenta.getMoneda() + " " + cuenta.getSaldoFormateado());
        lblCuenta.setFont(new Font("Inter", Font.PLAIN, 14));
        lblCuenta.setForeground(TEXT_GRAY);
        lblCuenta.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // === FORMULARIO ===
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.setBorder(new EmptyBorder(30, 0, 30, 0));

        comboServicio = createStyledComboBox(servicios);
        txtCodigo = createStyledTextField();
        txtMonto = createStyledTextField();
        
        formPanel.add(createInputPanel("Servicio", comboServicio));
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(createInputPanel("Código de Cliente", txtCodigo));
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(createInputPanel("Monto a Pagar", txtMonto));
        
        // === BOTONES ===
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JButton btnPagar = createPrimaryButton("Pagar Servicio", PRIMARY);
        btnPagar.addActionListener(e -> ejecutarPago());
        
        JButton btnCancelar = createSecondaryButton("Volver");
        btnCancelar.addActionListener(e -> dashboard.mostrarDashboardHome());

        buttonPanel.add(btnPagar);
        buttonPanel.add(btnCancelar);

        // === AGREGAR COMPONENTES ===
        add(titleLabel);
        add(Box.createVerticalStrut(10));
        add(lblCuenta);
        add(formPanel);
        add(buttonPanel);
        add(Box.createVerticalGlue());
    }
    
    private void ejecutarPago() {
        try {
            String servicio = (String) comboServicio.getSelectedItem();
            String codigo = txtCodigo.getText().trim();
            BigDecimal monto = new BigDecimal(txtMonto.getText().trim());
            
            if (codigo.isEmpty() || monto.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos con valores válidos.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (monto.compareTo(dashboard.getCuentaActual().getSaldo()) > 0) {
                JOptionPane.showMessageDialog(this, "Saldo insuficiente para realizar el pago.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int confirmacion = JOptionPane.showConfirmDialog(this,
                String.format("¿Confirma el pago de %s por %s %.2f?", servicio, cuenta.getMoneda(), monto),
                "Confirmar Pago", JOptionPane.YES_NO_OPTION);
            
            if (confirmacion != JOptionPane.YES_OPTION) {
                return;
            }
            
            // 1. Realizar pago
            boolean exito = accountDAO.pagarServicio(cuenta.getId(), monto);
            
            if (exito) {
                // 2. Registrar transacción
                Transaction transaccion = new Transaction(TipoTransaccion.PAGO_SERVICIO, monto, "Pago " + servicio + " - Cod: " + codigo);
                transaccion.setCuentaOrigenId(cuenta.getId());
                transactionDAO.registrar(transaccion);
                
                JOptionPane.showMessageDialog(this, "Pago realizado exitosamente!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                
                dashboard.actualizarDatos();
                dashboard.mostrarDashboardHome();
            } else {
                JOptionPane.showMessageDialog(this, "Error al procesar el pago o saldo insuficiente.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto numérico válido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // === MÉTODOS DE ESTILO ===
    
    private JPanel createInputPanel(String label, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Inter", Font.BOLD, 14));
        lbl.setForeground(TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(8));
        panel.add(field);
        
        return panel;
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Inter", Font.PLAIN, 15));
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_DARK);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            new EmptyBorder(12, 15, 12, 15)
        ));
        field.setMaximumSize(new Dimension(500, 48));
        field.setPreferredSize(new Dimension(500, 48));
        return field;
    }
    
    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("Inter", Font.PLAIN, 15));
        combo.setBackground(INPUT_BG);
        combo.setForeground(TEXT_DARK);
        combo.setBorder(new EmptyBorder(8, 10, 8, 10));
        combo.setMaximumSize(new Dimension(500, 48));
        combo.setPreferredSize(new Dimension(500, 48));
        return combo;
    }
    
    private JButton createPrimaryButton(String text, Color bgColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                if (getModel().isPressed()) {
                    g.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g.setColor(bgColor.brighter());
                } else {
                    g.setColor(bgColor);
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        btn.setFont(new Font("Inter", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 30, 12, 30));
        btn.setPreferredSize(new Dimension(180, 48));
        
        return btn;
    }
    
    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setForeground(TEXT_DARK);
        btn.setBackground(INPUT_BG);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            new EmptyBorder(10, 28, 10, 28)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 48));
        
        return btn;
    }
}