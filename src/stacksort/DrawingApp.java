package stacksort;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class DrawingApp extends JFrame {
    private static final long serialVersionUID = 1L;

    private final PnlDrawing pnlDrawing = new PnlDrawing();

    // alatke
    private final JToggleButton tglSelect  = new JToggleButton("Select");
    private final JToggleButton tglPoint   = new JToggleButton("Point");
    private final JToggleButton tglLine    = new JToggleButton("Line");
    private final JToggleButton tglRect    = new JToggleButton("Rectangle");
    private final JToggleButton tglCircle  = new JToggleButton("Circle");
    private final JToggleButton tglDonut   = new JToggleButton("Donut");

    // komande
    private final JButton btnModify     = new JButton("Modify");
    private final JButton btnDelete     = new JButton("Delete");
    private final JButton btnDuplicate  = new JButton("Duplicate");
    private final JButton btnBringFront = new JButton("Bring Front");
    private final JButton btnSendBack   = new JButton("Send Back");
    private final JButton btnUndo       = new JButton("Undo");  
    private final JButton btnRedo       = new JButton("Redo");  
    private final JButton btnClear      = new JButton("Clear");

    public DrawingApp() {
        super("Vucetic Jovana IM62/2021 - Drawing App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(pnlDrawing, BorderLayout.CENTER);

        // ===== Toolbar =====
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));

        ButtonGroup group = new ButtonGroup();
        for (JToggleButton b : new JToggleButton[]{tglSelect,tglPoint,tglLine,tglRect,tglCircle,tglDonut}) {
            group.add(b); toolbar.add(b);
        }

        toolbar.add(btnModify);
        toolbar.add(btnDelete);
        toolbar.add(btnDuplicate);
        toolbar.add(btnBringFront);
        toolbar.add(btnSendBack);

        
        toolbar.add(btnUndo);
        toolbar.add(btnRedo);

        toolbar.add(btnClear);

        add(toolbar, BorderLayout.NORTH);

        // alatke
        tglSelect.addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.SELECT));
        tglPoint .addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.POINT));
        tglLine  .addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.LINE));
        tglRect  .addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.RECT));
        tglCircle.addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.CIRCLE));
        tglDonut .addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.DONUT));
        tglSelect.setSelected(true);
        pnlDrawing.setTool(PnlDrawing.Tool.SELECT);

        // komande
        btnModify.addActionListener(e -> onModify());
        btnDelete.addActionListener(e -> onDelete());
        btnDuplicate.addActionListener(e -> {
            Shape s = pnlDrawing.getCurrentSelection();
            if (s != null) pnlDrawing.perform(new DuplicateShapeCommand(pnlDrawing, s));
            else info("Duplicate", "No shape selected to duplicate.");
        });
        btnBringFront.addActionListener(e -> {
            Shape s = pnlDrawing.getCurrentSelection();
            if (s != null) pnlDrawing.perform(new ReorderShapeCommand(pnlDrawing, s, ReorderShapeCommand.Direction.BRING_TO_FRONT));
            else info("Reorder", "No shape selected.");
        });
        btnSendBack.addActionListener(e -> {
            Shape s = pnlDrawing.getCurrentSelection();
            if (s != null) pnlDrawing.perform(new ReorderShapeCommand(pnlDrawing, s, ReorderShapeCommand.Direction.SEND_TO_BACK));
            else info("Reorder", "No shape selected.");
        });

        btnUndo.addActionListener(e -> pnlDrawing.undo());
        btnRedo.addActionListener(e -> pnlDrawing.redo());

        btnClear.addActionListener(e -> {
            int a = JOptionPane.showConfirmDialog(this, "Clear all shapes?", "Clear",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
            if (a == JOptionPane.OK_OPTION) pnlDrawing.clearAll();
        });

        // osvežavanje dugmadi
        pnlDrawing.setOnUndoRedoStateChanged(this::refreshButtons);
        refreshButtons();

        // prečice
        installShortcuts();
    }

    private void onModify() {
        Shape sel = pnlDrawing.getCurrentSelection();
        if (sel == null) { info("Modify", "No selected shape."); return; }

        Shape edited = null;

        if (sel instanceof LineShape l) {
            DlgLine d = new DlgLine(this, l);
            d.setVisible(true); if (!d.isConfirmed()) return; edited = d.getLine();
        } else if (sel instanceof RectangleShape r) {
            DlgRectangle d = new DlgRectangle(this, r);
            d.setVisible(true); if (!d.isConfirmed()) return; edited = d.getRect();
        } else if (sel instanceof CircleShape c) {
            DlgCircle d = new DlgCircle(this, c);
            d.setVisible(true); if (!d.isConfirmed()) return; edited = d.getCircle();
        } else if (sel instanceof DonutShape dn) {
            DlgDonut d = new DlgDonut(this, dn);
            d.setVisible(true); if (!d.isConfirmed()) return; edited = d.getDonut();
        } else if (sel instanceof PointShape p) {
            DlgPoint d = new DlgPoint(this, p, false);
            d.setVisible(true); if (!d.isConfirmed()) return; edited = d.getPoint();
        }

        pnlDrawing.perform(new UpdateShapeCommand(pnlDrawing, sel, edited));
    }

    private void onDelete() {
        Shape sel = pnlDrawing.getCurrentSelection();
        if (sel == null) { info("Delete", "No selected shape."); return; }
        int a = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete the selected shape?",
                "Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (a == JOptionPane.YES_OPTION) pnlDrawing.perform(new DeleteShapeCommand(pnlDrawing, sel));
    }

    private void refreshButtons() {
        boolean hasSel = pnlDrawing.getCurrentSelection()!=null;
        btnModify.setEnabled(hasSel);
        btnDelete.setEnabled(hasSel);
        btnDuplicate.setEnabled(hasSel);
        btnBringFront.setEnabled(hasSel);
        btnSendBack.setEnabled(hasSel);
        btnUndo.setEnabled(pnlDrawing.canUndo());
        btnRedo.setEnabled(pnlDrawing.canRedo());
        btnClear.setEnabled(true);
    }

    private void installShortcuts() {
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();

        im.put(KeyStroke.getKeyStroke("DELETE"), "del");
        am.put("del", new AbstractAction(){ @Override public void actionPerformed(ActionEvent e){ onDelete(); }});

        im.put(KeyStroke.getKeyStroke("control Z"), "undo");
        am.put("undo", new AbstractAction(){ @Override public void actionPerformed(ActionEvent e){ pnlDrawing.undo(); }});

        im.put(KeyStroke.getKeyStroke("control Y"), "redo");
        am.put("redo", new AbstractAction(){ @Override public void actionPerformed(ActionEvent e){ pnlDrawing.redo(); }});
    }

    private static void info(String title, String msg) {
        JOptionPane.showMessageDialog(null, msg, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DrawingApp().setVisible(true));
    }
}

