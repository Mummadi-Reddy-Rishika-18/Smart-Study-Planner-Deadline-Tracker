package com.smartstudy;
import javax.swing.*;
public class Main {
 public static void main(String[] args){SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}
  try{new PlannerFrame().setVisible(true);}catch(Exception e){JOptionPane.showMessageDialog(null,"Unable to start planner:\n"+e.getMessage(),"Startup Error",JOptionPane.ERROR_MESSAGE);}});}
}