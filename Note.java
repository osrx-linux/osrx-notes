package osrxnotes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.DisplayMode;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseMotionListener;

import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.event.MouseAdapter;

public class Note{
	
	public JTextArea textArea = new JTextArea();
	public Color background = new Color(230,230,150);
	private JLabel lblCornericon, lblEditicon, lblDeleteIcon;
	private JPanel note;
	public JDialog frame = new JDialog();
	public static boolean canSnapToBorder = false;
	
	public JDialog getFrame() {
		return frame;
		
	}
	
	public void setText(String txt)
	{
		textArea.setText(txt);
	}
	
	public String getText() {
		return textArea.getText();
	}
	
	public Color getColor()
	{
		return note.getBackground();
	}
	
	public void setSize(int w, int h) {
		frame.setSize(w,h);
		lblCornericon.setBounds(w-18, h-20, 20, 20);
		lblEditicon.setBounds(w-18-22, h-20, 20, 20);
		lblDeleteIcon.setBounds(w-18-22*2, h-20, 20, 20);
		textArea.setSize(w, h-30);
	}
	
	private MouseMotionListener dragResize = new MouseMotionAdapter() {
		@Override
		public void mouseDragged(MouseEvent e) {
			frame.setSize((int)Math.max(MouseInfo.getPointerInfo().getLocation().x-frame.getLocation().getX(),80)+5, (int) Math.max(MouseInfo.getPointerInfo().getLocation().y-frame.getLocation().getY(),80)+5);
			lblCornericon.setBounds(frame.getWidth()-18, frame.getHeight()-20, 20, 20);
			lblEditicon.setBounds(frame.getWidth()-18-22, frame.getHeight()-20, 20, 20);
			lblDeleteIcon.setBounds(frame.getWidth()-18-22*2, frame.getHeight()-20, 20, 20);
			textArea.setSize(note.getWidth(), note.getHeight()-30);
			textArea.setLineWrap(true);
		}
		
	},
	
	dragMove = new MouseMotionAdapter() {
		@Override
		public void mouseDragged(MouseEvent e) {
			GraphicsDevice gd = MouseInfo.getPointerInfo().getDevice();
			DisplayMode display = gd.getDisplayMode();
			Point mouse = MouseInfo.getPointerInfo().getLocation();
			frame.setLocation(mouse.x-frame.getWidth()/2, mouse.y-frame.getHeight()/2);
			//System.out.println(frame.getX()+ ","+ frame.getY());
			
			
			//snap to screen borders
			if(canSnapToBorder)
			{
				if(mouse.x+frame.getWidth()/2+20 >= display.getWidth()) {frame.setLocation(display.getWidth()-frame.getWidth(), frame.getY());}
				if(mouse.x-frame.getWidth()/2-20 <= 0) {frame.setLocation(0, frame.getY());}
				if(mouse.y+frame.getHeight()/2+20 >= display.getHeight()) {frame.setLocation(frame.getX(), display.getHeight()-frame.getHeight());}
				if(mouse.y-frame.getHeight()/2-20 <= 0) {frame.setLocation(frame.getX(), 0);}
			}
		}
		
	};
	
	public Note() {
		frame.setUndecorated(true);
		frame.setSize(200,200);
		frame.setLocation(GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDisplayMode().getWidth()/2 - frame.getWidth()/2, GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDisplayMode().getHeight()/2 - frame.getHeight()/2);
		
		
		note = new JPanel();
		note.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		note.addMouseMotionListener(dragMove);
		
		
		note.setBounds(0, 0, frame.getWidth(), frame.getHeight());
		note.setBackground(background);
		frame.setContentPane(note);
		note.setLayout(null);
		note.add(textArea);
		textArea.setLineWrap(true);
		textArea.setEnabled(false);
		textArea.setDisabledTextColor(textArea.getForeground());
		textArea.setWrapStyleWord(true);
		textArea.setLocation(6, 6);
		textArea.setSize(note.getWidth()-12, note.getHeight()-20-12);
		textArea.setOpaque(false);
		textArea.addMouseMotionListener(dragMove);
		textArea.setText("This is a note!");
		textArea.setEditable(false);
		textArea.setForeground(frame.getForeground());
		lblEditicon = new JLabel("");
		System.out.println("Adding motion listener for Editing...");
		lblEditicon.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				//call the editor and update the note
				System.out.println("Editing...");
				NoteEditor editor = new NoteEditor();
				String[] updatedNote = editor.display(textArea.getText(), note.getBackground().getRGB()+"");
				if(updatedNote[2] == "true")
				{
					note.setBackground(new Color(Integer.parseInt(updatedNote[1])));
					textArea.setText(updatedNote[0]);
				}
				NoteServerTray.saveNotes();
			}
		});
		lblEditicon.setCursor(new Cursor(Cursor.HAND_CURSOR));
		lblEditicon.setIcon(new ImageIcon(Note.class.getResource("/osrxnotes/pencil.png")));
		lblEditicon.setBounds(frame.getWidth()-18-22, frame.getHeight()-20, 20, 20);
		lblEditicon.setToolTipText("Edit the text on this sticky note");
		note.add(lblEditicon);
		
		lblDeleteIcon = new JLabel("");
		lblDeleteIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
		lblDeleteIcon.setIcon(new ImageIcon(Note.class.getResource("/osrxnotes/bin.png")));
		lblDeleteIcon.setToolTipText("Delete this sticky note");
		lblDeleteIcon.setBounds(frame.getWidth()-18-22*2, frame.getHeight()-20, 20, 20);
		System.out.println("Adding motion listener for Deletion...");
		lblDeleteIcon.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				System.out.println("Delete?");
				if(DeleteNote.display(frame.getX(), frame.getY())) {
					NoteServerTray.deleteNote(Note.this);
					NoteServerTray.saveNotes();
					frame.setVisible(false);
				}
			}
		});
		
		
		
		
		note.add(lblDeleteIcon);
		
		lblCornericon = new JLabel("");
		lblCornericon.setCursor(new Cursor(Cursor.SE_RESIZE_CURSOR));
		lblCornericon.addMouseMotionListener(dragResize);
		lblCornericon.setIcon(new ImageIcon(Note.class.getResource("/osrxnotes/resize.png")));
		lblCornericon.setBounds(frame.getWidth()-18, frame.getHeight()-20, 20, 20);
		note.add(lblCornericon);
	}
	
	public static void main(String[] args)
	{
		Note frame = new Note();
		frame.getFrame().setVisible(true);
	}
}
