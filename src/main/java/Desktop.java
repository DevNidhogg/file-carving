import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.zip.CRC32;

/** Local desktop front end. All filesystem operations run outside the EDT. */
public final class Desktop {
    static final Color BG=new Color(20,25,34), FG=new Color(231,237,245), ACCENT=new Color(225, 171, 80);
    static JFrame frame;
    static JTextArea output(int rows){JTextArea a=new JTextArea(rows,50);a.setEditable(false);a.setLineWrap(true);a.setWrapStyleWord(true);a.setFont(new Font(Font.MONOSPACED,Font.PLAIN,14));return a;}
    static JPanel panel(){JPanel p=new JPanel(new BorderLayout(12,12));p.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));return p;}
    static JPanel row(Component... items){JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,8,5));for(Component c:items)p.add(c);return p;}
    static JButton button(String name,Runnable action){JButton b=new JButton(name);b.addActionListener(e->action.run());return b;}
    static void error(Throwable e){JOptionPane.showMessageDialog(frame,e.getMessage()==null?e.toString():e.getMessage(),"Operation failed",JOptionPane.ERROR_MESSAGE);}
    static Path choose(boolean directory,boolean save){JFileChooser c=new JFileChooser();if(directory)c.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);int r=save?c.showSaveDialog(frame):c.showOpenDialog(frame);return r==JFileChooser.APPROVE_OPTION?c.getSelectedFile().toPath():null;}
    static <T> void task(JButton b,Callable<T> job,java.util.function.Consumer<T> result){b.setEnabled(false);new SwingWorker<T,Void>(){protected T doInBackground()throws Exception{return job.call();}protected void done(){try{result.accept(get());}catch(Exception e){error(e.getCause()==null?e:e.getCause());}finally{b.setEnabled(true);}}}.execute();}
    static JPanel carving(){JPanel p=panel(),top=new JPanel(new GridLayout(0,1));JTextField src=new JTextField(38),dst=new JTextField(38);JTextArea log=output(12);JButton run=new JButton("Recover files");top.add(row(new JLabel("Disk image"),src,button("Browse",()->{Path x=choose(false,false);if(x!=null)src.setText(x.toString());})));top.add(row(new JLabel("Output folder"),dst,button("Browse",()->{Path x=choose(true,false);if(x!=null)dst.setText(x.toString());})));top.add(row(run));run.addActionListener(e->{try{Path a=Path.of(src.getText()),b=Path.of(dst.getText());if(src.getText().isBlank()||dst.getText().isBlank())throw new IOException("Select both paths");log.setText("Scanning read-only image. Large files can take time.\n");task(run,()->FileCarving.recover(a,b),count->log.append("Recovered candidates: "+count+"\nOutput: "+b.toAbsolutePath()+"\nRead the TSV report for validation levels and SHA-256.\nLimits: "+FileCarving.MAX/1048576+" MiB per candidate; 1000 results; 10000 candidate attempts. Results may be incomplete.\n"));}catch(Exception ex){error(ex);}});p.add(top,BorderLayout.NORTH);p.add(new JScrollPane(log));return p;}
    public static void main(String[] args){SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");UIManager.put("control",BG);UIManager.put("nimbusBase",new Color(35,52,70));UIManager.put("nimbusLightBackground",new Color(29,36,47));UIManager.put("text",FG);UIManager.put("nimbusSelectedText",Color.WHITE);UIManager.put("nimbusSelectionBackground",new Color(45,88,128));UIManager.put("nimbusFocus",ACCENT);UIManager.put("defaultFont",new Font("SansSerif",Font.PLAIN,14));}catch(Exception ignored){}frame=new JFrame("File Carving");frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setContentPane(carving());frame.setSize(960,570);frame.setMinimumSize(new Dimension(820,490));frame.setLocationRelativeTo(null);frame.setVisible(true);});}
}
