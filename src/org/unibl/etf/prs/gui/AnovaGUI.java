package org.unibl.etf.prs.gui;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import org.apache.commons.math3.distribution.FDistribution;
import javax.swing.JLabel;

public class AnovaGUI 
{
	private JFrame frame;
	private JTable table;
    private DefaultTableModel model;
    private JLabel label;
    
    public static double SSE;
    private double vjerovatnoca = 0.95;

	public AnovaGUI() 
	{
		initialize();
	}
	
	public void showFrame()
	{
		frame.setVisible(true);
		frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
	}

	private void initialize() 
	{
		frame = new JFrame();
		frame.setBounds(100, 100, 450, 300);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		String[] kolonaIme = new String[4];
        kolonaIme[0] = "Variation";
        kolonaIme[1] = "Alternatives";
        kolonaIme[2] = "Error";
        kolonaIme[3] = "Total";
		
        Object[][] podaci = new Object[5][5];

        podaci[0][0] = "Sum of squares";
        podaci[1][0] = "Deg freedom";
        podaci[2][0] = "Mean square";
        podaci[3][0] = "Computed F";
        podaci[4][0] = "Tabulated F";

        model = new DefaultTableModel(podaci, kolonaIme);
        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        frame.getContentPane().add(scrollPane);
        
        // Računanje SSA
        double SSA = 0.0;
        
        double sumaSSA = 0.0;
        for(int i = 0; i < ProracunGUI.srednjaVrijednostPoKolonama.length; i++)
        {
        	double vrijednost = Math.pow((ProracunGUI.srednjaVrijednostPoKolonama[i] - ProracunGUI.ukupnaSrednjaVrijednost),2);
        	sumaSSA += vrijednost;
        }
        
        SSA = InterfejsGUI.brojMjerenja * sumaSSA;
        
        model.setValueAt("SSA= " + String.format(ProracunGUI.formatString, SSA), 0, 1);
       
        // Računanje SSE
        
        SSE = 0.0;
        for(int i = 0; i < ProracunGUI.podaci.length; i++)
        {
        	for(int j = 0; j < ProracunGUI.podaci[i].length; j++)
        	{
        		double vrijednost = Math.pow((ProracunGUI.podaci[i][j] - ProracunGUI.srednjaVrijednostPoKolonama[i]), 2);
        		SSE += vrijednost;
        	}
        	
        }
  
        model.setValueAt("SSE= " + String.format(ProracunGUI.formatString, SSE), 0, 2);
        
        // SST = SSA + SSE
        
        double SST = SSA + SSE;
        model.setValueAt("SST= " + String.format(ProracunGUI.formatString, SST), 0, 3);
        
        int Deg_Freedom_Alt = InterfejsGUI.brojAlternativa - 1;
        int Deg_Freedom_Error = InterfejsGUI.brojAlternativa * (InterfejsGUI.brojMjerenja - 1);
        int Deg_Fredom_Total = InterfejsGUI.brojAlternativa * InterfejsGUI.brojMjerenja - 1;
        
        model.setValueAt("k - 1 = " + Deg_Freedom_Alt, 1, 1);
        model.setValueAt("k * (n - 1) = " + Deg_Freedom_Error, 1, 2);
        model.setValueAt("k * n - 1 = " + Deg_Fredom_Total, 1, 3);

        
		double varijansaSumeKvadrataSSA = SSA / Deg_Freedom_Alt;
		double varijansaSumeKvadrataSSE = SSE / Deg_Freedom_Error;
		
		model.setValueAt("(s_a)^2 = " + String.format(ProracunGUI.formatString, varijansaSumeKvadrataSSA), 2 ,1);
		model.setValueAt("(s_e)^2 = " + String.format(ProracunGUI.formatString, varijansaSumeKvadrataSSE), 2 ,2);
		
		double F_test = varijansaSumeKvadrataSSA / varijansaSumeKvadrataSSE;
		
		model.setValueAt(String.format(ProracunGUI.formatString, varijansaSumeKvadrataSSA) + " / " + String.format(ProracunGUI.formatString, varijansaSumeKvadrataSSE) + " = " + String.format("%.2f", F_test), 3 ,1);
		
		FDistribution fDistribution = new FDistribution(Deg_Freedom_Alt, Deg_Freedom_Error);
		
		double fRaspodjela = fDistribution.inverseCumulativeProbability(vjerovatnoca);
		
		model.setValueAt("F[ " + vjerovatnoca + " ; " + Deg_Freedom_Alt + " , " + Deg_Freedom_Error + " ] = " + String.format("%.2f", fRaspodjela) , 4 , 1);
		
		String zakljucak;
		
		if (F_test > fRaspodjela) 
		{
		    zakljucak = "<html>* Izračunato F > tabelarno F<br>" + "->" + vjerovatnoca * 100 + "% - tno povjerenje da su razlike izmedju alternativa statistički značajne</html>";
		} 
		else 
		{
			zakljucak = "<html>* Izračunato F < tabelarno F<br>" + "->" + vjerovatnoca * 100 + "% - tno povjerenje da razlike izmedju alternativa NISU statistički značajne</html>";
		}
		
		label = new JLabel("<html>ZAKLJUČCI IZ PRIMJERA<br>"
		        + "* SSA / SST = " + String.format("%.4f", SSA / SST) + 
		        "<br> -> " + String.format("%.2f", (SSA / SST) * 100) + "% ukupne varijacije u mjerenjima je zbog razlika između alternativa"
		        		+ "<br> * SSE / SST = " + String.format(ProracunGUI.formatString, SSE / SST) + 
		        		"<br> -> " + String.format("%.2f", (SSE / SST) * 100) + "% ukupne varijacije u mjerenjima je zbog grešaka u mjerenjima" 
		        		+ "<br><b>" + zakljucak + "</b></html>");
		
		frame.getContentPane().add(label, BorderLayout.SOUTH);
	}

}
