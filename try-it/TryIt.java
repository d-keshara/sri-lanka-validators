import com.dkezara.lkvalidators.CheckResult;
import com.dkezara.lkvalidators.NicNumber;
import com.dkezara.lkvalidators.Note;
import com.dkezara.lkvalidators.PhoneNumber;
import com.dkezara.lkvalidators.Problem;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** A small window for trying the library. It is not part of the library, and it saves and sends nothing. */
public final class TryIt {

    private static final Color PAGE = new Color(0xF3F5F8);
    private static final Color LINE = new Color(0xD5DAE1);
    private static final Color QUIET = new Color(0x555B66);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM uuuu", Locale.ENGLISH);
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH);

    private static final String[] PHONE_SAMPLES = {"071 000 0000", "+94 11 000 0000", "0420000000"};
    private static final String[] NIC_SAMPLES = {"900010001V", "199053200009", "900610009V", "904000000V"};

    private final JRadioButton phone = new JRadioButton("Phone number", true);
    private final JRadioButton nic = new JRadioButton("NIC number");
    private final JTextField input = new JTextField();
    private final JPanel samples = row();
    private final JEditorPane result = new JEditorPane("text/html", "");

    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        for (String part : List.of("Label.font", "Button.font", "RadioButton.font")) {
            Font font = UIManager.getFont(part);
            if (font != null) {
                UIManager.put(part, font.deriveFont(13f));
            }
        }
        SwingUtilities.invokeLater(() -> new TryIt().open());
    }

    private void open() {
        ButtonGroup kinds = new ButtonGroup();
        kinds.add(phone);
        kinds.add(nic);
        phone.setOpaque(false);
        nic.setOpaque(false);
        phone.addActionListener(event -> changeKind());
        nic.addActionListener(event -> changeKind());

        input.setFont(input.getFont().deriveFont(18f));
        input.getAccessibleContext().setAccessibleName("Number to check");
        input.addActionListener(event -> showResult());
        // An old result must not be read as the result for new text.
        input.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { clearResult(); }
            @Override public void removeUpdate(DocumentEvent event) { clearResult(); }
            @Override public void changedUpdate(DocumentEvent event) { clearResult(); }
        });
        JButton check = new JButton("Check");
        check.addActionListener(event -> showResult());

        JPanel kindRow = row();
        kindRow.add(phone);
        kindRow.add(nic);
        JPanel entry = new JPanel(new BorderLayout(8, 0));
        entry.setOpaque(false);
        entry.add(input);
        entry.add(check, BorderLayout.EAST);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        form.add(kindRow);
        form.add(Box.createVerticalStrut(10));
        form.add(entry);
        form.add(Box.createVerticalStrut(10));
        form.add(samples);
        for (JComponent part : List.of(kindRow, entry, samples)) {
            part.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        }

        result.setEditable(false);
        result.getAccessibleContext().setAccessibleName("Result");
        JScrollPane scroll = new JScrollPane(result);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));

        JLabel limit = new JLabel("Checks the format only, not whether a number is real, active or whose it is. "
                + "Nothing is saved.");
        limit.setForeground(QUIET);

        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBackground(PAGE);
        page.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));
        page.add(form, BorderLayout.NORTH);
        page.add(scroll);
        page.add(limit, BorderLayout.SOUTH);

        changeKind();
        JFrame window = new JFrame("Sri Lanka Validators 1.0.0");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setContentPane(page);
        window.setMinimumSize(new Dimension(700, 480));
        window.setSize(740, 640);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        input.requestFocusInWindow();
    }

    private static JPanel row() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setOpaque(false);
        return row;
    }

    private void changeKind() {
        showSamples();
        input.setText("");
        clearResult();
    }

    private void showSamples() {
        samples.removeAll();
        samples.add(new JLabel("Made-up samples: "));
        for (String sample : phone.isSelected() ? PHONE_SAMPLES : NIC_SAMPLES) {
            JButton button = new JButton(sample);
            button.addActionListener(event -> {
                input.setText(sample);
                showResult();
            });
            samples.add(button);
        }
        samples.revalidate();
        samples.repaint();
    }

    /** Selects the other kind when the text clearly belongs to it, so a NIC is not refused as a phone number. */
    private void selectKindFor(String text) {
        String number = text.replaceAll("[ ()-]", "");
        boolean isNic = number.matches("[0-9]{5,}[A-Za-z]") || number.matches("[12][0-9]{9,}");
        boolean isPhone = number.matches("[+][0-9]+") || number.matches("0[0-9]{9,}") || number.matches("94[0-9]{9}");
        if (isNic && phone.isSelected()) {
            nic.setSelected(true);
            showSamples();
        } else if (isPhone && nic.isSelected()) {
            phone.setSelected(true);
            showSamples();
        }
    }

    private void clearResult() {
        show(heading("#555B66", "Not checked yet") + "<p>Type a number and press Enter, or choose a sample.</p>");
    }

    private void showResult() {
        selectKindFor(input.getText());
        if (phone.isSelected()) {
            CheckResult<PhoneNumber> checked = PhoneNumber.check(input.getText());
            checked.problem().ifPresent(this::showProblem);
            checked.value().ifPresent(number -> showAccepted(describe(number), number.notes()));
        } else {
            CheckResult<NicNumber> checked = NicNumber.check(input.getText());
            checked.problem().ifPresent(this::showProblem);
            checked.value().ifPresent(number -> showAccepted(describe(number), number.notes()));
        }
    }

    private void showProblem(Problem problem) {
        String kind = phone.isSelected() ? "phone number" : "NIC number";
        show(heading("#A3271F", "Not a correct " + kind) + "<p>" + problem.message() + "</p>");
    }

    private void showAccepted(String details, List<Note> notes) {
        StringBuilder html = new StringBuilder(heading("#1B6E3C", "The format is right")).append(details);
        if (!notes.isEmpty()) {
            html.append("<h3>Please note</h3><table width='100%' cellpadding='8' cellspacing='0' bgcolor='#FFF4D6'>");
            for (Note note : notes) {
                html.append("<tr><td>").append(note.message()).append("</td></tr>");
            }
            html.append("</table>");
        }
        show(html.toString());
    }

    /** Shows only our own text and checked numbers. Refused input is never put in the HTML. */
    private void show(String html) {
        result.setText("<html><head><style>"
                + "body { font-family: sans-serif; font-size: 13pt; color: #1F2430; margin: 12px; }"
                + "h2 { font-size: 17pt; margin: 0 0 8px 0; }"
                + "h3 { font-size: 13pt; margin: 14px 0 6px 0; }"
                + "p { margin: 6px 0 0 0; }"
                + ".label { font-size: 11pt; color: #555B66; }"
                + ".big { font-size: 17pt; font-weight: bold; }"
                + ".part { font-size: 16pt; font-weight: bold; color: #1D4F91; }"
                + "</style></head><body>" + html + "</body></html>");
        result.setCaretPosition(0);
    }

    private static String describe(PhoneNumber number) {
        boolean mobile = number.kind() == PhoneNumber.Kind.MOBILE;
        String local = number.local();
        return cells("big", "Kind", mobile ? "Mobile" : "Fixed line", "Area", number.area().orElse("None (mobile)"))
                + cells("big", "International form", number.international(), "Local form", local)
                + "<h3>How the number is read</h3>"
                + cells("part", "Country", "+94", mobile ? "Mobile code" : "Area code", local.substring(1, 3),
                        "Personal part", local.substring(3));
    }

    private static String describe(NicNumber number) {
        boolean female = number.gender() == NicNumber.Gender.FEMALE;
        String digits = number.twelveDigits();
        return cells("big", "Birthday", number.birthDate().map(DATE::format).orElse("Not clear"),
                        "Gender", female ? "Female (girl or woman)" : "Male (boy or man)")
                + cells("big", "Card format", number.format() == NicNumber.Format.OLD ? "Old" : "New",
                        "12-digit form", digits)
                + "<h3>How the number is read</h3>"
                + cells("part", "Birth year", digits.substring(0, 4), "Day and gender", digits.substring(4, 7),
                        "Serial number", digits.substring(7, 11), "Check digit", digits.substring(11))
                + "<p>" + explainDay(number, Integer.parseInt(digits.substring(4, 7)), female) + "</p>";
    }

    private static String explainDay(NicNumber number, int codedDay, boolean female) {
        int day = female ? codedDay - 500 : codedDay;
        String gender = female
                ? codedDay + " is more than 500, so the gender is female. " + codedDay + " - 500 = " + day + ". "
                : codedDay + " is not more than 500, so the gender is male. ";
        return gender + "Day " + day + " is " + number.birthDate().map(DAY::format).orElse("29 February") + ".";
    }

    private static String heading(String colour, String text) {
        return "<h2><font color='" + colour + "'>" + text + "</font></h2>";
    }

    /** A row of boxes. The texts come in pairs: a label and its value. */
    private static String cells(String style, String... labelsAndValues) {
        int width = 200 / labelsAndValues.length;
        StringBuilder html = new StringBuilder("<table width='100%' cellpadding='8' cellspacing='4'><tr>");
        for (int i = 0; i < labelsAndValues.length; i += 2) {
            html.append("<td valign='top' bgcolor='#EEF2F7' width='").append(width).append("%'><div class='label'>")
                    .append(labelsAndValues[i]).append("</div><div class='").append(style).append("'>")
                    .append(labelsAndValues[i + 1]).append("</div></td>");
        }
        return html.append("</tr></table>").toString();
    }
}
