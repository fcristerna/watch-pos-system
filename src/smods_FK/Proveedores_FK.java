/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smods_FK;

/**
 *
 * @author fercristerna
 */
public class Proveedores_FK {
    private int id_proveedor;
    private String nombre;
    private String telefono;
    private String email;
    private String direccion;
    private String notas;
    private String foto;

    public Proveedores_FK(int id_proveedor, String nombre, String telefono, String email, String direccion, String notas,String foto) {
        this.id_proveedor = id_proveedor;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.notas = notas;
        this.foto = foto;
    }

    
    /* private void b_buscarMouseClicked(java.awt.event.MouseEvent evt) {                                      
        // TODO add your handling code here:
    String q = t_buscar.getText().trim();
    if (q.isEmpty()) { 
        llenar_tabla(); 
        return; 
    }

    String like = "%" + q + "%";
    String sql = "SELECT id_proveedor AS ID, nombre AS Nombre, telefono AS Teléfono, email AS Email, " +
                 "empresa AS Empresa, direccion AS Dirección, notas AS Notas, foto AS Foto " +
                 "FROM Proveedores " +
                 "WHERE nombre LIKE ? OR telefono LIKE ? OR email LIKE ? OR empresa LIKE ? " +
                 "OR direccion LIKE ? OR notas LIKE ? OR id_proveedor LIKE ? " +
                 "ORDER BY nombre";

    DefaultTableModel m = (DefaultTableModel) table_proveedores.getModel();
    m.setRowCount(0);

    try (java.sql.PreparedStatement pst = micon.conectado().prepareStatement(sql)) {
        for (int i = 1; i <= 7; i++) pst.setString(i, like);
        try (java.sql.ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                m.addRow(new Object[]{
                    rs.getInt("ID"), rs.getString("Nombre"), rs.getString("Teléfono"),
                    rs.getString("Email"), rs.getString("Empresa"),
                    rs.getString("Dirección"), rs.getString("Notas"), rs.getString("Foto")
                });
            }
        }
    } catch (Exception ex) { 
        JOptionPane.showMessageDialog(this, "Error al buscar: " + ex.getMessage());
    }

    table_proveedores.clearSelection(); 
    limpiar_text();    
    }                                     

    private void b_editarActionPerformed(java.awt.event.ActionEvent evt) {                                         
        // TODO add your handling code here:
    if ("Editar".equals(b_editar.getText())) {
        b_editar.setText("Guardar");
        b_nuevo.setEnabled(false); b_eliminar.setEnabled(false); b_buscar.setEnabled(false);
        desbloquear_text(); t_id.setEditable(false); t_nombre.requestFocus();
    } else {
        bloquear_text();
        String sql = "UPDATE Proveedores SET nombre=?, telefono=?, email=?, empresa=?, direccion=?, notas=?, foto=? " +
                     "WHERE id_proveedor=?";
        micon.ejecutarSQL(sql,
            t_nombre.getText(), t_telefono.getText(), t_email.getText(),
            t_empresa.getText(), t_direccion.getText(), t_notas.getText(), t_foto.getText(),
            parseIntOrZero(t_id.getText())
        );
        b_editar.setText("Editar");
        b_nuevo.setEnabled(true); b_eliminar.setEnabled(true); b_buscar.setEnabled(true);
        llenar_tabla();
    }
    }                                        

    private void b_eliminarActionPerformed(java.awt.event.ActionEvent evt) {                                           
        // TODO add your handling code here:
    if (table_proveedores.getRowCount()==0) { limpiar_text(); return; }
    if (!t_id.getText().trim().isEmpty()) {
        micon.ejecutarSQL("DELETE FROM Proveedores WHERE id_proveedor=?",
                          parseIntOrZero(t_id.getText()));
    }
    llenar_tabla(); limpiar_text();
    }                                          

    private void b_buscarActionPerformed(java.awt.event.ActionEvent evt) {                                         
        // TODO add your handling code here:

    }                                        

    private void b_elegirfotoMouseClicked(java.awt.event.MouseEvent evt) {                                          
        // TODO add your handling code here:
    JFileChooser fc = new JFileChooser("/Users/fercristerna/fotos3_3/Proveedores");
    fc.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg","jpeg","png","gif"));
    if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
        String rutaSel = fc.getSelectedFile().getPath();
        t_foto.setText(rutaSel);
        cargar_foto();
    }
    }                                         

    private void t_nombreKeyPressed(java.awt.event.KeyEvent evt) {                                    
        // TODO add your handling code here:
        if (evt.getKeyCode()==KeyEvent.VK_ENTER) t_telefono.requestFocus();
    }                                   

    private void t_telefonoKeyPressed(java.awt.event.KeyEvent evt) {                                      
        // TODO add your handling code here:
        if (evt.getKeyCode()==KeyEvent.VK_ENTER) t_email.requestFocus();
    }                                     

    private void t_emailKeyPressed(java.awt.event.KeyEvent evt) {                                   
        // TODO add your handling code here:
        if (evt.getKeyCode()==KeyEvent.VK_ENTER) t_empresa.requestFocus();
    }                                  

    private void t_empresaKeyPressed(java.awt.event.KeyEvent evt) {                                     
        // TODO add your handling code here:
        if (evt.getKeyCode()==KeyEvent.VK_ENTER) t_direccion.requestFocus();
    }                                    

    private void t_direccionKeyPressed(java.awt.event.KeyEvent evt) {                                       
        // TODO add your handling code here:
        if (evt.getKeyCode()==KeyEvent.VK_ENTER) t_notas.requestFocus(); 
    }                                      

    private void t_notasKeyPressed(java.awt.event.KeyEvent evt) {                                   
        // TODO add your handling code here:
        if (evt.getKeyCode()==KeyEvent.VK_ENTER) t_foto.requestFocus(); 
    }                                  

    private void t_fotoKeyPressed(java.awt.event.KeyEvent evt) {                                  
        // TODO add your handling code here:
        if (evt.getKeyCode()==KeyEvent.VK_ENTER) b_nuevo.requestFocus();
    }                                 

    private void b_nuevoMouseClicked(java.awt.event.MouseEvent evt) {                                     
        // TODO add your handling code here:
    if ("Nuevo".equals(b_nuevo.getText())) {
        b_nuevo.setText("Guardar");
        limpiar_text();
        b_editar.setEnabled(false);
        b_eliminar.setEnabled(false);
        b_buscar.setEnabled(false);
        t_foto.setText("/Users/fercristerna/Downloads/sin_nom.jpg");
        cargar_foto();
        desbloquear_text();
        t_nombre.requestFocus();
    } else { // Guardar -> INSERT
        bloquear_text();
        if (t_nombre.getText().trim().isEmpty()) { // validación mínima
            JOptionPane.showMessageDialog(this,"Nombre es obligatorio"); 
            desbloquear_text(); t_nombre.requestFocus(); return;
        }
        String sql = "INSERT INTO Proveedores(nombre,telefono,email,empresa,direccion,notas,foto) VALUES(?,?,?,?,?,?,?)";
        micon.ejecutarSQL(sql,
            t_nombre.getText(), t_telefono.getText(), t_email.getText(),
            t_empresa.getText(), t_direccion.getText(), t_notas.getText(), t_foto.getText()
        );
        b_nuevo.setText("Nuevo");
        b_editar.setEnabled(true);
        b_eliminar.setEnabled(true);
        b_buscar.setEnabled(true);
        llenar_tabla();
        limpiar_text();
    }
    }                                    

    public void cargar_foto() {
    String url = t_foto.getText(); if (url==null || url.isEmpty()) { l_foto.setIcon(null); return; }
    ImageIcon img = new ImageIcon(url);
    Icon ico = new ImageIcon(img.getImage().getScaledInstance(l_foto.getWidth(), l_foto.getHeight(), Image.SCALE_DEFAULT));
    l_foto.setIcon(ico);
}

    public void limpiar_text() {
    t_id.setText(""); t_nombre.setText(""); t_telefono.setText(""); t_email.setText("");
    t_empresa.setText(""); t_direccion.setText(""); t_notas.setText(""); t_foto.setText("");
    l_foto.setIcon(null);
}

    public void desbloquear_text() {
    t_id.setEnabled(false); t_id.setEditable(false);
    t_nombre.setEditable(true); t_telefono.setEditable(true); t_email.setEditable(true);
    t_empresa.setEditable(true); t_direccion.setEditable(true); t_notas.setEditable(true); t_foto.setEditable(true);
}

    public void bloquear_text() {
    t_id.setEnabled(false); t_id.setEditable(false);
    t_nombre.setEditable(false); t_telefono.setEditable(false); t_email.setEditable(false);
    t_empresa.setEditable(false); t_direccion.setEditable(false); t_notas.setEditable(false); t_foto.setEditable(false);
}

    
    
    /**
     * @return the id_proveedor
     */
    public int getId_proveedor() {
        return id_proveedor;
    }

    /**
     * @param id_proveedor the id_proveedor to set
     */
    public void setId_proveedor(int id_proveedor) {
        this.id_proveedor = id_proveedor;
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
     * @return the telefono
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * @param telefono the telefono to set
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * @return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email the email to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return the direccion
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * @param direccion the direccion to set
     */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /**
     * @return the notas
     */
    public String getNotas() {
        return notas;
    }

    /**
     * @param notas the notas to set
     */
    public void setNotas(String notas) {
        this.notas = notas;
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
