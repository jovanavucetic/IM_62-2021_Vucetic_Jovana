package stacksort;

import javax.swing.*;
import java.awt.*;

public class DlgLine extends JDialog {
    private final JTextField txtX1 = new JTextField(5);
    private final JTextField txtY1 = new JTextField(5);
    private final JTextField txtX2 = new JTextField(5);
    private final JTextField txtY2 = new JTextField(5);

    private boolean confirmed = false;
    private LineShape line;

    public DlgLine(Frame owner, LineShape l) {
        super(owner, "Modify Line", true);
        this.line = l;
        if (l != null) {
            txtX1.setText(String.valueOf(l.getX1()));
            txtY1.setText(String.valueOf(l.getY1()));
            txtX2.setText(String.valueOf(l.getX2()));
            txtY2.setText(String.valueOf(l.getY2()));
        }

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("x1:")); form.add(txtX1);
        form.add(new JLabel("y1:")); form.add(txtY1);
        form.add(new JLabel("x2:")); form.add(txtX2);
        form.add(new JLabel("y2:")); form.add(txtY2);

        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> onOK());
        cancel.addActionListener(e -> dispose());

        JPanel south = new JPanel(); south.add(ok); south.add(cancel);

        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    private void onOK() {
        try {
            int x1 = Integer.parseInt(txtX1.getText().trim());
            int y1 = Integer.parseInt(txtY1.getText().trim());
            int x2 = Integer.parseInt(txtX2.getText().trim());
            int y2 = Integer.parseInt(txtY2.getText().trim());
            LineShape nl = new LineShape(x1, y1, x2, y2);
            if (line != null) nl.setEdgeColor(line.getEdgeColor());
            this.line = nl;
            confirmed = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers!", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public LineShape getLine() { return line; }
}
