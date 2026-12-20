import java.awt.*;
import java.io.File;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

class XmlTree extends JFrame {

    private final JTree tree = new JTree(
            new DefaultTreeModel(new DefaultMutableTreeNode("файл не открыт")));
    private final JLabel status = new JLabel(" ");

    XmlTree() {
        super("XML → дерево");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JButton open = new JButton("Открыть XML...");
        open.addActionListener(e -> openFile());
        add(open, BorderLayout.NORTH);
        add(new JScrollPane(tree), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        setSize(600, 500);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void openFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try {
            DefaultMutableTreeNode root = parse(file);
            tree.setModel(new DefaultTreeModel(root));
            expandAll();
            status.setText("Загружен: " + file.getName());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка разбора:\n" + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void expandAll() {
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
    }

    static DefaultMutableTreeNode parse(File file) throws Exception {
        Handler handler = new Handler();
        SAXParserFactory.newInstance().newSAXParser().parse(file, handler);
        return handler.root;
    }

    // SAX-обработчик: строит дерево по мере чтения тегов, без промежуточной DOM-модели
    static class Handler extends DefaultHandler {
        DefaultMutableTreeNode root;
        private final Deque<DefaultMutableTreeNode> stack = new ArrayDeque<>();
        private final StringBuilder text = new StringBuilder();

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attrs)
                throws SAXException {
            if (attrs.getLength() > 0) {
                throw new SAXException("тег <" + qName + "> содержит атрибуты, а в этом парсере их быть не должно");
            }
            flushText();

            DefaultMutableTreeNode node = new DefaultMutableTreeNode(qName);
            if (stack.isEmpty()) {
                root = node;
            } else {
                stack.peek().add(node);
            }
            stack.push(node);
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            flushText();
            stack.pop();
        }

        // SAX может отдавать текст кусками, поэтому накапливаем его до начала или конца тега
        @Override
        public void characters(char[] ch, int start, int length) {
            text.append(ch, start, length);
        }

        private void flushText() {
            String s = text.toString().trim();
            text.setLength(0);
            if (!s.isEmpty() && !stack.isEmpty()) {
                stack.peek().add(new DefaultMutableTreeNode(s));
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(XmlTree::new);
    }
}
