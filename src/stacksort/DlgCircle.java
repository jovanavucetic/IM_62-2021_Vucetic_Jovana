package stacksort;

import javax.swing.*;
import java.awt.*;

public class DlgCircle extends JDialog {
    private final JTextField txtX = new JTextField(8);
    private final JTextField txtY = new JTextField(8);
    private final JTextField txtR = new JTextField(8);

    private final JButton btnEdge = new JButton("Edge color");
    private final JButton btnFill = new JButton("Fill color");

    private Color edgeColor = Color.BLACK;
    private Color fillColor = new Color(230,230,230);

    private boolean confirmed = false;
    private CircleShape produced;

    public DlgCircle(Frame owner, CircleShape preset) {
        super(owner, (preset==null ? "New Circle" : "Modify Circle"), true);

        if (preset != null) {
            txtX.setText(String.valueOf(preset.getX()));
            txtY.setText(String.valueOf(preset.getY()));
            txtR.setText(String.valueOf(preset.getRadius()));
            edgeColor = preset.getEdgeColor();
            fillColor = preset.getFillColor();
        } else { txtX.setText("0"); txtY.setText("0"); txtR.setText("40"); }

        setResizable(false);
        buildForm();
        pack();
        setLocationRelativeTo(owner);
    }

    private void buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 10, 6, 10);
        gc.fill = GridBagConstraints.HORIZONTAL;
        int row=0;

        gc.gridx=0; gc.gridy=row; gc.anchor=GridBagConstraints.EAST; form.add(new JLabel("X:"), gc);
        gc.gridx=1; gc.anchor=GridBagConstraints.WEST; form.add(txtX, gc); row++;

        gc.gridx=0; gc.gridy=row; gc.anchor=GridBagConstraints.EAST; form.add(new JLabel("Y:"), gc);
        gc.gridx=1; gc.anchor=GridBagConstraints.WEST; form.add(txtY, gc); row++;

        gc.gridx=0; gc.gridy=row; gc.anchor=GridBagConstraints.EAST; form.add(new JLabel("Radius (>0):"), gc);
        gc.gridx=1; gc.anchor=GridBagConstraints.WEST; form.add(txtR, gc); row++;

        JPanel colors = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        colors.add(btnEdge); colors.add(btnFill);
        btnEdge.addActionListener(e -> { Color c = JColorChooser.showDialog(this,"Edge color",edgeColor); if(c!=null) edgeColor=c; });
        btnFill.addActionListener(e -> { Color c = JColorChooser.showDialog(this,"Fill color",fillColor); if(c!=null) fillColor=c; });

        gc.gridx=0; gc.gridy=row; gc.gridwidth=2; gc.anchor=GridBagConstraints.CENTER;
        form.add(colors, gc);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        JButton ok=new JButton("OK"), cancel=new JButton("Cancel");
        south.add(ok); south.add(cancel);
        ok.addActionListener(e -> onOK());
        cancel.addActionListener(e -> dispose());

        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);
    }

    private void onOK() {
        try {
            int x=Integer.parseInt(txtX.getText().trim());
            int y=Integer.parseInt(txtY.getText().trim());
            int r=Integer.parseInt(txtR.getText().trim());
            if (r<=0) throw new NumberFormatException();
            produced = new CircleShape(x,y,r, edgeColor, fillColor);
            confirmed = true; dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,"Radius must be > 0.","Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed(){ return confirmed; }
    public CircleShape getCircle(){ return produced; }
}
