package com.bancamovil.ui;

import com.bancamovil.models.Account;
import com.bancamovil.models.Transaction;
import com.bancamovil.services.TransactionService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardHomePanel extends JPanel {

    // Cambiamos a JPanel para contener los movimientos estilizados
    private JPanel movementsListPanel;
    private DashboardFrame dashboard;
    private Account cuenta;
    private TransactionService service;
    
    // Formateador de fecha simple: "04 Noviembre"
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMMM");

    public DashboardHomePanel(DashboardFrame dashboard, Account cuenta, TransactionService service) {
        this.dashboard = dashboard;
        this.cuenta = cuenta;
        this.service = service;

        initUI();
        cargarMovimientos();
    }

    private void initUI() {
        setOpaque(false);
        setLayout(new BorderLayout());
        this.setBorder(new EmptyBorder(5, 5, 5, 5)); 
        
        // El panel que contendrá los movimientos apilados verticalmente
        movementsListPanel = new JPanel();
        movementsListPanel.setLayout(new BoxLayout(movementsListPanel, BoxLayout.Y_AXIS));
        movementsListPanel.setBackground(new Color(240, 255, 240)); // Mismo color de fondo
        
        // Establecer una altura preferida para este panel. Esto ayuda al JScrollPane a funcionar
        // correctamente dentro del contenedor dinámico principal. 350px es un buen tamaño para unos 6-7 items.
        movementsListPanel.setPreferredSize(new Dimension(500, 350)); 
        movementsListPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
        
        // El JScrollPane es esencial para que la lista sea navegable
        JScrollPane sc = new JScrollPane(movementsListPanel);
        sc.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        sc.getViewport().setBackground(movementsListPanel.getBackground());
        
        sc.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sc.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        add(sc, BorderLayout.CENTER);
    }

    public void cargarMovimientos() {
        cuenta = dashboard.getCuentaActual(); 
        movementsListPanel.removeAll();
        
        if (cuenta == null || service == null) {
            movementsListPanel.add(new JLabel("No hay cuenta seleccionada o servicio no disponible."));
            movementsListPanel.revalidate();
            movementsListPanel.repaint();
            return;
        }
        
        // Limitamos a 10 para probar el scroll (aunque la UI solo muestre unos 6 o 7 visibles)
        List<Transaction> list = service.getRecentTransactions(cuenta, 10); 

        if (list == null || list.isEmpty()) {
            JLabel noMovements = new JLabel("No hay movimientos recientes en esta cuenta.", SwingConstants.CENTER);
            noMovements.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            // Usamos glue para centrar el mensaje verticalmente
            movementsListPanel.add(Box.createVerticalGlue());
            movementsListPanel.add(noMovements);
            movementsListPanel.add(Box.createVerticalGlue());
        } else {
            for (Transaction t : list) {
                // Separador visual entre items
                movementsListPanel.add(new JSeparator(SwingConstants.HORIZONTAL));
                
                // Usamos cuenta.getId() que es el ID de la cuenta actual.
                movementsListPanel.add(createMovementPanel(t, cuenta.getMoneda().toString(), cuenta.getId())); 
            }
        }
        
        movementsListPanel.revalidate();
        movementsListPanel.repaint();
    }
    
    /**
     * Crea un JPanel estilizado que simula un item de la lista de movimientos (similar a un historial móvil).
     * @param t La transacción.
     * @param monedaStr Símbolo de moneda de la cuenta (PEN o USD).
     * @param currentAccountId ID de la cuenta actual para determinar si es débito o crédito.
     */
    private JPanel createMovementPanel(Transaction t, String monedaStr, Integer currentAccountId) {
        
        // Si la cuenta origen de la transacción coincide con el ID de la cuenta actual, es un DEBITO.
        boolean isDebit = t.getCuentaOrigenId() != null && t.getCuentaOrigenId().equals(currentAccountId);
        
        // El monto que se muestra siempre debe ser positivo
        BigDecimal absoluteMonto = t.getMonto().abs();
        
        Color amountColor = isDebit ? Color.RED.darker() : new Color(34, 139, 34); // Rojo para débito, verde para crédito
        String amountPrefix = isDebit ? "- " : ""; // Solo agregar guion si es débito
        String currencySymbol = monedaStr.equals("PEN") ? "S/." : "$";
        String formattedAmount = currencySymbol + amountPrefix + String.format("%.2f", absoluteMonto);
        
        // --- Panel Principal (BorderLayout) ---
        JPanel itemPanel = new JPanel(new BorderLayout(10, 0));
        itemPanel.setBackground(new Color(250, 255, 250)); // Fondo ligeramente distinto para items
        itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60)); 
        itemPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // --- 1. Icono (Oeste) ---
        String iconText = t.getTipo().toString().substring(0, 1);
        
        JLabel iconLabel = new JLabel(iconText, SwingConstants.CENTER);
        iconLabel.setPreferredSize(new Dimension(30, 30));
        iconLabel.setOpaque(true);
        iconLabel.setBackground(new Color(150, 180, 255)); // Azul claro fijo
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setFont(new Font("Arial", Font.BOLD, 14));
        iconLabel.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        itemPanel.add(iconLabel, BorderLayout.WEST);

        // --- 2. Detalles (Centro) ---
        JPanel detailPanel = new JPanel();
        detailPanel.setLayout(new BoxLayout(detailPanel, BoxLayout.Y_AXIS));
        detailPanel.setOpaque(false);
        
        // Línea 1: Descripción
        JLabel lblDescription = new JLabel(t.getDescripcion());
        lblDescription.setFont(new Font("Arial", Font.BOLD, 13));
        lblDescription.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Línea 2: Fecha
        String dateStr = t.getFecha().toLocalDate().format(DATE_FORMAT);
        JLabel lblDate = new JLabel(dateStr);
        lblDate.setFont(new Font("Arial", Font.PLAIN, 11));
        lblDate.setForeground(Color.GRAY);
        lblDate.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        detailPanel.add(lblDescription);
        detailPanel.add(lblDate);
        itemPanel.add(detailPanel, BorderLayout.CENTER);

        // --- 3. Monto (Este) ---
        JLabel lblAmount = new JLabel(formattedAmount);
        lblAmount.setFont(new Font("Arial", Font.BOLD, 14));
        lblAmount.setForeground(amountColor);
        lblAmount.setHorizontalAlignment(SwingConstants.RIGHT);
        itemPanel.add(lblAmount, BorderLayout.EAST);
        
        return itemPanel;
    }
}