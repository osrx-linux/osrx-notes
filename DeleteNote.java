package osrxnotes;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.Point;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class DeleteNote extends JDialog {

	private final JPanel contentPanel = new JPanel();
	private static boolean yesno = false; //false=no, true=yes
	public static boolean display(int x, int y)
	{
		System.out.println("Delete note?");
		Point center = GraphicsEnvironment.getLocalGraphicsEnvironment().getCenterPoint(); //overriding to display in the center to avoid clipping out of the screen if the note is on the edge
		DeleteNote dialog = new DeleteNote((int)(center.getX())-160,(int)(center.getY())-51);
		dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		dialog.setVisible(true);
		return yesno;
	}
	
	public DeleteNote(int x, int y) {
		setModal(true);
		setBackground(NoteEditor.BG);
		setForeground(NoteEditor.FG);
		setResizable(false);
		setTitle("Note Deletion");
		setBounds(x, y, 320, 103);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setLayout(new FlowLayout());
		contentPanel.setBackground(getBackground());
		contentPanel.setForeground(getForeground());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		{
			JLabel lblWarn = new JLabel("Are you sure you want to delete this note?");
			lblWarn.setForeground(getForeground());
			contentPanel.add(lblWarn);
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setBackground(NoteEditor.BG2);
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton noButton = new JButton("No");
				noButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						yesno=false;
						setVisible(false);
					}
				});
				noButton.setBackground(NoteEditor.highlight.darker().darker());
				noButton.setActionCommand("Cancel");
				buttonPane.add(noButton);
				noButton.setForeground(getForeground());
				getRootPane().setDefaultButton(noButton);
			}
			{
				JButton yesButton = new JButton("Yes");
				yesButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						yesno=true;
						setVisible(false);
					}
				});
				yesButton.setBackground(NoteEditor.highlight.darker().darker());
				yesButton.setActionCommand("OK");
				yesButton.setForeground(getForeground());
				buttonPane.add(yesButton);
			}
		}
	}

}
