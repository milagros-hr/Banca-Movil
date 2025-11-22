package com.bancamovil.ui;

import com.bancamovil.dao.AccountDAO;
import com.bancamovil.models.Account;
import com.bancamovil.models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Random;

public class NewAccountPanel extends JPanel {
    private DashboardFrame dashboard;
    private User user;
    private AccountDAO accountDAO;

    private JComboBox<String> comboTipoCuenta;
    private JComboBox<String> comboMoneda;

    // Colores
    private static final Color BG_PRIMARY = new Color(15, 23, 42);
    private static final Color BG_SECONDARY = new Color(30, 41, 59);
    private static final Color BG_CARD = new Color(51, 65, 85);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color ACCENT_BLUE = new Color(59, 130, 246);
    private static final Color ACCENT_BLUE_HOVER = new Color(37, 99, 235);
    private static final Color INPUT_BG = new Color(30, 41, 59);
    private static final Color INPUT_BORDER = new Color(71, 85, 105);
    private static final Color CANCEL_BG = new Color(71, 85, 105);
    private static final Color SUCCESS = new Color(34, 197, 94);

    public NewAccountPanel(DashboardFrame dashboard, User user) {
        this.dashboard = dashboard;
        this.user = user;
        this.accountDAO = new AccountDAO();
        initComponents();
    }

