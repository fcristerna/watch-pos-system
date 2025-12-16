/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package smods_FK;

import java.awt.Image;
import java.awt.event.KeyEvent;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author fercristerna
 */
public class V_Pagos_FK extends javax.swing.JFrame {
 conexion_smods_FK micon = new conexion_smods_FK();
    /**
     * Creates new form V_Pagos
     */
    public V_Pagos_FK() {
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        t_id.setEditable(false); t_id.setEnabled(false);

        // Arranca bloqueado
        setModo("NORMAL");
    }
    
    private void cargarMetodosPago() {
    // Lista base
    String[] base = { "EFECTIVO", "TARJETA", "TRANSFERENCIA", "MERCADO PAGO", "PAYPAL" };

    java.util.LinkedHashSet<String> metodos = new java.util.LinkedHashSet<>();
    for (String s : base) metodos.add(s);

    // Agrega los distintos ya existentes en la BD (si hay)
    try (java.sql.Statement st = micon.conectado().createStatement();
         java.sql.ResultSet rs = st.executeQuery("SELECT DISTINCT metodo FROM Pagos WHERE metodo IS NOT NULL AND metodo<>'' ORDER BY metodo")) {
        while (rs.next()) metodos.add(rs.getString(1));
    } catch (Exception ex) {
        System.out.println("cargarMetodosPago: " + ex.getMessage());
    }

    // Llena el combo
    cb_metodo.removeAllItems();
    for (String s : metodos) cb_metodo.addItem(s);

    // (Opcional) permitir escribir uno nuevo manualmente
    cb_metodo.setEditable(true);
}

    
    private static class ComboItem {
        int id; String label;
        ComboItem(int id, String label){ this.id=id; this.label=label; }
        @Override public String toString(){ return label; }
    }
    private int idSeleccionado(javax.swing.JComboBox cb) {
        Object o = cb.getSelectedItem();
        return (o instanceof ComboItem) ? ((ComboItem)o).id : 0;
    }
    private void seleccionarPorId(javax.swing.JComboBox cb, int id) {
        for (int i=0; i<cb.getItemCount(); i++) {
            Object o = cb.getItemAt(i);
            if (o instanceof ComboItem && ((ComboItem)o).id==id) { cb.setSelectedIndex(i); return; }
        }
    }
    
    
    
    private void setModo(String modo) {
        boolean normal = "NORMAL".equals(modo);
        boolean nuevo  = "NUEVO".equals(modo);
        boolean editar = "EDITAR".equals(modo);

        b_nuevo.setText(nuevo ? "Guardar" : "Nuevo");
        b_editar.setText(editar ? "Guardar" : "Editar");

        b_buscar.setEnabled(normal);
        t_buscar.setEnabled(normal);
        b_eliminar.setEnabled(normal);

        if (nuevo) {
            b_editar.setEnabled(false);
            b_eliminar.setEnabled(false);
            b_buscar.setEnabled(false);
            t_buscar.setEnabled(false);
        } else if (editar) {
            b_nuevo.setEnabled(false);
            b_eliminar.setEnabled(false);
            b_buscar.setEnabled(false);
            t_buscar.setEnabled(false);
        } else { // normal
            b_nuevo.setEnabled(true);
            b_editar.setEnabled(true);
        }

        boolean ed = nuevo || editar;
        cb_venta.setEnabled(ed);
        t_monto.setEditable(ed);
        cb_metodo.setEnabled(ed);
        t_fecha.setEditable(ed);
        t_referencia.setEditable(ed);
        t_foto.setEditable(ed);
        b_elegirfoto.setEnabled(ed);
    }
    
private void cargarVentas() {
    cb_venta.removeAllItems();
    String sql =
        "SELECT v.id_venta, " +
        "CONCAT('Venta ', v.id_venta, ' | Subtotal: ', v.subtotal, ' | ', DATE_FORMAT(v.fecha,'%Y-%m-%d')) AS etiqueta " +
        "FROM Ventas v " +
        "ORDER BY v.id_venta ASC";

    try (java.sql.Statement st = micon.conectado().createStatement();
         java.sql.ResultSet rs = st.executeQuery(sql)) {

        while (rs.next()) {
            cb_venta.addItem(new ComboItem(rs.getInt("id_venta"), rs.getString("etiqueta")));
        }
    } catch (Exception ex) {
        System.out.println("cargarVentas: " + ex.getMessage());
    }

    if (cb_venta.getItemCount() > 0) {
        cb_venta.setSelectedIndex(0);
    }
}
    
private void llenar_tabla() {
    String sql =
        "SELECT p.id_pago AS ID, p.id_venta AS IdVenta, " +
        "CONCAT('Venta ', v.id_venta, ' | Subtotal: ', v.subtotal) AS Venta, " +
        "p.monto AS Monto, p.metodo AS Metodo, p.fecha AS Fecha, " +      // <- p.fecha (no fecha_pago)
        "p.referencia AS Referencia, p.foto AS Foto " +
        "FROM Pagos p " +
        "JOIN Ventas v ON v.id_venta = p.id_venta " +
        "ORDER BY p.id_pago ASC";
    DefaultTableModel m = (DefaultTableModel) table_pagos.getModel();
    m.setRowCount(0);
    try (java.sql.Statement st = micon.conectado().createStatement();
         java.sql.ResultSet rs = st.executeQuery(sql)) {
        while (rs.next()) {
            m.addRow(new Object[]{
                rs.getInt("ID"),
                rs.getInt("IdVenta"),            // <- 2ª col = IdVenta (oculta)
                rs.getString("Venta"),
                rs.getBigDecimal("Monto"),
                rs.getString("Metodo"),
                rs.getString("Fecha"),
                rs.getString("Referencia"),
                rs.getString("Foto")
            });
        }
    } catch (Exception ex) { System.out.println("llenar_tabla pagos: " + ex.getMessage()); }
    table_pagos.clearSelection();
    limpiar();
}
    
