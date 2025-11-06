package stacksort;

import javax.swing.*;
import java.awt.*;

public class DlgPoint extends JDialog {
    private final JTextField txtX = new JTextField(8);
    private final JTextField txtY = new JTextField(8);
    private final JButton btnColor = new JButton("Color");

    private Color edgeColor = Color.BLACK;
    private boolean confirmed = false;
    private PointShape produced;
    private final boolean newMode;

    /** Za MODIFIKACIJU (naslov: Modify Point). */
    public DlgPoint(Frame owner, PointShape preset) { this(owner, preset, false); }

    /** Ako je newMode=true → naslov "New Point", polja se prepunjavaju iz preset-a. */
    public DlgPoint(Frame owner, PointShape preset, boolean newMode) {
        super(owner, newMode ? "New Point" : "Modify Point", true);
        this.newMode = newMode;

        if (preset != null) {
            txtX.setText(String.valueOf(preset.getX()));
            txtY.setText(String.valueOf(preset.getY()));
            if (preset.getEdgeColor() != null) edgeColor = preset.getEdgeColor();
        } else { txtX.setText("0"); txtY.setText("0"); }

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

        gc.gridx=0; gc.gridy=row; gc.gridwidth=2; gc.anchor=GridBagConstraints.CENTER;
        form.add(btnColor, gc);
        btnColor.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Color", edgeColor);
            if (c != null) edgeColor = c;
        });

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        JButton ok = new JButton("OK"), cancel = new JButton("Cancel");
        south.add(ok); south.add(cancel);
        ok.addActionListener(e -> onOK());
        cancel.addActionListener(e -> dispose());

        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);
    }

    private void onOK() {
        try {
            int x = Integer.parseInt(txtX.getText().trim());
            int y = Integer.parseInt(txtY.getText().trim());
            produced = new PointShape(x, y);
            produced.setEdgeColor(edgeColor);
            confirmed = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid integers for X and Y.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public PointShape getPoint() { return produced; }
}
