package com.bancamovil.ui;

import com.bancamovil.dao.AccountDAO;
import com.bancamovil.dao.CardDAO;
import com.bancamovil.models.Account;
import com.bancamovil.models.Card;
import com.bancamovil.models.User;
import com.bancamovil.utils.CardUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class NewCardPanel extends JPanel {
    private DashboardFrame dashboard;
    private User user;
    private AccountDAO accountDAO;
    private CardDAO cardDAO;

    private JComboBox<String> comboTipoTarjeta;
    private JComboBox<String> comboRed;
    private JComboBox<Account> comboCuentas;
    private JCheckBox checkVincularCuenta;
    private JTextField txtLimiteCredito;
    private JPanel limitePanel;

    // Colores
    private static final Color BG_PRIMARY = new Color(15, 23, 42);
    private static final Color BG_CARD = new Color(51, 65, 85);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color ACCENT_PURPLE = new Color(139, 92, 246);
    private static final Color ACCENT_PURPLE_HOVER = new Color(124, 58, 237);
    private static final Color INPUT_BG = new Color(30, 41, 59);
    private static final Color INPUT_BORDER = new Color(71, 85, 105);
    private static final Color CANCEL_BG = new Color(71, 85, 105);
    private static final Color SUCCESS = new Color(34, 197, 94);

    public NewCardPanel(DashboardFrame dashboard, User user) {
        this.dashboard = dashboard;
        this.user = user;
        this.accountDAO = new AccountDAO();
        this.cardDAO = new CardDAO();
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

        JLabel iconLabel = new JLabel("💳");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));

        JLabel titleLabel = new JLabel("Solicitar Nueva Tarjeta");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_PRIMARY);

        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);

        // Info box
        JPanel infoBox = new JPanel();
        infoBox.setBackground(new Color(45, 55, 72));
        infoBox.setLayout(new BorderLayout());
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SUCCESS, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel infoText = new JLabel("<html>✓ La tarjeta será generada instantáneamente<br>" +
                "✓ Tarjetas de débito deben estar vinculadas a una cuenta<br>" +
                "✓ Tarjetas de crédito pueden ser independientes</html>");
        infoText.setFont(new Font("Inter", Font.PLAIN, 12));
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

        // Tipo de tarjeta
        String[] tiposTarjeta = {"DEBITO", "CREDITO"};
        comboTipoTarjeta = createStyledComboBox(tiposTarjeta);
        comboTipoTarjeta.addActionListener(e -> actualizarFormulario());

        // Red de tarjeta
        String[] redesTarjeta = {"VISA", "MASTERCARD"};
        comboRed = createStyledComboBox(redesTarjeta);

        // Cargar cuentas del usuario
        List<Account> cuentas = accountDAO.obtenerCuentasPorUsuario(user.getId());
        comboCuentas = new JComboBox<>();
        comboCuentas.setFont(new Font("Inter", Font.PLAIN, 15));
        comboCuentas.setBackground(INPUT_BG);
        comboCuentas.setForeground(Color.BLACK);
        comboCuentas.setBorder(new EmptyBorder(8, 10, 8, 10));
        comboCuentas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        for (Account cuenta : cuentas) {
            comboCuentas.addItem(cuenta);
        }

        comboCuentas.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setForeground(Color.BLACK);
                if (isSelected) setBackground(new Color(230, 230, 230));
                return this;
            }
        });

        // Checkbox
        checkVincularCuenta = new JCheckBox("Vincular a una cuenta");
        checkVincularCuenta.setFont(new Font("Inter", Font.PLAIN, 14));
        checkVincularCuenta.setForeground(Color.BLACK);
        checkVincularCuenta.setOpaque(false);
        checkVincularCuenta.setVisible(false);
        checkVincularCuenta.addActionListener(e -> comboCuentas.setEnabled(checkVincularCuenta.isSelected()));

        // Límite de crédito
        txtLimiteCredito = createStyledTextField();
        txtLimiteCredito.setBackground(Color.WHITE);
        txtLimiteCredito.setForeground(Color.BLACK);
        txtLimiteCredito.setCaretColor(Color.BLACK);
        txtLimiteCredito.setVisible(false);

        JPanel tipoPanel = createInputPanel("Tipo de Tarjeta", comboTipoTarjeta);
        JPanel redPanel = createInputPanel("Red de Pago", comboRed);
        JPanel cuentaPanel = createInputPanel("Cuenta a Vincular", comboCuentas);
        limitePanel = createInputPanel("Límite de Crédito (opcional)", txtLimiteCredito);

        tipoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        redPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cuentaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        limitePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formCard.add(tipoPanel);
        formCard.add(Box.createRigidArea(new Dimension(0, 20)));
        formCard.add(redPanel);
        formCard.add(Box.createRigidArea(new Dimension(0, 20)));
        formCard.add(checkVincularCuenta);
        formCard.add(Box.createRigidArea(new Dimension(0, 10)));
        formCard.add(cuentaPanel);
        formCard.add(Box.createRigidArea(new Dimension(0, 20)));
        formCard.add(limitePanel);

        // Botones
        JButton btnSolicitar = createPrimaryButton("Generar Tarjeta", "✓");
        btnSolicitar.addActionListener(e -> solicitarTarjeta());

        JButton btnCancelar = createSecondaryButton("Cancelar", "✕");
        btnCancelar.addActionListener(e -> dashboard.mostrarDashboardHome());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.add(btnSolicitar);
        buttonPanel.add(btnCancelar);

        // Agregar componentes
        add(headerPanel);
        add(Box.createRigidArea(new Dimension(0, 20)));
        add(infoBox);
        add(Box.createRigidArea(new Dimension(0, 25)));
        add(formCard);
        add(Box.createRigidArea(new Dimension(0, 30)));
        add(buttonPanel);
        add(Box.createVerticalGlue());

        actualizarFormulario();
    }

    // ✅ CORRECTO: método separado y visible
    private void solicitarTarjeta() {
        try {
            String tipoTarjeta = (String) comboTipoTarjeta.getSelectedItem();
            String red = (String) comboRed.getSelectedItem();
            boolean esDebito = "DEBITO".equals(tipoTarjeta);

            if (esDebito && comboCuentas.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this,
                        "Debe seleccionar una cuenta para vincular la tarjeta de débito.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!esDebito && checkVincularCuenta.isSelected() && comboCuentas.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this,
                        "Debe seleccionar una cuenta para vincular.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String mensaje = "¿Confirma la solicitud de una tarjeta de " + tipoTarjeta + " " + red + "?";
            int confirmacion = JOptionPane.showConfirmDialog(this, mensaje,
                    "Confirmar Solicitud", JOptionPane.YES_NO_OPTION);

            if (confirmacion != JOptionPane.YES_OPTION) return;

            Card nuevaTarjeta = new Card();

            String numeroTarjeta;
            do {
                numeroTarjeta = CardUtils.generarNumeroTarjeta(red, null);
            } while (cardDAO.existeNumeroTarjeta(numeroTarjeta));

            nuevaTarjeta.setNumeroTarjeta(numeroTarjeta);
            nuevaTarjeta.setTipoTarjeta(Card.TipoTarjeta.valueOf(tipoTarjeta));
            nuevaTarjeta.setNombreTitular(user.getNombreCompleto().toUpperCase());
            nuevaTarjeta.setFechaVencimiento(CardUtils.generarFechaVencimiento());
            nuevaTarjeta.setCvv(CardUtils.generarCVV());
            nuevaTarjeta.setActiva(true);

            if (esDebito || checkVincularCuenta.isSelected()) {
                Account cuentaSeleccionada = (Account) comboCuentas.getSelectedItem();
                nuevaTarjeta.setCuentaId(cuentaSeleccionada.getId());
            } else {
                nuevaTarjeta.setCuentaId(null);
            }

            if (!esDebito) {
                String limiteStr = txtLimiteCredito.getText().trim();
                if (!limiteStr.isEmpty()) {
                    nuevaTarjeta.setLimiteCredito(new BigDecimal(limiteStr));
                } else {
                    nuevaTarjeta.setLimiteCredito(new BigDecimal("5000.00"));
                }
            } else {
                nuevaTarjeta.setLimiteCredito(null);
            }

            if (cardDAO.crearTarjeta(nuevaTarjeta)) {
                String mensajeExito = String.format(
                        "¡Tarjeta generada exitosamente!\n\n" +
                                "Tipo: %s %s\n" +
                                "Número: %s\n" +
                                "Titular: %s\n" +
                                "Vencimiento: %s\n" +
                                "CVV: %s",
                        tipoTarjeta, red,
                        CardUtils.formatearNumeroTarjeta(numeroTarjeta),
                        nuevaTarjeta.getNombreTitular(),
                        nuevaTarjeta.getFechaFormateada(),
                        nuevaTarjeta.getCvv()
                );

                JOptionPane.showMessageDialog(this, mensajeExito,
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);

                dashboard.mostrarDashboardHome();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error al generar la tarjeta. Intente nuevamente.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "El límite de crédito debe ser un número válido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void actualizarFormulario() {
        String tipoSeleccionado = (String) comboTipoTarjeta.getSelectedItem();
        boolean esDebito = "DEBITO".equals(tipoSeleccionado);

        checkVincularCuenta.setVisible(!esDebito);
        txtLimiteCredito.setVisible(!esDebito);
        limitePanel.setVisible(!esDebito);

        if (esDebito) {
            comboCuentas.setEnabled(true);
            checkVincularCuenta.setSelected(true);
        } else {
            comboCuentas.setEnabled(checkVincularCuenta.isSelected());
        }

        revalidate();
        repaint();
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

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Inter", Font.PLAIN, 15));
        field.setBackground(INPUT_BG);
        field.setForeground(Color.BLACK);
        field.setCaretColor(Color.BLACK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1, true),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        return field;
    }

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("Inter", Font.PLAIN, 15));
        combo.setBackground(INPUT_BG);
        combo.setForeground(Color.BLACK);
        combo.setBorder(new EmptyBorder(8, 10, 8, 10));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        return combo;
    }

    private JButton createPrimaryButton(String text, String icon) {
        JButton btn = new JButton(icon + " " + text);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT_PURPLE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 28, 12, 28));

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