    private void ocultarColumna(int col) {
        try {
            table_pagos.getColumnModel().getColumn(col).setMinWidth(0);
            table_pagos.getColumnModel().getColumn(col).setMaxWidth(0);
            table_pagos.getColumnModel().getColumn(col).setWidth(0);
        } catch (Exception ignore) {}
    }

    private void cargar_foto() {
        String ruta = t_foto.getText();
        if (ruta==null || ruta.isBlank()) { l_foto.setIcon(null); return; }
        int w = Math.max(1, l_foto.getWidth());
        int h = Math.max(1, l_foto.getHeight());
        ImageIcon img = new ImageIcon(ruta);
        Icon icono = new ImageIcon(img.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
        l_foto.setIcon(icono);
    }

    private void limpiar() {
        t_id.setText("");
        if (cb_venta.getItemCount()>0) cb_venta.setSelectedIndex(0);
        t_monto.setText("");
        cb_metodo.setSelectedIndex(0);
        t_fecha.setText("");
        t_referencia.setText("");
        t_foto.setText("");
        l_foto.setIcon(null);
    }
    
    private java.math.BigDecimal parseMoney(String s) {
        try { return new java.math.BigDecimal(s.trim()); } catch(Exception e){ return java.math.BigDecimal.ZERO; }
    }
    private int parseIntOrZero(String s) {
        try { return Integer.parseInt(s.trim()); } catch(Exception e){ return 0; }
    }
    private String emptyToNull(String s) {
        if (s==null) return null;
        s = s.trim();
        return s.isEmpty()? null : s;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        l_id = new javax.swing.JLabel();
        l_nombre = new javax.swing.JLabel();
        t_id = new javax.swing.JTextField();
        t_foto = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        t_referencia = new javax.swing.JTextField();
        t_monto = new javax.swing.JTextField();
        t_buscar = new javax.swing.JTextField();
        b_buscar = new javax.swing.JButton();
        b_nuevo = new javax.swing.JButton();
        b_editar = new javax.swing.JButton();
        b_eliminar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        table_pagos = new javax.swing.JTable();
        b_elegirfoto = new javax.swing.JButton();
        l_foto = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        t_fecha = new javax.swing.JTextField();
        cb_venta = new javax.swing.JComboBox();
        cb_metodo = new javax.swing.JComboBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        l_id.setText("ID");
        getContentPane().add(l_id, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 70, 29));

        l_nombre.setText("Venta");
        getContentPane().add(l_nombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 70, 29));

