package stacksort;

import javax.swing.*;
import java.awt.*;

/**
 * Dijalog za liniju.
 * - NEW: korisnik menja samo X,Y prvog kraja + boju; drugi kraj je fiksiran (iz drugog klika).
 * - MODIFY: korisnik menja X,Y prvog kraja + boju; ceo segment se pomera tako da x1,y1 postanu nove vrednosti.
 */
public class DlgLine extends JDialog {
    private final JTextField txtX = new JTextField(8);
    private final JTextField txtY = new JTextField(8);
    private final JButton btnColor = new JButton("Color");

    private Color edgeColor = Color.BLACK;

    private boolean confirmed = false;
    private LineShape produced;

    private final LineShape preset;           // koristi se u MODIFY modu (može biti null u NEW)
    private final boolean newMode;
    private final int fixedX2;                // koristi se u NEW modu
    private final int fixedY2;                // koristi se u NEW modu

    /** Konstruktor za MODIFY (naslov: Modify Line). */
    public DlgLine(Frame owner, LineShape preset) {
        super(owner, "Modify Line", true);
        this.preset = preset;
        this.newMode = false;
        this.fixedX2 = 0;
        this.fixedY2 = 0;

        int x = preset.getX1(), y = preset.getY1();
        txtX.setText(String.valueOf(x));
        txtY.setText(String.valueOf(y));
        if (preset.getEdgeColor() != null) edgeColor = preset.getEdgeColor();

        buildUI(owner);
    }

    /**
     * NEW konstruktor (naslov: New Line).
     * Prvi klik → x1,y1 (prepunjeno u poljima i korisnik može izmeniti),
     * Drugi klik → x2,y2 (fiksirano u ovom dijalogu, ne prikazuje se).
     */
    public DlgLine(Frame owner, int x1, int y1, int x2, int y2) {
        super(owner, "New Line", true);
        this.preset = null;
        this.newMode = true;
        this.fixedX2 = x2;
        this.fixedY2 = y2;

        txtX.setText(String.valueOf(x1));
        txtY.setText(String.valueOf(y1));

        buildUI(owner);
    }

    private void buildUI(Frame owner) {
        setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 12, 6, 12);
        gc.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        gc.gridx = 0; gc.gridy = r; gc.anchor = GridBagConstraints.EAST;
        form.add(new JLabel("X:"), gc);
        gc.gridx = 1; gc.anchor = GridBagConstraints.WEST;
        form.add(txtX, gc); r++;

        gc.gridx = 0; gc.gridy = r; gc.anchor = GridBagConstraints.EAST;
        form.add(new JLabel("Y:"), gc);
        gc.gridx = 1; gc.anchor = GridBagConstraints.WEST;
        form.add(txtY, gc); r++;

        gc.gridx = 0; gc.gridy = r; gc.gridwidth = 2; gc.anchor = GridBagConstraints.CENTER;
        form.add(btnColor, gc);
        btnColor.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Color", edgeColor);
            if (c != null) edgeColor = c;
        });

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        JButton ok = new JButton("OK"), cancel = new JButton("Cancel");
        south.add(ok); south.add(cancel);
        ok.addActionListener(e -> onOK());
        cancel.addActionListener(e -> dispose());

        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
    }

    private void onOK() {
        try {
            int x = Integer.parseInt(txtX.getText().trim());
            int y = Integer.parseInt(txtY.getText().trim());

            if (newMode) {
                // NEW: drugi kraj je fiksni (drugi klik)
                produced = new LineShape(x, y, fixedX2, fixedY2);
            } else {
                // MODIFY: pomeri ceo segment tako da x1,y1 postanu nove vrednosti
                int dx = x - preset.getX1();
                int dy = y - preset.getY1();
                produced = new LineShape(x, y, preset.getX2() + dx, preset.getY2() + dy);
            }
            produced.setEdgeColor(edgeColor);

            confirmed = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid integers for X and Y.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public LineShape getLine()   { return produced; }
}

