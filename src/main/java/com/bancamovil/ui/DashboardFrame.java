package com.bancamovil.ui;

import com.bancamovil.dao.AccountDAO;
import com.bancamovil.models.Account;
import com.bancamovil.models.User;
import com.bancamovil.services.TransactionService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class DashboardFrame extends JFrame {

    private User user;
    private List<Account> cuentas;
    private Account cuentaActual;

    private final TransactionService transactionService = new TransactionService();
    private final AccountDAO accountDAO = new AccountDAO();  

    private JPanel mainContentPanel;
    private JPanel contentWrapperPanel;
    private JPanel accountInfoPanel; // Panel de saldo y cuenta
    private JPanel topHeaderPanel; // Panel con "Bienvenido" y "Cerrar sesión"
    private JPanel bottomButtonsPanel; // Panel con los botones inferiores

    private JLabel lblSaldo;
    private JComboBox<Account> comboCuentas;

    private static final Color PRIMARY_BG = new Color(240, 248, 255);
    private static final Color DARK_BG = new Color(15, 23, 42);
    private static final Color SUCCESS = new Color(34, 197, 94);
    private static final Color MENU_BG = new Color(30, 41, 59);

    public DashboardFrame(User user, List<Account> cuentas) {

        this.user = user;
        this.cuentas = (cuentas == null || cuentas.isEmpty())
                ? accountDAO.obtenerCuentasPorUsuario(user.getId())
                : cuentas;

        this.cuentaActual = (this.cuentas == null || this.cuentas.isEmpty())
                ? null
                : this.cuentas.get(0);

        initUI();
        mostrarDashboardHome();
        setVisible(true);
    }

    private void initUI() {
        setTitle("Dashboard - Banca Digital");
        setSize(1000, 500); 
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(850, 500));
        setLayout(new BorderLayout());

        add(createLeftMenu(), BorderLayout.WEST);
        
        JPanel rightContentArea = createRightContentArea();
        
        JScrollPane scrollPane = new JScrollPane(rightContentArea);
        
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createLeftMenu() {
        JPanel left = new JPanel();
        left.setPreferredSize(new Dimension(240, 0));
        left.setBackground(MENU_BG);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(51, 65, 85)));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(30, 20, 20, 20));

        JLabel iconLabel = new JLabel("🏦");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo = new JLabel("Banca Digital");
        lblTitulo.setFont(new Font("Inter", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(248, 250, 252));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel(user.getNombreCompleto());
        lblSubtitulo.setFont(new Font("Inter", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(148, 163, 184));
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(iconLabel);
        headerPanel.add(Box.createVerticalStrut(10));
        headerPanel.add(lblTitulo);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(lblSubtitulo);

        left.add(headerPanel);
        left.add(Box.createVerticalStrut(20));

        JPanel buttonWrapper = new JPanel();
        buttonWrapper.setLayout(new BoxLayout(buttonWrapper, BoxLayout.Y_AXIS));
        buttonWrapper.setOpaque(false);
        buttonWrapper.setBorder(new EmptyBorder(0, 15, 0, 15));

        final int V_GAP = 15;

        // BOTONES DEL MENÚ
        buttonWrapper.add(menuButton("🏠 Inicio", e -> mostrarDashboardHome()));
        buttonWrapper.add(Box.createVerticalStrut(V_GAP));
        buttonWrapper.add(menuButton("💸 Pagar servicios", e -> mostrarPagoServicios()));
        buttonWrapper.add(Box.createVerticalStrut(V_GAP));
        buttonWrapper.add(menuButton("💰 Recargar", e -> mostrarRecarga()));
        buttonWrapper.add(Box.createVerticalStrut(V_GAP));
        buttonWrapper.add(menuButton("↔️ Transferencia", e -> mostrarTransferencia()));
        buttonWrapper.add(Box.createVerticalStrut(V_GAP));
        buttonWrapper.add(menuButton("📋 Historial", e -> mostrarHistorial()));
        buttonWrapper.add(Box.createVerticalStrut(V_GAP));

        // NUEVO: Botón de Perfil
        buttonWrapper.add(menuButton("👤 Mi Perfil", e -> mostrarPerfil()));

        left.add(Box.createVerticalGlue());
        left.add(buttonWrapper);
        left.add(Box.createVerticalGlue());

        return left;
    }
    
    private JButton menuButton(String text, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                if (getModel().isRollover()) {
                    g.setColor(new Color(51, 65, 85));
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                super.paintComponent(g);
            }
        };
        
        btn.setAlignmentX(Component.CENTER_ALIGNMENT); 
        btn.setMaximumSize(new Dimension(210, 45));
        btn.setPreferredSize(new Dimension(210, 45));
        btn.setFont(new Font("Inter", Font.PLAIN, 15));
        btn.setForeground(new Color(226, 232, 240));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 15, 10, 15));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        
        return btn;
    }

    private JPanel createRightContentArea() {
        contentWrapperPanel = new JPanel(new GridBagLayout());
        contentWrapperPanel.setBackground(new Color(240, 255, 240));
        contentWrapperPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 💥 GUARDAMOS REFERENCIA AL HEADER 💥
        topHeaderPanel = createTopHeaderPanel();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        contentWrapperPanel.add(topHeaderPanel, gbc);

        // 💥 GUARDAMOS REFERENCIA AL PANEL DE SALDO 💥
        accountInfoPanel = createAccountInfoPanel();
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        contentWrapperPanel.add(accountInfoPanel, gbc);

        mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setOpaque(false);
        mainContentPanel.setBorder(BorderFactory.createTitledBorder("últimos movimientos"));

        gbc.gridy = 2;
        gbc.weighty = 1.0; 
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        contentWrapperPanel.add(mainContentPanel, gbc);
        
        // 💥 GUARDAMOS REFERENCIA AL PANEL DE BOTONES INFERIORES 💥
        bottomButtonsPanel = createBottomButtonsPanel();
        gbc.gridy = 3;
        gbc.weighty = 0.0;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.NONE; 
        gbc.anchor = GridBagConstraints.WEST; 
        contentWrapperPanel.add(bottomButtonsPanel, gbc);

        return contentWrapperPanel;
    }

    private JPanel createTopHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel lblUser = new JLabel("Bienvenido, " + user.getNombreCompleto());
        lblUser.setForeground(Color.DARK_GRAY);
        lblUser.setFont(new Font("Inter", Font.BOLD, 14));
        panel.add(lblUser, BorderLayout.WEST);

        // 💥 BOTÓN CERRAR SESIÓN CON BORDES REDONDEADOS 💥
        JButton btnLogout = new JButton("Cerrar sesión") {
            @Override
            protected void paintComponent(Graphics g) {
                if (getModel().isPressed()) {
                    g.setColor(getBackground().darker());
                } else {
                    g.setColor(getBackground());
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        btnLogout.setBackground(Color.RED);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogout.setBorder(new EmptyBorder(10, 20, 10, 20));
        btnLogout.setFocusPainted(false);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setOpaque(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> dispose());
        
        panel.add(btnLogout, BorderLayout.EAST);
        return panel;
    }

    private JPanel createAccountInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 5));
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY.brighter())); 

        JPanel comboWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        comboWrapper.setOpaque(false);
        
        JLabel lblCuentaTitle = new JLabel("CUENTA:");
        lblCuentaTitle.setFont(new Font("Arial", Font.BOLD, 14));
        comboWrapper.add(lblCuentaTitle);

        comboCuentas = new JComboBox<>();
        if (cuentas != null) {
            for (Account a : cuentas) comboCuentas.addItem(a);
        }
        comboCuentas.addActionListener(e -> cambiarCuenta());
        comboCuentas.setPreferredSize(new Dimension(300, 30));
        comboWrapper.add(comboCuentas);
        
        panel.add(comboWrapper, BorderLayout.NORTH);

        JPanel saldoCenterPanel = new JPanel();
        saldoCenterPanel.setOpaque(false);
        saldoCenterPanel.setLayout(new BoxLayout(saldoCenterPanel, BoxLayout.Y_AXIS));
        saldoCenterPanel.setBorder(new EmptyBorder(10, 0, 10, 0)); 

        JLabel lblSaldoActualTitle = new JLabel("Saldo Actual");
        lblSaldoActualTitle.setFont(new Font("Arial", Font.PLAIN, 16));
        lblSaldoActualTitle.setForeground(Color.DARK_GRAY);
        lblSaldoActualTitle.setAlignmentX(Component.CENTER_ALIGNMENT); 
        
        lblSaldo = new JLabel("S/. 0.00");
        lblSaldo.setFont(new Font("Inter", Font.BOLD, 32));
        lblSaldo.setForeground(SUCCESS);
        lblSaldo.setAlignmentX(Component.CENTER_ALIGNMENT); 

        saldoCenterPanel.add(lblSaldoActualTitle);
        saldoCenterPanel.add(Box.createVerticalStrut(5)); 
        saldoCenterPanel.add(lblSaldo);
        
        panel.add(saldoCenterPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createBottomButtonsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        panel.setOpaque(false);

        // BOTÓN SACAR TARJETA
        JButton btnTarjeta = createStyledButton("💳 Sacar Tarjeta");
        btnTarjeta.addActionListener(e -> mostrarSolicitarTarjeta());

        // BOTÓN CREAR CUENTA
        JButton btnCrear = createStyledButton("🏦 Crear Cuenta");
        btnCrear.addActionListener(e -> mostrarCrearCuenta());

        panel.add(btnTarjeta);
        panel.add(btnCrear);

        return panel;
    }

    // -------------------------
    // NAVEGACIÓN
    // -------------------------
    public void mostrarDashboardHome() {
        // 💥 MOSTRAR TODOS LOS ELEMENTOS DEL DASHBOARD 💥
        topHeaderPanel.setVisible(true);
        accountInfoPanel.setVisible(true);
        bottomButtonsPanel.setVisible(true);
        
        // Restaurar el borde del título
        mainContentPanel.setBorder(BorderFactory.createTitledBorder("últimos movimientos"));
        
        setMainContent(new DashboardHomePanel(this, cuentaActual, transactionService));
        actualizarDatos();
    }

    public void mostrarTransferencia() {
        if (validarCuenta()) {
            // 💥 OCULTAR TODOS LOS ELEMENTOS EXCEPTO EL CONTENIDO 💥
            topHeaderPanel.setVisible(false);
            accountInfoPanel.setVisible(false);
            bottomButtonsPanel.setVisible(false);
            
            // Quitar el borde del título para que el panel ocupe todo
            mainContentPanel.setBorder(null);
            
            setMainContent(new TransferPanel(this, cuentaActual));
        }
    }

    public void mostrarPagoServicios() {
        if (validarCuenta()) {
            // 💥 OCULTAR TODOS LOS ELEMENTOS EXCEPTO EL CONTENIDO 💥
            topHeaderPanel.setVisible(false);
            accountInfoPanel.setVisible(false);
            bottomButtonsPanel.setVisible(false);
            
            // Quitar el borde del título para que el panel ocupe todo
            mainContentPanel.setBorder(null);
            
            setMainContent(new PayServicePanel(this, cuentaActual));
        }
    }

    public void mostrarRecarga() {
        if (validarCuenta()) {
            // 💥 OCULTAR TODOS LOS ELEMENTOS EXCEPTO EL CONTENIDO 💥
            topHeaderPanel.setVisible(false);
            accountInfoPanel.setVisible(false);
            bottomButtonsPanel.setVisible(false);
            
            // Quitar el borde del título para que el panel ocupe todo
            mainContentPanel.setBorder(null);
            
            setMainContent(new RechargePanel(this, cuentaActual));
        }
    }

    public void mostrarHistorial() {
        if (validarCuenta()) {
            // 💥 OCULTAR TODOS LOS ELEMENTOS EXCEPTO EL CONTENIDO 💥
            topHeaderPanel.setVisible(false);
            accountInfoPanel.setVisible(false);
            bottomButtonsPanel.setVisible(false);

            // Quitar el borde del título para que el panel ocupe todo
            mainContentPanel.setBorder(null);

            // Usar el nuevo HistoryPanel en lugar de abrir una ventana
            setMainContent(new HistoryPanel(this, cuentaActual));
        }
    }
    private boolean validarCuenta() {
        if (cuentaActual == null) {
            JOptionPane.showMessageDialog(this, "No hay cuenta seleccionada", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void setMainContent(JPanel panel) {
        mainContentPanel.removeAll();
        mainContentPanel.add(panel, BorderLayout.CENTER);
        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }

    // -------------------------
    // REFRESCAR DATOS
    // -------------------------
    public void actualizarDatos() {
        if (cuentaActual == null || lblSaldo == null) return;

        // 💥 REFRESCAR CUENTA DESDE LA BASE DE DATOS 💥
        Account refreshed = accountDAO.obtenerPorId(cuentaActual.getId());
        if (refreshed != null) {
            this.cuentaActual = refreshed;
        } else {
             refreshed = this.cuentaActual;
        }

        // Actualizar el saldo en pantalla
        lblSaldo.setText(refreshed.getSaldoFormateado());
        
        // Actualizar la lista de cuentas en el combo
        comboCuentas.removeAllItems();
        cuentas = accountDAO.obtenerCuentasPorUsuario(user.getId());
        if (cuentas != null) {
            for (Account a : cuentas) {
                comboCuentas.addItem(a);
                if (Objects.equals(a.getId(), cuentaActual.getId())) {
                    comboCuentas.setSelectedItem(a);
                }
            }
        }
        
        comboCuentas.repaint();

        // Forzar actualización de movimientos si el Home Panel está visible
        Component[] components = mainContentPanel.getComponents();
        if (components.length > 0 && components[0] instanceof DashboardHomePanel homePanel) {
            homePanel.cargarMovimientos();
        }
    }

    private void cambiarCuenta() {
        Account a = (Account) comboCuentas.getSelectedItem();
        if (a != null && (cuentaActual == null || !Objects.equals(a.getId(), cuentaActual.getId()))) {
            cuentaActual = a;
            mostrarDashboardHome();
        }
    }

    public Account getCuentaActual() {
        return cuentaActual;
    }

    public void mostrarPerfil() {
        topHeaderPanel.setVisible(false);
        accountInfoPanel.setVisible(false);
        bottomButtonsPanel.setVisible(false);
        mainContentPanel.setBorder(null);

        setMainContent(new ProfilePanel(this, user));
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                if (getModel().isPressed()) {
                    g.setColor(new Color(100, 116, 139));
                } else if (getModel().isRollover()) {
                    g.setColor(new Color(148, 163, 184));
                } else {
                    g.setColor(new Color(71, 85, 105));
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("Inter", Font.BOLD, 13));
        btn.setForeground(new Color(248, 250, 252));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));

        return btn;
    }

    public void mostrarSolicitarTarjeta() {
        topHeaderPanel.setVisible(false);
        accountInfoPanel.setVisible(false);
        bottomButtonsPanel.setVisible(false);
        mainContentPanel.setBorder(null);

        setMainContent(new NewCardPanel(this, user));
    }

    public void mostrarCrearCuenta() {
        topHeaderPanel.setVisible(false);
        accountInfoPanel.setVisible(false);
        bottomButtonsPanel.setVisible(false);
        mainContentPanel.setBorder(null);

        setMainContent(new NewAccountPanel(this, user));
    }
    
    public User getUser() {
        return user;
    }
}