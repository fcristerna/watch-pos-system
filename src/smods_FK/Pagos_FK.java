/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smods_FK;

/**
 *
 * @author fercristerna
 */
public class Pagos_FK {
    private int id_pago;
    private int id_venta;
    private String metodo;          // guarda el texto tal cual (EFECTIVO, TARJETA, etc.)
    private float monto;
    private String referencia;
    private String foto;
    private String fecha;           // DATETIME en BD

    public Pagos_FK(int id_pago, int id_venta, String metodo, float monto,
                 String referencia, String foto, String fecha) {
        this.id_pago = id_pago;
        this.id_venta = id_venta;
        this.metodo = metodo;
        this.monto = monto;
        this.referencia = referencia;
        this.foto = foto;
        this.fecha = fecha;
    }

    /*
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
  /*  @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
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
    }// </editor-fold>                        

    private void b_buscarMouseClicked(java.awt.event.MouseEvent evt) {                                      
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
    }                                     

    private void b_nuevoMouseClicked(java.awt.event.MouseEvent evt) {                                     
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
    }                                    

    private void b_editarActionPerformed(java.awt.event.ActionEvent evt) {                                         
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
    }                                        
    private void b_elegirfotoMouseClicked(java.awt.event.MouseEvent evt) {                                          
        // TODO add your handling code here:

        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg","jpeg","png","gif"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            t_foto.setText(fc.getSelectedFile().getPath());
            cargar_foto();
        }
    }     
    
    private void b_eliminarMouseClicked(java.awt.event.MouseEvent evt) {                                        
        // TODO add your handling code here:
        if (table_pagos.getRowCount()==0) { limpiar(); return; }
        if (!t_id.getText().trim().isEmpty()) {
            micon.ejecutarSQL("DELETE FROM Pagos WHERE id_pago=?", parseIntOrZero(t_id.getText()));
        }
        llenar_tabla(); limpiar();
    }     
    
    /**
     * @return the id_pago
     */
    public int getId_pago() {
        return id_pago;
    }

    /**
     * @param id_pago the id_pago to set
     */
    public void setId_pago(int id_pago) {
        this.id_pago = id_pago;
    }

    /**
     * @return the id_venta
     */
    public int getId_venta() {
        return id_venta;
    }

    /**
     * @param id_venta the id_venta to set
     */
    public void setId_venta(int id_venta) {
        this.id_venta = id_venta;
    }

    /**
     * @return the metodo
     */
    public String getMetodo() {
        return metodo;
    }

    /**
     * @param metodo the metodo to set
     */
    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    /**
     * @return the monto
     */
    public float getMonto() {
        return monto;
    }

    /**
     * @param monto the monto to set
     */
    public void setMonto(float monto) {
        this.monto = monto;
    }

    /**
     * @return the referencia
     */
    public String getReferencia() {
        return referencia;
    }

    /**
     * @param referencia the referencia to set
     */
    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    /**
     * @return the foto
     */
    public String getFoto() {
        return foto;
    }

    /**
     * @param foto the foto to set
     */
    public void setFoto(String foto) {
        this.foto = foto;
    }

    /**
     * @return the fecha
     */
    public String getFecha() {
        return fecha;
    }

    /**
     * @param fecha the fecha to set
     */
    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
}
