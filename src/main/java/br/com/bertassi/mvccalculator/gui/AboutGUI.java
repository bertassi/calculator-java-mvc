package br.com.bertassi.mvccalculator.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.LayoutStyle;

/**
 * The "About" panel: the Duke mascot on the left, and the name, author and
 * license on the right.
 *
 * @author eduardo
 */
public class AboutGUI extends JPanel
{

    public AboutGUI ()
    {
        initComponents();
    }

    /** Creates the labels and arranges them on the panel. */
    private void initComponents ()
    {
        jLabel1 = new JLabel();
        jLabel2 = new JLabel();
        jLabel3 = new JLabel();
        jLabel4 = new JLabel();

        setBackground(new Color(255, 255, 255));
        setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0)));
        setMinimumSize(new Dimension(420, 200));
        setPreferredSize(new Dimension(420, 200));

        jLabel1.setBackground(new Color(255, 255, 255));
        jLabel1.setIcon(Images.load("images/duke.png"));

        jLabel2.setBackground(new Color(255, 255, 255));
        jLabel2.setFont(new Font("Tahoma", 0, 18));
        jLabel2.setText("MVC Swing Calculator");

        jLabel3.setBackground(new Color(255, 255, 255));
        jLabel3.setText("Designed by Bertassi");

        jLabel4.setBackground(new Color(255, 255, 255));
        jLabel4.setText("Copyright 2018 Bertassi · GPLv3");

        // GroupLayout places the image in a column on the left and stacks the
        // three texts in a column on the right. The numbers are spacing, in
        // pixels.
        GroupLayout layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1, GroupLayout.PREFERRED_SIZE, 190, GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(jLabel2)
                    .addComponent(jLabel4))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addComponent(jLabel2)
                .addGap(23, 23, 23)
                .addComponent(jLabel3)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addContainerGap(70, Short.MAX_VALUE))
            .addGroup(GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addContainerGap())
        );
    }

    private JLabel jLabel1;
    private JLabel jLabel2;
    private JLabel jLabel3;
    private JLabel jLabel4;
}
