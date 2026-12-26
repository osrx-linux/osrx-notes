package osrxnotes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.DisplayMode;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsDevice;
import java.awt.MouseInfo;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.BevelBorder;
import javax.swing.JLabel;
import java.awt.event.ActionListener;
import java.lang.reflect.InvocationTargetException;
import java.awt.event.ActionEvent;
import javax.swing.JScrollPane;

public class NoteEditor extends JDialog {
	
	private final JPanel contentPanel = new JPanel();
	static Color BG = new Color(45,45,45);
	static Color BG2 = new Color(56,56,56);
	static Color FG = new Color(233,233,233);
	static Color OSRX = new Color(46,42,100);
	static Color highlight = new Color(21,83,158);
	static Font Title = new Font("Dialog", Font.BOLD, 28);
	private static JTextArea noteText = new JTextArea();
	private static Color bg = new Color(255,255,255);;
	//note stuff
	private Note note = null;
	private static boolean successfulSelection; //assume the user clicks close or cancel (false) instead of ok (true)
	
	public void setSuccessfulSelection(boolean b) {System.out.println("selection..."); successfulSelection = b;}
	
	public Note updateColor(Color c)
	{
		noteText.setBackground(c);
		bg = c;
		return note;
	}
	
	public String[] display(String text, String RGBInt)
	{
		bg = new Color(Integer.parseInt(RGBInt)); System.out.println(RGBInt);
		noteText.setText(text); System.out.println(text);
		try {
			NoteEditor dialog = new NoteEditor();
			
			//load in centre of screen
			GraphicsDevice gd = MouseInfo.getPointerInfo().getDevice();
			DisplayMode display = gd.getDisplayMode();
			dialog.setLocation(display.getWidth()/2-dialog.getWidth()/2, display.getHeight()/2-dialog.getHeight()/2);
			
			
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		String[] output = {noteText.getText(), bg.getRGB()+"", !successfulSelection ? "false" : "true"};
		return output;
	}
	
	public NoteEditor() {
		successfulSelection = false;
		setModal(true);
		setResizable(false);
		setTitle("Note Editor");
		setBounds(100, 100, 500, 300);
		setBackground(BG);
		setForeground(FG);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPanel.setBackground(BG);
		contentPanel.setForeground(FG);
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(null);
		{
			JScrollPane scrollPane = new JScrollPane();
			scrollPane.setBounds(12, 30, 474, 140);
			contentPanel.add(scrollPane);
			noteText.setLineWrap(true);
			scrollPane.setViewportView(noteText);
			
			noteText.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
			noteText.setForeground(Color.black);
			noteText.setBackground(bg);
		}
		{
			JLabel lblNoteText = new JLabel("Note text:");
			lblNoteText.setForeground(FG);
			lblNoteText.setBounds(12, 0, 60, 29);
			contentPanel.add(lblNoteText);
		}
		
		JButton btnR = new JButton();
		btnR.addActionListener(new ActionListener() {public void actionPerformed(ActionEvent e) {updateColor(btnR.getBackground());}});
		btnR.setFocusable(false);
		btnR.setBackground(new Color(230, 150, 150));
		btnR.setBounds(134, 182, 40, 40);
		contentPanel.add(btnR);
		{
			JButton btnO = new JButton();
			btnO.setFocusable(false);
			btnO.addActionListener(new ActionListener() {public void actionPerformed(ActionEvent e) {updateColor(btnO.getBackground());}});
			btnO.setBackground(new Color(230, 180, 150));
			btnO.setBounds(186, 182, 40, 40);
			contentPanel.add(btnO);
		}
		{
			JButton btnY = new JButton();
			btnY.setFocusable(false);
			btnY.setBackground(new Color(230, 230, 150));
			btnY.addActionListener(new ActionListener() {public void actionPerformed(ActionEvent e) {updateColor(btnY.getBackground());}});
			btnY.setBounds(238, 182, 40, 40);
			contentPanel.add(btnY);
		}
		{
			JButton btnG = new JButton();
			btnG.setFocusable(false);
			btnG.setBackground(new Color(180, 230, 150));
			btnG.addActionListener(new ActionListener() {public void actionPerformed(ActionEvent e) {updateColor(btnG.getBackground());}});
			btnG.setBounds(290, 182, 40, 40);
			contentPanel.add(btnG);
		}
		{
			JButton btnB = new JButton();
			btnB.setFocusable(false);
			btnB.setBackground(new Color(150, 180, 230));
			btnB.addActionListener(new ActionListener() {public void actionPerformed(ActionEvent e) {updateColor(btnB.getBackground());}});
			btnB.setBounds(342, 182, 40, 40);
			contentPanel.add(btnB);
		}
		{
			JButton btnP = new JButton();
			btnP.setFocusable(false);
			btnP.setBackground(new Color(180, 130, 230));
			btnP.addActionListener(new ActionListener() {public void actionPerformed(ActionEvent e) {updateColor(btnP.getBackground());}});
			btnP.setBounds(394, 182, 40, 40);
			contentPanel.add(btnP);
		}
		{
			JButton btnBW = new JButton();
			btnBW.setFocusable(false);
			btnBW.setBackground(new Color(180, 180, 180));
			btnBW.addActionListener(new ActionListener() {public void actionPerformed(ActionEvent e) {updateColor(btnBW.getBackground());}});
			btnBW.setBounds(446, 182, 40, 40);
			contentPanel.add(btnBW);
		}
		{
			JLabel lblNoteBackground = new JLabel("Note background:");
			lblNoteBackground.setForeground(new Color(233, 233, 233));
			lblNoteBackground.setBounds(12, 182, 121, 40);
			contentPanel.add(lblNoteBackground);
		}
		
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setBorder(new MatteBorder(1, 0, 0, 0, (Color) new Color(0, 0, 0)));
			buttonPane.setBackground(BG2);
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("OK");
				okButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						note = new Note();
						System.out.println("Note generated.");
						note.background = bg;
						note.textArea = noteText;
						setSuccessfulSelection(true);
						System.out.println("Note returned, nullity: " + (successfulSelection));
						dispose();
						
					}
				});
				{
					JButton cancButton = new JButton("Cancel");
					cancButton.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							setSuccessfulSelection(false);
							dispose();
						}
					});
					cancButton.setForeground(new Color(233, 233, 233));
					cancButton.setFocusable(false);
					cancButton.setBackground(new Color(9, 40, 77));
					cancButton.setActionCommand("OK");
					buttonPane.add(cancButton);
				}
				okButton.setFocusable(false);
				okButton.setBackground(highlight.darker().darker());
				okButton.setForeground(FG);
				okButton.setActionCommand("OK");
				buttonPane.add(okButton);
				getRootPane().setDefaultButton(okButton);
			}
		}
	}
}
