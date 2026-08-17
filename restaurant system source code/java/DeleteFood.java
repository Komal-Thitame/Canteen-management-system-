package com.java;


import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

	public class DeleteFood {

	   private JFrame mainFrame;
	   private JLabel headerLabel;
	   private JPanel controlPanel;
	   private JLabel id,name,price,quantity;
	   private static int count = 0;
	   GridLayout experimentLayout = new GridLayout(1,1);
	    ResultSet rs;

	    DeleteFood(){


	      prepareGUI();
	   }

	   public static void main(String[] args){
	      UpdateFood  swingControlDemo = new UpdateFood();
	      swingControlDemo.showButtonDemo();
	   }

	   private void prepareGUI(){
	      mainFrame = new JFrame("Delete!");
	      mainFrame.setSize(700,400);
		  mainFrame.getContentPane().setBackground(Color.gray);

	      mainFrame.setLayout(new GridLayout(3, 1));
	      mainFrame.addWindowListener(new WindowAdapter() {
	         public void windowClosing(WindowEvent windowEvent){
	            mainFrame.setVisible(false);
	         }
	      });
	      headerLabel = new JLabel("", JLabel.CENTER);

	      controlPanel = new JPanel();
	      controlPanel.setLayout(new FlowLayout());

	      mainFrame.add(headerLabel);
	      mainFrame.add(controlPanel);
	      mainFrame.setVisible(true);
	   }


	   public void showButtonDemo(){

			headerLabel.setText("AIUB Canteen");
			headerLabel.setFont(new Font(null, Font.BOLD, 27));
			headerLabel.setForeground(Color.white);
	  
	        name = new JLabel("Enter Name");
	        JTextField tf2=new JTextField();
	        tf2.setSize(100,30);
	        
	        JButton okButton = new JButton("DELETE");


	      okButton.addActionListener(new ActionListener() {
	         public void actionPerformed(ActionEvent e) {
	            PreparedStatement pst;
	            DBConnection con = new DBConnection();
	            try{
	                pst = con.mkDataBase().prepareStatement("DELETE FROM canteenmanagement.food where f_name = ?");
	                pst.setString(1,tf2.getText());
					
	                pst.execute();
	                
	                JOptionPane.showMessageDialog(null, "Item Deleted " + tf2.getText());
	                mainFrame.setVisible(false);
	                
	            }catch(Exception ex){
	                System.out.println(ex);
	                System.out.println("EEEE");
	                JOptionPane.showMessageDialog(null, "Item not found : " + tf2.getText());
	            }finally{
	                
	            }
	         }
	      });


	      
	      JPanel jp = new JPanel();
	      jp.add(name);
	      jp.add(tf2);
	    
	      jp.setSize(700,400);
	      jp.setLayout(experimentLayout);
	      controlPanel.add(jp);
	      jp.add(okButton);


	      
	      mainFrame.setVisible(true);
		  mainFrame.setLocationRelativeTo(null);
	   }

	public JLabel getPrice() {
		return price;
	}

	public void setPrice(JLabel price) {
		this.price = price;
	}

	public static int getCount() {
		return count;
	}

	public static void setCount(int count) {
		DeleteFood.count = count;
	}
	}



