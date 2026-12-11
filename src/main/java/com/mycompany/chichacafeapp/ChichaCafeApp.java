/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

// Chicha Cafe Orders, Menu and Sales
// This is my Java desktop app for Chicha Cafe in Lipa City near Cathedral.
// The cashier takes the orders of the customers, the app computes the total and the change, and then it shows a receipt.
// The owner also adds, edits, searches, and deletes menu items, and looks at the past orders and the sales of the day.
// Everything is saved in text files, so the data is still there the next time the app opens.
// All the art, like the cat and the paw prints, is drawn with code, so no image files are needed.
 
package com.mycompany.chichacafeapp;
 
// These four imports give us the tools for the window, the drawing, the mouse events, and the lists.
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
 
// The main class is also the window, so it extends JFrame.
public class ChichaCafeApp extends JFrame {
 
    // These are the colors and fonts of the app. Change them here to restyle the whole app.
    static final Color INK     = new Color(0x141414);
    static final Color WHITE   = Color.WHITE;
    static final Color PINK    = new Color(0xFF8CC0);
    static final Color HOT     = new Color(0xFF4F9A);
    static final Color PINK_DK = new Color(0xD6408D);
    static final Color BLUSH   = new Color(0xFFE4F0);
    static final Color HOVER   = new Color(0xFFC8E0);
    static final Color GRAY    = new Color(0x4A4A4A);
    static final Font  TITLE_FONT = new Font("Georgia", Font.BOLD, 30);
    static final Font  HEAD_FONT  = new Font("Georgia", Font.BOLD, 18);
    static final Font  BODY_FONT  = new Font("SansSerif", Font.PLAIN, 14);
    static final Font  BOLD_FONT  = new Font("SansSerif", Font.BOLD, 14);
 
    // This is the name of the text file where the menu is saved, and the list of categories.
    static final String DATA_FILE = "chicha_menu.txt";
    static final String[] CATEGORIES = {"Coffee", "Non-Coffee", "Pastry", "Meal"};
 
    // These are the file for the saved orders, the discount choices at the counter, and the keys of the three pages.
    static final String ORDERS_FILE = "chicha_orders.txt";
    static final String[] DISCOUNT_NAMES = {"No discount", "Senior / PWD 20%", "Student 10%"};
    static final double[] DISCOUNT_RATES = {0, 0.20, 0.10};
    static final String[] PAGE_KEYS = {"order", "menu", "sales"};
 
    // This switch turns the dotted texture on or off. The checkbox at the bottom changes it.
    static boolean dither = true;
 
    // An Item holds the details of one menu product, like its name, price, and stock.
    static class Item {
        String id, name, category;
        double price;
        int stock;
        Item(String id, String name, String category, double price, int stock) {
            this.id = id; this.name = name; this.category = category;
            this.price = price; this.stock = stock;
        }
    }
 
    // A Line is one row of an order, like "2 Spanish Latte". It remembers the price when the order was made.
    static class Line {
        String id, name;
        int qty;
        double price;
        Line(String id, String name, int qty, double price) {
            this.id = id; this.name = name; this.qty = qty; this.price = price;
        }
        double total() { return qty * price; }
    }
 
    // An Order is one sale to a customer. It has the lines, the discount, the payment, and the methods that compute the money.
    static class Order {
        int no;
        String date, customer, type, payment, discName;
        double discRate, cash;
        ArrayList<Line> lines = new ArrayList<>();
        double subtotal() { double t = 0; for (Line l : lines) t += l.total(); return t; }
        double discount() { return subtotal() * discRate; }
        double total() { return subtotal() - discount(); }
        double change() { return Math.max(0, cash - total()); }
    }
 
    // These variables store the list of items and the parts of the screen we need to reach later.
    private final ArrayList<Item> items = new ArrayList<>();
    private javax.swing.table.DefaultTableModel model;
    private JTable table;
    private JTextField tfId, tfName, tfPrice, tfStock, tfSearch;
    private JComboBox<String> cbCategory;
    private JLabel status;
    private int hoverRow = -1;
 
    private HeaderPanel header;
    private CatComponent cat;
 
    // These variables belong to the order page, the cart, and the sales page.
    private final ArrayList<Line> cart = new ArrayList<>();
    private final ArrayList<Order> orders = new ArrayList<>();
    private CardLayout pageLayout;
    private JPanel pages, cardGrid;
    private DitherButton[] navButtons, chips;
    private String category = "All";
    private JTextField tfFind, tfCustomer, tfCash;
    private JComboBox<String> cbType, cbPay, cbDiscount;
    private JLabel lbSub, lbDisc, lbTotal, lbChange, lbToday;
    private javax.swing.table.DefaultTableModel cartModel, orderModel;
    private JTable cartTable, orderTable;
    private JTextArea receiptArea;
 
    // The constructor builds the window, puts all the parts together, and then loads the saved data.
    public ChichaCafeApp() {
        super("Chicha Cafe | Orders, Menu and Sales");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 740);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
 
        // The three pages sit on top of each other, and the navigation buttons choose which one is shown.
        pageLayout = new CardLayout();
        pages = new JPanel(pageLayout);
        pages.setBackground(WHITE);
        JPanel menuPage = new JPanel(new BorderLayout());
        menuPage.setBackground(WHITE);
        menuPage.add(buildForm(), BorderLayout.WEST);
        menuPage.add(buildTablePanel(), BorderLayout.CENTER);
        pages.add(buildOrderPage(), "order");
        pages.add(menuPage, "menu");
        pages.add(buildSalesPage(), "sales");
 
        // The root panel holds the header and the navigation bar on top, the pages in the middle, and the status bar at the bottom.
        JPanel top = new JPanel(new BorderLayout());
        top.add(buildHeader(), BorderLayout.NORTH);
        top.add(buildNavBar(), BorderLayout.CENTER);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(WHITE);
        root.add(top, BorderLayout.NORTH);
        root.add(pages, BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);
 
        // Load the saved items and orders, fill the tables, and open the order page first.
        loadData();
        loadOrders();
        refreshTable(items);
        clearForm();
        refreshSales();
        showPage("order");
        setStatus("Welcome! Click a menu card to start an order.");
 
