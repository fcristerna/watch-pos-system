/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smods_FK;

/**
 *
 * @author fercristerna
 */
public class Productos_FK {
    private int id_producto;
    private String sku;
    private String nombre;
    private float precio;
    private int stock;
    private boolean activo;
    private String foto;

    public Productos_FK(int id_producto, String sku, String nombre, float precio, int stock, boolean activo, String foto) {
        this.id_producto = id_producto;
        this.sku = sku;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.activo = activo;
        this.foto = foto;
    }
    
    /*
        private void b_nuevoMouseClicked(java.awt.event.MouseEvent evt) {                                     
        // TODO add your handling code here:
  if ("Nuevo".equals(b_nuevo.getText())) {
        b_nuevo.setText("Guardar");
        limpiar_text();
        b_editar.setEnabled(false); b_eliminar.setEnabled(false); b_buscar.setEnabled(false);
        chk_activo.setSelected(true);
        t_foto.setText("/Users/fercristerna/Downloads/sin_nom.jpg"); cargar_foto();
        desbloquear_text(); t_sku.requestFocus();
    } else { // Guardar -> INSERT
        bloquear_text();
        String sql = "INSERT INTO Productos(sku,nombre,movimiento,material,cristal,color,precio,stock,activo,foto) VALUES(?,?,?,?,?,?,?,?,?,?)";
        micon.ejecutarSQL(sql,
            t_sku.getText(), t_nombre.getText(), t_movimiento.getText(), t_material.getText(),
            t_cristal.getText(), t_color.getText(), parseOrZero(t_precio.getText()),
            parseIntOrZero(t_stock.getText()), chk_activo.isSelected()?1:0, t_foto.getText()
        );
        b_nuevo.setText("Nuevo");
        b_editar.setEnabled(true); b_eliminar.setEnabled(true); b_buscar.setEnabled(true);
        llenar_tabla(); limpiar_text();
    }
    }                                    

    private void b_elegirfotoMouseClicked(java.awt.event.MouseEvent evt) {                                          
        // TODO add your handling code here:
        
    JFileChooser fc = new JFileChooser("/Users/fercristerna/fotos3_3/Productos");
    fc.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg","jpeg","png","gif"));
    if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
        String rutaSel = fc.getSelectedFile().getPath();
        t_foto.setText(rutaSel); cargar_foto();
    }
    }                                         

    private void b_eliminarMouseClicked(java.awt.event.MouseEvent evt) {                                        
        // TODO add your handling code here:
    if (table_productos.getRowCount()==0) { limpiar_text(); return; }
    if (!t_id.getText().trim().isEmpty()) {
    micon.ejecutarSQL("DELETE FROM Productos WHERE sku=?", t_sku.getText());
    }
    llenar_tabla(); limpiar_text();
    }                                       

    private void b_editarActionPerformed(java.awt.event.ActionEvent evt) {                                         
        // TODO add your handling code here:
    if ("Editar".equals(b_editar.getText())) {
        b_editar.setText("Guardar");
        b_nuevo.setEnabled(false); b_eliminar.setEnabled(false); b_buscar.setEnabled(false);
        desbloquear_text(); t_id.setEditable(false); t_nombre.requestFocus();
    } else { // Guardar edición -> UPDATE
        bloquear_text();
        String sql = "UPDATE Productos SET sku=?, nombre=?, movimiento=?, material=?, cristal=?, color=?, precio=?, stock=?, activo=?, foto=? WHERE id_producto=?";
        micon.ejecutarSQL(sql,
            t_sku.getText(), t_nombre.getText(), t_movimiento.getText(), t_material.getText(),
            t_cristal.getText(), t_color.getText(), parseOrZero(t_precio.getText()),
            parseIntOrZero(t_stock.getText()), chk_activo.isSelected()?1:0, t_foto.getText(),
            parseIntOrZero(t_id.getText())
        );
        b_editar.setText("Editar");
        b_nuevo.setEnabled(true); b_eliminar.setEnabled(true); b_buscar.setEnabled(true);
        llenar_tabla();
    }
        
    }                                        

    private void b_buscarMouseClicked(java.awt.event.MouseEvent evt) {                                      
        // TODO add your handling code here:
    String q = t_buscar.getText().trim();
    if (q.isEmpty()) { llenar_tabla(); return; }

    boolean isNum = q.matches("\\d+(\\.\\d+)?");
    String sql = "SELECT id_producto AS ID, sku AS SKU, nombre AS Nombre, movimiento AS Movimiento," +
                 " material AS Material, cristal AS Cristal, color AS Color, precio AS Precio," +
                 " stock AS Stock, activo AS Activo, foto AS Foto " +
                 "FROM Productos WHERE sku LIKE ? OR nombre LIKE ? OR movimiento LIKE ? OR material LIKE ? " +
                 "OR cristal LIKE ? OR color LIKE ? " +
                 (isNum ? "OR id_producto=? OR precio=? OR stock=? OR activo=? " : "") +
                 "ORDER BY nombre";

    DefaultTableModel m = (DefaultTableModel) table_productos.getModel();
    m.setRowCount(0);
    try (java.sql.PreparedStatement pst = micon.conectado().prepareStatement(sql)) {
        int i = 1;
        for (int k=0;k<6;k++) pst.setString(i++, "%"+q+"%");
        if (isNum) {
            int qi = (int) Double.parseDouble(q);
            java.math.BigDecimal qd = new java.math.BigDecimal(q);
            pst.setInt(i++, qi);          // id_producto
            pst.setBigDecimal(i++, qd);   // precio
            pst.setInt(i++, qi);          // stock
            pst.setInt(i++, qi);          // activo
        }
        try (java.sql.ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                m.addRow(new Object[]{
                    rs.getInt("ID"), rs.getString("SKU"), rs.getString("Nombre"),
                    rs.getString("Movimiento"), rs.getString("Material"), rs.getString("Cristal"),
                    rs.getString("Color"), rs.getBigDecimal("Precio"), rs.getInt("Stock"),
                    rs.getInt("Activo"), rs.getString("Foto")
                });
            }
        }
    } catch (Exception ex) { System.out.println("Buscar: " + ex.getMessage()); }

    table_productos.clearSelection();
    limpiar_text();
    }                   
     public void llenar_tabla() {
    String miconsulta =
       "SELECT id_producto AS ID, sku AS SKU, nombre AS Nombre, movimiento AS Movimiento, " +
             "material AS Material, cristal AS Cristal, color AS Color, precio AS Precio, "
            + "stock AS Stock, activo AS Activo, foto AS Foto FROM Productos";
    table_productos.setModel(
        micon.mostrar_datos((DefaultTableModel) this.table_productos.getModel(), miconsulta)
    );

    table_productos.clearSelection();
    limpiar_text(); // deja todo vacío
}
    
       public void cargar_foto() {
       String urlImagen = this.t_foto.getText();
       ImageIcon img = new ImageIcon(urlImagen);
       Icon micono = new ImageIcon(img.getImage().getScaledInstance(this.l_foto.getWidth(), this.l_foto.getHeight(), Image.SCALE_DEFAULT));
       this.l_foto.setIcon(micono);
   }
    
    public void llenar_text() {
    if (table_productos.getRowCount()==0) return;
    t_id.setText(String.valueOf(table_productos.getValueAt(0, 0)));
    t_sku.setText(String.valueOf(table_productos.getValueAt(0, 1)));
    t_nombre.setText(String.valueOf(table_productos.getValueAt(0, 2)));
    t_movimiento.setText(String.valueOf(table_productos.getValueAt(0, 3)));
    t_material.setText(String.valueOf(table_productos.getValueAt(0, 4)));
    t_cristal.setText(String.valueOf(table_productos.getValueAt(0, 5)));
    t_color.setText(String.valueOf(table_productos.getValueAt(0, 6)));
    t_precio.setText(String.valueOf(table_productos.getValueAt(0, 7)));
    t_stock.setText(String.valueOf(table_productos.getValueAt(0, 8)));
    Object a = table_productos.getValueAt(0, 9);
    chk_activo.setSelected(a!=null && ("1".equals(a.toString()) || "true".equalsIgnoreCase(a.toString())));
    t_foto.setText(String.valueOf(table_productos.getValueAt(0,10)));
    cargar_foto();
}
    
    public void limpiar_text() {
    this.t_id.setText("");
    this.t_sku.setText("");
    this.t_nombre.setText("");
    this.t_movimiento.setText("");
    this.t_material.setText("");
    this.t_cristal.setText("");
    this.t_color.setText("");
    this.t_foto.setText("");
    this.t_precio.setText("");
    this.t_stock.setText("");
    this.chk_activo.setSelected(true);
    this.t_sku.requestFocus();
}

public void desbloquear_text() {
    t_id.setEnabled(false); t_id.setEditable(false);
    t_sku.setEditable(true);
    t_nombre.setEditable(true);
    t_movimiento.setEditable(true);
    t_material.setEditable(true);
    t_cristal.setEditable(true);
    t_color.setEditable(true);
    t_foto.setEditable(true);
    t_precio.setEditable(true);
    t_stock.setEditable(true);
    chk_activo.setEnabled(true);
}

public void bloquear_text() {
    t_id.setEnabled(false); t_id.setEditable(false);
    t_sku.setEditable(false);
    t_nombre.setEditable(false);
    t_movimiento.setEditable(false);
    t_material.setEditable(false);
    t_cristal.setEditable(false);
    t_color.setEditable(false);
    t_foto.setEditable(false);
    t_precio.setEditable(false);
    t_stock.setEditable(false);
    chk_activo.setEnabled(false);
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
     * @return the sku
     */
    public String getSku() {
        return sku;
    }

    /**
     * @param sku the sku to set
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * @return the nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @param nombre the nombre to set
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * @return the precio
     */
    public float getPrecio() {
        return precio;
    }

    /**
     * @param precio the precio to set
     */
    public void setPrecio(float precio) {
        this.precio = precio;
    }

    /**
     * @return the stock
     */
    public int getStock() {
        return stock;
    }

    /**
     * @param stock the stock to set
     */
    public void setStock(int stock) {
        this.stock = stock;
    }

    /**
     * @return the activo
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * @param activo the activo to set
     */
    public void setActivo(boolean activo) {
        this.activo = activo;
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
