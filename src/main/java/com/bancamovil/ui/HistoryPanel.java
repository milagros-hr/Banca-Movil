package com.bancamovil.ui;

import com.bancamovil.dao.TransactionDAO;
import com.bancamovil.models.Account;
import com.bancamovil.models.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panel para ver el historial completo de transacciones
 */
public class HistoryPanel extends JPanel {
    private DashboardFrame dashboard;
    private Account cuenta;
    private TransactionDAO transactionDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Paleta de colores mejorada
    private static final Color BG_PRIMARY = new Color(15, 23, 42);
    private static final Color BG_CARD = new Color(30, 41, 59);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color ACCENT_INDIGO = new Color(99, 102, 241);
    private static final Color ACCENT_INDIGO_HOVER = new Color(79, 70, 229);
    private static final Color SUCCESS_GREEN = new Color(34, 197, 94);
    private static final Color ERROR_RED = new Color(239, 68, 68);
    private static final Color INPUT_BORDER = new Color(71, 85, 105);
    private static final Color TABLE_ROW_ALT = new Color(37, 50, 69);
    
    public HistoryPanel(DashboardFrame dashboard, Account cuenta) {
        this.dashboard = dashboard;
        this.cuenta = cuenta;
        this.transactionDAO = new TransactionDAO();
        
        initComponents();
        cargarHistorial();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(0, 20));
        setBackground(BG_PRIMARY);
        setBorder(new EmptyBorder(25, 30, 25, 30));
        