        // This timer runs every 40 milliseconds to move the cat's eyes and fade the paw prints.
        new javax.swing.Timer(40, e -> {
            cat.tick();
            header.tick();
        }).start();
    }
 
    // These are the dither helpers i used them with the help of google. The Bayer matrix is a grid of numbers that decides which pixels get the second color.
    private static final int[][] BAYER = bayer(8);
 
    private static int[][] bayer(int n) {
        if (n == 2) return new int[][]{{0, 2}, {3, 1}};
        int[][] m = bayer(n / 2);
        int s = n / 2;
        int[][] r = new int[n][n];
        for (int y = 0; y < s; y++) {
            for (int x = 0; x < s; x++) {
                r[y][x] = 4 * m[y][x];
                r[y][x + s] = 4 * m[y][x] + 2;
                r[y + s][x] = 4 * m[y][x] + 3;
                r[y + s][x + s] = 4 * m[y][x] + 1;
            }
        }
        return r;
    }
 
    // This method blends two colors together. The buttons use it for their light highlight.
    static Color mix(Color a, Color b, double t) {
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }
 
    // DitherPanel is a panel with a dotted gradient background. It makes the texture on the header, the form, and the status bar.
    static class DitherPanel extends JPanel {
        private final Color a, b;
        private final boolean horizontal;
        private final double from, to;
        private Image cache;
 
        DitherPanel(LayoutManager lm, Color a, Color b, boolean horizontal, double from, double to) {
            super(lm);
            this.a = a; this.b = b;
            this.horizontal = horizontal;
            this.from = from; this.to = to;
            setOpaque(true);
        }
 
        // This checks if a pixel should use the second color, based on how far along the gradient it is.
        private boolean on(int x, int y, int w, int h) {
            double pos = horizontal ? x / (double) w : y / (double) h;
            double t = Math.max(0, Math.min(1, (pos - from) / (to - from)));
            return t > (BAYER[y & 7][x & 7] + 0.5) / 64.0;
        }
 
        // This draws the dotted pattern one time and saves it as an image, so the app does not repeat the work.
        private void build(int w, int h) {
            cache = createImage(w, h);
            if (cache == null) return;
            Graphics ig = cache.getGraphics();
            for (int y = 0; y < h; y++) {
                int start = 0;
                boolean cur = on(0, y, w, h);
                for (int x = 1; x <= w; x++) {
                    boolean v = x < w ? on(x, y, w, h) : !cur;
                    if (v != cur) {
                        ig.setColor(cur ? b : a);
                        ig.fillRect(start, y, x - start, 1);
                        start = x;
                        cur = v;
                    }
                }
            }
            ig.dispose();
        }
 
        // This shows the saved pattern. If dither is off, it draws a smooth gradient instead.
        @Override protected void paintComponent(Graphics g) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            if (!dither) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(horizontal
                        ? new GradientPaint((float) (w * from), 0, a, (float) (w * to), 0, b)
                        : new GradientPaint(0, (float) (h * from), a, 0, (float) (h * to), b));
                g2.fillRect(0, 0, w, h);
                return;
            }
            if (cache == null || cache.getWidth(null) != w || cache.getHeight(null) != h) build(w, h);
            if (cache != null) g.drawImage(cache, 0, 0, null);
            else { g.setColor(a); g.fillRect(0, 0, w, h); }
        }
    }
 
    // DitherButton is a button with a flat color and a dotted highlight at the top. It gets lighter when the mouse is on it.
    static class DitherButton extends JButton {
        private Color base;
        private boolean hover;
 
        // The constructor sets the look of the button, like the font, the color, and the size.
        DitherButton(String text, Color base) {
            super(text);
            this.base = base;
            setFont(BOLD_FONT);
            setForeground(WHITE);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setMargin(new Insets(2, 6, 2, 6));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(100, 36));
            // This listener remembers if the mouse is on the button, so we change its color.
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }
 
        // This changes the main color of the button. The navigation and the category buttons use it to show which one is active.
        void setBase(Color c) { base = c; repaint(); }
 
        // This paints the button color first, then the dotted highlight, and then the text on top.
        @Override protected void paintComponent(Graphics g) {
            int w = getWidth(), h = getHeight();
            Color c = hover ? base.brighter() : base;
            g.setColor(c);
            g.fillRect(0, 0, w, h);
            if (dither) {
                Color hi = mix(c, WHITE, 0.35);
                g.setColor(hi);
                for (int y = 0; y < h; y++) {
                    double density = 0.5 * (1 - y / (h * 0.75));
                    if (density <= 0) break;
                    for (int x = 0; x < w; x++) {
                        if (density > (BAYER[y & 7][x & 7] + 0.5) / 64.0) g.fillRect(x, y, 1, 1);
                    }
                }
            }
            super.paintComponent(g);
        }
    }
 
    // These helpers draw the cat and the paw prints with basic shapes. The shapes use numbers ten times bigger, so the curves look smooth.
 
    // This turns on smoothing so the edges of shapes and text do not look jagged.
    static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
 
    // This changes a number to the bigger size used by the shapes.
    static int u(double v) { return (int) Math.round(v * 10); }
 
    // This draws a filled oval from its center and its two radii.
    static void oval(Graphics2D g, double cx, double cy, double rx, double ry) {
        g.fillOval(u(cx - rx), u(cy - ry), u(2 * rx), u(2 * ry));
    }
 
    // This draws a filled shape from a list of points.
    static void poly(Graphics2D g, double... xy) {
        Polygon p = new Polygon();
        for (int i = 0; i < xy.length; i += 2) p.addPoint(u(xy[i]), u(xy[i + 1]));
        g.fillPolygon(p);
    }
 
    // This turns a curve into many small points, so the curve is filled like a normal shape.
    static void curve(Polygon p, double x0, double y0, double x1, double y1,
                      double x2, double y2, double x3, double y3) {
        for (int i = 1; i <= 12; i++) {
            double t = i / 12.0, m = 1 - t;
            double x = m * m * m * x0 + 3 * m * m * t * x1 + 3 * m * t * t * x2 + t * t * t * x3;
            double y = m * m * m * y0 + 3 * m * m * t * y1 + 3 * m * t * t * y2 + t * t * t * y3;
            p.addPoint(u(x), u(y));
        }
    }
 
    // This draws one paw print with a big pad and four toes. The size and the angle are given when it is called.
    static void drawPaw(Graphics2D g0, double cx, double cy, double size, double angle) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(cx, cy);
        g.rotate(angle);
        g.scale(size / 1000.0, size / 1000.0);
        // Draw the big pad at the bottom of the paw.
        Polygon pad = new Polygon();
        pad.addPoint(0, u(2));
        curve(pad, 0, 2, 24, 2, 42, 26, 36, 40);
        curve(pad, 36, 40, 32, 50, 14, 44, 0, 44);
        curve(pad, 0, 44, -14, 44, -32, 50, -36, 40);
        curve(pad, -36, 40, -42, 26, -24, 2, 0, 2);
        g.fillPolygon(pad);
        // Draw the two toes in the middle.
        oval(g, -15, -32, 9.5, 13);
        oval(g, 15, -32, 9.5, 13);
        // Draw the two toes on the sides. Each one is tilted a little.
        Graphics2D l = (Graphics2D) g.create();
        l.translate(u(-37), u(-6));
        l.rotate(-0.45);
        oval(l, 0, 0, 8.5, 12);
        l.dispose();
        Graphics2D r = (Graphics2D) g.create();
        r.translate(u(37), u(-6));
        r.rotate(0.45);
        oval(r, 0, 0, 8.5, 12);
        r.dispose();
        g.dispose();
    }
 
    // This draws the black cat. The eyes move by the numbers given, and the cat blinks when blink is true.
    static void drawCat(Graphics2D g0, double cx, double cy, double s,
                        double eyeDx, double eyeDy, boolean blink) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(cx, cy);
        g.scale(s / 10.0, s / 10.0);
        g.translate(0, -510);
        Color ink = new Color(0x0C0C0C);
        g.setColor(ink);
        // Draw the body, the head, the ears, and the feet in black.
        Polygon body = new Polygon();
        body.addPoint(u(-17), u(48));
        curve(body, -17, 48, -36, 66, -34, 92, -22, 104);
        body.addPoint(u(22), u(104));
        curve(body, 22, 104, 36, 92, 30, 64, 17, 48);
        g.fillPolygon(body);
        oval(g, 0, 30, 25, 22);
        poly(g, -24, 22, -25, -4, -5, 11);
        poly(g, 24, 22, 25, -4, 5, 11);
        oval(g, -14, 104, 9, 4.5);
        oval(g, 14, 104, 9, 4.5);
        // Draw the curled tail.
        g.setStroke(new BasicStroke(65f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc(u(-10), u(58), u(64), u(44), -90, 90);
        // If the cat is blinking, draw lines for closed eyes. If not, draw white eyes with black pupils.
        if (blink) {
            g.setColor(new Color(0xB9B9B9));
            g.setStroke(new BasicStroke(16f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(u(-14), u(30), u(-5), u(30));
            g.drawLine(u(5), u(30), u(14), u(30));
        } else {
            g.setColor(WHITE);
            oval(g, -9.5, 29, 6.5, 7.5);
            oval(g, 9.5, 29, 6.5, 7.5);
            g.setColor(ink);
            oval(g, -9.5 + eyeDx, 29 + eyeDy, 3.4, 3.4);
            oval(g, 9.5 + eyeDx, 29 + eyeDy, 3.4, 3.4);
        }
        // Draw a small pink nose.
        g.setColor(PINK);
        poly(g, -3, 36, 3, 36, 0, 39);
        g.dispose();
    }
 
    // PawIcon turns the paw drawing into a small icon for the labels and buttons.
    static class PawIcon implements Icon {
        private final int size;
        private final Color color;
        PawIcon(int size, Color color) { this.size = size; this.color = color; }
        public int getIconWidth() { return size; }
        public int getIconHeight() { return size; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(color);
            drawPaw(g2, x + size / 2.0, y + size / 2.0 - 1, size, 0);
            g2.dispose();
        }
    }
 
    // HintField is a text box that shows a gray hint, like "Search the menu...", while it is empty.
    static class HintField extends JTextField {
        private final String hint;
        HintField(String hint) { this.hint = hint; }
 
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                aa(g2);
                g2.setColor(new Color(0x8A8A8A));
                g2.setFont(BODY_FONT.deriveFont(Font.ITALIC));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(hint, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        }
    }
 
    // ZebraTable is a table with pink and white rows and some space inside each cell. The cart and the orders list use it.
    static class ZebraTable extends JTable {
        ZebraTable(javax.swing.table.TableModel m) { super(m); }
 
        @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
            Component c = super.prepareRenderer(r, row, col);
            if (!isRowSelected(row)) c.setBackground(row % 2 == 0 ? WHITE : BLUSH);
            if (c instanceof JComponent) ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return c;
        }
    }
 
    // This cuts a long text and adds three dots, so the text always fits inside the card.
    static String fit(FontMetrics fm, String s, int max) {
        if (fm.stringWidth(s) <= max) return s;
        while (s.length() > 1 && fm.stringWidth(s + "...") > max) s = s.substring(0, s.length() - 1);
        return s + "...";
    }
 
    // An ItemCard is one menu product on the order page. Clicking it adds the product to the order.
    class ItemCard extends JComponent {
        private final Item item;
        private boolean hover;
 
        ItemCard(Item item) {
            this.item = item;
            setPreferredSize(new Dimension(170, 100));
            if (item.stock > 0) setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(item.stock > 0 ? "Click to add " + item.name + " to the order" : item.name + " is sold out");
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { if (item.stock > 0) addToCart(item); }
            });
        }
 
        // This draws the card: a pink strip with the category, then the name, the stock, and the price.
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            int w = getWidth(), h = getHeight();
            boolean out = item.stock <= 0;
            g.setColor(hover && !out ? BLUSH : WHITE);
            g.fillRect(0, 0, w, h);
            g.setColor(out ? new Color(0xD0D0D0) : PINK);
            g.fillRect(0, 0, w, 24);
            if (dither && !out) {
                for (int y = 24; y < 40; y++) {
                    double d = 1 - (y - 24) / 16.0;
                    for (int x = 0; x < w; x++) {
                        if (d > (BAYER[y & 7][x & 7] + 0.5) / 64.0) g.fillRect(x, y, 1, 1);
                    }
                }
            }
            g.setColor(INK);
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            g.drawString(item.category.toUpperCase(), 10, 16);
            new PawIcon(14, INK).paintIcon(this, g, w - 24, 5);
            g.setColor(out ? GRAY : INK);
            g.setFont(BOLD_FONT);
            g.drawString(fit(g.getFontMetrics(), item.name, w - 20), 10, 50);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.setColor(item.stock <= 5 ? PINK_DK : GRAY);
            g.drawString(out ? "SOLD OUT" : (item.stock <= 5 ? "Only " + item.stock + " left" : item.stock + " in stock"), 10, 68);
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.setColor(out ? GRAY : PINK_DK);
            g.drawString(String.format("PHP %.2f", item.price), 10, 91);
            g.setColor(hover && !out ? HOT : INK);
            g.setStroke(new BasicStroke(2f));
            g.drawRect(1, 1, w - 3, h - 3);
            g.dispose();
        }
    }
 
    // CatComponent is the cat in the header. Its eyes follow the mouse, it blinks, and it talks when you click it.
    class CatComponent extends JComponent {
        // These variables remember where the eyes look, when the cat blinks, and what the cat is saying.
        private double eyeDx, eyeDy;
        private long blinkUntil, nextBlink = System.currentTimeMillis() + 2500;
        private long sayUntil, sayStart;
        private String sayText = "";
        private final String[] meows = {"Meow!", "Mrrp?", "Purr...", "Nyaa~", "Welcome!"};
        private final Random rnd = new Random();
 
        // The constructor sets the size and makes the cat say something when it is clicked.
        CatComponent() {
            setPreferredSize(new Dimension(290, 88));
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    say(meows[rnd.nextInt(meows.length)]);
                    setStatus("The cat says hello to Chicha Cafe customers.");
                }
            });
        }
 
        // This makes the cat show a speech bubble with the given words for about two seconds.
        void say(String text) {
            sayText = text;
            sayStart = System.currentTimeMillis();
            sayUntil = sayStart + 1800;
            repaint();
        }
 
        // This runs on the timer. It finds the mouse and turns the eyes toward it, and it decides when the cat blinks.
        void tick() {
            if (!isShowing()) return;
            PointerInfo pi = MouseInfo.getPointerInfo();
            if (pi == null) return;
            Point p = pi.getLocation();
            SwingUtilities.convertPointFromScreen(p, this);
            double dx = p.x - (getWidth() - 44), dy = p.y - getHeight() / 2.0;
            double len = Math.hypot(dx, dy);
            double k = len / (len + 40);
            double nx = len == 0 ? 0 : dx / len * k * 3.0;
            double ny = len == 0 ? 0 : dy / len * k * 3.0;
            long now = System.currentTimeMillis();
            if (now > nextBlink) {
                blinkUntil = now + 160;
                nextBlink = now + 2200 + rnd.nextInt(3000);
            }
            if (Math.abs(nx - eyeDx) > 0.05 || Math.abs(ny - eyeDy) > 0.05
                    || now < sayUntil + 100 || now < blinkUntil + 100) {
                eyeDx = nx; eyeDy = ny;
                repaint();
            }
        }
 
        // This draws the pink circle, the cat, and the speech bubble if the cat is talking.
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            long now = System.currentTimeMillis();
            double cx = getWidth() - 44, cy = getHeight() / 2.0;
            double bounce = 0;
            if (now < sayStart + 500) bounce = -6 * Math.abs(Math.sin((now - sayStart) / 90.0));
            g.setColor(PINK);
            g.fillOval((int) cx - 40, (int) cy - 40, 80, 80);
            g.setColor(WHITE);
            g.setStroke(new BasicStroke(2.5f));
            g.drawOval((int) cx - 40, (int) cy - 40, 80, 80);
            drawCat(g, cx, cy + 3 + bounce, 0.6, eyeDx, eyeDy, now < blinkUntil);
            if (now < sayUntil) {
                g.setFont(BOLD_FONT);
                FontMetrics fm = g.getFontMetrics();
                int bw = fm.stringWidth(sayText) + 20, bh = 28;
                int bx = (int) (cx - 48 - bw), by = (int) (cy - bh / 2.0 - 6);
                g.setColor(WHITE);
                g.fillRoundRect(bx, by, bw, bh, 14, 14);
                g.fillPolygon(new int[]{bx + bw - 1, bx + bw + 8, bx + bw - 1},
                        new int[]{by + 8, by + 16, by + 22}, 3);
                g.setColor(INK);
                g.drawString(sayText, bx + 10, by + 19);
            }
            g.dispose();
        }
    }
 
    // A Stamp stores one paw print on the header, like where it is and when it was made.
    static class Stamp {
        double x, y, ang, size;
        long t;
        Stamp(double x, double y, double ang, double size) {
            this.x = x; this.y = y; this.ang = ang; this.size = size;
            this.t = System.currentTimeMillis();
        }
    }
 
    // HeaderPanel is the top bar. It leaves a trail of paw prints when the mouse moves and a bigger paw when you click.
    static class HeaderPanel extends DitherPanel {
        private final ArrayList<Stamp> stamps = new ArrayList<>();
        private double lx = -999, ly = -999;
        private boolean left = true;
 
        HeaderPanel() {
            super(new BorderLayout(), INK, PINK, true, 0.35, 1.0);
            setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));
            MouseAdapter ma = new MouseAdapter() {
                @Override public void mouseMoved(MouseEvent e) { trail(e.getX(), e.getY()); }
                @Override public void mousePressed(MouseEvent e) {
                    stamps.add(new Stamp(e.getX(), e.getY(), Math.random() * 6.28, 34));
                }
            };
            addMouseMotionListener(ma);
            addMouseListener(ma);
        }
 
        // This adds a new paw print after the mouse moved far enough. The left and right paws take turns.
        private void trail(int x, int y) {
            if (lx < -900) { lx = x; ly = y; return; }
            double dx = x - lx, dy = y - ly, d = Math.hypot(dx, dy);
            if (d < 36) return;
            double off = left ? -9 : 9;
            double px = x + (-dy / d) * off, py = y + (dx / d) * off;
            stamps.add(new Stamp(px, py, Math.atan2(dy, dx) + Math.PI / 2, 18));
            if (stamps.size() > 40) stamps.remove(0);
            left = !left;
            lx = x; ly = y;
        }
 
        // This redraws the header so the old paw prints keep fading away.
        void tick() { if (!stamps.isEmpty()) repaint(); }
 
        // This draws the background first, then every paw print. Older paw prints get lighter until they disappear.
        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            long now = System.currentTimeMillis();
            Iterator<Stamp> it = stamps.iterator();
            while (it.hasNext()) {
                Stamp s = it.next();
                double age = (now - s.t) / 2500.0;
                if (age >= 1) { it.remove(); continue; }
                g.setColor(new Color(255, 255, 255, (int) (170 * (1 - age))));
                drawPaw(g, s.x, s.y, s.size, s.ang);
            }
            g.dispose();
        }
    }
 
    // This builds the top bar with the title, the subtitle, and the cat.
    private JPanel buildHeader() {
        header = new HeaderPanel();
        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        JLabel t = new JLabel("Chicha Cafe");
        t.setFont(TITLE_FONT);
        t.setForeground(WHITE);
        t.setIcon(new PawIcon(28, PINK));
        t.setIconTextGap(12);
        JLabel s = new JLabel("Lipa City, Batangas  |  Orders, Menu and Sales");
        s.setFont(BODY_FONT);
        s.setForeground(PINK);
        titles.add(t);
        titles.add(s);
        cat = new CatComponent();
        header.add(titles, BorderLayout.WEST);
        header.add(cat, BorderLayout.EAST);
        return header;
    }
 
    // This builds the form on the left where the user types the item details. It also has the four buttons.
    private JPanel buildForm() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(WHITE);
        wrap.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 8));
 
        DitherPanel p = new DitherPanel(new GridBagLayout(), WHITE, PINK, false, 0.1, 1.15);
        p.setBorder(BorderFactory.createLineBorder(INK, 2));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridx = 0;
 
        // The heading has its own row, so it does not touch the labels below it.
        JLabel heading = new JLabel("Item Details");
        heading.setFont(HEAD_FONT);
        heading.setForeground(INK);
        heading.setIcon(new PawIcon(18, HOT));
        heading.setIconTextGap(8);
        c.gridy = 0;
        c.insets = new Insets(14, 14, 10, 14);
        p.add(heading, c);
 
        // Make the input boxes. The ID box is locked because the program makes the ID by itself.
        tfId = field(false);
        tfName = field(true);
        tfPrice = field(true);
        tfStock = field(true);
        cbCategory = new JComboBox<>(CATEGORIES);
        cbCategory.setFont(BODY_FONT);
        cbCategory.setBackground(WHITE);
 
        // Put each label and its input box in the form, one under the other.
        String[] labels = {"Item ID", "Name", "Category", "Price (PHP)", "Stock"};
        JComponent[] inputs = {tfId, tfName, cbCategory, tfPrice, tfStock};
        int row = 1;
        for (int i = 0; i < labels.length; i++) {
            c.gridy = row++;
            c.insets = new Insets(6, 14, 2, 14);
            p.add(label(labels[i]), c);
            c.gridy = row++;
            c.insets = new Insets(0, 14, 4, 14);
            p.add(inputs[i], c);
        }
 
        // Add the Add, Update, Delete, and Clear buttons in a two by two grid.
        JPanel btns = new JPanel(new GridLayout(2, 2, 8, 8));
        btns.setOpaque(false);
        DitherButton add = button("Add", HOT, e -> addItem());
        add.setIcon(new PawIcon(14, WHITE));
        add.setIconTextGap(6);
        btns.add(add);
        btns.add(button("Update", INK, e -> updateItem()));
        btns.add(button("Delete", GRAY, e -> deleteItem()));
        btns.add(button("Clear", PINK_DK, e -> clearForm()));
        c.gridy = row++;
        c.insets = new Insets(14, 14, 6, 14);
        p.add(btns, c);
 
        c.gridy = row;
        c.weighty = 1;
        p.add(Box.createVerticalGlue(), c);
 
        wrap.add(p, BorderLayout.CENTER);
        wrap.setPreferredSize(new Dimension(300, 0));
        return wrap;
    }
 
    // This builds the right side with the search bar and the table of items.
    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 16));
 
        // The search bar has a text box, a Find button, and a Show All button.
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setBackground(WHITE);
        tfSearch = field(true);
        searchBar.add(label("Search"), BorderLayout.WEST);
        searchBar.add(tfSearch, BorderLayout.CENTER);
        JPanel sb = new JPanel(new GridLayout(1, 2, 6, 0));
        sb.setBackground(WHITE);
        DitherButton find = button("Find", INK, e -> searchItems());
        find.setIcon(new PawIcon(14, PINK));
        find.setIconTextGap(6);
        sb.add(find);
        sb.add(button("Show All", HOT, e -> { tfSearch.setText(""); refreshTable(items); }));
        searchBar.add(sb, BorderLayout.EAST);
        tfSearch.addActionListener(e -> searchItems());
        p.add(searchBar, BorderLayout.NORTH);
 
        // The model holds the table data. The cells are locked, so the user cannot type in them.
        model = new javax.swing.table.DefaultTableModel(new String[]{"ID", "Name", "Category", "Price", "Stock"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        // The table colors its rows, highlights the row under the mouse, and draws faint paw prints in the corner.
        table = new JTable(model) {
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row == hoverRow ? HOVER : (row % 2 == 0 ? WHITE : BLUSH));
                    // The stock number turns bold and dark pink when only 5 or less are left.
                    Object v = getValueAt(row, 4);
                    if (col == 4 && v instanceof Integer && (Integer) v <= 5) {
                        c.setForeground(PINK_DK);
                        c.setFont(BOLD_FONT);
                    }
                }
                if (c instanceof JComponent) {
                    ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                return c;
            }
 
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                aa(g2);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f));
                g2.setColor(HOT);
                drawPaw(g2, getWidth() - 70, getHeight() - 70, 80, -0.35);
                drawPaw(g2, getWidth() - 140, getHeight() - 40, 44, 0.3);
                g2.dispose();
            }
        };
        // These lines set the look of the table, like the colors, the font, and the row height.
        table.setFillsViewportHeight(true);
        table.setBackground(WHITE);
        table.setFont(BODY_FONT);
        table.setRowHeight(28);
        table.setForeground(INK);
        table.setSelectionBackground(HOT);
        table.setSelectionForeground(WHITE);
        table.setGridColor(WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(BOLD_FONT);
        table.getTableHeader().setBackground(INK);
        table.getTableHeader().setForeground(WHITE);
        // These listeners track which row the mouse is on, so that row is highlighted.
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                if (r != hoverRow) { hoverRow = r; table.repaint(); }
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) { hoverRow = -1; table.repaint(); }
        });
        // When the user clicks a row, its details go into the form so they are edited there.
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelection();
        });
 
        // The scroll pane adds a scroll bar when there are many items.
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(INK, 2));
        sp.getViewport().setBackground(WHITE);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }
 
    // This builds the bottom bar with the status message and the Dither checkbox.
    private JPanel buildStatusBar() {
        DitherPanel p = new DitherPanel(new BorderLayout(), INK, PINK, true, 0.4, 1.0);
        p.setBorder(BorderFactory.createEmptyBorder(6, 24, 6, 24));
        status = new JLabel("Ready");
        status.setFont(BODY_FONT);
        status.setForeground(WHITE);
        p.add(status, BorderLayout.WEST);
 
        // The checkbox turns the dither texture on or off and redraws the window.
        JCheckBox cbDither = new JCheckBox("Dither", true);
        cbDither.setFont(BOLD_FONT);
        cbDither.setForeground(INK);
        cbDither.setOpaque(false);
        cbDither.setFocusPainted(false);
        cbDither.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cbDither.addActionListener(e -> {
            dither = cbDither.isSelected();
            getContentPane().repaint();
        });
        p.add(cbDither, BorderLayout.EAST);
        return p;
    }
 
    // This method makes a text box with the same style every time.
    private JTextField field(boolean editable) {
        JTextField f = new JTextField();
        f.setFont(BODY_FONT);
        f.setForeground(INK);
        f.setEditable(editable);
        f.setBackground(editable ? WHITE : BLUSH);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INK),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }
 
    // This method makes a label with the same style every time.
    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BOLD_FONT);
        l.setForeground(INK);
        return l;
    }
 
    // This method makes a styled button and connects it to the action it does.
    private DitherButton button(String text, Color bg, ActionListener al) {
        DitherButton b = new DitherButton(text, bg);
        b.addActionListener(al);
        return b;
    }
 
    // These methods do the main jobs of the app. Each one checks the form, changes the list, saves the file, and refreshes the table.
 
    // Add: this makes a new item from the form and puts it in the list.
    private void addItem() {
        Item it = readForm(nextId());
        if (it == null) return;
        items.add(it);
        saveData();
        refreshTable(items);
        clearForm();
        setStatus("Added " + it.name);
        cat.say("Added!");
    }
 
    // Update: this changes the selected item with the new values from the form.
    private void updateItem() {
        Item cur = findById(tfId.getText());
        if (cur == null) {
            error("Select an item from the table first.");
            return;
        }
        Item edited = readForm(cur.id);
        if (edited == null) return;
        cur.name = edited.name;
        cur.category = edited.category;
        cur.price = edited.price;
        cur.stock = edited.stock;
        saveData();
        refreshTable(items);
        clearForm();
        setStatus("Updated " + cur.name);
        cat.say("Updated!");
    }
 
    // Delete: this asks for a confirmation first, then removes the selected item.
    private void deleteItem() {
        Item cur = findById(tfId.getText());
        if (cur == null) {
            error("Select an item from the table first.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete " + cur.name + "?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        items.remove(cur);
        saveData();
        refreshTable(items);
        clearForm();
        setStatus("Deleted " + cur.name);
        cat.say("Bye bye!");
    }
 
    // Search: this shows only the items with a name, category, or ID that matches the typed text.
    private void searchItems() {
        String q = tfSearch.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            error("Type a name, category, or ID to search.");
            return;
        }
        ArrayList<Item> found = new ArrayList<>();
        for (Item it : items) {
            if (it.name.toLowerCase().contains(q)
                    || it.category.toLowerCase().contains(q)
                    || it.id.toLowerCase().contains(q)) {
                found.add(it);
            }
        }
        refreshTable(found);
        setStatus(found.size() + " result(s) for \"" + q + "\"");
        cat.say(found.size() + " found");
    }
 
    // This checks everything the user typed. It shows an error if the name is empty or repeated, if the price is not above zero, or if the stock is not a whole number.
    private Item readForm(String id) {
        String name = tfName.getText().trim().replaceAll("[|;~]", "");
        String category = (String) cbCategory.getSelectedItem();
        if (name.isEmpty()) {
            error("Name is required.");
            return null;
        }
        for (Item it : items) {
            if (it.name.equalsIgnoreCase(name) && !it.id.equals(id)) {
                error("An item named \"" + name + "\" already exists.");
                return null;
            }
        }
        double price;
        try {
            price = Double.parseDouble(tfPrice.getText().trim());
            if (price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            error("Price must be a number greater than 0.");
            return null;
        }
        int stock;
        try {
            stock = Integer.parseInt(tfStock.getText().trim());
            if (stock < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            error("Stock must be a whole number, 0 or higher.");
            return null;
        }
        return new Item(id, name, category, price, stock);
    }
 
    // This reads the menu from the text file. If the file is not there yet, it makes four sample items and saves them.
    private void loadData() {
        java.io.File file = new java.io.File(DATA_FILE);
        if (!file.exists()) {
            items.add(new Item("C001", "Iced Barako Latte", "Coffee", 120, 30));
            items.add(new Item("C002", "Spanish Latte", "Coffee", 130, 25));
            items.add(new Item("C003", "Matcha Cloud", "Non-Coffee", 140, 20));
            items.add(new Item("C004", "Ensaymada", "Pastry", 65, 15));
            saveData();
            return;
        }
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String[] p = sc.nextLine().split("\\|");
                if (p.length == 5) {
                    items.add(new Item(p[0], p[1], p[2],
                            Double.parseDouble(p[3]), Integer.parseInt(p[4])));
                }
            }
        } catch (java.io.FileNotFoundException | NumberFormatException ex) {
            error("Could not read " + DATA_FILE + ": " + ex.getMessage());
        }
    }
 
    // This writes every item to the text file, one line each, with the parts separated by a bar symbol.
    private void saveData() {
        try (java.io.PrintWriter pw = new java.io.PrintWriter(DATA_FILE)) {
            for (Item it : items) {
                pw.println(it.id + "|" + it.name + "|" + it.category + "|" + it.price + "|" + it.stock);
            }
        } catch (java.io.FileNotFoundException ex) {
            error("Could not save data: " + ex.getMessage());
        }
    }
 
    // These helper methods do small jobs, like refreshing the table, filling the form, and making new IDs.
 
    // This clears the table and fills it again with the given items.
    private void refreshTable(ArrayList<Item> list) {
        model.setRowCount(0);
        for (Item it : list) {
            model.addRow(new Object[]{it.id, it.name, it.category,
                    String.format("PHP %.2f", it.price), it.stock});
        }
        setStatus(list.size() + " item(s) shown");
    }
 
    // This copies the selected row into the form boxes.
    private void fillFormFromSelection() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        Item it = findById((String) model.getValueAt(r, 0));
        if (it == null) return;
        tfId.setText(it.id);
        tfName.setText(it.name);
        cbCategory.setSelectedItem(it.category);
        tfPrice.setText(String.valueOf(it.price));
        tfStock.setText(String.valueOf(it.stock));
    }
 
    // This empties the form and gets a new ID ready for the next item.
    private void clearForm() {
        table.clearSelection();
        tfId.setText(nextId());
        tfName.setText("");
        tfPrice.setText("");
        tfStock.setText("");
        cbCategory.setSelectedIndex(0);
        tfName.requestFocus();
    }
 
    // This looks for the item with the given ID and gives back null if there is none.
    private Item findById(String id) {
        for (Item it : items) if (it.id.equals(id)) return it;
        return null;
    }
 
    // This finds the biggest ID number in use and adds one, like C005.
    private String nextId() {
        int max = 0;
        for (Item it : items) {
            try { max = Math.max(max, Integer.parseInt(it.id.substring(1))); }
            catch (NumberFormatException ignored) { }
        }
        return String.format("C%03d", max + 1);
    }
 
    // This changes the message on the status bar.
    private void setStatus(String s) { status.setText(s); }
 
    // This makes the cat say oops and shows an error message box.
    private void error(String msg) {
        cat.say("Oops!");
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
    }
 
    // This builds the navigation bar with three big buttons, one for each page of the app.
    private JPanel buildNavBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, PINK));
        String[] names = {"Take Orders", "Menu Manager", "Sales and Receipts"};
        navButtons = new DitherButton[3];
        for (int i = 0; i < 3; i++) {
            final String key = PAGE_KEYS[i];
            navButtons[i] = button(names[i], INK, e -> showPage(key));
            navButtons[i].setPreferredSize(new Dimension(190, 38));
            bar.add(navButtons[i]);
        }
        return bar;
    }
 
    // This shows the page with the given key and colors its button hot pink, so the user knows where they are.
    private void showPage(String key) {
        pageLayout.show(pages, key);
        for (int i = 0; i < 3; i++) navButtons[i].setBase(PAGE_KEYS[i].equals(key) ? HOT : INK);
        if (key.equals("order")) refreshCards();
        if (key.equals("sales")) refreshSales();
    }
 
    // This builds the order page. The menu cards are on the left and the current order is on the right.
    private JPanel buildOrderPage() {
        JPanel page = new JPanel(new BorderLayout(14, 0));
        page.setBackground(WHITE);
        page.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
 
        // The category buttons let the cashier filter the menu with one click.
        JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chipRow.setBackground(WHITE);
        String[] cats = new String[CATEGORIES.length + 1];
        cats[0] = "All";
        for (int i = 0; i < CATEGORIES.length; i++) cats[i + 1] = CATEGORIES[i];
        chips = new DitherButton[cats.length];
        for (int i = 0; i < cats.length; i++) {
            final String name = cats[i];
            chips[i] = button(name, i == 0 ? HOT : INK, e -> { category = name; refreshCards(); });
            chips[i].setPreferredSize(new Dimension(name.length() > 8 ? 114 : 76, 30));
            chipRow.add(chips[i]);
        }
 
        // The search box filters the cards while the user types.
        tfFind = hintField("Search the menu...");
        tfFind.setPreferredSize(new Dimension(200, 30));
        tfFind.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { refreshCards(); }
        });
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(WHITE);
        top.add(chipRow, BorderLayout.WEST);
        top.add(tfFind, BorderLayout.EAST);
 
        // The cards are placed in a grid with four columns inside a scroll pane.
        cardGrid = new JPanel(new GridLayout(0, 4, 10, 10));
        cardGrid.setBackground(WHITE);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBackground(WHITE);
        holder.add(cardGrid, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(holder);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(24);
 
        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.setBackground(WHITE);
        left.add(top, BorderLayout.NORTH);
        left.add(sp, BorderLayout.CENTER);
        page.add(left, BorderLayout.CENTER);
        page.add(buildCartPanel(), BorderLayout.EAST);
        return page;
    }
 
    // This builds the panel of the current order. It has the customer, the items, the discount, the payment, and the total.
    private JPanel buildCartPanel() {
        DitherPanel p = new DitherPanel(new BorderLayout(0, 8), WHITE, PINK, false, 0.55, 1.2);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INK, 2),
                BorderFactory.createEmptyBorder(10, 12, 12, 12)));
        p.setPreferredSize(new Dimension(390, 0));
 
        // The top part has the heading, the name of the customer, and the order type.
        JLabel heading = new JLabel("Current Order");
        heading.setFont(HEAD_FONT);
        heading.setForeground(INK);
        heading.setIcon(new PawIcon(18, HOT));
        heading.setIconTextGap(8);
        tfCustomer = hintField("Customer name (optional)");
        cbType = new JComboBox<>(new String[]{"Dine-in", "Take-out"});
        styleCombo(cbType);
        JPanel who = new JPanel(new BorderLayout(6, 0));
        who.setOpaque(false);
        who.add(tfCustomer, BorderLayout.CENTER);
        who.add(cbType, BorderLayout.EAST);
        JPanel north = new JPanel(new GridLayout(0, 1, 0, 6));
        north.setOpaque(false);
        north.add(heading);
        north.add(who);
        p.add(north, BorderLayout.NORTH);
 
        // The middle part is the table of the chosen items with the buttons to change them.
        cartModel = new javax.swing.table.DefaultTableModel(new String[]{"Item", "Qty", "Price", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new ZebraTable(cartModel);
        styleTable(cartTable);
        int[] widths = {150, 40, 70, 80};
        for (int i = 0; i < widths.length; i++) cartTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        JScrollPane sp = new JScrollPane(cartTable);
        sp.setBorder(BorderFactory.createLineBorder(INK, 1));
        sp.getViewport().setBackground(WHITE);
        JPanel tools = new JPanel(new GridLayout(1, 4, 6, 0));
        tools.setOpaque(false);
        DitherButton plus = button("+", HOT, e -> changeQty(1));
        plus.setToolTipText("Add one more of the selected item");
        DitherButton minus = button("-", INK, e -> changeQty(-1));
        minus.setToolTipText("Take one away from the selected item");
        DitherButton remove = button("Remove", GRAY, e -> removeLine());
        remove.setToolTipText("Remove the selected item from the order");
        DitherButton clear = button("Clear", PINK_DK, e -> clearOrder());
        clear.setToolTipText("Start over with an empty order");
        tools.add(plus);
        tools.add(minus);
        tools.add(remove);
        tools.add(clear);
        JPanel mid = new JPanel(new BorderLayout(0, 6));
        mid.setOpaque(false);
        mid.add(sp, BorderLayout.CENTER);
        mid.add(tools, BorderLayout.SOUTH);
        p.add(mid, BorderLayout.CENTER);
 
        // The bottom part has the discount, the payment method, the cash box, the quick cash buttons, and the totals.
        cbDiscount = new JComboBox<>(DISCOUNT_NAMES);
        cbPay = new JComboBox<>(new String[]{"Cash", "GCash"});
        styleCombo(cbDiscount);
        styleCombo(cbPay);
        cbDiscount.addActionListener(e -> updateTotals());
        cbPay.addActionListener(e -> updateTotals());
        JPanel opts = new JPanel(new GridLayout(1, 2, 6, 0));
        opts.setOpaque(false);
        opts.add(cbDiscount);
        opts.add(cbPay);
        tfCash = hintField("Cash received (PHP)");
        tfCash.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { updateTotals(); }
        });
        tfCash.addActionListener(e -> checkout());
        JPanel quick = new JPanel(new GridLayout(1, 5, 4, 0));
        quick.setOpaque(false);
        for (String amount : new String[]{"Exact", "100", "200", "500", "1000"}) {
            DitherButton b = button(amount, INK, e -> quickCash(amount));
            b.setPreferredSize(new Dimension(60, 26));
            quick.add(b);
        }
        lbSub = valueLabel();
        lbDisc = valueLabel();
        lbTotal = valueLabel();
        lbChange = valueLabel();
        DitherButton go = button("Place Order and Show Receipt", HOT, e -> checkout());
        go.setPreferredSize(new Dimension(100, 44));
        go.setIcon(new PawIcon(16, WHITE));
        go.setIconTextGap(8);
        JPanel south = stack(6, opts, tfCash, quick, moneyRow("Subtotal", lbSub), moneyRow("Discount", lbDisc),
                moneyRow("TOTAL", lbTotal), moneyRow("Change", lbChange), go);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }
 
    // These small helpers make the same style of combo box, table, hint box, and money label every time.
    private void styleCombo(JComboBox<String> cb) {
        cb.setFont(BODY_FONT);
        cb.setBackground(WHITE);
    }
 
    private void styleTable(JTable t) {
        t.setFillsViewportHeight(true);
        t.setBackground(WHITE);
        t.setFont(BODY_FONT);
        t.setRowHeight(26);
        t.setForeground(INK);
        t.setSelectionBackground(HOT);
        t.setSelectionForeground(WHITE);
        t.setGridColor(WHITE);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(BOLD_FONT);
        t.getTableHeader().setBackground(INK);
        t.getTableHeader().setForeground(WHITE);
    }
 
    private JTextField hintField(String hint) {
        HintField f = new HintField(hint);
        f.setFont(BODY_FONT);
        f.setForeground(INK);
        f.setBackground(WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INK),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }
 
    private JLabel valueLabel() {
        JLabel l = new JLabel("PHP 0.00");
        l.setFont(BOLD_FONT);
        l.setForeground(INK);
        return l;
    }
 
    private JPanel moneyRow(String name, JLabel value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JLabel l = new JLabel(name);
        l.setFont(name.equals("TOTAL") ? HEAD_FONT : BOLD_FONT);
        l.setForeground(INK);
        if (name.equals("TOTAL")) value.setFont(HEAD_FONT);
        row.add(l, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }
 
    // This puts the given parts in one column. Each part keeps its own height, so the table in the middle gets the extra space.
    private JPanel stack(int gap, JComponent... parts) {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setOpaque(false);
        for (int i = 0; i < parts.length; i++) {
            parts[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            parts[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, parts[i].getPreferredSize().height));
            col.add(parts[i]);
            if (i < parts.length - 1) col.add(Box.createVerticalStrut(gap));
        }
        return col;
    }
 
    // This rebuilds the menu cards using the chosen category and the typed search text.
    private void refreshCards() {
        validateCart();
        cardGrid.removeAll();
        String q = tfFind.getText().trim().toLowerCase();
        for (Item it : items) {
            boolean okCat = category.equals("All") || it.category.equals(category);
            boolean okText = q.isEmpty() || it.name.toLowerCase().contains(q);
            if (okCat && okText) cardGrid.add(new ItemCard(it));
        }
        if (cardGrid.getComponentCount() == 0) {
            JLabel none = new JLabel("No menu items found.");
            none.setFont(BODY_FONT);
            cardGrid.add(none);
        }
        for (int i = 0; i < chips.length; i++) chips[i].setBase(chips[i].getText().equals(category) ? HOT : INK);
        cardGrid.revalidate();
        cardGrid.repaint();
        refreshCart(cartTable.getSelectedRow());
    }
 
    // If the menu changed, this removes the lines of deleted or sold out items and lowers the quantity that is too high.
    private void validateCart() {
        for (int i = cart.size() - 1; i >= 0; i--) {
            Line l = cart.get(i);
            Item it = findById(l.id);
            if (it == null || it.stock <= 0) cart.remove(i);
            else if (l.qty > it.stock) l.qty = it.stock;
        }
    }
 
    // This adds one piece of the item to the order. It stops when the quantity is the same as the stock.
    private void addToCart(Item it) {
        for (Line l : cart) {
            if (l.id.equals(it.id)) {
                if (l.qty >= it.stock) {
                    cat.say("Only " + it.stock + " left");
                    setStatus("There are only " + it.stock + " of " + it.name + " in stock.");
                    return;
                }
                l.qty++;
                refreshCart(cart.indexOf(l));
                cat.say("+1 " + it.name);
                return;
            }
        }
        cart.add(new Line(it.id, it.name, 1, it.price));
        refreshCart(cart.size() - 1);
        cat.say("+1 " + it.name);
    }
 
    // This shows the lines of the cart in the table and keeps the same row selected.
    private void refreshCart(int keepRow) {
        cartModel.setRowCount(0);
        for (Line l : cart) {
            cartModel.addRow(new Object[]{l.name, l.qty, String.format("%.2f", l.price), String.format("%.2f", l.total())});
        }
        if (keepRow >= 0 && keepRow < cart.size()) cartTable.setRowSelectionInterval(keepRow, keepRow);
        updateTotals();
    }
 
    private Line selectedLine() {
        int r = cartTable.getSelectedRow();
        return (r < 0 || r >= cart.size()) ? null : cart.get(r);
    }
 
    // The plus and minus buttons change the quantity of the selected line. At zero, the line is removed.
    private void changeQty(int delta) {
        Line l = selectedLine();
        if (l == null) {
            setStatus("Click an item in the current order first.");
            cat.say("Pick an item");
            return;
        }
        Item it = findById(l.id);
        int row = cartTable.getSelectedRow();
        if (delta > 0 && (it == null || l.qty >= it.stock)) {
            cat.say("No more stock");
            return;
        }
        l.qty += delta;
        if (l.qty <= 0) cart.remove(l);
        refreshCart(row);
    }
 
    private void removeLine() {
        Line l = selectedLine();
        if (l == null) {
            setStatus("Click an item in the current order first.");
            return;
        }
        cart.remove(l);
        refreshCart(-1);
    }
 
    private void clearOrder() {
        if (cart.isEmpty()) return;
        int ok = JOptionPane.showConfirmDialog(this, "Remove everything from the current order?",
                "Clear Order", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        cart.clear();
        refreshCart(-1);
    }
 
    // These methods compute the money. The discount is taken from the subtotal to get the total.
    private double orderTotal() {
        double sub = 0;
        for (Line l : cart) sub += l.total();
        return sub - sub * DISCOUNT_RATES[cbDiscount.getSelectedIndex()];
    }
 
    private double parseMoney(String s) {
        try { return Double.parseDouble(s.trim()); }
        catch (NumberFormatException ex) { return -1; }
    }
 
    private static String money(double v) { return String.format("PHP %,.2f", v); }
 
    // This updates the subtotal, the discount, the total, and the change every time something in the order changes.
    private void updateTotals() {
        double sub = 0;
        for (Line l : cart) sub += l.total();
        double disc = sub * DISCOUNT_RATES[cbDiscount.getSelectedIndex()];
        double total = sub - disc;
        boolean cash = cbPay.getSelectedIndex() == 0;
        tfCash.setEnabled(cash);
        lbSub.setText(money(sub));
        lbDisc.setText((disc > 0 ? "-" : "") + money(disc));
        lbTotal.setText(money(total));
        if (!cash) {
            lbChange.setText("No change (GCash)");
            return;
        }
        double paid = parseMoney(tfCash.getText());
        if (paid < 0) lbChange.setText(money(0));
        else if (paid < total) lbChange.setText("Need " + money(total - paid) + " more");
        else lbChange.setText(money(paid - total));
    }
 
    // The quick cash buttons fill the cash box with one click. Exact means the same as the total.
    private void quickCash(String amount) {
        tfCash.setText(amount.equals("Exact") ? String.format("%.2f", orderTotal()) : amount);
        updateTotals();
    }
 
    private int nextOrderNo() {
        int max = 0;
        for (Order o : orders) max = Math.max(max, o.no);
        return max + 1;
    }
 
    // This finishes the sale. It checks the order and the payment, lowers the stock, saves everything, and shows the receipt.
    private void checkout() {
        if (cart.isEmpty()) {
            error("The order is empty. Click a menu card to add an item first.");
            return;
        }
        for (Line l : cart) {
            Item it = findById(l.id);
            if (it == null || l.qty > it.stock) {
                error("There is not enough stock for " + l.name + ".");
                return;
            }
        }
        double total = orderTotal();
        boolean cash = cbPay.getSelectedIndex() == 0;
        double paid = cash ? parseMoney(tfCash.getText()) : total;
        if (paid < total - 0.001) {
            error("Enter the cash received. It must be at least " + money(total) + ".");
            return;
        }
 
        Order o = new Order();
        o.no = nextOrderNo();
        o.date = String.format("%1$tY-%1$tm-%1$td %1$tH:%1$tM", new Date());
        String who = tfCustomer.getText().trim().replaceAll("[|;~]", "");
        o.customer = who.isEmpty() ? "Walk-in" : who;
        o.type = (String) cbType.getSelectedItem();
        o.payment = (String) cbPay.getSelectedItem();
        o.discName = DISCOUNT_NAMES[cbDiscount.getSelectedIndex()];
        o.discRate = DISCOUNT_RATES[cbDiscount.getSelectedIndex()];
        o.cash = paid;
        for (Line l : cart) {
            o.lines.add(new Line(l.id, l.name, l.qty, l.price));
            findById(l.id).stock -= l.qty;
        }
        orders.add(o);
        saveData();
        saveOrders();
 
        // Reset the order page for the next customer.
        cart.clear();
        tfCustomer.setText("");
        tfCash.setText("");
        cbDiscount.setSelectedIndex(0);
        refreshTable(items);
        refreshCards();
        refreshSales();
        setStatus("Order " + String.format("%04d", o.no) + " is saved. Total: " + money(o.total()));
        cat.say("Thank you!");
        showReceipt(o);
    }
 
    // ===== Receipts =====
    // These small methods help to line up the text of the receipt.
    private static String spaces(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(' ');
        return sb.toString();
    }
 
    private static String dashes(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append('-');
        return sb.toString();
    }
 
    private static String center(String s, int w) { return spaces(Math.max(0, (w - s.length()) / 2)) + s; }
 
    private static String twoSides(String left, String right, int w) {
        return left + spaces(Math.max(1, w - left.length() - right.length())) + right;
    }
 
    // This makes the whole receipt as plain text, using a width of 38 characters like a real receipt printer.
    private static String receiptText(Order o) {
        int w = 38;
        StringBuilder sb = new StringBuilder();
        sb.append(center("CHICHA CAFE", w)).append("\n");
        sb.append(center("Lipa City, Batangas", w)).append("\n");
        sb.append(dashes(w)).append("\n");
        sb.append("Order No : ").append(String.format("%04d", o.no)).append("\n");
        sb.append("Date     : ").append(o.date).append("\n");
        sb.append("Customer : ").append(o.customer).append("\n");
        sb.append("Type     : ").append(o.type).append("\n");
        sb.append(dashes(w)).append("\n");
        sb.append(String.format("%-4s%-17s%7s %8s", "Qty", "Item", "Price", "Total")).append("\n");
        for (Line l : o.lines) {
            String name = l.name.length() > 17 ? l.name.substring(0, 17) : l.name;
            sb.append(String.format("%-4s%-17s%7.2f %8.2f", l.qty + "x", name, l.price, l.total())).append("\n");
        }
        sb.append(dashes(w)).append("\n");
        sb.append(twoSides("Subtotal", money(o.subtotal()), w)).append("\n");
        if (o.discRate > 0) sb.append(twoSides(o.discName, "-" + money(o.discount()), w)).append("\n");
        sb.append(twoSides("TOTAL", money(o.total()), w)).append("\n");
        sb.append(dashes(w)).append("\n");
        sb.append("Payment  : ").append(o.payment).append("\n");
        if (o.payment.equals("Cash")) {
            sb.append(twoSides("Cash", money(o.cash), w)).append("\n");
            sb.append(twoSides("Change", money(o.change()), w)).append("\n");
        }
        sb.append(dashes(w)).append("\n");
        sb.append(center("Thank you, come again!", w)).append("\n");
        sb.append(center("Salamat po!", w)).append("\n");
        return sb.toString();
    }
 
    // This opens a window that shows the receipt like a paper. The user prints it, saves it, or closes the window.
    private void showReceipt(Order o) {
        JDialog d = new JDialog(this, "Receipt for Order " + String.format("%04d", o.no), true);
        d.getContentPane().setBackground(PINK);
        d.getContentPane().setLayout(new BorderLayout());
        JTextArea area = new JTextArea(receiptText(o));
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        area.setBackground(WHITE);
        area.setForeground(INK);
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INK, 2),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)));
        JPanel paper = new JPanel(new BorderLayout());
        paper.setOpaque(false);
        paper.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        paper.add(area, BorderLayout.CENTER);
        JPanel btns = new JPanel(new GridLayout(1, 3, 8, 0));
        btns.setOpaque(false);
        btns.setBorder(BorderFactory.createEmptyBorder(4, 16, 16, 16));
        btns.add(button("Print", INK, e -> printReceipt(area)));
        btns.add(button("Save", GRAY, e -> saveReceipt(o)));
        btns.add(button("Done", HOT, e -> d.dispose()));
        d.getContentPane().add(paper, BorderLayout.CENTER);
        d.getContentPane().add(btns, BorderLayout.SOUTH);
        d.pack();
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }
 
    private void printReceipt(JTextArea area) {
        try {
            area.print();
        } catch (java.awt.print.PrinterException ex) {
            error("Could not print the receipt: " + ex.getMessage());
        }
    }
 
    // This lets the user choose where to save the receipt as a text file.
    private void saveReceipt(Order o) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("receipt_" + String.format("%04d", o.no) + ".txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (java.io.PrintWriter pw = new java.io.PrintWriter(fc.getSelectedFile())) {
            pw.print(receiptText(o));
            setStatus("Receipt saved as " + fc.getSelectedFile().getName());
        } catch (java.io.FileNotFoundException ex) {
            error("Could not save the receipt: " + ex.getMessage());
        }
    }
 
    // ===== Sales page =====
    // This builds the sales page. The past orders are on the left and the receipt of the selected order is on the right.
    private JPanel buildSalesPage() {
        JPanel page = new JPanel(new BorderLayout(14, 0));
        page.setBackground(WHITE);
        page.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
 
        orderModel = new javax.swing.table.DefaultTableModel(new String[]{"Order", "Date", "Customer", "Type", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        orderTable = new ZebraTable(orderModel);
        styleTable(orderTable);
        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelectedReceipt();
        });
        JScrollPane sp = new JScrollPane(orderTable);
        sp.setBorder(BorderFactory.createLineBorder(INK, 2));
        sp.getViewport().setBackground(WHITE);
 
        lbToday = new JLabel("Sales today: PHP 0.00");
        lbToday.setFont(HEAD_FONT);
        lbToday.setForeground(INK);
        lbToday.setIcon(new PawIcon(18, HOT));
        lbToday.setIconTextGap(8);
        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.setBackground(WHITE);
        left.add(lbToday, BorderLayout.NORTH);
        left.add(sp, BorderLayout.CENTER);
 
        receiptArea = new JTextArea();
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        receiptArea.setEditable(false);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JScrollPane rs = new JScrollPane(receiptArea);
        rs.setBorder(BorderFactory.createLineBorder(INK, 1));
        JLabel rh = new JLabel("Receipt Preview");
        rh.setFont(HEAD_FONT);
        rh.setForeground(INK);
        JPanel rb = new JPanel(new GridLayout(1, 2, 8, 0));
        rb.setOpaque(false);
        rb.add(button("Print", INK, e -> { if (selectedOrder() != null) printReceipt(receiptArea); }));
        rb.add(button("Open Receipt", HOT, e -> { if (selectedOrder() != null) showReceipt(selectedOrder()); }));
        DitherPanel right = new DitherPanel(new BorderLayout(0, 8), WHITE, PINK, false, 0.55, 1.2);
        right.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INK, 2),
                BorderFactory.createEmptyBorder(10, 12, 12, 12)));
        right.setPreferredSize(new Dimension(400, 0));
        right.add(rh, BorderLayout.NORTH);
        right.add(rs, BorderLayout.CENTER);
        right.add(rb, BorderLayout.SOUTH);
 
        page.add(left, BorderLayout.CENTER);
        page.add(right, BorderLayout.EAST);
        return page;
    }
 
    // The newest order is shown first, so the order in the table is the opposite of the order in the list.
    private Order selectedOrder() {
        int r = orderTable.getSelectedRow();
        return r < 0 ? null : orders.get(orders.size() - 1 - r);
    }
 
    private void showSelectedReceipt() {
        Order o = selectedOrder();
        receiptArea.setText(o == null ? "Select an order to see its receipt." : receiptText(o));
        receiptArea.setCaretPosition(0);
    }
 
    // This fills the table with the past orders and adds up the sales of today.
    private void refreshSales() {
        orderModel.setRowCount(0);
        String today = String.format("%tF", new Date());
        double sum = 0;
        int count = 0;
        for (int i = orders.size() - 1; i >= 0; i--) {
            Order o = orders.get(i);
            orderModel.addRow(new Object[]{String.format("%04d", o.no), o.date, o.customer, o.type, money(o.total())});
            if (o.date.startsWith(today)) {
                sum += o.total();
                count++;
            }
        }
        lbToday.setText("Sales today: " + money(sum) + "   |   Orders today: " + count);
        if (orders.isEmpty()) showSelectedReceipt();
        else orderTable.setRowSelectionInterval(0, 0);
    }
 
    // ===== Order storage =====
    // This reads the old orders from the text file. Each line is one order, and its items are separated by semicolons.
    private void loadOrders() {
        java.io.File file = new java.io.File(ORDERS_FILE);
        if (!file.exists()) return;
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String[] p = sc.nextLine().split("\\|", -1);
                if (p.length != 9) continue;
                Order o = new Order();
                o.no = Integer.parseInt(p[0]);
                o.date = p[1];
                o.customer = p[2];
                o.type = p[3];
                o.payment = p[4];
                o.discName = p[5];
                o.discRate = Double.parseDouble(p[6]);
                o.cash = Double.parseDouble(p[7]);
                for (String part : p[8].split(";")) {
                    String[] f = part.split("~", -1);
                    if (f.length == 4) o.lines.add(new Line(f[0], f[3], Integer.parseInt(f[1]), Double.parseDouble(f[2])));
                }
                orders.add(o);
            }
        } catch (java.io.FileNotFoundException | NumberFormatException ex) {
            error("Could not read " + ORDERS_FILE + ": " + ex.getMessage());
        }
    }
 
    // This writes all the orders to the text file, one line for each order.
    private void saveOrders() {
        try (java.io.PrintWriter pw = new java.io.PrintWriter(ORDERS_FILE)) {
            for (Order o : orders) {
                StringBuilder sb = new StringBuilder();
                for (Line l : o.lines) {
                    if (sb.length() > 0) sb.append(";");
                    sb.append(l.id).append("~").append(l.qty).append("~").append(l.price).append("~").append(l.name);
                }
                pw.println(o.no + "|" + o.date + "|" + o.customer + "|" + o.type + "|" + o.payment + "|"
                        + o.discName + "|" + o.discRate + "|" + o.cash + "|" + sb);
            }
        } catch (java.io.FileNotFoundException ex) {
            error("Could not save the orders: " + ex.getMessage());
        }
    }
 
    // The program starts here. It sets the look of the app and opens the window.
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new ChichaCafeApp().setVisible(true));
    }
}