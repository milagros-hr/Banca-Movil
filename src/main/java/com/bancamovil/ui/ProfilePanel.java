package com.bancamovil.ui;

import com.bancamovil.dao.AccountDAO;
import com.bancamovil.dao.CardDAO;
import com.bancamovil.dao.TransactionDAO;
import com.bancamovil.models.Account;
import com.bancamovil.models.Card;
import com.bancamovil.models.Transaction;
import com.bancamovil.models.User;
import com.bancamovil.services.AuthService; // NUEVA IMPORTACIÓN NECESARIA

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ProfilePanel extends JPanel {
    private DashboardFrame dashboard;
    private User user;
    private AccountDAO accountDAO;
    private CardDAO cardDAO;
    private TransactionDAO transactionDAO;
    private AuthService authService; // DEPENDENCIA AÑADIDA
    
    // Colores
    private static final Color BG_PRIMARY = new Color(15, 23, 42);
    private static final Color BG_SECONDARY = new Color(30, 41, 59);
    private static final Color BG_CARD = new Color(51, 65, 85);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color ACCENT_PURPLE = new Color(139, 92, 246);
    private static final Color ACCENT_PURPLE_HOVER = new Color(124, 58, 237);
    private static final Color INPUT_BORDER = new Color(71, 85, 105);
    private static final Color SUCCESS_GREEN = new Color(34, 197, 94);
    private static final Color ERROR_RED = new Color(239, 68, 68);
    private static final Color WARNING_ORANGE = new Color(251, 146, 60);
    
    public ProfilePanel(DashboardFrame dashboard, User user) {
        this.dashboard = dashboard;
        this.user = user;
        this.accountDAO = new AccountDAO();
        this.cardDAO = new CardDAO();
        this.transactionDAO = new TransactionDAO();
        this.authService = new AuthService(); // INICIALIZACIÓN
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(BG_PRIMARY);
        
        // Panel principal con scroll
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BG_PRIMARY);
        mainContent.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        // Header
        JPanel headerPanel = createHeader();
        
        // Información Personal
        JPanel personalInfoCard = createPersonalInfoCard();
        
        // Cuentas del usuario
        JPanel cuentasCard = createCuentasCard();
        
        // Tarjetas del usuario
        JPanel tarjetasCard = createTarjetasCard();
        
        // Botón volver
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JButton btnVolver = createPrimaryButton("← Volver al Inicio");
        btnVolver.addActionListener(e -> dashboard.mostrarDashboardHome());
        bottomPanel.add(btnVolver);
        
        // Agregar todo al contenido principal
        mainContent.add(headerPanel);
        mainContent.add(Box.createRigidArea(new Dimension(0, 25)));
        mainContent.add(personalInfoCard);
        mainContent.add(Box.createRigidArea(new Dimension(0, 20)));
        mainContent.add(cuentasCard);
        mainContent.add(Box.createRigidArea(new Dimension(0, 20)));
        mainContent.add(tarjetasCard);
        mainContent.add(Box.createRigidArea(new Dimension(0, 30)));
        mainContent.add(bottomPanel);
        mainContent.add(Box.createVerticalGlue());
        
        // Scroll
        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.setBackground(BG_PRIMARY);
        scrollPane.getViewport().setBackground(BG_PRIMARY);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createHeader() {
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel iconLabel = new JLabel("👤");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        
        JLabel titleLabel = new JLabel("Mi Perfil");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_PRIMARY);
        
        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);
        
        return headerPanel;
    }
    
    private JPanel createPersonalInfoCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(INPUT_BORDER, 1),
            new EmptyBorder(25, 30, 25, 30)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        
        // Título de la sección
        JLabel sectionTitle = new JLabel("📋 Información Personal");
        sectionTitle.setFont(new Font("Inter", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        card.add(sectionTitle);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Datos personales
        card.add(createInfoRow("Nombre Completo", user.getNombreCompleto()));
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(createInfoRow("DNI", enmascararDNI(user.getDni())));
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(createInfoRow("Correo Electrónico", user.getEmail()));
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        String telefono = user.getTelefono() != null ? user.getTelefono() : "No registrado";
        card.add(createInfoRow("Teléfono", telefono));
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // CORRECCIÓN: Usar "Estado del Usuario"
        String estado = user.isActivo() ? "✓ Activo" : "✗ Inactivo";
        Color estadoColor = user.isActivo() ? SUCCESS_GREEN : ERROR_RED;
        card.add(createInfoRow("**Estado del Usuario**", estado, estadoColor));
        
        return card;
    }
    
    private JPanel createCuentasCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(INPUT_BORDER, 1),
            new EmptyBorder(25, 30, 25, 30)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        
        // Título de la sección
        JLabel sectionTitle = new JLabel("🏦 Mis Cuentas");
        sectionTitle.setFont(new Font("Inter", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        card.add(sectionTitle);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Obtener cuentas del usuario
        List<Account> cuentas = accountDAO.obtenerCuentasPorUsuario(user.getId());
        
        if (cuentas.isEmpty()) {
            JLabel noCuentas = new JLabel("No tiene cuentas registradas");
            noCuentas.setFont(new Font("Inter", Font.PLAIN, 14));
            noCuentas.setForeground(TEXT_SECONDARY);
            noCuentas.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(noCuentas);
        } else {
            for (int i = 0; i < cuentas.size(); i++) {
                Account cuenta = cuentas.get(i);
                
                if (i > 0) {
                    card.add(Box.createRigidArea(new Dimension(0, 15)));
                    card.add(new JSeparator(SwingConstants.HORIZONTAL));
                    card.add(Box.createRigidArea(new Dimension(0, 15)));
                }
                
                card.add(createCuentaItem(cuenta));
            }
        }
        
        return card;
    }
    
    private JPanel createCuentaItem(Account cuenta) {
        JPanel item = new JPanel();
        item.setLayout(new BorderLayout(15, 5));
        item.setOpaque(false);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100)); 
        
        // Icono según tipo de cuenta
        String iconoCuenta = "💰";
        if (cuenta.getTipoCuenta() == Account.TipoCuenta.CORRIENTE) {
            iconoCuenta = "💳";
        } else if (cuenta.getTipoCuenta() == Account.TipoCuenta.CTS) {
            iconoCuenta = "🏦";
        }
        
        JLabel iconLabel = new JLabel(iconoCuenta);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        
        // Información de la cuenta
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        
        JLabel lblTipo = new JLabel(cuenta.getTipoCuenta().toString());
        lblTipo.setFont(new Font("Inter", Font.BOLD, 15));
        lblTipo.setForeground(TEXT_PRIMARY);
        lblTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblNumero = new JLabel("Nº " + enmascararCuenta(cuenta.getNumeroCuenta()));
        lblNumero.setFont(new Font("Inter", Font.PLAIN, 13));
        lblNumero.setForeground(TEXT_SECONDARY);
        lblNumero.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblMoneda = new JLabel("Moneda: " + cuenta.getMoneda());
        lblMoneda.setFont(new Font("Inter", Font.PLAIN, 12));
        lblMoneda.setForeground(TEXT_SECONDARY);
        lblMoneda.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        infoPanel.add(lblTipo);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        infoPanel.add(lblNumero);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        infoPanel.add(lblMoneda);
        
        // Saldo y Botones (Alineado a la derecha)
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);
        
        // Saldo
        JLabel lblSaldoTitle = new JLabel("Saldo");
        lblSaldoTitle.setFont(new Font("Inter", Font.PLAIN, 11));
        lblSaldoTitle.setForeground(TEXT_SECONDARY);
        lblSaldoTitle.setAlignmentX(Component.RIGHT_ALIGNMENT);
        
        JLabel lblSaldo = new JLabel(cuenta.getSaldoFormateado());
        lblSaldo.setFont(new Font("Inter", Font.BOLD, 16));
        lblSaldo.setForeground(SUCCESS_GREEN);
        lblSaldo.setAlignmentX(Component.RIGHT_ALIGNMENT);
        
        rightPanel.add(lblSaldoTitle);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        rightPanel.add(lblSaldo);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // Botón de Detalles para Cuentas
        JButton btnVerDetalles = createSecondaryButton("Ver Detalles");
        btnVerDetalles.setAlignmentX(Component.RIGHT_ALIGNMENT);
        btnVerDetalles.addActionListener(e -> {
            JOptionPane.showMessageDialog(item, 
                "Detalles de Cuenta: \nID: " + cuenta.getId() + 
                "\nNúmero Completo: " + cuenta.getNumeroCuenta() + 
                "\nTipo: " + cuenta.getTipoCuenta() + 
                "\nActiva: " + (cuenta.isActiva() ? "Sí" : "No"), 
                "Detalle de Cuenta", JOptionPane.INFORMATION_MESSAGE);
        });
        rightPanel.add(btnVerDetalles);
        
        item.add(iconLabel, BorderLayout.WEST);
        item.add(infoPanel, BorderLayout.CENTER);
        item.add(rightPanel, BorderLayout.EAST);
        
        return item;
    }
    
    private JPanel createTarjetasCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(INPUT_BORDER, 1),
            new EmptyBorder(25, 30, 25, 30)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        
        // Título de la sección
        JLabel sectionTitle = new JLabel("💳 Mis Tarjetas");
        sectionTitle.setFont(new Font("Inter", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        card.add(sectionTitle);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Obtener tarjetas del usuario
        List<Card> tarjetas = cardDAO.obtenerTarjetasPorUsuario(user.getId());
        
        if (tarjetas.isEmpty()) {
            JLabel noTarjetas = new JLabel("No tiene tarjetas registradas");
            noTarjetas.setFont(new Font("Inter", Font.PLAIN, 14));
            noTarjetas.setForeground(TEXT_SECONDARY);
            noTarjetas.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(noTarjetas);
        } else {
            for (int i = 0; i < tarjetas.size(); i++) {
                Card tarjeta = tarjetas.get(i);
                
                if (i > 0) {
                    card.add(Box.createRigidArea(new Dimension(0, 15)));
                    card.add(new JSeparator(SwingConstants.HORIZONTAL));
                    card.add(Box.createRigidArea(new Dimension(0, 15)));
                }
                
                card.add(createTarjetaItem(tarjeta));
            }
        }
        
        return card;
    }
    
    /**
     * MODIFICADO: Ahora el botón "Ver Detalles" requiere verificación de contraseña.
     */
    private JPanel createTarjetaItem(Card tarjeta) {
        JPanel item = new JPanel();
        item.setLayout(new BorderLayout(15, 5));
        item.setOpaque(false);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        
        // Icono según tipo de tarjeta
        String iconoTarjeta = tarjeta.getTipoTarjeta() == Card.TipoTarjeta.DEBITO ? "🏧" : "💳";
        
        JLabel iconLabel = new JLabel(iconoTarjeta);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        
        // Información de la tarjeta
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        
        JLabel lblTipo = new JLabel(tarjeta.getTipoTarjeta().toString());
        lblTipo.setFont(new Font("Inter", Font.BOLD, 15));
        lblTipo.setForeground(TEXT_PRIMARY);
        lblTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblNumero = new JLabel(tarjeta.getNumeroEnmascarado());
        lblNumero.setFont(new Font("Courier New", Font.PLAIN, 13));
        lblNumero.setForeground(TEXT_SECONDARY);
        lblNumero.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblVencimiento = new JLabel("Vence: " + tarjeta.getFechaFormateada());
        lblVencimiento.setFont(new Font("Inter", Font.PLAIN, 12));
        lblVencimiento.setForeground(TEXT_SECONDARY);
        lblVencimiento.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Límite de crédito (solo si es tarjeta de crédito)
        if (tarjeta.getTipoTarjeta() == Card.TipoTarjeta.CREDITO && tarjeta.getLimiteCredito() != null) {
            JLabel lblLimite = new JLabel("Límite: S/. " + String.format("%.2f", tarjeta.getLimiteCredito()));
            lblLimite.setFont(new Font("Inter", Font.PLAIN, 12));
            lblLimite.setForeground(TEXT_SECONDARY);
            lblLimite.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            infoPanel.add(lblTipo);
            infoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
            infoPanel.add(lblNumero);
            infoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
            infoPanel.add(lblVencimiento);
            infoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
            infoPanel.add(lblLimite);
        } else {
            infoPanel.add(lblTipo);
            infoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
            infoPanel.add(lblNumero);
            infoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
            infoPanel.add(lblVencimiento);
        }
        
        // Estado y Botones (Alineado a la derecha)
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);
        
        String estado = tarjeta.getEstado();
        Color estadoColor = SUCCESS_GREEN;
        if (estado.equals("VENCIDA")) {
            estadoColor = ERROR_RED;
        } else if (estado.equals("BLOQUEADA")) {
            estadoColor = WARNING_ORANGE;
        }
        
        JLabel lblEstado = new JLabel(estado);
        lblEstado.setFont(new Font("Inter", Font.BOLD, 13));
        lblEstado.setForeground(estadoColor);
        lblEstado.setAlignmentX(Component.RIGHT_ALIGNMENT);
        
        // Panel para botones (para que estén en horizontal)
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.RIGHT_ALIGNMENT);

        // Nuevo Botón de Detalles (con validación de contraseña)
        JButton btnVerDetalles = createSecondaryButton("Ver Detalles");
        btnVerDetalles.addActionListener(e -> {
            if (solicitarYVerificarPassword()) {
                showFullCardDetails(tarjeta);
            } else {
                 JOptionPane.showMessageDialog(this,
                    "Contraseña incorrecta. Acceso denegado.",
                    "Error de Seguridad", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonRow.add(btnVerDetalles);

        // Botón para bloquear/desbloquear
        if (!tarjeta.estaVencida()) {
            JButton btnBloquear = createSecondaryButton(tarjeta.isActiva() ? "🔒 Bloquear" : "🔓 Desbloquear");
            btnBloquear.addActionListener(e -> {
                // VERIFICACIÓN DE CONTRASEÑA AÑADIDA AQUÍ
                if (!solicitarYVerificarPassword()) {
                    JOptionPane.showMessageDialog(this,
                        "Contraseña incorrecta. La operación fue cancelada.",
                        "Error de Seguridad", JOptionPane.ERROR_MESSAGE);
                    return; 
                }
                // FIN DE VERIFICACIÓN
                
                int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Desea " + (tarjeta.isActiva() ? "bloquear" : "desbloquear") + " esta tarjeta?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean nuevoEstado = !tarjeta.isActiva();
                    if (cardDAO.cambiarEstadoTarjeta(tarjeta.getId(), nuevoEstado)) {
                        JOptionPane.showMessageDialog(this,
                            "Tarjeta " + (nuevoEstado ? "desbloqueada" : "bloqueada") + " exitosamente",
                            "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        // Refrescar el panel
                        dashboard.mostrarPerfil();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Error al cambiar el estado de la tarjeta",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            buttonRow.add(btnBloquear);
            
            rightPanel.add(lblEstado);
            rightPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            rightPanel.add(buttonRow);
        } else {
            rightPanel.add(lblEstado);
        }
        
        item.add(iconLabel, BorderLayout.WEST);
        item.add(infoPanel, BorderLayout.CENTER);
        item.add(rightPanel, BorderLayout.EAST);
        
        return item;
    }

    /**
     * Pide la contraseña al usuario y la verifica usando el AuthService.
     * @return true si la contraseña es correcta, false en caso contrario o si cancela.
     */
    private boolean solicitarYVerificarPassword() {
        JPasswordField pf = new JPasswordField();
        int okCxl = JOptionPane.showConfirmDialog(this, pf, 
            "Confirme su contraseña para ver detalles sensibles o realizar la operación", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (okCxl == JOptionPane.OK_OPTION) {
            String password = new String(pf.getPassword());
            try {
                // Llama al servicio de autenticación usando el email del usuario actual y la contraseña ingresada.
                return authService.verificarCredenciales(user.getEmail(), password); 
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error de servicio de autenticación.", "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
                return false;
            }
        }
        return false;
    }

    /**
     * Muestra todos los detalles sensibles de la tarjeta.
     */
    private void showFullCardDetails(Card tarjeta) {
        String limiteStr = tarjeta.getLimiteCredito() != null ? 
                           "S/. " + String.format("%.2f", tarjeta.getLimiteCredito()) : 
                           "N/A (Débito)";
        
        String detalles = String.format(
            "Detalles Sensibles de Tarjeta:\n\n" +
            "ID: %d\n" +
            "Número Completo: %s\n" + 
            "CVV: %s\n" + 
            "Nombre del Titular: %s\n" + 
            "Tipo: %s\n" +
            "Estado Activa: %s\n" +
            "Fecha de Vencimiento: %s\n" + 
            "Fecha de Emisión: %s\n" +
            "Límite de Crédito: %s",
            tarjeta.getId(),
            tarjeta.getNumeroTarjeta(), 
            tarjeta.getCvv(), 
            tarjeta.getNombreTitular(),
            tarjeta.getTipoTarjeta(),
            tarjeta.isActiva() ? "Sí" : "No",
            tarjeta.getFechaFormateada(),
            tarjeta.getFechaEmision() != null ? tarjeta.getFechaEmision().toString() : "N/A",
            limiteStr
        );
        
        JOptionPane.showMessageDialog(this, detalles, "Información Confidencial de Tarjeta", JOptionPane.WARNING_MESSAGE);
    }
    
    // MÉTODOS AUXILIARES
    
    private JPanel createInfoRow(String label, String value) {
        return createInfoRow(label, value, TEXT_PRIMARY);
    }
    
    private JPanel createInfoRow(String label, String value, Color valueColor) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        
        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Inter", Font.PLAIN, 13));
        lblLabel.setForeground(TEXT_SECONDARY);
        
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Inter", Font.BOLD, 14));
        lblValue.setForeground(valueColor);
        
        row.add(lblLabel, BorderLayout.WEST);
        row.add(lblValue, BorderLayout.EAST);
        
        return row;
    }
    
    private String enmascararDNI(String dni) {
        if (dni == null || dni.length() < 4) return "****";
        return "****" + dni.substring(dni.length() - 4);
    }
    
    private String enmascararCuenta(String numeroCuenta) {
        if (numeroCuenta == null || numeroCuenta.length() < 6) return "******";
        // Mostrar solo los últimos 6 caracteres
        String ultimos6 = numeroCuenta.substring(numeroCuenta.length() - 6);
        return "**** **** " + ultimos6;
    }
    
    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Inter", Font.PLAIN, 11));
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(BG_SECONDARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(5, 10, 5, 10));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(INPUT_BORDER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(BG_SECONDARY);
            }
        });
        return btn;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Inter", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT_PURPLE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 24, 10, 24));
        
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
}