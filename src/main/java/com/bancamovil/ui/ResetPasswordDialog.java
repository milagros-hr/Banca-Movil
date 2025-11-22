package com.bancamovil.ui;

import com.bancamovil.dao.UserDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ResetPasswordDialog extends JDialog {

    private int userId;
    private UserDAO userDAO = new UserDAO();

    private JPasswordField txtNew;
    private JPasswordField txtConfirm;
    private boolean updated = false;

    private static final Color BACKGROUND = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color BORDER = new Color(51, 65, 85);

    public ResetPasswordDialog(Window owner, int userId) {
    super(owner, "Restablecer contraseña", ModalityType.APPLICATION_MODAL);
    this.userId = userId;

    setResizable(true); // ⬅️ AHORA LA VENTANA PUEDE AGRANDARSE

    initUI();

    pack(); // ⬅️ SE AJUSTA AL TAMAÑO REAL DEL CONTENIDO (card)
    setLocationRelativeTo(owner);
    }


    private void initUI() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        RoundedPanel card = new RoundedPanel(20);
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(25, 25, 25, 25));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Restablecer contraseña");
        title.setFont(new Font("Inter", Font.BOLD, 18));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 15)));

        txtNew = createPasswordField();
        txtConfirm = createPasswordField();

        card.add(createInputPanel("Nueva contraseña", txtNew));
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(createInputPanel("Confirmar contraseña", txtConfirm));
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton btnChange = createPrimaryButton("Cambiar contraseña");
        btnChange.addActionListener(e -> cambiar());

        card.add(btnChange);

        content.add(card, BorderLayout.CENTER);
        add(content);
    }

    private void cambiar() {
        String p1 = new String(txtNew.getPassword());
        String p2 = new String(txtConfirm.getPassword());

        if (p1.isEmpty() || p2.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (p1.length() < 6) {
            JOptionPane.showMessageDialog(this, "La contraseña debe tener mínimo 6 caracteres", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!p1.equals(p2)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (userDAO.actualizarPassword(userId, p1)) {
            updated = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error de conexión al actualizar", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isPasswordUpdated() {
        return updated;
    }

    // Helpers visuales

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Inter", Font.PLAIN, 15));
        field.setBackground(BACKGROUND);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(new Color(99,102,241));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 2, true),
                new EmptyBorder(12, 15, 12, 15)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return field;
    }

    private JPanel createInputPanel(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Inter", Font.BOLD, 14));
        lbl.setForeground(TEXT_SECONDARY);

        p.add(lbl);
        p.add(Box.createRigidArea(new Dimension(0, 8)));
        p.add(field);

        return p;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0,
                        new Color(99,102,241), getWidth(), getHeight(),
                        new Color(139,92,246));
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