        t_id.setColumns(5);
        getContentPane().add(t_id, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 20, -1, -1));

        t_foto.setColumns(5);
        t_foto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                t_fotoKeyPressed(evt);
            }
        });
        getContentPane().add(t_foto, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 170, -1, -1));

        jLabel2.setText("Metodo");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, -1, -1));

        jLabel3.setText("Referencia");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 140, -1, -1));

        jLabel4.setText("Monto");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, -1, -1));

        t_referencia.setColumns(5);
        t_referencia.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                t_referenciaKeyPressed(evt);
            }
        });
        getContentPane().add(t_referencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 140, -1, -1));

        t_monto.setColumns(5);
        t_monto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                t_montoKeyPressed(evt);
            }
        });
        getContentPane().add(t_monto, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 110, -1, -1));

        t_buscar.setColumns(5);
        getContentPane().add(t_buscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 20, -1, -1));

        b_buscar.setText("Buscar");
        b_buscar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                b_buscarMouseClicked(evt);
            }
        });
        getContentPane().add(b_buscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 20, -1, -1));

        b_nuevo.setText("Nuevo");
        b_nuevo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                b_nuevoMouseClicked(evt);
            }
        });
        getContentPane().add(b_nuevo, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 60, -1, -1));

        b_editar.setText("Editar");
        b_editar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                b_editarActionPerformed(evt);
            }
        });
        getContentPane().add(b_editar, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 100, -1, -1));

        b_eliminar.setText("Eliminar");
        b_eliminar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                b_eliminarMouseClicked(evt);
            }
        });
        getContentPane().add(b_eliminar, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 140, -1, -1));

        table_pagos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Venta", "Metodo", "Monto", "Referencia", "Foto", "Fecha"
            }
        ));
        table_pagos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                table_pagosMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(table_pagos);

        getContentPane().add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 360, 830, 140));

        b_elegirfoto.setText("...");
        b_elegirfoto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                b_elegirfotoMouseClicked(evt);
            }
        });
        getContentPane().add(b_elegirfoto, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 170, -1, 20));
        getContentPane().add(l_foto, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 20, 380, 330));

        jLabel7.setText("Foto");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 170, -1, -1));

        jLabel5.setText("Fecha");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 200, 40, -1));

        t_fecha.setColumns(5);
        getContentPane().add(t_fecha, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 200, -1, -1));

        cb_venta.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(cb_venta, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 50, -1, -1));

        cb_metodo.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(cb_metodo, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 80, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void b_buscarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_b_buscarMouseClicked
        // TODO add your handling code here:
        String q = t_buscar.getText().trim();
        if (q.isEmpty()) { llenar_tabla(); return; }
String sql =
  "SELECT p.id_pago AS ID, p.id_venta AS IdVenta, " +
  "CONCAT('Venta ', v.id_venta, ' | Subtotal: ', v.subtotal) AS Venta, " + // v.subtotal
  "p.monto AS Monto, p.metodo AS Metodo, p.fecha AS Fecha, " +             // p.fecha
  "p.referencia AS Referencia, p.foto AS Foto " +
  "FROM Pagos p JOIN Ventas v ON v.id_venta=p.id_venta " +
  "WHERE p.metodo LIKE ? OR p.referencia LIKE ? OR v.id_venta LIKE ? " +
  "ORDER BY p.id_pago ASC";

DefaultTableModel m = (DefaultTableModel) table_pagos.getModel();
m.setRowCount(0);
try (java.sql.PreparedStatement pst = micon.conectado().prepareStatement(sql)) {
    pst.setString(1, "%"+q+"%");
    pst.setString(2, "%"+q+"%");
    pst.setString(3, "%"+q+"%");
    try (java.sql.ResultSet rs = pst.executeQuery()) {
        while (rs.next()) {
            m.addRow(new Object[]{
                rs.getInt("ID"),
                rs.getInt("IdVenta"),            // <- 2ª col
                rs.getString("Venta"),
                rs.getBigDecimal("Monto"),
                rs.getString("Metodo"),
                rs.getString("Fecha"),
                rs.getString("Referencia"),
                rs.getString("Foto")
            });
        }
    }
} catch (Exception ex) { System.out.println("Buscar pagos: " + ex.getMessage()); }
ocultarColumna(1);
table_pagos.clearSelection();
limpiar();
    }//GEN-LAST:event_b_buscarMouseClicked

    private void b_nuevoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_b_nuevoMouseClicked
        // TODO add your handling code here:
        if ("Nuevo".equals(b_nuevo.getText())) {
            setModo("NUEVO");
            limpiar();
            cb_metodo.setSelectedIndex(0);
            
        t_foto.setText("/Users/fercristerna/Downloads/sin_nom.jpg");
        cargar_foto();
            t_monto.requestFocus();
        } else {
String sql = "INSERT INTO Pagos(id_venta, monto, metodo, fecha, referencia, foto) VALUES(?,?,?,?,?,?)";
            micon.ejecutarSQL(sql,
                idSeleccionado(cb_venta),
                parseMoney(t_monto.getText()),
                String.valueOf(cb_metodo.getSelectedItem()),
                emptyToNull(t_fecha.getText()),
                t_referencia.getText(),
                t_foto.getText()
            );
            setModo("NORMAL");
            llenar_tabla();
        }
    }//GEN-LAST:event_b_nuevoMouseClicked

    private void b_editarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_b_editarActionPerformed
        // TODO add your handling code here:
        if ("Editar".equals(b_editar.getText())) {
            if (t_id.getText().trim().isEmpty()) return;
            setModo("EDITAR");
            t_monto.requestFocus();
        } else {
            String sql = "UPDATE Pagos SET id_venta=?, monto=?, metodo=?, fecha=?, "
                    + "referencia=?, foto=? WHERE id_pago=?";
            micon.ejecutarSQL(sql,
                idSeleccionado(cb_venta),
                parseMoney(t_monto.getText()),
                String.valueOf(cb_metodo.getSelectedItem()),
                emptyToNull(t_fecha.getText()),
                t_referencia.getText(),
                t_foto.getText(),
                parseIntOrZero(t_id.getText())
            );
            setModo("NORMAL");
            llenar_tabla();
        }
    }//GEN-LAST:event_b_editarActionPerformed

    private void b_eliminarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_b_eliminarMouseClicked
        // TODO add your handling code here:
        if (table_pagos.getRowCount()==0) { limpiar(); return; }
        if (!t_id.getText().trim().isEmpty()) {
            micon.ejecutarSQL("DELETE FROM Pagos WHERE id_pago=?", parseIntOrZero(t_id.getText()));
        }
        llenar_tabla(); limpiar();
    }//GEN-LAST:event_b_eliminarMouseClicked

    private void table_pagosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_table_pagosMouseClicked
        // TODO add your handling code here:
