import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

/*
 * Blush & Bloom - Beauty Boutique
 * Java Swing mini-project. Uses local text files; no database or external libraries.
 * Run: javac Main.java && java Main
 */
public class Main {
    private static final Color PINK = new Color(232, 153, 177);
    private static final Color PALE = new Color(255, 241, 244);
    private static final Color CREAM = new Color(250, 244, 235);
    private static final Color ROSE = new Color(176, 91, 119);
    private static final Color INK = new Color(74, 43, 55);
    private static final Color WHITE = Color.WHITE;

    private final JFrame frame = new JFrame("Blush & Bloom - Beauty Boutique");
    private final CardLayout cards = new CardLayout();
    private final JPanel screen = new JPanel(cards);
    private final List<Product> products = new ArrayList<>();
    private final LinkedHashMap<Integer, Integer> cart = new LinkedHashMap<>();
    private final List<Order> orders = new ArrayList<>();
    private JPanel shopGrid;
    private JLabel cartCount;
    private JTextField searchField;
    private String activeCategory = "All Products";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().start());
    }

    private void start() {
        loadProducts();
        loadOrders();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(900, 650));
        frame.setSize(1120, 760);
        frame.setLocationRelativeTo(null);
        frame.setContentPane(buildRoot());
        frame.setVisible(true);
        showHome();
    }

    private JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PALE);
        root.add(buildHeader(), BorderLayout.NORTH);
        screen.setBackground(PALE);
        screen.add(buildHome(), "home");
        screen.add(buildShop(), "shop");
        root.add(screen, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(WHITE);
        header.setBorder(new EmptyBorder(14, 22, 14, 22));
        JLabel brand = new JLabel("<html><span style='font-size:25px;color:#B05B77'><b>♡ Blush & Bloom</b></span><br><span style='font-size:10px;letter-spacing:3px'>BEAUTY BOUTIQUE</span></html>");
        brand.setForeground(INK);
        header.add(brand, BorderLayout.WEST);
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nav.setOpaque(false);
        nav.add(navButton("Home", e -> showHome()));
        nav.add(navButton("Shop", e -> showShop()));
        nav.add(navButton("Cart", e -> showCart()));
        nav.add(navButton("Orders", e -> showOrders()));
        header.add(nav, BorderLayout.EAST);
        return header;
    }

    private JButton navButton(String text, ActionListener action) {
        JButton b = new JButton(text);
        styleButton(b, false);
        b.addActionListener(action);
        return b;
    }

    private JPanel buildHome() {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setBackground(PALE);
        p.setBorder(new EmptyBorder(28, 35, 28, 35));
        JPanel hero = new JPanel(new GridLayout(1, 2, 15, 0));
        hero.setBackground(new Color(255, 222, 231));
        hero.setBorder(new CompoundBorder(new LineBorder(new Color(242, 190, 204), 1, true), new EmptyBorder(35, 35, 35, 35)));
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("<html><div style='font-size:34px;color:#6E3047'>Your Beauty,<br>Your Bloom.</div></html>");
        JLabel sub = new JLabel("<html><div style='font-size:15px;color:#593B46'>Discover beauty essentials<br>for your natural glow.</div></html>");
        JButton shop = new JButton("Shop Now  →");
        styleButton(shop, true);
        shop.addActionListener(e -> showShop());
        copy.add(title); copy.add(Box.createVerticalStrut(18)); copy.add(sub);
        copy.add(Box.createVerticalStrut(25)); copy.add(shop);
        JLabel art = new JLabel("<html><div style='font-size:100px;color:#B05B77;text-align:center'>✿<br>❀</div></html>", SwingConstants.CENTER);
        art.setOpaque(false);
        hero.add(copy); hero.add(art);
        p.add(hero, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setOpaque(false);
        JLabel heading = new JLabel("Shop by Category", SwingConstants.CENTER);
        heading.setFont(new Font("Serif", Font.BOLD, 25)); heading.setForeground(INK);
        bottom.add(heading, BorderLayout.NORTH);
        JPanel cats = new JPanel(new GridLayout(1, 5, 10, 0));
        cats.setOpaque(false);
        String[] names = {"Skincare", "Makeup", "Haircare", "Bodycare", "Fragrance"};
        String[] icons = {"❀", "♢", "✿", "♡", "✧"};
        for (int i=0; i<names.length; i++) {
            final String cat = names[i];
            JButton b = new JButton("<html><center><font size='6' color='#B05B77'>" + icons[i] + "</font><br><b>" + cat + "</b></center></html>");
            b.setBackground(WHITE); b.setForeground(INK);
            b.setFocusPainted(false); b.setBorder(new LineBorder(new Color(239, 194, 207), 1, true));
            b.addActionListener(e -> { activeCategory = cat; showShop(); });
            cats.add(b);
        }
        bottom.add(cats, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildShop() {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBackground(PALE);
        page.setBorder(new EmptyBorder(18, 22, 18, 22));
        JPanel top = new JPanel(new BorderLayout(10, 0)); top.setOpaque(false);
        JLabel heading = new JLabel("Our Beauty Collection");
        heading.setFont(new Font("Serif", Font.BOLD, 27)); heading.setForeground(INK);
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 36));
        searchField.setToolTipText("Search by product name");
        searchField.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { refreshShopGrid(); }});
        top.add(heading, BorderLayout.WEST); top.add(searchField, BorderLayout.EAST);
        page.add(top, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(12, 0)); body.setOpaque(false);
        JPanel side = new JPanel(); side.setBackground(CREAM); side.setBorder(new EmptyBorder(12, 10, 12, 10));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        JLabel c = new JLabel("CATEGORIES"); c.setForeground(ROSE); c.setFont(new Font("SansSerif", Font.BOLD, 13));
        side.add(c); side.add(Box.createVerticalStrut(10));
        String[] categories = {"All Products", "Skincare", "Makeup", "Haircare", "Bodycare", "Fragrance"};
        for (String cat : categories) {
            JButton b = new JButton(cat); b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(150, 34)); b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setBorderPainted(false); b.setBackground(CREAM); b.setForeground(INK);
            b.addActionListener(e -> { activeCategory = cat; refreshShopGrid(); });
            side.add(b);
        }
        body.add(side, BorderLayout.WEST);
        shopGrid = new JPanel(new GridLayout(0, 3, 14, 14)); shopGrid.setBackground(PALE);
        JScrollPane scroll = new JScrollPane(shopGrid);
        scroll.setBorder(null); scroll.getViewport().setBackground(PALE);
        body.add(scroll, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        refreshShopGrid();
        return page;
    }

    private void refreshShopGrid() {
        if (shopGrid == null) return;
        shopGrid.removeAll();
        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase();
        for (Product product : products) {
            if (!activeCategory.equals("All Products") && !product.category.equals(activeCategory)) continue;
            if (!product.name.toLowerCase().contains(query)) continue;
            shopGrid.add(productCard(product));
        }
        shopGrid.revalidate(); shopGrid.repaint();
    }

    private JPanel productCard(Product product) {
        JPanel card = new JPanel(new BorderLayout(5, 6));
        card.setBackground(WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(239, 194, 207), 1, true), new EmptyBorder(12, 12, 12, 12)));
        JLabel image = new JLabel(product.symbol, SwingConstants.CENTER);
        image.setFont(new Font("Serif", Font.PLAIN, 58)); image.setForeground(ROSE);
        image.setOpaque(true); image.setBackground(new Color(255, 233, 239));
        image.setPreferredSize(new Dimension(180, 105));
        JLabel name = new JLabel(product.name, SwingConstants.CENTER);
        name.setFont(new Font("SansSerif", Font.BOLD, 14)); name.setForeground(INK);
        JLabel price = new JLabel("₹" + product.price, SwingConstants.CENTER);
        price.setFont(new Font("SansSerif", Font.BOLD, 16)); price.setForeground(ROSE);
        JButton add = new JButton("Add to Cart");
        styleButton(add, true);
        add.addActionListener(e -> { cart.put(product.id, cart.getOrDefault(product.id, 0) + 1); message(product.name + " added to cart."); });
        JButton details = new JButton("View Details");
        styleButton(details, false);
        details.addActionListener(e -> showProductDetails(product));
        JPanel actions = new JPanel(new GridLayout(1, 2, 5, 0)); actions.setOpaque(false);
        actions.add(details); actions.add(add);
        card.add(image, BorderLayout.NORTH);
        JPanel info = new JPanel(new GridLayout(2, 1)); info.setOpaque(false); info.add(name); info.add(price);
        card.add(info, BorderLayout.CENTER); card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void showProductDetails(Product p) {
        String detail = p.name + "\n\nCategory: " + p.category + "\nPrice: ₹" + p.price +
                "\nAvailable stock: " + p.stock + "\n\n" + p.description;
        Object[] options = {"Add to Cart", "Close"};
        int choice = JOptionPane.showOptionDialog(frame, detail, "Product Details",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
        if (choice == 0) { cart.put(p.id, cart.getOrDefault(p.id, 0) + 1); message("Added to cart."); }
    }

    private void showCart() {
        JPanel page = new JPanel(new BorderLayout(12, 12)); page.setBackground(PALE);
        page.setBorder(new EmptyBorder(22, 25, 22, 25));
        JLabel title = heading("Your Shopping Cart");
        page.add(title, BorderLayout.NORTH);
        JPanel rows = new JPanel(); rows.setOpaque(false); rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        int subtotal = 0;
        if (cart.isEmpty()) rows.add(new JLabel("Your cart is empty. Visit Shop to add products."));
        for (Map.Entry<Integer,Integer> entry : new ArrayList<>(cart.entrySet())) {
            Product p = findProduct(entry.getKey()); if (p == null) continue;
            int qty = entry.getValue(); subtotal += p.price * qty;
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
            row.setBackground(WHITE); row.setBorder(new EmptyBorder(6, 10, 6, 10));
            row.add(new JLabel(p.symbol + "  " + p.name + "   ₹" + p.price));
            JButton minus = new JButton("−"); JButton plus = new JButton("+"); JButton remove = new JButton("Remove");
            JLabel q = new JLabel("Qty: " + qty);
            minus.addActionListener(e -> { if (qty <= 1) cart.remove(p.id); else cart.put(p.id, qty-1); showCart(); });
            plus.addActionListener(e -> { cart.put(p.id, qty+1); showCart(); });
            remove.addActionListener(e -> { cart.remove(p.id); showCart(); });
            row.add(minus); row.add(q); row.add(plus); row.add(remove);
            rows.add(row); rows.add(Box.createVerticalStrut(7));
        }
        page.add(new JScrollPane(rows), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT)); bottom.setOpaque(false);
        int discount = subtotal >= 1000 ? 100 : 0;
        JLabel total = new JLabel("Subtotal: ₹" + subtotal + "    Discount: ₹" + discount + "    Total: ₹" + (subtotal-discount));
        total.setFont(new Font("SansSerif", Font.BOLD, 17)); total.setForeground(INK);
        JButton checkout = new JButton("Proceed to Checkout");
        styleButton(checkout, true); checkout.setEnabled(!cart.isEmpty());
        checkout.addActionListener(e -> showCheckout());
        bottom.add(total); bottom.add(checkout); page.add(bottom, BorderLayout.SOUTH);
        setScreen(page);
    }

    private void showCheckout() {
        if (cart.isEmpty()) { message("Your cart is empty."); return; }
        JTextField name = new JTextField(20), mobile = new JTextField(20);
        JTextArea address = new JTextArea(3, 20); address.setLineWrap(true);
        JRadioButton cod = new JRadioButton("Cash on Delivery", true);
        JRadioButton upi = new JRadioButton("UPI (Demo)");
        ButtonGroup group = new ButtonGroup(); group.add(cod); group.add(upi);
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Customer name:")); form.add(name);
        form.add(new JLabel("Mobile number:")); form.add(mobile);
        form.add(new JLabel("Delivery address:")); form.add(new JScrollPane(address));
        form.add(new JLabel("Payment method:")); form.add(cod); form.add(upi);
        int result = JOptionPane.showConfirmDialog(frame, form, "Checkout", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        if (name.getText().trim().isEmpty() || mobile.getText().trim().isEmpty() || address.getText().trim().isEmpty()) {
            message("Please fill in all customer details."); return;
        }
        if (!mobile.getText().trim().matches("[0-9]{10}")) { message("Enter a valid 10-digit mobile number."); return; }
        int subtotal = cartTotal(), discount = subtotal >= 1000 ? 100 : 0;
        String id = "BB" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        Order order = new Order(id, name.getText().trim(), mobile.getText().trim(),
                address.getText().trim().replace("\n", " "), cod.isSelected() ? "Cash on Delivery" : "UPI (Demo)",
                subtotal-discount, new LinkedHashMap<>(cart));
        orders.add(order); saveOrder(order); cart.clear();
        JOptionPane.showMessageDialog(frame, "Order placed successfully!\n\nOrder ID: " + id +
                "\nTotal: ₹" + order.total + "\nPayment: " + order.payment +
                "\n\nThank you for shopping with Blush & Bloom ♥", "Order Confirmation", JOptionPane.INFORMATION_MESSAGE);
        showOrders();
    }

    private void showOrders() {
        JPanel page = new JPanel(new BorderLayout(10, 10)); page.setBackground(PALE);
        page.setBorder(new EmptyBorder(22, 25, 22, 25));
        page.add(heading("My Orders"), BorderLayout.NORTH);
        String[] columns = {"Order ID", "Date", "Customer", "Items", "Total", "Payment"};
        Object[][] data = new Object[orders.size()][columns.length];
        for (int i=0; i<orders.size(); i++) {
            Order o = orders.get(i);
            data[i] = new Object[]{o.id, o.id.substring(2, 10), o.customer, o.items.size(), "₹"+o.total, o.payment};
        }
        JTable table = new JTable(data, columns);
        table.setRowHeight(30); table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton receipt = new JButton("View Selected Receipt");
        styleButton(receipt, true);
        receipt.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { message("Select an order first."); return; }
            showReceipt(orders.get(row));
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT)); bottom.setOpaque(false); bottom.add(receipt);
        page.add(bottom, BorderLayout.SOUTH);
        setScreen(page);
    }

    private void showReceipt(Order o) {
        StringBuilder text = new StringBuilder("BLUSH & BLOOM - BEAUTY BOUTIQUE\n");
        text.append("------------------------------------\nOrder ID: ").append(o.id)
            .append("\nCustomer: ").append(o.customer).append("\nMobile: ").append(o.mobile)
            .append("\nAddress: ").append(o.address).append("\n\n");
        int subtotal = 0;
        for (Map.Entry<Integer,Integer> e : o.items.entrySet()) {
            Product p = findProduct(e.getKey()); if (p == null) continue;
            int line = p.price * e.getValue(); subtotal += line;
            text.append(p.name).append(" x ").append(e.getValue()).append(" = ₹").append(line).append("\n");
        }
        text.append("\nSubtotal: ₹").append(subtotal).append("\nDiscount: ₹").append(subtotal-o.total)
            .append("\nTOTAL: ₹").append(o.total).append("\nPayment: ").append(o.payment)
            .append("\n\nThank you for shopping with us!");
        JTextArea area = new JTextArea(text.toString(), 20, 45); area.setEditable(false);
        JOptionPane.showMessageDialog(frame, new JScrollPane(area), "Order Receipt", JOptionPane.INFORMATION_MESSAGE);
    }

    private void setScreen(JPanel p) {
        screen.add(p, "dynamic"); cards.show(screen, "dynamic"); screen.revalidate(); screen.repaint();
    }
    private void showHome() { cards.show(screen, "home"); }
    private void showShop() { cards.show(screen, "shop"); refreshShopGrid(); }
    private JLabel heading(String s) {
        JLabel l = new JLabel(s); l.setFont(new Font("Serif", Font.BOLD, 27)); l.setForeground(INK); return l;
    }
    private void styleButton(JButton b, boolean primary) {
        b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 15, 9, 15));
        b.setBackground(primary ? PINK : CREAM); b.setForeground(primary ? Color.WHITE : INK);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
    }
    private void message(String s) { JOptionPane.showMessageDialog(frame, s); }
    private Product findProduct(int id) { for (Product p : products) if (p.id == id) return p; return null; }
    private int cartTotal() { int t=0; for (Map.Entry<Integer,Integer> e:cart.entrySet()) { Product p=findProduct(e.getKey()); if(p!=null)t+=p.price*e.getValue(); } return t; }

    private void loadProducts() {
        products.add(new Product(1,"Hydra Glow Moisturizer","Skincare",799,15,"❀","Deep hydration for soft, glowing skin."));
        products.add(new Product(2,"Matte Luxe Lipstick","Makeup",599,20,"♢","A smooth, comfortable matte finish."));
        products.add(new Product(3,"Radiant Face Serum","Skincare",899,12,"✧","A lightweight serum for a radiant look."));
        products.add(new Product(4,"Smooth Shine Shampoo","Haircare",499,18,"✿","Gentle cleansing for shiny, soft hair."));
        products.add(new Product(5,"Velvet Touch Body Lotion","Bodycare",599,14,"♡","A nourishing lotion for everyday softness."));
        products.add(new Product(6,"Bloom Essence Perfume","Fragrance",1299,8,"✧","A delicate floral fragrance."));
        products.add(new Product(7,"Rose Petal Cleanser","Skincare",449,16,"❀","A gentle daily face cleanser."));
        products.add(new Product(8,"Silky Hair Serum","Haircare",399,22,"✿","Adds shine and helps tame frizz."));
        products.add(new Product(9,"Nude Blush Palette","Makeup",699,10,"♢","Soft shades for a natural flush."));
        products.add(new Product(10,"Cocoa Butter Cream","Bodycare",549,11,"♡","Rich moisture with a comforting feel."));
    }
    private void loadOrders() {
        Path file = Paths.get("data", "orders.txt");
        if (!Files.exists(file)) return;
        try (BufferedReader br = Files.newBufferedReader(file)) {
            String line;
            while ((line=br.readLine())!=null) {
                String[] a=line.split("\\\\|", -1);
                if (a.length != 7) continue;
                LinkedHashMap<Integer,Integer> items = new LinkedHashMap<>();
                if (!a[6].isEmpty()) for (String pair:a[6].split(",")) {
                    String[] kv=pair.split(":"); if(kv.length==2) items.put(Integer.parseInt(kv[0]),Integer.parseInt(kv[1]));
                }
                orders.add(new Order(a[0],a[1],a[2],a[3],a[4],Integer.parseInt(a[5]),items));
            }
        } catch (Exception ex) { System.err.println("Could not load order history: " + ex.getMessage()); }
    }
    private void saveOrder(Order o) {
        try {
            Files.createDirectories(Paths.get("data"));
            StringBuilder items=new StringBuilder();
            for(Map.Entry<Integer,Integer> e:o.items.entrySet()) {
                if(items.length()>0)items.append(",");
                items.append(e.getKey()).append(":").append(e.getValue());
            }
            String line=String.join("|", clean(o.id),clean(o.customer),clean(o.mobile),clean(o.address),clean(o.payment),String.valueOf(o.total),items.toString());
            Files.write(Paths.get("data","orders.txt"), (line+System.lineSeparator()).getBytes(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch(IOException ex) { message("Could not save order: "+ex.getMessage()); }
    }
    private String clean(String s) { return s.replace("|"," ").replace("\n"," ").replace("\r"," "); }

    static class Product {
        int id, price, stock; String name, category, symbol, description;
        Product(int id,String name,String category,int price,int stock,String symbol,String description) {
            this.id=id;this.name=name;this.category=category;this.price=price;this.stock=stock;this.symbol=symbol;this.description=description;
        }
    }
    static class Order {
        String id,customer,mobile,address,payment; int total; LinkedHashMap<Integer,Integer> items;
        Order(String id,String customer,String mobile,String address,String payment,int total,LinkedHashMap<Integer,Integer> items) {
            this.id=id;this.customer=customer;this.mobile=mobile;this.address=address;this.payment=payment;this.total=total;this.items=items;
        }
    }
}
