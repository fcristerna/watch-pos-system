/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smods_FK;

/**
 *
 * @author fercristerna
 */
public class Ventas_FK {
    private int id_venta;
    private String fecha;           // DATETIME en BD, aquí como String para facilitar
    private Integer id_cliente;     // puede ser null
    private int id_producto;
    private int cantidad;
    private float precio_unit;
    private float descuento;
    private float subtotal;
    private String estado;
    private String nota;
    private String foto;

    public Ventas_FK(int id_venta, String fecha, Integer id_cliente, int id_producto, int cantidad,
                  float precio_unit, float descuento, float subtotal,
                  String estado, String nota, String foto) {
        this.id_venta = id_venta;
        this.fecha = fecha;
        this.id_cliente = id_cliente;
        this.id_producto = id_producto;
        this.cantidad = cantidad;
        this.precio_unit = precio_unit;
        this.descuento = descuento;
        this.subtotal = subtotal;
        this.estado = estado;
        this.nota = nota;
        this.foto = foto;
    }

    
    /*     private void b_elegirfotoActionPerformed(java.awt.event.ActionEvent evt) {                                             
        // TODO add your handling code here:
            elegirFoto();

    }                                            

    private void onProductoChange() {
    Integer idPro = idFromCombo(cb_producto);
    if (idPro == null) { 
        t_preciou.setText("");
        recalcularSubtotal();
        return;
    }
    String sql = "SELECT precio, stock FROM Productos WHERE id_producto=?";
    try (java.sql.PreparedStatement pst = micon.conectado().prepareStatement(sql)) {
        pst.setInt(1, idPro);
        try (java.sql.ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                // precio desde BD
                java.math.BigDecimal precio = rs.getBigDecimal("precio");
                t_preciou.setText(precio!=null ? precio.toPlainString() : "");
                // si quieres, puedes mostrar stock en el TextField/Label que prefieras
                // ej: t_estado.setText("Stock: "+rs.getInt("stock"));
            } else {
                t_preciou.setText("");
            }
        }
    } catch (Exception ex) {
        System.out.println("onProductoChange: " + ex.getMessage());
        t_preciou.setText("");
    }
    // cada que cambie el producto, recalculamos subtotal
    recalcularSubtotal();
}
    
    private void b_buscarMouseClicked(java.awt.event.MouseEvent evt) {                                      
        // TODO add your handling code here:
      String q = t_buscar.getText().trim();
    if (q.isEmpty()){ llenar_tabla(); return; }
    String like = "%"+q+"%";
    String sql =
      "SELECT v.id_venta, v.fecha, IFNULL(c.nombre,'(Sin cliente)') AS cliente, " +
      "       CONCAT(p.sku,' - ',p.nombre) AS producto, v.cantidad, v.precio_unit, " +
      "       v.descuento, v.subtotal, v.estado, v.nota, v.foto, v.id_cliente, v.id_producto " +
      "FROM Ventas v " +
      "LEFT JOIN Clientes c  ON c.id_cliente  = v.id_cliente " +
      "INNER JOIN Productos p ON p.id_producto = v.id_producto " +
      "WHERE c.nombre LIKE ? OR p.nombre LIKE ? OR p.sku LIKE ? OR v.estado LIKE ? OR v.nota LIKE ? " +
      "ORDER BY v.id_venta DESC";
    DefaultTableModel m = (DefaultTableModel) table_ventas.getModel();
    m.setRowCount(0);
    try (java.sql.PreparedStatement pst = micon.conectado().prepareStatement(sql)){
        pst.setString(1, like);
        pst.setString(2, like);
        pst.setString(3, like);
        pst.setString(4, like);
        pst.setString(5, like);
        try (java.sql.ResultSet rs = pst.executeQuery()){
            while (rs.next()){
                m.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getInt(5), rs.getBigDecimal(6),
                    rs.getBigDecimal(7), rs.getBigDecimal(8), rs.getString(9),
                    rs.getString(10), rs.getString(11), rs.getObject(12), rs.getObject(13)
                });
            }
        }
    } catch(Exception ex){ System.out.println("buscar ventas: "+ex.getMessage()); }
    table_ventas.clearSelection();
    limpiar_campos();
    }                                     

    private void b_nuevoMouseClicked(java.awt.event.MouseEvent evt) {                                     
        // TODO add your handling code here:
if ("Nuevo".equals(b_nuevo.getText())){
    setModo("nuevo");
    limpiar_campos();
    t_estado.setText("PENDIENTE");
    t_foto.setText("/Users/fercristerna/fotos3_3/Ventas/sin_nom.jpg");
    cargarFoto();             
    
        t_foto.setText("/Users/fercristerna/Downloads/sin_nom.jpg");
        cargarFoto();// <-- pinta la foto por defecto
    cb_cliente.requestFocus();
} else {
    Integer idCli = idFromCombo(cb_cliente); // puede ser null
    Integer idPro = idFromCombo(cb_producto);
    if (idPro==null){ JOptionPane.showMessageDialog(this, "Selecciona un producto."); return; }
    recalcularSubtotal();
    if (t_preciou.getText().trim().isEmpty()) {
    onProductoChange(); // vuelve a jalarlo de BD
}
    String sql = "INSERT INTO Ventas(id_cliente,id_producto,cantidad,precio_unit,descuento,subtotal,estado,nota,foto) VALUES(?,?,?,?,?,?,?,?,?)";
    try {
        micon.ejecutarSQL(sql,
            idCli, idPro,
            parseIntOrZero(t_cantidad.getText()),
            parseBig(t_preciou.getText()),
            parseBig(t_descuento.getText()),
            parseBig(t_subtotal.getText()),
            t_estado.getText(),
            t_nota.getText(),
            t_foto.getText()
        );
        setModo("idle");
        llenar_tabla();
        limpiar_campos();
        l_foto.setIcon(null);
    } catch(Exception ex){
        JOptionPane.showMessageDialog(this, "Error al guardar: "+ex.getMessage());
    }
}
    }                                    

    private void b_editarActionPerformed(java.awt.event.ActionEvent evt) {                                         
        // TODO add your handling code here:
    if ("Editar".equals(b_editar.getText())){
        if (t_id.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this, "Selecciona una venta primero.");
            return;
        }
        setModo("editar");
        cb_cliente.requestFocus();
    } else {
        // Guardar edición -> UPDATE
        if (t_id.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this, "No hay ID para actualizar.");
            return;
        }
        Integer idCli = idFromCombo(cb_cliente);
        Integer idPro = idFromCombo(cb_producto);
        if (idPro==null){ JOptionPane.showMessageDialog(this, "Selecciona un producto."); return; }
        recalcularSubtotal();
        String sql = "UPDATE Ventas SET id_cliente=?, id_producto=?, cantidad=?, precio_unit=?, descuento=?, subtotal=?, estado=?, nota=?, foto=? " +
                     "WHERE id_venta=?";
        try {
            micon.ejecutarSQL(sql,
                idCli, idPro,
                parseIntOrZero(t_cantidad.getText()),
                parseBig(t_preciou.getText()),
                parseBig(t_descuento.getText()),
                parseBig(t_subtotal.getText()),
                t_estado.getText(),
                t_nota.getText(),
                t_foto.getText(),
                parseIntOrZero(t_id.getText())
            );
            setModo("idle");
            llenar_tabla();
        } catch(Exception ex){
            JOptionPane.showMessageDialog(this, "Error al actualizar: "+ex.getMessage());
        }
    }
        

    }                                        

    private void b_eliminarMouseClicked(java.awt.event.MouseEvent evt) {                                        
        // TODO add your handling code here:
    if (t_id.getText().trim().isEmpty()){ JOptionPane.showMessageDialog(this, "Selecciona una venta."); return; }
    int r = JOptionPane.showConfirmDialog(this, "¿Eliminar la venta "+t_id.getText()+"?", "Confirmar", JOptionPane.YES_NO_OPTION);
    if (r!=JOptionPane.YES_OPTION) return;
    micon.ejecutarSQL("DELETE FROM Ventas WHERE id_venta=?", parseIntOrZero(t_id.getText()));
    llenar_tabla(); limpiar_campos();

    }                                       

    private void cargarClientes() {
    cb_cliente.removeAllItems();
    cb_cliente.addItem(new Item(null, "— Sin cliente —"));
    String sql = "SELECT id_cliente, nombre FROM Clientes ORDER BY nombre";
    try (java.sql.PreparedStatement pst = micon.conectado().prepareStatement(sql);
         java.sql.ResultSet rs = pst.executeQuery()) {
        while (rs.next()) {
            cb_cliente.addItem(new Item(rs.getInt(1), rs.getString(2)));
        }
    } catch (Exception ex) {
        System.out.println("cargarClientes: " + ex.getMessage());
    }
    cb_cliente.setSelectedIndex(0);
}  
     private void cargarProductos() {
    cb_producto.removeAllItems();
    String sql = "SELECT id_producto, CONCAT(sku,' - ',nombre) AS etiqueta FROM Productos WHERE activo=1 ORDER BY nombre";
    try (java.sql.PreparedStatement pst = micon.conectado().prepareStatement(sql);
         java.sql.ResultSet rs = pst.executeQuery()) {
        while (rs.next()) {
            cb_producto.addItem(new Item(rs.getInt("id_producto"), rs.getString("etiqueta")));
        }
    } catch (Exception ex) {
        System.out.println("cargarProductos: " + ex.getMessage());
    }
}

    private void configurarTabla(){
    table_ventas.setModel(new DefaultTableModel(
        new Object[][]{},
        new String[]{"ID","Fecha","Cliente","Producto","Cantidad","Precio/unidad","Descuento","Subtotal","Estado","Notas","Foto","id_cliente","id_producto"}
    ));
    table_ventas.getColumnModel().getColumn(11).setMinWidth(0);
    table_ventas.getColumnModel().getColumn(11).setMaxWidth(0);
    table_ventas.getColumnModel().getColumn(11).setWidth(0);
    table_ventas.getColumnModel().getColumn(12).setMinWidth(0);
    table_ventas.getColumnModel().getColumn(12).setMaxWidth(0);
    table_ventas.getColumnModel().getColumn(12).setWidth(0);
}

    private void llenar_tabla(){
    String sql =
      "SELECT v.id_venta, v.fecha, IFNULL(c.nombre,'(Sin cliente)') AS cliente, " +
      "       CONCAT(p.sku,' - ',p.nombre) AS producto, v.cantidad, v.precio_unit, " +
      "       v.descuento, v.subtotal, v.estado, v.nota, v.foto, v.id_cliente, v.id_producto " +
      "FROM Ventas v " +
      "LEFT JOIN Clientes c  ON c.id_cliente  = v.id_cliente " +
      "INNER JOIN Productos p ON p.id_producto = v.id_producto " +
      "ORDER BY v.id_venta ASC";
    DefaultTableModel m = (DefaultTableModel) table_ventas.getModel();
    m.setRowCount(0);
    try (java.sql.PreparedStatement pst = micon.conectado().prepareStatement(sql);
         java.sql.ResultSet rs = pst.executeQuery()){
        while (rs.next()){
            m.addRow(new Object[]{
                rs.getInt(1), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getInt(5), rs.getBigDecimal(6),
                rs.getBigDecimal(7), rs.getBigDecimal(8), rs.getString(9),
                rs.getString(10), rs.getString(11), rs.getObject(12), rs.getObject(13)
            });
        }
    } catch(Exception ex){ System.out.println("llenar_tabla ventas: "+ex.getMessage()); }
    table_ventas.clearSelection();
    limpiar_campos();
}

    private void limpiar_campos(){
    t_id.setText("");
    // si manejas fecha manual, ponla; si no, queda vacía y la BD usará CURRENT_TIMESTAMP
    t_fecha.setText("");
    cb_cliente.setSelectedIndex(cb_cliente.getItemCount()>0 ? 0 : -1);
    cb_producto.setSelectedIndex(cb_producto.getItemCount()>0 ? 0 : -1);
    t_cantidad.setText("");
    t_preciou.setText("");
    t_descuento.setText("");
    t_subtotal.setText("");
    t_estado.setText("PENDIENTE");
    t_nota.setText("");
    t_foto.setText("");
    l_foto.setIcon(null);
}

    private void elegirFoto(){
    JFileChooser fc = new JFileChooser("/Users/fercristerna/fotos3_3/Ventas");
    fc.setFileFilter(new FileNameExtensionFilter("Imágenes","jpg","jpeg","png","gif","heic"));
    if (fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
        t_foto.setText(fc.getSelectedFile().getPath());
        cargarFoto();               
    }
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

    /**
     * @return the id_cliente
     */
    public Integer getId_cliente() {
        return id_cliente;
    }

