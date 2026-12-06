package client;
import javax.swing.*;
import com.formdev.flatlaf.FlatLightLaf;
public class Main {
 public static void main(String[] args){
  FlatLightLaf.setup();
  SwingUtilities.invokeLater(()->{
   var form=new LibraryForm(new HttpLibraryApi(System.getProperty("library.url","http://localhost:8080")));
   var frame=new JFrame("Библиотека: выдача и возврат");
   frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setContentPane(form.panel());
   frame.setSize(940,540);frame.setLocationRelativeTo(null);frame.setVisible(true);form.load();
  });
 }
}