int i = table_pagos.rowAtPoint(evt.getPoint());
if (i < 0) return;

t_id.setText(String.valueOf(table_pagos.getValueAt(i, 0)));

// IdVenta está en la columna 1 (oculta)
Object v = table_pagos.getValueAt(i, 1);
Integer idVenta = null;
if (v instanceof Number) idVenta = ((Number) v).intValue();
else if (v != null && !"null".equalsIgnoreCase(String.valueOf(v)))
    idVenta = Integer.parseInt(String.valueOf(v));
if (idVenta != null) seleccionarPorId(cb_venta, idVenta);

t_monto.setText(String.valueOf(table_pagos.getValueAt(i, 3)));
cb_metodo.setSelectedItem(String.valueOf(table_pagos.getValueAt(i, 4)));
t_fecha.setText(String.valueOf(table_pagos.getValueAt(i, 5)));
t_referencia.setText(String.valueOf(table_pagos.getValueAt(i, 6)));
t_foto.setText(String.valueOf(table_pagos.getValueAt(i, 7)));
cargar_foto();
    }//GEN-LAST:event_table_pagosMouseClicked

    private void b_elegirfotoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_b_elegirfotoMouseClicked
        // TODO add your handling code here:

        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg","jpeg","png","gif"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            t_foto.setText(fc.getSelectedFile().getPath());
            cargar_foto();
        }
    }//GEN-LAST:event_b_elegirfotoMouseClicked

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        // TODO add your handling code here:
    micon.conectar();
    cargarVentas();          // si ya lo tienes
    cargarMetodosPago();     // <-- AQUI
    table_pagos.setModel(new DefaultTableModel(
    new Object[][]{},
    new String[]{"ID","IdVenta","Venta","Monto","Metodo","Fecha","Referencia","Foto"}
));
ocultarColumna(1); // ocultamos IdVenta (2ª col)
    llenar_tabla();
    setModo("NORMAL");

    }//GEN-LAST:event_formWindowOpened

    private void t_montoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_t_montoKeyPressed
        // TODO add your handling code here:
                    if (evt.getKeyCode() == KeyEvent.VK_ENTER) t_referencia.requestFocus(); 

    }//GEN-LAST:event_t_montoKeyPressed

    private void t_referenciaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_t_referenciaKeyPressed
        // TODO add your handling code here:
                    if (evt.getKeyCode() == KeyEvent.VK_ENTER) t_foto.requestFocus(); 

    }//GEN-LAST:event_t_referenciaKeyPressed

    private void t_fotoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_t_fotoKeyPressed
        // TODO add your handling code here:
                    if (evt.getKeyCode() == KeyEvent.VK_ENTER) t_fecha.requestFocus(); 

    }//GEN-LAST:event_t_fotoKeyPressed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(V_Pagos_FK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(V_Pagos_FK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(V_Pagos_FK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(V_Pagos_FK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new V_Pagos_FK().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton b_buscar;
    private javax.swing.JButton b_editar;
    private javax.swing.JButton b_elegirfoto;
    private javax.swing.JButton b_eliminar;
    private javax.swing.JButton b_nuevo;
    private javax.swing.JComboBox cb_metodo;
    private javax.swing.JComboBox cb_venta;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel l_foto;
    private javax.swing.JLabel l_id;
    private javax.swing.JLabel l_nombre;
    private javax.swing.JTextField t_buscar;
    private javax.swing.JTextField t_fecha;
    private javax.swing.JTextField t_foto;
    private javax.swing.JTextField t_id;
    private javax.swing.JTextField t_monto;
    private javax.swing.JTextField t_referencia;
    private javax.swing.JTable table_pagos;
    // End of variables declaration//GEN-END:variables
}
