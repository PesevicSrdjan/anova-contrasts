package org.unibl.etf.prs.gui;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import org.apache.commons.math3.distribution.TDistribution;

public class KontrastGUI 
{
	private JFrame frame;
	private JTable table;
    private DefaultTableModel model;
	
	public KontrastGUI() 
	{
		initialize();
	}

	private void initialize() 
	{
		frame = new JFrame();
		frame.setBounds(100, 100, 450, 300);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		String[] kolonaIme = new String[3];
        kolonaIme[0] = "Par za poređenje";
        kolonaIme[1] = "Kontrast";
        kolonaIme[2] = "Interval Povjerenja";
        
        int brojParova = (InterfejsGUI.brojAlternativa * (InterfejsGUI.brojAlternativa - 1)) / 2;
        
        Object[][] data = new Object[brojParova][3];

        int index = 0;
        
        for (int i = 0; i < InterfejsGUI.brojAlternativa; i++) 
        {
            for (int j = i + 1; j < InterfejsGUI.brojAlternativa; j++) 
            {
                data[index][0] = "(" + "A" + (i + 1) + ", A" + (j + 1) + ")";
                double kontrast = 1 * ProracunGUI.efekti[i] + (-1) * ProracunGUI.efekti[j];
                data[index][1] = String.format(ProracunGUI.formatString,kontrast);
                data[index][2] = intervalPovjerenja(kontrast);
                index++;
            }
        }
        model = new DefaultTableModel(data, kolonaIme);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        frame.getContentPane().add(scrollPane);
	}
	
	public String intervalPovjerenja(double kontrast)
	{
		double alpha = 0.10; // 0.20
		double vjerovatnoca = 1 - alpha / 2;
		double Deg_Freedom_Error = InterfejsGUI.brojAlternativa * (InterfejsGUI.brojMjerenja - 1);
		
		TDistribution tDistribution = new TDistribution(Deg_Freedom_Error);
		double raspodjela = tDistribution.inverseCumulativeProbability(vjerovatnoca);
		double s_c = Math.sqrt((AnovaGUI.SSE / Deg_Freedom_Error)) * Math.sqrt(2.0 /((double)InterfejsGUI.brojAlternativa * InterfejsGUI.brojMjerenja));
		
		double c_1 = kontrast - raspodjela * s_c;
		double c_2 = kontrast + raspodjela * s_c;
		
		return "(c1,c2) = (" + String.format(ProracunGUI.formatString, c_1) + " , " + String.format(ProracunGUI.formatString, c_2) + ")";
	}
	
	public void showFrame()
	{
		frame.setVisible(true);
		frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
	}

}
