/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smods_FK;

import java.awt.Image;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author fercristerna
 */
public class Clientes_FK {
conexion_smods_FK micon = new conexion_smods_FK();    private int id_cliente;
    private String nombre;
    private String telefono;
    private String email;
    private String direccion;
    private String foto;
    
    public Clientes_FK (int id_cliente, String nombre, String telefono, String direccion, String foto) {
        this.id_cliente = id_cliente;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.foto = foto;
    }

      /*  private void llenar_tabla() {
        String sql = "SELECT id_cliente AS ID, nombre AS Nombre, telefono AS Telefono, " +
                 "email AS Email, direccion AS Direccion, foto AS Foto " +
                 "FROM Clientes_FK ORDER BY id_cliente ASC";
    table_clientes.setModel(
        micon.mostrar_datos((DefaultTableModel) table_clientes.getModel(), sql)
    );
    table_clientes.clearSelection();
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

    private void limpiar_text() {
        t_id.setText("");
    t_nombre.setText("");
    t_tel.setText("");
    t_email.setText("");
    t_dir.setText("");
    t_foto.setText("");
    l_foto.setIcon(null);
    }

private void desbloquear_text(boolean editar) {
    b_buscar.setEnabled(!editar);
    t_buscar.setEnabled(!editar);
    b_eliminar.setEnabled(!editar);
    b_editar.setEnabled(!editar);

    t_id.setEnabled(false);
    t_nombre.setEditable(editar);
    t_tel.setEditable(editar);
    t_email.setEditable(editar);
    t_dir.setEditable(editar);
    t_foto.setEditable(editar);
    b_elegirfoto.setEnabled(editar);
}

    private void b_buscarMouseClicked(java.awt.event.MouseEvent evt) {                                      
        // TODO add your handling code here:
        String q = t_buscar.getText().trim();
    if (q.isEmpty()) { llenar_tabla(); return; }

    String sql = "SELECT id_cliente AS ID, nombre AS Nombre, telefono AS Telefono, " +
                 "email AS Email, direccion AS Direccion, foto AS Foto " +
                 "FROM Clientes_FK WHERE nombre LIKE ? OR telefono LIKE ? OR email LIKE ? OR direccion LIKE ? " +
                 "ORDER BY nombre";

    DefaultTableModel m = (DefaultTableModel) table_clientes.getModel();
    m.setRowCount(0);
    try (java.sql.PreparedStatement pst = micon.conectado().prepareStatement(sql)) {
        for (int i = 1; i <= 4; i++) pst.setString(i, "%"+q+"%");
        try (java.sql.ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                m.addRow(new Object[]{
                    rs.getInt("ID"),
                    rs.getString("Nombre"),
                    rs.getString("Telefono"),
                    rs.getString("Email"),
                    rs.getString("Direccion"),
                    rs.getString("Foto")
                });
            }
        }
    } catch (Exception ex) {
        System.out.println("Buscar clientes: " + ex.getMessage());
    }
    table_clientes.clearSelection();
    limpiar_text();
    }                                     

    private void b_nuevoMouseClicked(java.awt.event.MouseEvent evt) {                                     
        // TODO add your handling code here:
    if ("Nuevo".equals(b_nuevo.getText())) {
        b_nuevo.setText("Guardar");
        desbloquear_text(true);
        limpiar_text();

        t_foto.setText("/Users/fercristerna/Downloads/sin_nom.jpg");
        cargar_foto();

        t_nombre.requestFocus();
    } else {
        String sql = "INSERT INTO Clientes_FK(nombre, telefono, email, direccion, foto) VALUES(?,?,?,?,?)";
        micon.ejecutarSQL(sql,
            t_nombre.getText(), t_tel.getText(), t_email.getText(), t_dir.getText(), t_foto.getText()
        );
        b_nuevo.setText("Nuevo");
        desbloquear_text(false);
        llenar_tabla();
    }
    }                                    

    private void b_editarActionPerformed(java.awt.event.ActionEvent evt) {                                         
        // TODO add your handling code here:
    if ("Editar".equals(b_editar.getText())) {
        if (t_id.getText().trim().isEmpty()) return; // nada seleccionado
        setModo("EDITAR");
        t_nombre.requestFocus();
    } else {
        String sql = "UPDATE Clientes_FK SET nombre=?, telefono=?, email=?, direccion=?, foto=? WHERE id_cliente=?";
        micon.ejecutarSQL(sql, t_nombre.getText(), t_tel.getText(), t_email.getText(), t_dir.getText(), t_foto.getText(), parseIntOrZero(t_id.getText()));
        setModo("NORMAL");
        llenar_tabla();
    }
    }                                        

    private void b_eliminarMouseClicked(java.awt.event.MouseEvent evt) {                                        
        // TODO add your handling code here:
       if (table_clientes.getRowCount()==0) { limpiar_text(); return; }
    if (!t_id.getText().trim().isEmpty()) {
        micon.ejecutarSQL("DELETE FROM Clientes_FK WHERE id_cliente=?", parseIntOrZero(t_id.getText()));
    }
    llenar_tabla(); limpiar_text();
    }                                       

    private void table_clientesMouseClicked(java.awt.event.MouseEvent evt) {                                            
        // TODO add your handling code here:
        int i = table_clientes.rowAtPoint(evt.getPoint());
    if (i < 0) return;
    t_id.setText(String.valueOf(table_clientes.getValueAt(i, 0)));
    t_nombre.setText(String.valueOf(table_clientes.getValueAt(i, 1)));
    t_tel.setText(String.valueOf(table_clientes.getValueAt(i, 2)));
    t_email.setText(String.valueOf(table_clientes.getValueAt(i, 3)));
    t_dir.setText(String.valueOf(table_clientes.getValueAt(i, 4)));
    t_foto.setText(String.valueOf(table_clientes.getValueAt(i, 5)));
    cargar_foto();
    }                                           

    private void b_elegirfotoMouseClicked(java.awt.event.MouseEvent evt) {                                          
        // TODO add your handling code here:

        JFileChooser fc = new JFileChooser("/Users/fercristerna/fotos3_3/Clientes");
    fc.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg","jpeg","png","gif"));
    if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
        t_foto.setText(fc.getSelectedFile().getPath());
        cargar_foto();
    }
    }  
    
    
    /**
     * @return the id_cliente
     */ 
    public int getId_cliente() {
        return id_cliente;
    }

    /**
     * @param id_cliente the id_cliente to set
     */
    public void setId_cliente(int id_cliente) {
        this.id_cliente = id_cliente;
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

