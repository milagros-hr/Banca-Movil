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

public class PayServicePanel extends JPanel {

    private DashboardFrame dashboard;
    private Account cuenta;
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;

    private JComboBox<String> comboServicio;
    private JTextField txtCodigo;
    private JTextField txtMonto;

    // 🎨 TEMA OSCURO — IGUAL A LOGINFRAME / RECUPERAR CONTRASEÑA
    private static final Color BACKGROUND = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color BORDER_COLOR = new Color(51, 65, 85);
    private static final Color PRIMARY = new Color(99, 102, 241);
    private static final Color SECONDARY = new Color(139, 92, 246);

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
        setLayout(new BorderLayout());
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(35, 45, 35, 45));

        // CARD PRINCIPAL (como en Recuperar Contraseña)
        RoundedPanel card = new RoundedPanel(22);
        card.setBackground(CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(35, 35, 35, 35));

        // === TÍTULO ===
        JLabel titleLabel = new JLabel("💳 Pago de Servicios");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // === INFO DE CUENTA ===
        JLabel lblCuenta = new JLabel(
                "Pagando desde: " + cuenta.getNumeroCuenta() +
                        " | Saldo: " + cuenta.getMoneda() + " " + cuenta.getSaldoFormateado()
        );
        lblCuenta.setFont(new Font("Inter", Font.PLAIN, 15));
        lblCuenta.setForeground(TEXT_SECONDARY);
        lblCuenta.setAlignmentX(Component.LEFT_ALIGNMENT);

        // === FORMULARIO ===
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(new EmptyBorder(25, 0, 25, 0));
        formPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        comboServicio = createStyledComboBox(servicios);
        txtCodigo = createStyledTextField();
        txtMonto = createStyledTextField();

        formPanel.add(createInputPanel("Servicio", comboServicio));
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(createInputPanel("Código de Cliente", txtCodigo));
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(createInputPanel("Monto a Pagar", txtMonto));

        // === BOTONES ===
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnPagar = createPrimaryButton("Pagar Servicio");
        btnPagar.addActionListener(e -> ejecutarPago());

        JButton btnVolver = createSecondaryButton("Volver");
        btnVolver.addActionListener(e -> dashboard.mostrarDashboardHome());

        buttonPanel.add(btnPagar);
        buttonPanel.add(btnVolver);

        // AGREGAR TODO AL CARD
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(lblCuenta);
        card.add(formPanel);
        card.add(buttonPanel);

        // AGREGAR A LA PANTALLA
        add(card, BorderLayout.CENTER);
    }

    private void ejecutarPago() {
        try {
            String servicio = (String) comboServicio.getSelectedItem();
            String codigo = txtCodigo.getText().trim();
            BigDecimal monto = new BigDecimal(txtMonto.getText().trim());

            if (codigo.isEmpty() || monto.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Complete todos los campos con valores válidos.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (monto.compareTo(dashboard.getCuentaActual().getSaldo()) > 0) {
                JOptionPane.showMessageDialog(this,
                        "Saldo insuficiente.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    String.format("¿Confirmar pago de %s por %s %.2f?",
                            servicio, cuenta.getMoneda(), monto),
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) return;

            boolean ok = accountDAO.pagarServicio(cuenta.getId(), monto);

            if (ok) {
                Transaction t = new Transaction(
                        TipoTransaccion.PAGO_SERVICIO,
                        monto,
                        "Pago " + servicio + " - Cod: " + codigo
                );
                t.setCuentaOrigenId(cuenta.getId());
                transactionDAO.registrar(t);

                JOptionPane.showMessageDialog(this,
                        "Pago realizado con éxito.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);

                dashboard.actualizarDatos();
                dashboard.mostrarDashboardHome();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error al procesar el pago.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===================== ESTILOS OSCUROS ============================

    private JPanel createInputPanel(String label, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Inter", Font.BOLD, 14));
        lbl.setForeground(new Color(220, 225, 235)); // texto gris claro visible sobre fondo oscuro
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Ajuste de alineación para coincidir con los combos
        lbl.setBorder(new EmptyBorder(0, 2, 0, 0));

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(lbl);
        panel.add(Box.createVerticalStrut(8));
        panel.add(field);

        return panel;
    }

    private JTextField createStyledTextField() {
            JTextField f = new JTextField();
            f.setFont(new Font("Inter", Font.PLAIN, 15));
            f.setBackground(BACKGROUND);
            f.setForeground(TEXT_PRIMARY);
            f.setCaretColor(PRIMARY);
            f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 2, true),
                    new EmptyBorder(12, 15, 12, 15)
            ));
            f.setMaximumSize(new Dimension(500, 48));
            return f;
        }

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);

        combo.setFont(new Font("Inter", Font.PLAIN, 15));
        combo.setBackground(Color.WHITE);
        combo.setForeground(Color.BLACK);
        combo.setOpaque(true);

        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 2, true),
                new EmptyBorder(8, 10, 8, 10)
        ));

        combo.setMaximumSize(new Dimension(500, 48));
        combo.setPreferredSize(new Dimension(500, 48));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Render para que LOS ITEMS también sean negros sobre fondo blanco
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                lbl.setFont(new Font("Inter", Font.PLAIN, 15));

                if (isSelected) {
                    lbl.setBackground(new Color(230, 230, 230));  // gris suave
                    lbl.setForeground(Color.BLACK);
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(Color.BLACK);
                }

                return lbl;
            }
        });

        // Forzar popup blanco y letras negras
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", new Color(230, 230, 230));
        UIManager.put("ComboBox.selectionForeground", Color.BLACK);
        UIManager.put("ComboBox.foreground", Color.BLACK);

        UIManager.put("List.background", Color.WHITE);
        UIManager.put("List.foreground", Color.BLACK);

        return combo;
    }



    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, PRIMARY,
                        getWidth(), getHeight(), SECONDARY
                );
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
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
        btn.setPreferredSize(new Dimension(180, 48));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Inter", Font.BOLD, 15));
        btn.setForeground(TEXT_SECONDARY);  // ← Fix: ya no blanco
        btn.setBackground(CARD_BG);         // ← Fondo oscuro
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2, true),
                new EmptyBorder(12, 28, 12, 28)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 48));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        return btn;
    }


    class RoundedPanel extends JPanel {
        private final int radius;

        RoundedPanel(int r) { radius = r; setOpaque(false); }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
