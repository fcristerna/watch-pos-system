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
 * @author kevin
 */
public class V_Encargos_FK extends javax.swing.JFrame {
conexion_smods_FK micon = new conexion_smods_FK();
    /**
     * Creates new form V_encargos1
     */
    public V_Encargos_FK(conexion_smods_FK micon) {
        this.micon = micon;
        initComponents();
    setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
    t_id.setEditable(false); t_id.setEnabled(false);

    // estados disponibles
    cb_estado.removeAllItems();
    cb_estado.addItem("PENDIENTE");
    cb_estado.addItem("ORDENADO");
    cb_estado.addItem("EN_CAMINO");
    cb_estado.addItem("RECIBIDO");
    cb_estado.addItem("CANCELADO");

    // arranca en modo NORMAL (todo bloqueado, botones estándar)
    setModo("NORMAL");
    micon.conectar();
configurarTabla();   // <--- AQUI
cargarCombos();
llenar_tabla();
    }

    

    // ---- util para ocultar columnas de la JTable ----
private void ocultarColumna(int col) {
    table_encargos.getColumnModel().getColumn(col).setMinWidth(0);
    table_encargos.getColumnModel().getColumn(col).setMaxWidth(0);
    table_encargos.getColumnModel().getColumn(col).setWidth(0);
}

private static class ComboItem {
    int id; String label;
    ComboItem(int id, String label) { this.id = id; this.label = label; }
    @Override public String toString() { return label; }
}

private int idSeleccionado(javax.swing.JComboBox cb) {
    Object o = cb.getSelectedItem();
    return (o instanceof ComboItem) ? ((ComboItem)o).id : 0;
}

private void seleccionarPorId(javax.swing.JComboBox cb, int id) {
    for (int i = 0; i < cb.getItemCount(); i++) {
        Object o = cb.getItemAt(i);
        if (o instanceof ComboItem && ((ComboItem)o).id == id) {
            cb.setSelectedIndex(i);
            return;
        }
    }
}


private void setModo(String modo) {
    boolean normal = "NORMAL".equals(modo);
    boolean nuevo  = "NUEVO".equals(modo);
    boolean editar = "EDITAR".equals(modo);

    // textos de botones
    b_nuevo.setText(nuevo ? "Guardar" : "Nuevo");
    b_editar.setText(editar ? "Guardar" : "Editar");

    // habilitar botones
    b_buscar.setEnabled(normal);
    t_buscar.setEnabled(normal);

    b_eliminar.setEnabled(normal);
    // En NORMAL puedes presionar Nuevo o Editar para cambiar de modo
    b_nuevo.setEnabled(normal || nuevo);   // en NUEVO solo queda activo "Guardar" (b_nuevo)
    b_editar.setEnabled(normal || editar); // en EDITAR solo queda activo "Guardar" (b_editar)

    // Cuando estoy en NUEVO, desactivo Editar/Eliminar/Buscar
    if (nuevo) {
        b_editar.setEnabled(false);
        b_eliminar.setEnabled(false);
        b_buscar.setEnabled(false);
        t_buscar.setEnabled(false);
    }

    // Cuando estoy en EDITAR, desactivo Nuevo/Eliminar/Buscar
    if (editar) {
        b_nuevo.setEnabled(false);
        b_eliminar.setEnabled(false);
        b_buscar.setEnabled(false);
        t_buscar.setEnabled(false);
    }

    // campos
    t_id.setEnabled(false);
    boolean edicion = nuevo || editar;

    cb_proveedor.setEnabled(edicion);
    cb_producto.setEnabled(edicion);
    t_cantidad.setEditable(edicion);
    t_costo.setEditable(edicion);
    cb_estado.setEnabled(edicion);
    t_fecha_estimada.setEditable(edicion);
    t_nota.setEditable(edicion);
    t_foto.setEditable(edicion);
    b_elegirfoto.setEnabled(edicion);
}

private void cargarCombos() {
    cb_proveedor.removeAllItems();
    try (java.sql.Statement st = micon.conectado().createStatement();
         java.sql.ResultSet rs = st.executeQuery(
             "SELECT id_proveedor, nombre FROM Proveedores ORDER BY nombre")) {
        while (rs.next()) {
            cb_proveedor.addItem(new ComboItem(rs.getInt(1), rs.getString(2)));
        }
    } catch (Exception ex) {
        System.out.println("Combo proveedores: " + ex.getMessage());
    }

    // Productos activos
    cb_producto.removeAllItems();
    try (java.sql.Statement st = micon.conectado().createStatement();
         java.sql.ResultSet rs = st.executeQuery(
             "SELECT id_producto, nombre FROM Productos WHERE activo=1 ORDER BY nombre")) {
        while (rs.next()) {
            cb_producto.addItem(new ComboItem(rs.getInt(1), rs.getString(2)));
        }
    } catch (Exception ex) {
        System.out.println("Combo productos: " + ex.getMessage());
    }
}

private void limpiar_text() {
    t_id.setText("");
    if (cb_proveedor.getItemCount()>0) cb_proveedor.setSelectedIndex(0);
    if (cb_producto.getItemCount()>0) cb_producto.setSelectedIndex(0);
    t_cantidad.setText("");
    t_costo.setText("");
    cb_estado.setSelectedItem("PENDIENTE");
    t_fecha_estimada.setText("");
    t_nota.setText("");
    t_foto.setText("");
    l_foto.setIcon(null);
}

// ---- llenar tabla ----
private void llenar_tabla() {
    String sql =
        "SELECT e.id_encargo AS ID, e.id_proveedor AS IdProv, e.id_producto AS IdProd, " +
        "p.nombre AS Proveedor, pr.nombre AS Producto, e.cantidad AS Cantidad, e.costo_unit AS Costo, " +
        "e.estado AS Estado, e.fecha_estimada AS FechaEstimada, e.nota AS Nota, e.foto AS Foto " +
        "FROM Encargos e " +
        "JOIN Proveedores p ON p.id_proveedor=e.id_proveedor " +
        "JOIN Productos pr ON pr.id_producto=e.id_producto " +
        "ORDER BY e.id_encargo DESC";

    DefaultTableModel m = (DefaultTableModel) table_encargos.getModel();
    m.setRowCount(0); // limpiamos
    try (var pst = micon.conectado().prepareStatement(sql);
         var rs  = pst.executeQuery()) {
        while (rs.next()) {
            m.addRow(new Object[]{
                rs.getInt("ID"),
                rs.getInt("IdProv"),
                rs.getInt("IdProd"),
                rs.getString("Proveedor"),
                rs.getString("Producto"),
                rs.getInt("Cantidad"),
                rs.getBigDecimal("Costo"),
                rs.getString("Estado"),
                rs.getString("FechaEstimada"),
                rs.getString("Nota"),
                rs.getString("Foto")
            });
        }
    } catch (Exception ex) {
        System.out.println("llenar_tabla encargos: " + ex.getMessage());
    }
    table_encargos.clearSelection();
    limpiar_text();
}

private void cargar_foto() {
    String ruta = t_foto.getText();
    if (ruta == null || ruta.isBlank()) { l_foto.setIcon(null); return; }
    int w = Math.max(1, l_foto.getWidth());
    int h = Math.max(1, l_foto.getHeight());
    ImageIcon img = new ImageIcon(ruta);
    Icon icono = new ImageIcon(img.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
    l_foto.setIcon(icono);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        t_id = new javax.swing.JTextField();
        cb_proveedor = new javax.swing.JComboBox();
        cb_producto = new javax.swing.JComboBox();
        t_cantidad = new javax.swing.JTextField();
        t_costo = new javax.swing.JTextField();
        cb_estado = new javax.swing.JComboBox<>();
        t_fecha_estimada = new javax.swing.JTextField();
        t_nota = new javax.swing.JTextField();
        t_foto = new javax.swing.JTextField();
        b_elegirfoto = new javax.swing.JButton();
        l_foto = new javax.swing.JLabel();
        t_buscar = new javax.swing.JTextField();
        b_buscar = new javax.swing.JButton();
        b_nuevo = new javax.swing.JButton();
        b_editar = new javax.swing.JButton();
        b_eliminar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        table_encargos = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setText("ID");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 90, -1));

