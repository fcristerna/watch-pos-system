/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smods_FK;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author fercristerna
 */
public class conexion_smods_FK {
    private DefaultTableModel model;
    private Connection con;
    private String driver;
    private String user;
    private String pass;
    private String url;

    public conexion_smods_FK() {
        this.model = null;
        this.con = null;
        this.driver = "com.mysql.cj.jdbc.Driver";                
        this.user = "root";                                      
        this.pass = "170306lf";                                          
        this.url  = "jdbc:mysql://localhost:3306/SMods";
    }
    
    public Connection conectar()
    {
        setCon(null);
        try{
            Class.forName(getDriver());
            // Nos conectamos a la bd0
            setCon((Connection) DriverManager.getConnection(this.getUrl(), this.getUser(), this.getPass()));
            // Si la conexion fue exitosa mostramos un mensaje de conexion exitosa
             System.out.println("Conexion exitosa");
            if (getCon()!=null){              
               
            }
        }
        // Si la conexion NO fue exitosa mostramos un mensaje de error
        catch (ClassNotFoundException | SQLException e){
            //this.l_resp.setText("Error de conexion" + e);
        }
        return getCon();
    }
    
    public Connection conectado()
    {
      return getCon();

    }
    
    public void desconectar(){     //Por seguridad, cuando terminemos sentencias, cerramos la conexion o si la necesitamos cerrar por otro caso
                         //Ahora de nuevo con sera null
   
    try{
        getCon().close();
        System.out.println("La conexion la BD se ha cerrado");
         
    }catch(SQLException ex){

        }
                         
               
       
    }
    
public DefaultTableModel mostrar_datos(DefaultTableModel tabla, String sql) {
  try (PreparedStatement pst=conectado().prepareStatement(sql);
       ResultSet rs=pst.executeQuery()){
    ResultSetMetaData md=rs.getMetaData(); int n=md.getColumnCount();
    tabla.setRowCount(0);
    while(rs.next()){
      Object[] fila=new Object[n];
      for(int c=1;c<=n;c++) fila[c-1]=rs.getObject(c);
      tabla.addRow(fila);
    }
  } catch(Exception ex){ System.out.println("Error "+ex.getMessage()); }
  return tabla;
}

public int escalarEntero(String sql, Object... params) {
    try (PreparedStatement pst = conectado().prepareStatement(sql)) {
        for (int i=0;i<params.length;i++) pst.setObject(i+1, params[i]);
        try (ResultSet rs = pst.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    } catch (Exception e) { System.out.println("Escalar: " + e.getMessage()); return 0; }
}


    public void insertar_datos(String sql){
        try {
            PreparedStatement pst = getCon().prepareStatement(sql);
            
            pst.executeUpdate();
            
        }catch(SQLException ex){
            System.out.println("Error" + ex.getMessage());
        }
    }

    public void ejecutarSQL(String sql, Object... params) {
    if (getCon() == null) return;
    try (PreparedStatement pst = getCon().prepareStatement(sql)) {
        for (int i = 0; i < params.length; i++) pst.setObject(i + 1, params[i]);
        pst.executeUpdate();
    } catch (SQLException ex) {
        System.out.println("Error ejecutarSQL: " + ex.getMessage());
    }
}
    
    /**
     * @return the model
     */
    public DefaultTableModel getModel() {
        return model;
    }

    /**
     * @param model the model to set
     */
    public void setModel(DefaultTableModel model) {
        this.model = model;
    }

    /**
     * @return the con
     */
    public Connection getCon() {
        return con;
    }

    /**
     * @param con the con to set
     */
    public void setCon(Connection con) {
        this.con = con;
    }

    /**
     * @return the driver
     */
    public String getDriver() {
        return driver;
    }

    /**
     * @param driver the driver to set
     */
    public void setDriver(String driver) {
        this.driver = driver;
    }

    /**
     * @return the user
     */
    public String getUser() {
        return user;
    }

    /**
     * @param user the user to set
     */
    public void setUser(String user) {
        this.user = user;
    }

    /**
     * @return the pass
     */
    public String getPass() {
        return pass;
    }

    /**
     * @param pass the pass to set
     */
    public void setPass(String pass) {
        this.pass = pass;
    }

    /**
     * @return the url
     */
    public String getUrl() {
        return url;
    }

    /**
     * @param url the url to set
     */
    public void setUrl(String url) {
        this.url = url;
    }
}
