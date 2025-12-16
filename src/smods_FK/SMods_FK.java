/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package smods_FK;

import static java.awt.Frame.MAXIMIZED_BOTH;

/**
 *
 * @author fercristerna
 */
public class SMods_FK {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
   conexion_smods_FK micon = new conexion_smods_FK();
    micon.conectar();

    Menu_SMods_FK ventana = new Menu_SMods_FK(); 
    ventana.setVisible(true);
    }
    
}