        // Panel superior con título e info
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        
        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel iconLabel = new JLabel("📋");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        
        JLabel titleLabel = new JLabel("Historial de Transacciones");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_PRIMARY);
        
        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);
        
        // Info de cuenta
        JPanel infoPanel = new JPanel(new BorderLayout(10, 8));
        infoPanel.setBackground(BG_CARD);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(INPUT_BORDER, 1),
            new EmptyBorder(12, 16, 12, 16)
        ));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        
        JPanel infoLeft = new JPanel();
        infoLeft.setLayout(new BoxLayout(infoLeft, BoxLayout.Y_AXIS));
        infoLeft.setOpaque(false);
        
        JLabel lblCuentaTitle = new JLabel("Cuenta");
        lblCuentaTitle.setFont(new Font("Inter", Font.PLAIN, 11));
        lblCuentaTitle.setForeground(TEXT_SECONDARY);
        
        JLabel lblCuentaNum = new JLabel(cuenta.getTipoCuenta() + ": " + cuenta.getNumeroCuenta());
        lblCuentaNum.setFont(new Font("Inter", Font.BOLD, 14));
        lblCuentaNum.setForeground(TEXT_PRIMARY);
        
        infoLeft.add(lblCuentaTitle);
        infoLeft.add(Box.createRigidArea(new Dimension(0, 3)));
        infoLeft.add(lblCuentaNum);
        
        JLabel lblInfo = new JLabel("Mostrando las últimas 50 transacciones");
        lblInfo.setFont(new Font("Inter", Font.PLAIN, 11));
        lblInfo.setForeground(TEXT_SECONDARY);
        
        infoPanel.add(infoLeft, BorderLayout.WEST);
        infoPanel.add(lblInfo, BorderLayout.EAST);
        
        topPanel.add(headerPanel);
        topPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        topPanel.add(infoPanel);
        
        // Tabla con diseño compacto y mejorado
        String[] columnNames = {"Fecha", "Hora", "Tipo", "Descripción", "Monto", "Estado"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(tableModel);
        table.setFont(new Font("Inter", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(71, 85, 105, 80));
        table.setSelectionBackground(new Color(99, 102, 241, 30));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(8, 1));

        table.setFocusable(false); 
        table.setRowSelectionAllowed(false);
        table.setColumnSelectionAllowed(false);
        
        // Header de la tabla - COLORIMETRÍA MEJORADA
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Inter", Font.BOLD, 13));
        header.setBackground(BG_CARD); 
        header.setForeground(TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(99, 102, 241)));
        header.setOpaque(true);
        
        // Renderer personalizado para el header
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                label.setHorizontalAlignment(JLabel.LEFT);
                label.setBackground(BG_CARD); 
                label.setForeground(TEXT_SECONDARY); 
                label.setBorder(new EmptyBorder(8, 10, 8, 10)); 
                
                if (column == 3) {
                     label.setForeground(TEXT_PRIMARY);
                }
                return label;
            }
        };
        
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        
        // Ajustar ancho de columnas
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(70);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(250);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        
        // Renderer para alternar colores de filas
        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            // Usamos un JLabel para el renderizado
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column); 
            
            // 💥 CORRECCIÓN: Forzamos el color de fondo de la fila, ignorando el foco de Swing.
            Color rowColor = row % 2 == 0 ? BG_CARD : TABLE_ROW_ALT;
            
            // Si la fila está seleccionada, usamos el color de selección, si no, usamos el color de fila.
            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
            } else {
                label.setBackground(rowColor);
            }
            label.setForeground(TEXT_PRIMARY); // Color de texto principal para todos los datos
            
            // Truncar texto largo
            if (column == 3 && value != null) {
                String text = value.toString();
                if (text.length() > 35) {
                    label.setText(text.substring(0, 32) + "...");
                    label.setToolTipText(text);
                } else {
                    label.setText(text);
                    label.setToolTipText(null);
                }
            }
            
            label.setHorizontalAlignment(SwingConstants.LEFT);
            label.setFont(new Font("Inter", Font.PLAIN, 12));
            label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            label.setOpaque(true); 

            return label;
        }
    };
        
        // Renderer especial para el monto
        DefaultTableCellRenderer montoRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                // Usar el renderer base para el color de fondo de fila
                Component c = defaultRenderer.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                
                if (value != null) {
                    String montoStr = value.toString();
                    if (montoStr.startsWith("+")) {
                        c.setForeground(SUCCESS_GREEN);
                    } else if (montoStr.startsWith("-")) {
                        c.setForeground(ERROR_RED);
                    } else {
                        c.setForeground(TEXT_PRIMARY);
                    }
                }
                
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(new Font("Inter", Font.BOLD, 12));
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                
                return c;
            }
        };
        
        // Renderer para estado
        DefaultTableCellRenderer estadoRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                // Usar el renderer base para el color de fondo de fila
                Component c = defaultRenderer.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                
                if (value != null && value.toString().equals("EXITOSA")) {
                    c.setForeground(SUCCESS_GREEN);
                } else {
                    c.setForeground(TEXT_SECONDARY);
                }
                
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font("Inter", Font.PLAIN, 11));
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                
                return c;
            }
        };
        
        // Aplicar renderers a las celdas
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 4) {
                table.getColumnModel().getColumn(i).setCellRenderer(montoRenderer);
            } else if (i == 5) {
                table.getColumnModel().getColumn(i).setCellRenderer(estadoRenderer);
            } else {
                table.getColumnModel().getColumn(i).setCellRenderer(defaultRenderer);
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(INPUT_BORDER, 1));
        scrollPane.setBackground(BG_CARD);
        scrollPane.getViewport().setBackground(BG_CARD);
        
        // Botón volver
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottomPanel.setOpaque(false);
        
        JButton btnCerrar = createPrimaryButton("← Volver al Inicio");
        btnCerrar.addActionListener(e -> dashboard.mostrarDashboardHome());
        
        bottomPanel.add(btnCerrar);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // --------------------------------------------------------------
    // MÉTODOS RESTANTES
    // --------------------------------------------------------------

    private void cargarHistorial() {
        tableModel.setRowCount(0);
        List<Transaction> transacciones = transactionDAO.obtenerPorCuenta(cuenta.getId(), 50);
        if (transacciones.isEmpty()) return;
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        
        for (Transaction t : transacciones) {
            String fecha = t.getFechaTransaccion().format(dateFormatter);
            String hora = t.getFechaTransaccion().format(timeFormatter);
            String tipo = formatearTipo(t.getTipoTransaccion().toString());
            String descripcion = t.getDescripcion();
            String estado = t.getEstado().toString();
            
            String monto;
            boolean esIngreso = t.getCuentaDestinoId() != null &&  
                                 t.getCuentaDestinoId().equals(cuenta.getId()) &&
                                 (t.getCuentaOrigenId() == null || !t.getCuentaOrigenId().equals(cuenta.getId()));
            
            if (esIngreso) {
                monto = "+ " + cuenta.getMoneda() + " " + String.format("%.2f", t.getMonto());
            } else {
                monto = "- " + cuenta.getMoneda() + " " + String.format("%.2f", t.getMonto());
            }
            
            tableModel.addRow(new Object[]{fecha, hora, tipo, descripcion, monto, estado});
        }
    }
    
    private String formatearTipo(String tipo) {
        return switch (tipo) {
            case "TRANSFERENCIA" -> "Transferencia Saliente";
            case "DEPOSITO" -> "Depósito Entrante";
            case "RETIRO" -> "Retiro ATM";
            case "PAGO_SERVICIO" -> "Pago de Servicio";
            case "RECARGA" -> "Recarga";
            default -> tipo;
        };
    }
    
    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Inter", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT_INDIGO);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 24, 10, 24));
        
        // Hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_INDIGO_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_INDIGO);
            }
        });
        
        return btn;
    }
}