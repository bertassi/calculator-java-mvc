package br.com.bertassi.mvccalculator.gui;

import br.com.bertassi.mvccalculator.domain.CalculatorState;
import br.com.bertassi.mvccalculator.domain.Operation;
import br.com.bertassi.mvccalculator.view.CalculatorView;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.GroupLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/**
 *
 * @author eduardo
 */
public class CalculatorWindow extends JFrame implements CalculatorView
{

    public CalculatorWindow ()
    {
        this.initComponents();
        this.loadCalculatorScreen();
    }

    private void initComponents ()
    {
        jPanelScreen = new JPanel();
        jLabelAbout = new JLabel();
        jLabelExpression = new JLabel();
        jLabelDisplay = new JLabel();
        jPanelButtons = new JPanel();
        jButtonClear = new JButton();
        jButtonChangeSignal = new JButton();
        jButtonPercentage = new JButton();
        jButtonDivision = new JButton();
        jButtonSeven = new JButton();
        jButtonEight = new JButton();
        jButtonNine = new JButton();
        jButtonMultiplication = new JButton();
        jButtonFour = new JButton();
        jButtonFive = new JButton();
        jButtonSix = new JButton();
        jButtonSubtraction = new JButton();
        jButtonOne = new JButton();
        jButtonTwo = new JButton();
        jButtonThree = new JButton();
        jButtonSum = new JButton();
        jButtonZero = new JButton();
        jButtonComma = new JButton();
        jButtonEqual = new JButton();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setBackground(new Color(0, 0, 0));
        setResizable(false);
        setSize(new Dimension(360, 620));

        jPanelScreen.setBackground(new Color(26, 26, 26));

        jLabelAbout.setForeground(new Color(255, 255, 255));
        jLabelAbout.setText("About");
        jLabelAbout.setMaximumSize(new Dimension(50, 30));
        jLabelAbout.setMinimumSize(new Dimension(50, 30));
        jLabelAbout.setPreferredSize(new Dimension(50, 30));
        jLabelAbout.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mousePressed (MouseEvent evt)
            {
                jLabelAboutMousePressed(evt);
            }
        });

        jLabelExpression.setForeground(new Color(255, 255, 255));
        jLabelExpression.setHorizontalAlignment(SwingConstants.RIGHT);
        jLabelExpression.setText("250 + 250 = 500");
        jLabelExpression.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        jLabelExpression.setMaximumSize(new Dimension(300, 25));
        jLabelExpression.setMinimumSize(new Dimension(300, 25));
        jLabelExpression.setPreferredSize(new Dimension(300, 25));

        jLabelDisplay.setFont(new Font("Tahoma", 0, 48));
        jLabelDisplay.setForeground(new Color(255, 255, 255));
        jLabelDisplay.setHorizontalAlignment(SwingConstants.RIGHT);
        jLabelDisplay.setText("-123456789.0");
        jLabelDisplay.setMaximumSize(new Dimension(300, 105));
        jLabelDisplay.setMinimumSize(new Dimension(300, 105));
        jLabelDisplay.setPreferredSize(new Dimension(300, 105));

        GroupLayout jPanelScreenLayout = new GroupLayout(jPanelScreen);
        jPanelScreen.setLayout(jPanelScreenLayout);
        jPanelScreenLayout.setHorizontalGroup(
            jPanelScreenLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanelScreenLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(jPanelScreenLayout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabelDisplay, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabelExpression, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabelAbout, GroupLayout.PREFERRED_SIZE, 50, GroupLayout.PREFERRED_SIZE))
                .addGap(0, 34, Short.MAX_VALUE))
        );
        jPanelScreenLayout.setVerticalGroup(
            jPanelScreenLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(GroupLayout.Alignment.TRAILING, jPanelScreenLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jLabelAbout, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabelExpression, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabelDisplay, GroupLayout.PREFERRED_SIZE, 86, GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19))
        );

        jPanelButtons.setBackground(new Color(0, 0, 0));

        bindIcons(jButtonClear, "ac");
        jButtonClear.setBorder(null);
        jButtonClear.setBorderPainted(false);
        jButtonClear.setIconTextGap(0);
        jButtonClear.setMargin(new Insets(0, 0, 0, 0));
        jButtonClear.setMaximumSize(new Dimension(100, 81));
        jButtonClear.setMinimumSize(new Dimension(100, 81));
        jButtonClear.setPreferredSize(new Dimension(100, 81));

        bindIcons(jButtonChangeSignal, "signal");
        jButtonChangeSignal.setBorder(null);
        jButtonChangeSignal.setBorderPainted(false);
        jButtonChangeSignal.setMaximumSize(new Dimension(80, 81));
        jButtonChangeSignal.setMinimumSize(new Dimension(80, 81));
        jButtonChangeSignal.setName("");
        jButtonChangeSignal.setPreferredSize(new Dimension(80, 81));

        bindIcons(jButtonPercentage, "percentage");
        jButtonPercentage.setBorder(null);
        jButtonPercentage.setBorderPainted(false);
        jButtonPercentage.setMargin(new Insets(0, 0, 0, 0));
        jButtonPercentage.setMaximumSize(new Dimension(80, 81));
        jButtonPercentage.setMinimumSize(new Dimension(80, 81));
        jButtonPercentage.setPreferredSize(new Dimension(80, 81));

        bindIcons(jButtonDivision, "division");
        jButtonDivision.setBorder(null);
        jButtonDivision.setBorderPainted(false);
        jButtonDivision.setPreferredSize(new Dimension(100, 81));

        bindIcons(jButtonSeven, "seven");
        jButtonSeven.setBorder(null);
        jButtonSeven.setBorderPainted(false);
        jButtonSeven.setIconTextGap(0);
        jButtonSeven.setMargin(new Insets(0, 0, 0, 0));
        jButtonSeven.setMaximumSize(new Dimension(100, 80));
        jButtonSeven.setMinimumSize(new Dimension(100, 80));
        jButtonSeven.setPreferredSize(new Dimension(100, 80));

        bindIcons(jButtonEight, "eight");
        jButtonEight.setBorder(null);
        jButtonEight.setBorderPainted(false);
        jButtonEight.setMargin(new Insets(0, 0, 0, 0));
        jButtonEight.setMaximumSize(new Dimension(80, 80));
        jButtonEight.setMinimumSize(new Dimension(80, 80));
        jButtonEight.setPreferredSize(new Dimension(80, 80));

        bindIcons(jButtonNine, "nine");
        jButtonNine.setBorder(null);
        jButtonNine.setBorderPainted(false);
        jButtonNine.setMargin(new Insets(0, 0, 0, 0));
        jButtonNine.setMaximumSize(new Dimension(80, 80));
        jButtonNine.setMinimumSize(new Dimension(80, 80));
        jButtonNine.setPreferredSize(new Dimension(80, 80));

        bindIcons(jButtonMultiplication, "multiplication");
        jButtonMultiplication.setBorder(null);
        jButtonMultiplication.setBorderPainted(false);
        jButtonMultiplication.setMargin(new Insets(0, 0, 0, 0));
        jButtonMultiplication.setMaximumSize(new Dimension(100, 80));
        jButtonMultiplication.setMinimumSize(new Dimension(100, 80));
        jButtonMultiplication.setPreferredSize(new Dimension(100, 80));

        bindIcons(jButtonFour, "four");
        jButtonFour.setBorder(null);
        jButtonFour.setBorderPainted(false);
        jButtonFour.setIconTextGap(0);
        jButtonFour.setMargin(new Insets(0, 0, 0, 0));
        jButtonFour.setMaximumSize(new Dimension(100, 80));
        jButtonFour.setMinimumSize(new Dimension(100, 80));
        jButtonFour.setPreferredSize(new Dimension(100, 80));

        bindIcons(jButtonFive, "five");
        jButtonFive.setBorder(null);
        jButtonFive.setBorderPainted(false);
        jButtonFive.setMargin(new Insets(0, 0, 0, 0));
        jButtonFive.setMaximumSize(new Dimension(80, 80));
        jButtonFive.setMinimumSize(new Dimension(80, 80));
        jButtonFive.setPreferredSize(new Dimension(80, 80));

        bindIcons(jButtonSix, "six");
        jButtonSix.setBorder(null);
        jButtonSix.setBorderPainted(false);
        jButtonSix.setMargin(new Insets(0, 0, 0, 0));
        jButtonSix.setMaximumSize(new Dimension(80, 80));
        jButtonSix.setMinimumSize(new Dimension(80, 80));
        jButtonSix.setPreferredSize(new Dimension(80, 80));

        bindIcons(jButtonSubtraction, "subtraction");
        jButtonSubtraction.setBorder(null);
        jButtonSubtraction.setBorderPainted(false);
        jButtonSubtraction.setMaximumSize(new Dimension(100, 80));
        jButtonSubtraction.setMinimumSize(new Dimension(100, 80));
        jButtonSubtraction.setPreferredSize(new Dimension(100, 80));

        bindIcons(jButtonOne, "one");
        jButtonOne.setBorder(null);
        jButtonOne.setBorderPainted(false);
        jButtonOne.setIconTextGap(0);
        jButtonOne.setMargin(new Insets(0, 0, 0, 0));
        jButtonOne.setMaximumSize(new Dimension(100, 80));
        jButtonOne.setMinimumSize(new Dimension(100, 80));
        jButtonOne.setPreferredSize(new Dimension(100, 80));

        bindIcons(jButtonTwo, "two");
        jButtonTwo.setBorder(null);
        jButtonTwo.setBorderPainted(false);
        jButtonTwo.setMargin(new Insets(0, 0, 0, 0));
        jButtonTwo.setMaximumSize(new Dimension(80, 80));
        jButtonTwo.setMinimumSize(new Dimension(80, 80));
        jButtonTwo.setPreferredSize(new Dimension(80, 80));

        bindIcons(jButtonThree, "three");
        jButtonThree.setBorder(null);
        jButtonThree.setBorderPainted(false);
        jButtonThree.setMargin(new Insets(0, 0, 0, 0));
        jButtonThree.setMaximumSize(new Dimension(80, 80));
        jButtonThree.setMinimumSize(new Dimension(80, 80));
        jButtonThree.setPreferredSize(new Dimension(80, 80));

        bindIcons(jButtonSum, "sum");
        jButtonSum.setBorder(null);
        jButtonSum.setBorderPainted(false);
        jButtonSum.setMaximumSize(new Dimension(100, 80));
        jButtonSum.setMinimumSize(new Dimension(100, 80));
        jButtonSum.setPreferredSize(new Dimension(100, 80));

        bindIcons(jButtonZero, "zero");
        jButtonZero.setBorder(null);
        jButtonZero.setBorderPainted(false);
        jButtonZero.setIconTextGap(0);
        jButtonZero.setMargin(new Insets(0, 0, 0, 0));
        jButtonZero.setMaximumSize(new Dimension(180, 100));
        jButtonZero.setMinimumSize(new Dimension(180, 100));
        jButtonZero.setPreferredSize(new Dimension(100, 80));

        bindIcons(jButtonComma, "comma");
        jButtonComma.setBorder(null);
        jButtonComma.setBorderPainted(false);
        jButtonComma.setMargin(new Insets(0, 0, 0, 0));
        jButtonComma.setMaximumSize(new Dimension(80, 100));
        jButtonComma.setMinimumSize(new Dimension(80, 100));
        jButtonComma.setPreferredSize(new Dimension(80, 100));

        bindIcons(jButtonEqual, "equal");
        jButtonEqual.setBorder(null);
        jButtonEqual.setBorderPainted(false);
        jButtonEqual.setMaximumSize(new Dimension(180, 100));
        jButtonEqual.setMinimumSize(new Dimension(180, 100));
        jButtonEqual.setPreferredSize(new Dimension(100, 80));

        GroupLayout jPanelButtonsLayout = new GroupLayout(jPanelButtons);
        jPanelButtons.setLayout(jPanelButtonsLayout);
        jPanelButtonsLayout.setHorizontalGroup(
            jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(GroupLayout.Alignment.TRAILING, jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(jPanelButtonsLayout.createSequentialGroup()
                    .addGap(180, 180, 180)
                    .addComponent(jButtonComma, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanelButtonsLayout.createSequentialGroup()
                    .addGap(260, 260, 260)
                    .addComponent(jButtonEqual, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
            .addGroup(GroupLayout.Alignment.TRAILING, jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(jPanelButtonsLayout.createSequentialGroup()
                    .addGroup(jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(jButtonSeven, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButtonFour, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(jButtonFive, GroupLayout.Alignment.TRAILING, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButtonEight, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(jButtonNine, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButtonSix, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
                .addGroup(jPanelButtonsLayout.createSequentialGroup()
                    .addComponent(jButtonClear, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, 0)
                    .addComponent(jButtonChangeSignal, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, 0)
                    .addComponent(jButtonPercentage, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, 0)
                    .addGroup(jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(jButtonMultiplication, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButtonDivision, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButtonSubtraction, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
                .addGroup(jPanelButtonsLayout.createSequentialGroup()
                    .addGap(260, 260, 260)
                    .addComponent(jButtonSum, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanelButtonsLayout.createSequentialGroup()
                    .addGroup(jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                        .addComponent(jButtonZero, GroupLayout.PREFERRED_SIZE, 180, GroupLayout.PREFERRED_SIZE)
                        .addGroup(GroupLayout.Alignment.LEADING, jPanelButtonsLayout.createSequentialGroup()
                            .addComponent(jButtonOne, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                            .addGap(0, 0, 0)
                            .addComponent(jButtonTwo, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
                    .addGap(0, 0, 0)
                    .addComponent(jButtonThree, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
        );
        jPanelButtonsLayout.setVerticalGroup(
            jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanelButtonsLayout.createSequentialGroup()
                .addGroup(jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jButtonClear, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonChangeSignal, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonPercentage, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonDivision, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jButtonNine, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonMultiplication, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonEight, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonSeven, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0)
                .addGroup(jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jButtonFour, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonFive, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonSix, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonSubtraction, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0)
                .addGroup(jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jButtonOne, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonTwo, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonThree, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButtonSum, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0)
                .addGroup(jPanelButtonsLayout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButtonZero, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButtonEqual, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButtonComma, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addComponent(jPanelButtons, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanelScreen, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanelScreen, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanelButtons, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
        );

        pack();
        setLocationRelativeTo(null);
    }

    private void jLabelAboutMousePressed (MouseEvent evt)
    {
        JOptionPane.showOptionDialog(this, new AboutGUI(), null, JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, new Object[]{}, null);
    }

    @Override
    public void onDigit (IntConsumer handler)
    {
        Map<JButton, Integer> digitButtons = Map.of(
                this.jButtonZero, 0,
                this.jButtonOne, 1,
                this.jButtonTwo, 2,
                this.jButtonThree, 3,
                this.jButtonFour, 4,
                this.jButtonFive, 5,
                this.jButtonSix, 6,
                this.jButtonSeven, 7,
                this.jButtonEight, 8,
                this.jButtonNine, 9
        );
        digitButtons.forEach((button, digit) -> button.addActionListener(evt -> handler.accept(digit)));
    }

    @Override
    public void onDot (Runnable handler)
    {
        this.jButtonComma.addActionListener(evt -> handler.run());
    }

    @Override
    public void onOperation (Consumer<Operation> handler)
    {
        this.jButtonSum.addActionListener(evt -> handler.accept(Operation.ADD));
        this.jButtonSubtraction.addActionListener(evt -> handler.accept(Operation.SUBTRACT));
        this.jButtonMultiplication.addActionListener(evt -> handler.accept(Operation.MULTIPLY));
        this.jButtonDivision.addActionListener(evt -> handler.accept(Operation.DIVIDE));
    }

    @Override
    public void onEquals (Runnable handler)
    {
        this.jButtonEqual.addActionListener(evt -> handler.run());
    }

    @Override
    public void onClear (Runnable handler)
    {
        this.jButtonClear.addActionListener(evt -> handler.run());
    }

    @Override
    public void onChangeSignal (Runnable handler)
    {
        this.jButtonChangeSignal.addActionListener(evt -> handler.run());
    }

    @Override
    public void onPercentage (Runnable handler)
    {
        this.jButtonPercentage.addActionListener(evt -> handler.run());
    }

    @Override
    public void render (CalculatorState state)
    {
        this.jLabelDisplay.setText(state.display());
    }

    private JButton jButtonClear;
    private JButton jButtonChangeSignal;
    private JButton jButtonComma;
    private JButton jButtonDivision;
    private JButton jButtonEight;
    private JButton jButtonEqual;
    private JButton jButtonFive;
    private JButton jButtonFour;
    private JButton jButtonMultiplication;
    private JButton jButtonNine;
    private JButton jButtonOne;
    private JButton jButtonPercentage;
    private JButton jButtonSeven;
    private JButton jButtonSix;
    private JButton jButtonSubtraction;
    private JButton jButtonSum;
    private JButton jButtonThree;
    private JButton jButtonTwo;
    private JButton jButtonZero;
    private JLabel jLabelAbout;
    private JLabel jLabelExpression;
    private JLabel jLabelDisplay;
    private JPanel jPanelButtons;
    private JPanel jPanelScreen;

    /**
     * Panel that paints the calculator screen image as its background.
     */
    private class ImagePanel extends JPanel
    {

        private final Image img;

        public ImagePanel ()
        {
            ImageIcon imageicon = Images.load("normal/screen.png");
            this.img = imageicon.getImage();

            Dimension size = new Dimension(this.img.getWidth(null), this.img.getHeight(null));

            this.setPreferredSize(size);
            this.setMinimumSize(size);
            this.setMaximumSize(size);
            this.setSize(size);
            this.setLayout(null);
        }

        /**
         * Overridden so the panel draws the image instead of a plain background.
         */
        @Override
        public void paintComponent (Graphics g)
        {
            g.drawImage(this.img, 0, 0, null);
        }
    }

    private void bindIcons (JButton button, String name)
    {
        ImageIcon normal = Images.load("normal/" + name + ".png");
        ImageIcon pressed = Images.load("pressed/" + name + ".png");
        button.setIcon(normal);
        button.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mousePressed (MouseEvent evt)
            {
                button.setIcon(pressed);
            }

            @Override
            public void mouseReleased (MouseEvent evt)
            {
                button.setIcon(normal);
            }
        });
    }

    private void loadCalculatorScreen ()
    {
        this.jPanelScreen.add(new ImagePanel());
        this.jLabelExpression.setText("");
    }
}