        jLabel2.setText("Proveedor");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 90, -1));

        jLabel3.setText("Producto");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, 90, -1));

        jLabel4.setText("Cantidad");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 90, -1));

        jLabel5.setText("Costo");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 140, 90, -1));

        jLabel6.setText("Estado");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 170, 90, -1));

        jLabel7.setText("Fecha estimada");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 200, 90, -1));

        jLabel8.setText("Nota");
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 230, 90, -1));

        jLabel9.setText("Foto");
        getContentPane().add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 260, 90, -1));
        getContentPane().add(t_id, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 20, 71, -1));

        cb_proveedor.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(cb_proveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 50, -1, -1));

        cb_producto.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(cb_producto, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 80, -1, -1));

        t_cantidad.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                t_cantidadKeyPressed(evt);
            }
        });
        getContentPane().add(t_cantidad, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 110, 71, -1));

        t_costo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                t_costoKeyPressed(evt);
            }
        });
        getContentPane().add(t_costo, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 140, 71, -1));

        cb_estado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(cb_estado, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 170, -1, -1));

        t_fecha_estimada.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                t_fecha_estimadaKeyPressed(evt);
            }
        });
        getContentPane().add(t_fecha_estimada, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 200, 71, -1));

        t_nota.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                t_notaKeyPressed(evt);
            }
        });
        getContentPane().add(t_nota, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 230, 71, -1));
        getContentPane().add(t_foto, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 260, 71, -1));

        b_elegirfoto.setText("...");
        b_elegirfoto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                b_elegirfotoMouseClicked(evt);
            }
        });
        getContentPane().add(b_elegirfoto, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 260, -1, 20));
        getContentPane().add(l_foto, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 20, 380, 330));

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

        table_encargos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Proveedor", "Producto", "Cantidad", "Costo", "Estado", "Fecha Estimada", "Nota", "Foto"
            }
        ));
        table_encargos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                table_encargosMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(table_encargos);

        getContentPane().add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 360, 830, 140));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void b_elegirfotoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_b_elegirfotoMouseClicked
        // TODO add your handling code here:

        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Imágenes","jpg","jpeg","png","gif"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            t_foto.setText(fc.getSelectedFile().getPath());
            cargar_foto();
        }
    }//GEN-LAST:event_b_elegirfotoMouseClicked

    private void b_buscarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_b_buscarMouseClicked
        // TODO add your handling code here:
    String q = t_buscar.getText().trim();
    if (q.isEmpty()) { llenar_tabla(); return; }

    // Asegura cabeceras correctas
    if (table_encargos.getColumnModel().getColumnCount() != 11) {
        configurarTabla();
    }

    String sql =
      "SELECT e.id_encargo AS ID, e.id_proveedor AS IdProv, e.id_producto AS IdProd, " +
      "p.nombre AS Proveedor, pr.nombre AS Producto, e.cantidad AS Cantidad, e.costo_unit AS Costo, " +
      "e.estado AS Estado, e.fecha_estimada AS FechaEstimada, e.nota AS Nota, e.foto AS Foto " +
      "FROM Encargos e " +
      "JOIN Proveedores p ON p.id_proveedor=e.id_proveedor " +
      "JOIN Productos pr ON pr.id_producto=e.id_producto " +
      "WHERE p.nombre LIKE ? OR pr.nombre LIKE ? OR e.estado LIKE ? OR e.nota LIKE ? " +
      "ORDER BY e.id_encargo DESC";

    DefaultTableModel m = (DefaultTableModel) table_encargos.getModel();
    m.setRowCount(0);
    try (var pst = micon.conectado().prepareStatement(sql)) {
        String like = "%"+q+"%";
        pst.setString(1, like); pst.setString(2, like);
        pst.setString(3, like); pst.setString(4, like);
        try (var rs = pst.executeQuery()) {
            while (rs.next()) {
                m.addRow(new Object[]{
                    rs.getInt("ID"),
                    rs.getInt("IdProv"),
                    rs.getInt("IdProd"),
                    rs.getString("Proveedor"),
                    rs.getString("Producto"),
                    rs.getInt("Cantidad"),
                    rs.getBigDecimal("Costo"),
                    rs.getString("Estado"),
                    rs.getString("FechaEstimada"),
                    rs.getString("Nota"),
                    rs.getString("Foto")
                });
            }
        }
    } catch (Exception ex) { System.out.println("Buscar encargos: " + ex.getMessage()); }
    ocultarColumna(1);
    ocultarColumna(2);
    table_encargos.clearSelection();
    limpiar_text();
    }//GEN-LAST:event_b_buscarMouseClicked

    private void b_nuevoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_b_nuevoMouseClicked
        // TODO add your handling code here:
        if ("Nuevo".equals(b_nuevo.getText())) {
            b_nuevo.setText("Guardar");
            setModo("NUEVO");
            t_foto.setText("/ruta/a/sin_nom.jpg");
            cargar_foto();
            limpiar_text();
            cb_estado.setSelectedItem("PENDIENTE");
            t_foto.setText("");
            
        t_foto.setText("/Users/fercristerna/Downloads/sin_nom.jpg");
        cargar_foto();
            t_cantidad.requestFocus();
        } else {
            String sql = "INSERT INTO Encargos(id_proveedor, id_producto, cantidad, costo_unit, estado, fecha_estimada, nota, foto) " +
            "VALUES(?,?,?,?,?,?,?,?)";
            micon.ejecutarSQL(sql,
                idSeleccionado(cb_proveedor),
                idSeleccionado(cb_producto),
                parseIntOrZero(t_cantidad.getText()),
                parseDecimalOrZero(t_costo.getText()),
                String.valueOf(cb_estado.getSelectedItem()),
                emptyToNull(t_fecha_estimada.getText()),
                t_nota.getText(),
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
            t_cantidad.requestFocus();
        } else {
            String sql = "UPDATE Encargos SET id_proveedor=?, id_producto=?, cantidad=?, costo_unit=?, estado=?, " +
            "fecha_estimada=?, nota=?, foto=? WHERE id_encargo=?";
            micon.ejecutarSQL(sql,
                idSeleccionado(cb_proveedor),
                idSeleccionado(cb_producto),
                parseIntOrZero(t_cantidad.getText()),
                parseDecimalOrZero(t_costo.getText()),
                String.valueOf(cb_estado.getSelectedItem()),
                emptyToNull(t_fecha_estimada.getText()),
                t_nota.getText(),
                t_foto.getText(),
                parseIntOrZero(t_id.getText())
            );
            setModo("NORMAL");
            llenar_tabla();
        }
    }//GEN-LAST:event_b_editarActionPerformed

    private void b_eliminarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_b_eliminarMouseClicked
        // TODO add your handling code here:
        if (table_encargos.getRowCount()==0) { limpiar_text(); return; }
        if (!t_id.getText().trim().isEmpty()) {
            micon.ejecutarSQL("DELETE FROM Encargos WHERE id_encargo=?", parseIntOrZero(t_id.getText()));
        }
        llenar_tabla(); limpiar_text();
    }//GEN-LAST:event_b_eliminarMouseClicked

    private void table_encargosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_table_encargosMouseClicked
        // TODO add your handling code here:
    int i = table_encargos.rowAtPoint(evt.getPoint());
    if (i<0) return;

    t_id.setText(String.valueOf(table_encargos.getValueAt(i, 0)));
    int idProv = Integer.parseInt(String.valueOf(table_encargos.getValueAt(i, 1)));
    int idProd = Integer.parseInt(String.valueOf(table_encargos.getValueAt(i, 2)));
    seleccionarPorId(cb_proveedor, idProv);
    seleccionarPorId(cb_producto, idProd);

    t_cantidad.setText(String.valueOf(table_encargos.getValueAt(i, 5)));
    t_costo.setText(String.valueOf(table_encargos.getValueAt(i, 6)));
    cb_estado.setSelectedItem(String.valueOf(table_encargos.getValueAt(i, 7)));
    t_fecha_estimada.setText(String.valueOf(table_encargos.getValueAt(i, 8)));
    t_nota.setText(String.valueOf(table_encargos.getValueAt(i, 9)));
    t_foto.setText(String.valueOf(table_encargos.getValueAt(i,10)));
    cargar_foto();
    }//GEN-LAST:event_table_encargosMouseClicked
