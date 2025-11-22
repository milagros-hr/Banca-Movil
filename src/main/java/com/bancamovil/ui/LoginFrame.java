package com.bancamovil.ui;

import com.bancamovil.dao.AccountDAO;
import com.bancamovil.dao.UserDAO;
import com.bancamovil.models.Account;
import com.bancamovil.models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class LoginFrame extends JFrame {
    private UserDAO userDAO;
    private AccountDAO accountDAO;
    private JTextField txtDni;
    private JPasswordField txtPassword;

    // Colores
    private static final Color PRIMARY = new Color(99, 102, 241);
    private static final Color SECONDARY = new Color(139, 92, 246);
    private static final Color BACKGROUND = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color NEW_BACKGROUND_COLOR = new Color(255, 255, 255);
    private static final Color NEW_TEXT_PRIMARY = new Color(30, 41, 59);
    private static final Color NEW_TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color BORDER = new Color(51, 65, 85);

    public LoginFrame() {
        this.userDAO = new UserDAO();
        this.accountDAO = new AccountDAO();
        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setTitle("Banca Digital");
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;
        
        int windowWidth = Math.min(1000, (int)(screenWidth * 0.7));
        int windowHeight = Math.min(700, (int)(screenHeight * 0.8));
        
        setSize(windowWidth, windowHeight);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setResizable(true);
        setMinimumSize(new Dimension(700, 550));
        
        JPanel contentPanel = createContentPanel();
        
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane);
        
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                revalidate();
                repaint();
            }
        });
        
        txtPassword.addActionListener(e -> login());
    }

    private JPanel createContentPanel() {
        JPanel mainPanel = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.width = Math.max(d.width, getParent() != null ? getParent().getWidth() : 500);
                return d;
            }
        };
        mainPanel.setBackground(NEW_BACKGROUND_COLOR);
        mainPanel.setLayout(new BorderLayout());
        
        int horizontalPadding = Math.max(20, Math.min(50, getWidth() / 10));
        mainPanel.setBorder(new EmptyBorder(40, horizontalPadding, 40, horizontalPadding));

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 10, 0, 10);
        
        JPanel headerPanel = createHeaderPanel();
        JPanel cardPanel = createCardPanel();
        
        // Columna izquierda - Header (Centrado vertical)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        centerPanel.add(headerPanel, gbc);
        
        // Columna derecha - Card de login
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.CENTER;
        centerPanel.add(cardPanel, gbc);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
    
        JLabel lblFooter = new JLabel("Seguro y encriptado • © 2025 Banca Digital");
        lblFooter.setFont(new Font("Inter", Font.PLAIN, 11));
        lblFooter.setForeground(NEW_TEXT_SECONDARY);
        lblFooter.setHorizontalAlignment(SwingConstants.CENTER);
        lblFooter.setBorder(new EmptyBorder(20, 0, 10, 0));
        mainPanel.add(lblFooter, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        int iconSize = Math.max(48, Math.min(64, getWidth() / 8));
        JLabel iconLabel = new JLabel("🏦");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, iconSize));
        iconLabel.setForeground(NEW_TEXT_PRIMARY);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        int titleSize = Math.max(24, Math.min(32, getWidth() / 15));
        JLabel titleLabel = new JLabel("Banca Digital");
        titleLabel.setFont(new Font("Inter", Font.BOLD, titleSize));
        titleLabel.setForeground(NEW_TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Ingresa a tu cuenta de forma segura");
        subtitleLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        subtitleLabel.setForeground(NEW_TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(iconLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(subtitleLabel);

        return panel;
    }

    private JPanel createCardPanel() {
        RoundedPanel cardPanel = new RoundedPanel(20);
        cardPanel.setBackground(CARD_BG);
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));

        int cardPadding = Math.max(20, Math.min(30, getWidth() / 20));
        cardPanel.setBorder(new EmptyBorder(cardPadding, cardPadding, cardPadding, cardPadding));

        int maxCardWidth = Math.min(400, (int)(getWidth() * 0.45));
        cardPanel.setMaximumSize(new Dimension(maxCardWidth, Integer.MAX_VALUE));
        cardPanel.setPreferredSize(new Dimension(maxCardWidth, 480));

        JLabel cardTitle = new JLabel("Iniciar Sesión");
        cardTitle.setFont(new Font("Inter", Font.BOLD, 20));
        cardTitle.setForeground(TEXT_PRIMARY);
        cardTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dniPanel = createInputPanel("DNI", txtDni = createStyledTextField());
        JPanel passPanel = createInputPanel("Contraseña", txtPassword = createStyledPasswordField());

        JButton btnLogin = createPrimaryButton("Iniciar Sesión");
        btnLogin.addActionListener(e -> login());

        JPanel separatorPanel = createSeparator();

        JButton btnRegister = createSecondaryButton("Crear nueva cuenta");
        btnRegister.addActionListener(e -> openRegister());

        // 🔵 NUEVO: Botón "¿Olvidaste tu contraseña?"
        JButton btnForgot = new JButton("¿Olvidaste tu contraseña?");
        btnForgot.setBorder(null);
        btnForgot.setContentAreaFilled(false);
        btnForgot.setForeground(TEXT_SECONDARY);
        btnForgot.setFont(new Font("Inter", Font.PLAIN, 12));
        btnForgot.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnForgot.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnForgot.addActionListener(e -> {
            new RecoverPasswordFrame();
        });

        // --- Armado visual ---
        cardPanel.add(cardTitle);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        cardPanel.add(dniPanel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        cardPanel.add(passPanel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        cardPanel.add(btnForgot); // <-- Aquí va el nuevo botón

        cardPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        cardPanel.add(btnLogin);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        cardPanel.add(separatorPanel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        cardPanel.add(btnRegister);
        cardPanel.add(Box.createVerticalGlue());

        return cardPanel;
    }


    private JPanel createInputPanel(String label, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblField = new JLabel(label);
        lblField.setFont(new Font("Inter", Font.BOLD, 13));
        lblField.setForeground(TEXT_SECONDARY);
        lblField.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        panel.add(lblField);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(field);

        return panel;
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Inter", Font.PLAIN, 15));
        field.setBackground(BACKGROUND);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 2, true),
            new EmptyBorder(12, 15, 12, 15)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Inter", Font.PLAIN, 15));
        field.setBackground(BACKGROUND);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 2, true),
            new EmptyBorder(12, 15, 12, 15)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return field;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(0, 0, PRIMARY, getWidth(), getHeight(), SECONDARY);
                g2.setPaint(gradient);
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
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setForeground(TEXT_SECONDARY);
        btn.setBackground(BACKGROUND);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 2, true),
            new EmptyBorder(12, 15, 12, 15)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        return btn;
    }

    private JPanel createSeparator() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel orLabel = new JLabel("  o  ");
        orLabel.setForeground(TEXT_SECONDARY);
        orLabel.setFont(new Font("Inter", Font.PLAIN, 12));
        orLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        JSeparator leftLine = new JSeparator(SwingConstants.HORIZONTAL);
        leftLine.setForeground(BORDER);
        
        JSeparator rightLine = new JSeparator(SwingConstants.HORIZONTAL);
        rightLine.setForeground(BORDER);

        panel.add(leftLine);
        panel.add(orLabel);
        panel.add(rightLine);

        return panel;
    }

    private void login() {
        String dni = txtDni.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (dni.isEmpty() || password.isEmpty()) {
            showError("Complete todos los campos");
            return;
        }

        if (dni.length() != 8 || !dni.matches("\\d+")) {
            showError("El DNI debe tener 8 dígitos numéricos");
            return;
        }

        User user = userDAO.autenticar(dni, password);
        if (user != null) {
            List<Account> cuentas = accountDAO.obtenerCuentasPorUsuario(user.getId());

            if (cuentas.isEmpty()) {
                showWarning("No tienes cuentas asociadas. Contacta con un administrador.");
                return;
            }

            showSuccess("¡Bienvenido, " + user.getNombreCompleto() + "!");
            new DashboardFrame(user, cuentas); 
            dispose();
        } else {
            showError("DNI o contraseña incorrectos");
            txtPassword.setText("");
        }
    }

    // ✅ CORREGIDO: Método que abre RegisterFrame
    private void openRegister() {
        new RegisterFrame(this); // Abre la ventana de registro
        setVisible(false); // Oculta el login mientras se registra
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Advertencia", JOptionPane.WARNING_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    class RoundedPanel extends JPanel {
        private int cornerRadius;

        public RoundedPanel(int radius) {
            super();
            this.cornerRadius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}