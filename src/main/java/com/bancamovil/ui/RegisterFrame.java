package com.bancamovil.ui;

import com.bancamovil.dao.UserDAO;
import com.bancamovil.dao.AccountDAO;
import com.bancamovil.models.User;
import com.bancamovil.models.Account;
import com.bancamovil.models.Account.TipoCuenta;
import com.bancamovil.models.Account.Moneda;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List; 
import java.util.Random;

public class RegisterFrame extends JFrame {
    private UserDAO userDAO;
    private AccountDAO accountDAO;
    private LoginFrame loginFrame;
    
    private JTextField txtDni, txtNombre, txtApellido, txtEmail, txtTelefono;
    private JPasswordField txtPassword, txtConfirmPassword;

    private static final Color PRIMARY = new Color(99, 102, 241);
    private static final Color BACKGROUND = new Color(15, 23, 42); 
    private static final Color CARD_BG = new Color(30, 41, 59); 
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color BORDER = new Color(51, 65, 85);
    private static final Color SUCCESS = new Color(34, 197, 94); 
    
    private static final Color WINDOW_BACKGROUND_SOLID = new Color(20, 29, 46); 

    public RegisterFrame(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        this.userDAO = new UserDAO();
        this.accountDAO = new AccountDAO();
        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setTitle("Crear Cuenta - Banca Digital");
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;

        int windowWidth = Math.min(600, (int)(screenWidth * 0.40));
        int windowHeight = Math.min(900, (int)(screenHeight * 0.85));
        
        setSize(windowWidth, windowHeight);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setResizable(true);
        setMinimumSize(new Dimension(450, 600)); 
        
        getContentPane().setBackground(WINDOW_BACKGROUND_SOLID);

        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new BorderLayout());
        
        JPanel contentContainer = createContentPanel();
        