private void configurarTabla() {
    table_encargos.setModel(new DefaultTableModel(
        new Object[][]{},
        new String[]{
            "ID",          // 0
            "IdProv",      // 1 (oculta)
            "IdProd",      // 2 (oculta)
            "Proveedor",   // 3
            "Producto",    // 4
            "Cantidad",    // 5
            "Costo",       // 6
            "Estado",      // 7
            "Fecha Estimada", // 8
            "Nota",        // 9
            "Foto"         // 10
        }
    ));
    ocultarColumna(1);
    ocultarColumna(2);
}
    
    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        // TODO add your handling code here:
        micon.conectar();
        setModo("NORMAL");

    ocultarColumna(1);
    ocultarColumna(2);
    cargarCombos();   
    llenar_tabla();
    }//GEN-LAST:event_formWindowOpened

    private void t_cantidadKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_t_cantidadKeyPressed
        // TODO add your handling code here:
                    if (evt.getKeyCode() == KeyEvent.VK_ENTER) t_costo.requestFocus(); 

    }//GEN-LAST:event_t_cantidadKeyPressed

    private void t_costoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_t_costoKeyPressed
        // TODO add your handling code here:
                    if (evt.getKeyCode() == KeyEvent.VK_ENTER) t_fecha_estimada.requestFocus(); 

    }//GEN-LAST:event_t_costoKeyPressed

    private void t_fecha_estimadaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_t_fecha_estimadaKeyPressed
            if (evt.getKeyCode() == KeyEvent.VK_ENTER) t_nota.requestFocus(); 

        // TODO add your handling code here:
    }//GEN-LAST:event_t_fecha_estimadaKeyPressed

    private void t_notaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_t_notaKeyPressed
            if (evt.getKeyCode() == KeyEvent.VK_ENTER) t_foto.requestFocus(); 
        // TODO add your handling code here:
    }//GEN-LAST:event_t_notaKeyPressed

        private int parseIntOrZero(String s) {
    try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
}

