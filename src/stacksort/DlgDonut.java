package stacksort;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class DlgDonut extends JDialog {
    private final JTextField txtX = new JTextField(6);
    private final JTextField txtY = new JTextField(6);
    private final JTextField txtOuter = new JTextField(6);
    private final JTextField txtInner = new JTextField(6);

    private final JButton btnEdge = new JButton("Edge color");
    private final JButton btnFill = new JButton("Fill color");

    private Color edgeColor = Color.BLACK;
    private Color fillColor = new Color(230, 230, 230);

    private boolean confirmed = false;
    private DonutShape donut; // ako je prosleđen, menjamo ga; u suprotnom kreiramo novi

    public DlgDonut(java.awt.Frame owner, DonutShape d) {
        super(owner, "Modify Donut", true);
        this.donut = d;

        // Prefill ako menjamo postojeći
        if (donut != null) {
            txtX.setText(String.valueOf(donut.getX()));
            txtY.setText(String.valueOf(donut.getY()));
            txtOuter.setText(String.valueOf(donut.getOuterR()));
            txtInner.setText(String.valueOf(donut.getInnerR()));
            edgeColor = donut.getEdgeColor();
            fillColor = donut.getFillColor();
        }

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new java.awt.Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        gc.gridx = 0; gc.gridy = r; form.add(new JLabel("X:"), gc); gc.gridx = 1; form.add(txtX, gc); r++;
        gc.gridx = 0; gc.gridy = r; form.add(new JLabel("Y:"), gc); gc.gridx = 1; form.add(txtY, gc); r++;
        gc.gridx = 0; gc.gridy = r; form.add(new JLabel("Outer R (> 0):"), gc); gc.gridx = 1; form.add(txtOuter, gc); r++;
        gc.gridx = 0; gc.gridy = r; form.add(new JLabel("Inner R (>= 0, < outer):"), gc); gc.gridx = 1; form.add(txtInner, gc); r++;

        gc.gridx = 0; gc.gridy = r; form.add(btnEdge, gc);
        gc.gridx = 1; form.add(btnFill, gc);

        btnEdge.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Edge color", edgeColor);
            if (c != null) edgeColor = c;
        });
        btnFill.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Fill color", fillColor);
            if (c != null) fillColor = c;
        });

        JPanel south = new JPanel();
        JButton btnOK = new JButton("OK");
        JButton btnCancel = new JButton("Cancel");
        south.add(btnOK);
        south.add(btnCancel);

        btnOK.addActionListener(this::onOK);
        btnCancel.addActionListener(e -> dispose());

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
    }

    private void onOK(java.awt.event.ActionEvent e) {
        try {
            int x = Integer.parseInt(txtX.getText().trim());
            int y = Integer.parseInt(txtY.getText().trim());
            int outer = Integer.parseInt(txtOuter.getText().trim());
            int inner = Integer.parseInt(txtInner.getText().trim());

            if (outer <= 0 || inner < 0 || inner >= outer) {
                JOptionPane.showMessageDialog(this,
                        "Outer > 0, Inner ≥ 0 i Inner < Outer.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (donut == null) {
                donut = new DonutShape(x, y, outer, inner, edgeColor, fillColor);
            } else {
                donut.setX(x);
                donut.setY(y);
                donut.setOuterR(outer);
                donut.setInnerR(inner);
                donut.setEdgeColor(edgeColor);
                donut.setFillColor(fillColor);
            }

            confirmed = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers!", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }

    /** Ako je kreiran novi / izmenjen postojeći, vraća aktuelni objekat. */
    public DonutShape getDonut() { return donut; }
}