    private void initComponents() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(BG_PRIMARY);
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel iconLabel = new JLabel("🏦");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));

        JLabel titleLabel = new JLabel("Crear Nueva Cuenta");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_PRIMARY);

        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);

        // Info del usuario
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(BG_SECONDARY);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                new EmptyBorder(15, 20, 15, 20)
        ));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel lblUsuarioTitle = new JLabel("Titular de la cuenta");
        lblUsuarioTitle.setFont(new Font("Inter", Font.PLAIN, 12));
        lblUsuarioTitle.setForeground(TEXT_SECONDARY);

        JLabel lblUsuarioNombre = new JLabel(user.getNombreCompleto());
        lblUsuarioNombre.setFont(new Font("Inter", Font.BOLD, 16));
        lblUsuarioNombre.setForeground(TEXT_PRIMARY);

        JLabel lblUsuarioDni = new JLabel("DNI: " + user.getDni());
        lblUsuarioDni.setFont(new Font("Inter", Font.PLAIN, 14));
        lblUsuarioDni.setForeground(TEXT_SECONDARY);

        JPanel infoContent = new JPanel();
        infoContent.setLayout(new BoxLayout(infoContent, BoxLayout.Y_AXIS));
        infoContent.setOpaque(false);
        infoContent.add(lblUsuarioTitle);
        infoContent.add(Box.createRigidArea(new Dimension(0, 5)));
        infoContent.add(lblUsuarioNombre);
        infoContent.add(Box.createRigidArea(new Dimension(0, 5)));
        infoContent.add(lblUsuarioDni);

        infoPanel.add(infoContent, BorderLayout.CENTER);

        // Info box
        JPanel infoBox = new JPanel();
        infoBox.setBackground(new Color(45, 55, 72));
        infoBox.setLayout(new BorderLayout());
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SUCCESS, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JLabel infoText = new JLabel("<html><b>Información importante:</b><br>" +
                "• La cuenta se creará con saldo inicial de S/. 0.00<br>" +
                "• El número de cuenta se generará automáticamente<br>" +
                "• Puede elegir el tipo de cuenta y la moneda<br>" +
                "• AHORROS: Para ahorro personal<br>" +
                "• CORRIENTE: Para movimientos frecuentes<br>" +
                "• CTS: Para compensación por tiempo de servicio</html>");
        infoText.setFont(new Font("Inter", Font.PLAIN, 11));
        infoText.setForeground(SUCCESS);
        infoBox.add(infoText, BorderLayout.CENTER);

        // Formulario
        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(BG_CARD);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                new EmptyBorder(30, 30, 30, 30)
        ));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Tipo de cuenta
        String[] tiposCuenta = {"AHORROS", "CORRIENTE", "CTS"};
        comboTipoCuenta = createStyledComboBox(tiposCuenta);

        // Moneda
        String[] monedas = {"PEN", "USD"};
        comboMoneda = createStyledComboBox(monedas);

        JPanel tipoPanel = createInputPanel("Tipo de Cuenta", comboTipoCuenta);
        JPanel monedaPanel = createInputPanel("Moneda", comboMoneda);

        tipoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        monedaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formCard.add(tipoPanel);
        formCard.add(Box.createRigidArea(new Dimension(0, 20)));
        formCard.add(monedaPanel);

        // Botones
        JButton btnCrear = createPrimaryButton("Crear Cuenta", "✓");
        btnCrear.addActionListener(e -> crearCuenta());

        JButton btnCancelar = createSecondaryButton("Cancelar", "✕");
        btnCancelar.addActionListener(e -> dashboard.mostrarDashboardHome());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.add(btnCrear);
        buttonPanel.add(btnCancelar);

        // Agregar componentes
        add(headerPanel);
        add(Box.createRigidArea(new Dimension(0, 20)));
        add(infoPanel);
        add(Box.createRigidArea(new Dimension(0, 20)));
        add(infoBox);
        add(Box.createRigidArea(new Dimension(0, 25)));
        add(formCard);
        add(Box.createRigidArea(new Dimension(0, 30)));
        add(buttonPanel);
        add(Box.createVerticalGlue());
    }

    private void crearCuenta() {
        try {
            String tipoCuenta = (String) comboTipoCuenta.getSelectedItem();
            String moneda = (String) comboMoneda.getSelectedItem();

            String mensaje = String.format(
                    "¿Confirma la creación de una cuenta de tipo %s en %s?\n\n" +
                            "Titular: %s\n" +
                            "Saldo inicial: %s 0.00",
                    tipoCuenta, moneda,
                    user.getNombreCompleto(),
                    moneda.equals("PEN") ? "S/." : "$"
            );

            int confirmacion = JOptionPane.showConfirmDialog(this, mensaje,
                    "Confirmar Creación de Cuenta", JOptionPane.YES_NO_OPTION);

            if (confirmacion != JOptionPane.YES_OPTION) return;

            // Generar número único
            String numeroCuenta;
            do {
                numeroCuenta = generarNumeroCuenta();
            } while (accountDAO.obtenerPorNumero(numeroCuenta) != null);

            Account nuevaCuenta = new Account();
            nuevaCuenta.setUsuarioId(user.getId());
            nuevaCuenta.setNumeroCuenta(numeroCuenta);
            nuevaCuenta.setTipoCuenta(Account.TipoCuenta.valueOf(tipoCuenta));
            nuevaCuenta.setSaldo(BigDecimal.ZERO);
            nuevaCuenta.setMoneda(Account.Moneda.valueOf(moneda));

            if (accountDAO.crearCuenta(nuevaCuenta)) {
                String mensajeExito = String.format(
                        "¡Cuenta creada exitosamente!\n\n" +
                                "Número de cuenta: %s\n" +
                                "Tipo: %s\n" +
                                "Moneda: %s\n" +
                                "Saldo inicial: %s 0.00",
                        numeroCuenta, tipoCuenta, moneda,
                        moneda.equals("PEN") ? "S/." : "$"
                );

                JOptionPane.showMessageDialog(this, mensajeExito,
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);

                dashboard.actualizarDatos();
                dashboard.mostrarDashboardHome();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error al crear la cuenta. Intente nuevamente.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String generarNumeroCuenta() {
        Random random = new Random();
        String banco = "191";
        String cuenta = String.format("%08d", random.nextInt(100000000));
        String verificador = String.valueOf(random.nextInt(10));

        String tipo = "01";
        String tipoCuenta = (String) comboTipoCuenta.getSelectedItem();
        if ("CORRIENTE".equals(tipoCuenta)) tipo = "02";
        else if ("CTS".equals(tipoCuenta)) tipo = "03";

        return banco + "-" + cuenta + "-" + verificador + "-" + tipo;
    }

    private JPanel createInputPanel(String label, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Inter", Font.BOLD, 13));
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        panel.add(lbl);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(field);

        return panel;
    }

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("Inter", Font.PLAIN, 15));
        combo.setBackground(Color.WHITE); // Fondo blanco
        combo.setForeground(Color.BLACK); // Texto negro
        combo.setBorder(new EmptyBorder(8, 10, 8, 10));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);

        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setForeground(Color.BLACK);
                if (isSelected) setBackground(new Color(230, 230, 230));
                return this;
            }
        });
        return combo;
    }

    private JButton createPrimaryButton(String text, String icon) {
        JButton btn = new JButton(icon + " " + text);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT_BLUE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 28, 12, 28));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_BLUE_HOVER);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_BLUE);
            }
        });

        return btn;
    }

    private JButton createSecondaryButton(String text, String icon) {
        JButton btn = new JButton(icon + " " + text);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(CANCEL_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 28, 12, 28));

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
