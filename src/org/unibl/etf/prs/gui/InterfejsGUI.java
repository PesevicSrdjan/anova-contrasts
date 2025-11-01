package org.unibl.etf.prs.gui;

import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JButton;


public class InterfejsGUI 
{
	private JFrame frame;
	private JTextField brojAlternTextBox;
	private JTextField brojMjerenjaTextBox;
	
	public static int brojAlternativa;
	public static int brojMjerenja;


	public static void main(String[] args) 
	{
		EventQueue.invokeLater(new Runnable() 
		{
			public void run() 
			{
				try 
				{
					InterfejsGUI window = new InterfejsGUI();
					window.frame.setVisible(true);
					
				} 
				catch (Exception e) 
				{
					e.printStackTrace();
				}
			}
		});
	}
	
	public InterfejsGUI() {
		initialize();
	}

	private void initialize() 
	{
		frame = new JFrame();
		frame.setBounds(100, 100, 282, 229);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
		JLabel alternativeLabel = new JLabel("Broj alternativa:");
		alternativeLabel.setBounds(26, 47, 108, 14);
		frame.getContentPane().add(alternativeLabel);
		
		brojAlternTextBox = new JTextField();
		brojAlternTextBox.setBounds(147, 41, 96, 20);
		frame.getContentPane().add(brojAlternTextBox);
		brojAlternTextBox.setColumns(10);
		
		JLabel mjerenjaLabel = new JLabel("Broj mjerenja:");
		mjerenjaLabel.setBounds(26, 84, 108, 14);
		frame.getContentPane().add(mjerenjaLabel);
		
		brojMjerenjaTextBox = new JTextField();
		brojMjerenjaTextBox.setBounds(147, 78, 96, 20);
		frame.getContentPane().add(brojMjerenjaTextBox);
		brojMjerenjaTextBox.setColumns(10);
		
		JButton unosPodatakaButton = new JButton("Unesi Podatke");
		unosPodatakaButton.setBounds(67, 127, 121, 23);
		frame.getContentPane().add(unosPodatakaButton);
		
		unosPodatakaButton.addActionListener(_ ->
		{
			try 
			{
		        brojAlternativa = Integer.parseInt(brojAlternTextBox.getText().trim());
		        brojMjerenja = Integer.parseInt(brojMjerenjaTextBox.getText().trim());

		        if (brojAlternativa > 1 && brojMjerenja > 2) 
		        {
		            ProracunGUI drugiFrame = new ProracunGUI();
		            drugiFrame.showFrame();
		        }
		        else if(brojAlternativa < 2)
		        {
		            javax.swing.JOptionPane.showMessageDialog(frame, "Broj alternativa mora biti veći od 1!", "Greška", javax.swing.JOptionPane.ERROR_MESSAGE);
		        }
		        else if(brojMjerenja < 3)
		        {
		            javax.swing.JOptionPane.showMessageDialog(frame, "Broj mjerenja mora biti barem 3!", "Greška", javax.swing.JOptionPane.WARNING_MESSAGE);
		        }
		        else 
		        {
		            javax.swing.JOptionPane.showMessageDialog(frame, "Unesite brojeve veće od 0!", "Greška", javax.swing.JOptionPane.ERROR_MESSAGE);
		        }
		    } 
			catch (NumberFormatException e) 
			{
		        javax.swing.JOptionPane.showMessageDialog(frame, "Unesite validne brojeve!", "Greška", javax.swing.JOptionPane.ERROR_MESSAGE);
		    }
			
		});

	}
}