    /**
     * @param id_cliente the id_cliente to set
     */
    public void setId_cliente(Integer id_cliente) {
        this.id_cliente = id_cliente;
    }

    /**
     * @return the id_producto
     */
    public int getId_producto() {
        return id_producto;
    }

    /**
     * @param id_producto the id_producto to set
     */
    public void setId_producto(int id_producto) {
        this.id_producto = id_producto;
    }

    /**
     * @return the cantidad
     */
    public int getCantidad() {
        return cantidad;
    }

    /**
     * @param cantidad the cantidad to set
     */
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    /**
     * @return the precio_unit
     */
    public float getPrecio_unit() {
        return precio_unit;
    }

    /**
     * @param precio_unit the precio_unit to set
     */
    public void setPrecio_unit(float precio_unit) {
        this.precio_unit = precio_unit;
    }

    /**
     * @return the descuento
     */
    public float getDescuento() {
        return descuento;
    }

    /**
     * @param descuento the descuento to set
     */
    public void setDescuento(float descuento) {
        this.descuento = descuento;
    }

    /**
     * @return the subtotal
     */
    public float getSubtotal() {
        return subtotal;
    }

    /**
     * @param subtotal the subtotal to set
     */
    public void setSubtotal(float subtotal) {
        this.subtotal = subtotal;
    }

    /**
     * @return the estado
     */
    public String getEstado() {
        return estado;
    }

    /**
     * @param estado the estado to set
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * @return the nota
     */
    public String getNota() {
        return nota;
    }

    /**
     * @param nota the nota to set
     */
    public void setNota(String nota) {
        this.nota = nota;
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
}