private java.math.BigDecimal parseDecimalOrZero(String s) {
    try { return new java.math.BigDecimal(s.trim()); } catch (Exception e) { return java.math.BigDecimal.ZERO; }
}

private String emptyToNull(String s) {
    if (s==null) return null;
    s = s.trim();
    return s.isEmpty() ? null : s;
}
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
            java.util.logging.Logger.getLogger(V_Encargos_FK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(V_Encargos_FK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(V_Encargos_FK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(V_Encargos_FK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
            conexion_smods_FK micon = new conexion_smods_FK();
            micon.conectar();
            new V_Encargos_FK(micon).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton b_buscar;
    private javax.swing.JButton b_editar;
    private javax.swing.JButton b_elegirfoto;
    private javax.swing.JButton b_eliminar;
    private javax.swing.JButton b_nuevo;
    private javax.swing.JComboBox<String> cb_estado;
    private javax.swing.JComboBox cb_producto;
    private javax.swing.JComboBox cb_proveedor;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel l_foto;
    private javax.swing.JTextField t_buscar;
    private javax.swing.JTextField t_cantidad;
    private javax.swing.JTextField t_costo;
    private javax.swing.JTextField t_fecha_estimada;
    private javax.swing.JTextField t_foto;
    private javax.swing.JTextField t_id;
    private javax.swing.JTextField t_nota;
    private javax.swing.JTable table_encargos;
    // End of variables declaration//GEN-END:variables
}