        JScrollPane scrollPane = new JScrollPane(contentContainer);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        scrollPane.setBackground(WINDOW_BACKGROUND_SOLID);
        scrollPane.getViewport().setBackground(WINDOW_BACKGROUND_SOLID);
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                revalidate();
                repaint();
            }
        });
    }
    
    private JPanel createContentPanel() {
        JPanel paddedWrapper = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.width = getParent() != null ? getParent().getWidth() : 550;
                return d;
            }
        };
        paddedWrapper.setOpaque(true);
        paddedWrapper.setBackground(WINDOW_BACKGROUND_SOLID); 
        
        paddedWrapper.setBorder(new EmptyBorder(30, 40, 30, 40));
        paddedWrapper.setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Header
        JLabel titleLabel = new JLabel("Crear Cuenta Nueva");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Complete el formulario para registrarse");
        subtitleLabel.setFont(new Font("Inter", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        headerPanel.add(subtitleLabel);
        
        contentPanel.add(headerPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Card
        RoundedPanel cardPanel = new RoundedPanel(20);
        cardPanel.setBackground(CARD_BG);
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        
        cardPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        cardPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        
        // Form fields
        cardPanel.add(createInputPanel("DNI (8 dígitos)", txtDni = createStyledTextField()));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        cardPanel.add(createInputPanel("Nombre", txtNombre = createStyledTextField()));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        cardPanel.add(createInputPanel("Apellido", txtApellido = createStyledTextField()));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        cardPanel.add(createInputPanel("Email", txtEmail = createStyledTextField()));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        cardPanel.add(createInputPanel("Teléfono (opcional)", txtTelefono = createStyledTextField()));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        cardPanel.add(createInputPanel("Contraseña", txtPassword = createStyledPasswordField()));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        cardPanel.add(createInputPanel("Confirmar Contraseña", txtConfirmPassword = createStyledPasswordField()));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Info box (Caja Verde Ajustada)
        JPanel infoBox = new JPanel();
        infoBox.setBackground(new Color(45, 55, 72));
        infoBox.setLayout(new BorderLayout()); 
        infoBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SUCCESS, 1, true),
            new EmptyBorder(12, 12, 12, 12)
        ));

        // JTextArea para el mensaje completo con ajuste de línea
        JTextArea infoText = new JTextArea("Se creará automáticamente una cuenta de AHORROS en SOLES");
        infoText.setEditable(false);
        infoText.setLineWrap(true); 
        infoText.setWrapStyleWord(true); 
        infoText.setFont(new Font("Inter", Font.PLAIN, 12));
        infoText.setForeground(SUCCESS);
        infoText.setBackground(new Color(45, 55, 72));
        infoText.setBorder(null); 
        
        // Usaremos BoxLayout para que el texto fluya verticalmente
        JPanel textWrapper = new JPanel();
        textWrapper.setLayout(new BoxLayout(textWrapper, BoxLayout.X_AXIS)); 
        textWrapper.setOpaque(false);
        
        JLabel checkIcon = new JLabel("✓"); 
        checkIcon.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        checkIcon.setForeground(SUCCESS);
        
        // Añadir el ícono y un pequeño espacio
        textWrapper.add(checkIcon);
        textWrapper.add(Box.createRigidArea(new Dimension(5, 0))); 
        
        // Añadir el JTextArea, que ahora puede expandir la altura de sus padres
        textWrapper.add(infoText);

        infoBox.add(textWrapper, BorderLayout.CENTER);
        
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, infoBox.getPreferredSize().height));

        cardPanel.add(infoBox);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Buttons
        JButton btnRegister = createPrimaryButton("Crear Cuenta");
        btnRegister.addActionListener(e -> register());

        JButton btnCancel = createSecondaryButton("Cancelar");
        btnCancel.addActionListener(e -> cancel());

        cardPanel.add(btnRegister);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        cardPanel.add(btnCancel);

        contentPanel.add(cardPanel);
        
        paddedWrapper.add(contentPanel, BorderLayout.CENTER);

        return paddedWrapper;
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
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(field);

        return panel;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Inter", Font.PLAIN, 14));
        field.setBackground(BACKGROUND);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 2, true),
            new EmptyBorder(10, 12, 10, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Inter", Font.PLAIN, 14));
        field.setBackground(BACKGROUND);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 2, true),
            new EmptyBorder(10, 12, 10, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return field;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(0, 0, PRIMARY, getWidth(), getHeight(), new Color(139, 92, 246));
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
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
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
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return btn;
    }

    private void register() {
        String dni = txtDni.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String email = txtEmail.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());
        
        if (dni.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Complete todos los campos obligatorios");
            return;
        }
        
        if (dni.length() != 8 || !dni.matches("\\d+")) {
            showError("El DNI debe tener exactamente 8 dígitos");
            return;
        }
        
        if (!email.contains("@")) {
            showError("Ingrese un email válido");
            return;
        }
        
        if (password.length() < 4) {
            showError("La contraseña debe tener al menos 4 caracteres");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showError("Las contraseñas no coinciden");
            return;
        }
        
        User existingUser = userDAO.obtenerPorDni(dni);
        if (existingUser != null) {
            showError("Ya existe un usuario registrado con este DNI");
            return;
        }
        
        User newUser = new User();
        newUser.setDni(dni);
        newUser.setNombre(nombre);
        newUser.setApellido(apellido);
        newUser.setEmail(email);
        newUser.setTelefono(telefono);
        
        if (userDAO.registrar(newUser, password)) {
            String numeroCuenta = generarNumeroCuenta();
            
            Account nuevaCuenta = new Account();
            nuevaCuenta.setUsuarioId(newUser.getId());
            nuevaCuenta.setNumeroCuenta(numeroCuenta);
            nuevaCuenta.setTipoCuenta(TipoCuenta.AHORROS);
            nuevaCuenta.setSaldo(BigDecimal.ZERO);
            nuevaCuenta.setMoneda(Moneda.PEN);
            
            if (accountDAO.crearCuenta(nuevaCuenta)) {
                showSuccess("¡Registro exitoso!\n\nUsuario: " + newUser.getNombreCompleto() + 
                            "\nCuenta: " + numeroCuenta + "\nTipo: Ahorros en Soles");
                
                // === CONEXIÓN: Abrir DashboardFrame y cerrar la ventana actual ===
                List<Account> cuentas = accountDAO.obtenerCuentasPorUsuario(newUser.getId());
                new DashboardFrame(newUser, cuentas); 
                dispose();
            } else {
                showWarning("Usuario creado pero error al crear cuenta.\nContacte al administrador.");
            }
        } else {
            showError("Error al registrar usuario");
        }
    }

    private String generarNumeroCuenta() {
        Random random = new Random();
        String banco = "191";
        String cuenta = String.format("%08d", random.nextInt(100000000));
        String verificador = String.valueOf(random.nextInt(10));
        String tipo = "01";
        return banco + "-" + cuenta + "-" + verificador + "-" + tipo;
    }

    private void cancel() {
        loginFrame.setVisible(true);
        dispose();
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

    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            
            // Gradiente de fondo
            GradientPaint gradient = new GradientPaint(0, 0, BACKGROUND, 0, getHeight(), new Color(30, 41, 59));
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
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