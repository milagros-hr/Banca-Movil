package com.bancamovil.ui;

import com.bancamovil.dao.UserDAO;
import com.bancamovil.models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RecoverPasswordFrame extends JFrame {

    private UserDAO userDAO = new UserDAO();
    private JTextField txtDni;
    private JTextField txtEmail;

    // Colores base del sistema
    private static final Color BACKGROUND = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color BORDER = new Color(51, 65, 85);
    private static final Color PRIMARY = new Color(99, 102, 241);
    private static final Color SECONDARY = new Color(139, 92, 246);

    public RecoverPasswordFrame() {
        setTitle("Recuperar Contraseña - Banca Digital");
        setSize(500, 450); // ⬅️ Mejor tamaño inicial
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();
        setVisible(true);
    }

    private void initUI() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Card principal
        RoundedPanel card = new RoundedPanel(22);
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(30, 30, 30, 30));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Recuperar contraseña");
        title.setFont(new Font("Inter", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        txtDni = createStyledTextField();
        txtEmail = createStyledTextField();

        card.add(createInputPanel("DNI registrado", txtDni));
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(createInputPanel("Email registrado", txtEmail));
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        // BOTÓN VALIDAR DATOS
        JButton btnValidate = createPrimaryButton("Validar datos");
        btnValidate.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnValidate.addActionListener(e -> validarDatos());

        // BOTÓN CANCELAR (tamaño igual que btnValidate)
        JButton btnCancel = new JButton("Cancelar");
        btnCancel.setFont(new Font("Inter", Font.BOLD, 14));
        btnCancel.setForeground(TEXT_SECONDARY);
        btnCancel.setBackground(BACKGROUND);
        btnCancel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 2, true),
                new EmptyBorder(12, 15, 12, 15)
        ));
        btnCancel.setFocusPainted(false);
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ⬅️ Se iguala tamaño EXACTO al botón de validar
        Dimension btnSize = new Dimension(Integer.MAX_VALUE, 48);
        btnValidate.setMaximumSize(btnSize);
        btnCancel.setMaximumSize(btnSize);

        btnCancel.addActionListener(e -> dispose());

        card.add(btnValidate);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(btnCancel);

        content.add(card, BorderLayout.CENTER);
        add(content);
    }

    private void validarDatos() {
        String dni = txtDni.getText().trim();
        String email = txtEmail.getText().trim();

        if (dni.isEmpty() || email.isEmpty()) {
            showError("Complete todos los campos.");
            return;
        }

        if (!dni.matches("\\d{8}")) {
            showError("El DNI debe tener 8 dígitos numéricos.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showError("Ingrese un email válido.");
            return;
        }

        User u1 = userDAO.obtenerPorDni(dni);
        if (u1 == null) {
            showError("No existe un usuario con ese DNI.");
            return;
        }

        User u2 = userDAO.obtenerPorEmail(email);
        if (u2 == null) {
            showError("No existe un usuario con ese email.");
            return;
        }

        if (u1.getId() != u2.getId()) {
            showError("El DNI y el email no corresponden al mismo usuario.");
            return;
        }

        ResetPasswordDialog dialog = new ResetPasswordDialog(this, u1.getId());
        dialog.setVisible(true);

        if (dialog.isPasswordUpdated()) {
            JOptionPane.showMessageDialog(this,
                    "Contraseña restablecida correctamente.",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }
    }

    private JPanel createInputPanel(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Inter", Font.BOLD, 14));
        lbl.setForeground(TEXT_SECONDARY);

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        p.add(lbl);
        p.add(Box.createRigidArea(new Dimension(0, 8)));
        p.add(field);
        return p;
    }

    private JTextField createStyledTextField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Inter", Font.PLAIN, 15));
        f.setBackground(BACKGROUND);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(PRIMARY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 2, true),
                new EmptyBorder(12, 15, 12, 15)
        ));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return f;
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
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return btn;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    class RoundedPanel extends JPanel {
        private int radius;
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
