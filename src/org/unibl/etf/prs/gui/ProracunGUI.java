package org.unibl.etf.prs.gui;

import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class ProracunGUI 
{
	private JFrame frame;
	private JTable table;
    private DefaultTableModel model;
    private int brojDecimala = 0;
    
    public static double podaci[][];
    public static double srednjaVrijednostPoKolonama[];
    public static double ukupnaSrednjaVrijednost = 0.0;
    public static double efekti[];
    public static String formatString;

	 public ProracunGUI() 
	 {
		 initialize();
	 }


	private void initialize() 
	{
		frame = new JFrame();
		frame.setBounds(100, 100, 450, 300);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		int brojAlternativa = InterfejsGUI.brojAlternativa;
		int brojMjerenja = InterfejsGUI.brojMjerenja;
		
        String[] kolonaIme = new String[brojAlternativa + 2];
        kolonaIme[0] = "Mjerenja";
        
        for (int i = 1; i <= brojAlternativa; i++) 
        {
            kolonaIme[i] = "A" + i; 
        }
        kolonaIme[brojAlternativa + 1] = "Ukupna srednja vrijednost";
		
        
        Object[][] data = new Object[brojMjerenja + 2][brojAlternativa + 2];

        for (int i = 0; i < brojMjerenja; i++) 
        {
            data[i][0] = i + 1;
        }
        
        data[brojMjerenja][0] = "Sr. vrijednost kolone";
        data[brojMjerenja + 1][0] = "Efekti";

        model = new DefaultTableModel(data, kolonaIme);
        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        frame.getContentPane().add(scrollPane);
		
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        frame.add(buttonPanel,"South");
        
        JButton calculateButton = new JButton("Izračunaj");
        calculateButton.addActionListener(_ -> calculateValues(brojAlternativa, brojMjerenja));
        buttonPanel.add(calculateButton, "South");

        	
        JButton moreInfoButton = new JButton("ANOVA");
        buttonPanel.add(moreInfoButton,"East");
        
        moreInfoButton.addActionListener(_ -> 
        {
        	AnovaGUI treciFrame = new AnovaGUI();
        	treciFrame.showFrame();
        });
        
        JButton kontrastButton = new JButton("Kontrast");
        buttonPanel.add(kontrastButton,"East");
        
        kontrastButton.addActionListener(_-> 
        {
        	
        	KontrastGUI kontrastGUI = new KontrastGUI();
        	kontrastGUI.showFrame();
        	
        });
        
        frame.setVisible(true);
	}

	private void calculateValues(int brojAlternativa, int brojMjerenja) 
	{
        try 
        {	
        	podaci = new double[brojAlternativa][brojMjerenja];
        	efekti = new double[brojAlternativa];
    		srednjaVrijednostPoKolonama = new double[brojAlternativa];
    		for (int j = 1; j <= brojAlternativa; j++) 
            {
                for (int i = 0; i < brojMjerenja; i++) 
                {
                	double vrijednost = Double.parseDouble(model.getValueAt(i, j).toString());
                	if(j == 1 && i == 0)
                	{
                		brojDecimala = brojDecimala(vrijednost);
                		formatString = "%." + brojDecimala + "f";
                	}
                	podaci[j - 1][i] = vrijednost;
                }
            }
    		
            double ukupnaSrednja = 0;
            int totalValues = 0;
            

            for (int j = 1; j <= brojAlternativa; j++) 
            {
                double sum = 0;
                for (int i = 0; i < brojMjerenja; i++) 
                {
                	double vrijednost = Double.parseDouble(model.getValueAt(i, j).toString());
                    sum += vrijednost;
                }
                double srednjaKolone = sum / brojMjerenja;
                srednjaVrijednostPoKolonama[j - 1] = srednjaKolone;
                model.setValueAt(String.format(formatString, srednjaKolone), brojMjerenja, j);

                ukupnaSrednja += sum;
                totalValues += brojMjerenja;
            }

            // Ukupna srednja vrijednost
            double ukupnaSrednjaVrijednost = ukupnaSrednja / totalValues;
            ProracunGUI.ukupnaSrednjaVrijednost = ukupnaSrednjaVrijednost;
            model.setValueAt(String.format(formatString, ukupnaSrednjaVrijednost), brojMjerenja, brojAlternativa + 1);

            // Izračunavanje efekata
            for (int j = 1; j <= brojAlternativa; j++) 
            {
                double srVrijednostKolone = Double.parseDouble(model.getValueAt(brojMjerenja, j).toString());
                double efekat = srVrijednostKolone - ukupnaSrednjaVrijednost;
                efekti[j - 1] = efekat;
                model.setValueAt(String.format(formatString, efekat), brojMjerenja + 1, j);
            }

        } 
        catch (Exception ex) 
        {
            JOptionPane.showMessageDialog(frame, "Provjerite da ste unijeli sve vrijednosti!", "Greška", JOptionPane.ERROR_MESSAGE);
            for (int j = 0; j < brojAlternativa; j++) 
            {
                for (int i = 0; i < brojMjerenja; i++) 
                {
                    podaci[j][i] = 0.0;
                }
            }
        }
    }
	
	private int brojDecimala(double broj) 
	{
	    String decimalniDio = String.valueOf(broj).split("\\.")[1];
	    return decimalniDio.length();
	}
	
	public void showFrame()
	{
		frame.setVisible(true);
		frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
	}
}
