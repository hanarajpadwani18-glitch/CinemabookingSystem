
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;

// DSA Viva Edition: 2D array, hash table, linked list, FIFO queue and LIFO stack.
public class CinemaBookingManager extends JFrame {
    static final String SAVE_FILE = "cinema-viva.ser";

    // GUI colors
    static final Color BG = new Color(245, 247, 252), NAVY = new Color(26, 39, 65);
    static final Color PURPLE = new Color(100, 77, 220), MINT = new Color(44, 183, 150);
    static final Color ROSE = new Color(249, 188, 198), GOLD = new Color(255, 206, 117);

    Store data = load();
    JComboBox<Show> showBox = new JComboBox<>();
    JComboBox<Food> foodBox = new JComboBox<>();
    JTextField name = new JTextField(12), bookingId = new JTextField(10), foodBookingId = new JTextField(10);
    JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    JTextArea details = new JTextArea(), foodDetails = new JTextArea();
    JButton[][] seatButtons = new JButton[5][8];
    LinkedHashSet<String> selected = new LinkedHashSet<>();
    ArrayList<Cart> cart = new ArrayList<>();
    JTabbedPane tabs = new JTabbedPane();

    CinemaBookingManager() {
        super("Cinema Booking & Food Ordering");
        setSize(990, 690);
        setMinimumSize(new Dimension(850, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG);

        JLabel heading = new JLabel("  CINEMADESK   /   Booking & Food Ordering");
        heading.setOpaque(true);
        heading.setBackground(NAVY);
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("SansSerif", Font.BOLD, 21));
        heading.setPreferredSize(new Dimension(1, 68));
        add(heading, BorderLayout.NORTH);

        tabs.addTab("  Tickets  ", ticketsTab());
        tabs.addTab("  Food Orders  ", foodTab());
        tabs.addTab("  Records  ", recordsTab());
        tabs.addTab("  Admin  ", adminTab());
        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.setBackground(Color.WHITE);
        tabs.setForeground(NAVY);
        add(tabs);

        for (JTextArea a : new JTextArea[]{details, foodDetails}) {
            a.setEditable(false);
            a.setFont(new Font("Monospaced", Font.PLAIN, 14));
            a.setBackground(Color.WHITE);
            a.setForeground(NAVY);
            a.setMargin(new Insets(18, 20, 18, 20));
        }

        for (JTextField t : new JTextField[]{name, bookingId, foodBookingId}) {
            t.setFont(new Font("SansSerif", Font.PLAIN, 14));
        }

        showBox.addActionListener(e -> {
            selected.clear();
            updateSeats();
        });
        refresh();
    }

    JPanel bar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        p.setBackground(BG);
        return p;
    }

    JPanel page() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        return p;
    }

    JButton button(String label, Runnable action) {
        JButton b = new JButton(label);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBackground(PURPLE);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(11, 17, 11, 17));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        b.addActionListener(e -> {
            try {
                action.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Notice", 2);
            }
        });
        return b;
    }

    static String code(int row, int col) {
        return "" + (char) ('A' + row) + (col + 1);
    }

    static int row(String s) {
        return s.charAt(0) - 'A';
    }

    static int col(String s) {
        return Integer.parseInt(s.substring(1)) - 1;
    }

    void changed() {
        save();
        refresh();
    }

    // TAB 1: TICKETS
    JPanel ticketsTab() {
        JPanel p = page();
        JPanel top = bar();
        top.add(new JLabel("Movie / Showtime"));
        top.add(showBox);
        top.add(new JLabel("Customer"));
        top.add(name);
        p.add(top, BorderLayout.NORTH);

        JPanel seats = new JPanel(new GridLayout(5, 8, 9, 9));
        seats.setBackground(Color.WHITE);
        seats.setBorder(BorderFactory.createEmptyBorder(24, 36, 27, 36));

        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 8; c++) {
                String position = code(r, c);
                JButton b = new JButton(position);
                b.setFont(new Font("SansSerif", Font.BOLD, 13));
                b.setOpaque(true);
                b.setFocusPainted(false);
                b.setBorder(BorderFactory.createLineBorder(new Color(227, 231, 239), 1));

                b.addActionListener(e -> {
                    if (!selected.add(position)) selected.remove(position);
                    updateSeats();
                });

                seatButtons[r][c] = b;
                seats.add(b);
            }
        }

        JPanel middle = new JPanel(new BorderLayout());
        middle.setBackground(Color.WHITE);
        middle.setBorder(BorderFactory.createLineBorder(new Color(224, 231, 240)));

        JLabel screen = new JLabel("S C R E E N", SwingConstants.CENTER);
        screen.setOpaque(true);
        screen.setBackground(new Color(228, 233, 245));
        screen.setForeground(NAVY);
        screen.setFont(new Font("SansSerif", Font.BOLD, 15));
        screen.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        middle.add(screen, BorderLayout.NORTH);
        middle.add(seats);
        p.add(middle, BorderLayout.CENTER);

        JPanel bottom = bar();
        bottom.add(new JLabel("Mint: Available    Rose: Booked    Purple: Selected"));
        bottom.add(button("Confirm booking", this::book));
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // TAB 2: FOOD
    JPanel foodTab() {
        JPanel p = page();
        JPanel top = bar();
        top.add(new JLabel("Food"));
        top.add(foodBox);
        top.add(new JLabel("Qty"));
        top.add(quantity);
        top.add(button("Add to cart", this::addCart));
        p.add(top, BorderLayout.NORTH);

        p.add(new JScrollPane(foodDetails), BorderLayout.CENTER);

        JPanel bottom = bar();
        bottom.add(new JLabel("Booking ID (optional)"));
        bottom.add(foodBookingId);
        bottom.add(button("Place order", this::placeFood));
        bottom.add(button("Process FIFO", this::processFood));
        bottom.add(button("Advance status", this::advanceFood));
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // TAB 3: RECORDS
    JPanel recordsTab() {
        JPanel p = page();
        JPanel top = bar();
        top.add(new JLabel("Booking / Food ID"));
        top.add(bookingId);
        top.add(button("Find receipt", () ->
            details.setText(receipt(bookingId.getText().trim()))
        ));
        top.add(button("Cancel", this::cancel));
        top.add(button("Undo", this::undo));
        p.add(top, BorderLayout.NORTH);

        p.add(new JScrollPane(details), BorderLayout.CENTER);

        JPanel bottom = bar();
        bottom.add(button("Booking history", this::history));
        bottom.add(button("Food status", this::foodStatus));
        bottom.add(button("Save receipt", this::export));
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // TAB 4: ADMIN
    JPanel adminTab() {
        JPanel p = page();
        JPanel actions = new JPanel(new GridLayout(3, 2, 14, 14));
        actions.setBackground(BG);
        actions.setPreferredSize(new Dimension(630, 240));

        for (String label : new String[]{
            "Add movie", "Add show", "Add food",
            "Merge sort movies", "Binary search movie"
        }) {
            Runnable action = label.equals("Add movie") ? this::addMovie :
                    label.equals("Add show") ? this::addShow :
                    label.equals("Add food") ? this::addFood :
                    label.equals("Merge sort movies") ? this::sortMovies :
                    this::searchMovie;

            JButton b = button(label, action);
            if (label.startsWith("Add"))
                b.setBackground(new Color(21, 145, 141));

            actions.add(b);
        }

        JPanel centered = bar();
        centered.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 30));
        centered.add(actions);
        p.add(centered, BorderLayout.NORTH);
        return p;
    }

    // REFRESH THE GUI
    void refresh() {
        Show old = (Show) showBox.getSelectedItem();
        showBox.removeAllItems();
        foodBox.removeAllItems();

        for (Show s : data.shows) showBox.addItem(s);
        for (Food f : data.foods) foodBox.addItem(f);
        if (old != null) showBox.setSelectedItem(old);

        updateSeats();
        showCart();
    }

    void updateSeats() {
        Show s = (Show) showBox.getSelectedItem();

        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 8; c++) {
                JButton b = seatButtons[r][c];
                boolean taken = s != null && s.seats[r][c];
                b.setEnabled(s != null && !taken);

                boolean pick = selected.contains(code(r, c));
                b.setBackground(taken ? ROSE :
                    pick ? PURPLE : new Color(202, 242, 228));
                b.setForeground(pick ? Color.WHITE : NAVY);
            }
        }
    }

    // BOOK SEATS
    void book() {
        Show s = (Show) showBox.getSelectedItem();

        if (s == null || selected.isEmpty() || name.getText().trim().isEmpty())
            throw new IllegalArgumentException("Enter a name and select seats.");

        for (String x : selected)
            if (s.seats[row(x)][col(x)])
                throw new IllegalArgumentException("Seat occupied: " + x);

        Booking b = new Booking(
            "B" + ++data.bookingNumber,
            name.getText().trim(),
            s,
            new ArrayList<>(selected)
        );

        for (String x : selected)
            s.seats[row(x)][col(x)] = true;

        data.hash.put(b);
        data.history.add(b);

        name.setText("");
        selected.clear();
        bookingId.setText(b.id);
        changed();
        details.setText(receipt(b.id));
        tabs.setSelectedIndex(2);
    }

    // ADD FOOD TO CART
    void addCart() {
        Food f = (Food) foodBox.getSelectedItem();
        if (f == null) return;

        int n = (Integer) quantity.getValue();
        int count = n;

        for (Cart x : cart)
            if (x.food == f) count += x.qty;

        if (count > f.stock)
            throw new IllegalArgumentException("Not enough stock.");

        for (Cart x : cart) {
            if (x.food == f) {
                x.qty += n;
                showCart();
                return;
            }
        }

        cart.add(new Cart(f, n));
        showCart();
    }

    void showCart() {
        StringBuilder text = new StringBuilder("CART\n\n");
        int total = 0;

        for (Cart x : cart) {
            text.append(x.food.name).append(" x ")
                .append(x.qty).append(" = Rs. ")
                .append(x.total()).append("\n");
            total += x.total();
        }

        foodDetails.setText(text.append("\nTotal: Rs. ")
            .append(total).toString());
    }

    // PLACE FOOD ORDER IN FIFO QUEUE
    void placeFood() {
        String id = foodBookingId.getText().trim();
        Booking b = id.isEmpty() ? null : data.hash.get(id);

        if (!id.isEmpty() && (b == null || !b.active))
            throw new IllegalArgumentException("Booking ID not active.");

        if (cart.isEmpty())
            throw new IllegalArgumentException("Cart is empty.");

        for (Cart x : cart)
            if (x.qty > x.food.stock)
                throw new IllegalArgumentException("Not enough stock.");

        for (Cart x : cart)
            x.food.stock -= x.qty;

        Order o = new Order(
            "F" + ++data.orderNumber,
            b,
            new ArrayList<>(cart)
        );

        data.orders.add(o);
        data.queue.add(o);
        cart.clear();
        foodBookingId.setText("");
        bookingId.setText(o.id);

        changed();
        details.setText(receipt(o.id));
        tabs.setSelectedIndex(2);
    }

    void processFood() {
        Order o = data.queue.poll();

        if (o == null)
            throw new IllegalArgumentException("Queue is empty.");

        o.status = "Preparing";
        changed();
        JOptionPane.showMessageDialog(this, o.id + " -> Preparing");
    }

    void advanceFood() {
        String id = JOptionPane.showInputDialog(this, "Food order ID:");
        if (id == null) return;

        Order o = data.order(id.trim());

        if (o == null)
            throw new IllegalArgumentException("Order not found.");

        if (o.status.equals("Preparing"))
            o.status = "Ready";
        else if (o.status.equals("Ready"))
            o.status = "Collected";
        else
            throw new IllegalArgumentException(
                "Process Pending orders using FIFO first."
            );

        changed();
        JOptionPane.showMessageDialog(this, o.id + " -> " + o.status);
    }

    // CANCEL BOOKING
    void cancel() {
        Booking b = data.hash.get(bookingId.getText().trim());

        if (b == null || !b.active)
            throw new IllegalArgumentException("Active booking not found.");

        for (String x : b.seats)
            b.show.seats[row(x)][col(x)] = false;

        b.active = false;
        data.undo.push(b);
        changed();
        details.setText(receipt(b.id));
    }

    // UNDO LAST CANCELLATION USING STACK
    void undo() {
        Booking b = data.undo.peek();

        if (b == null)
            throw new IllegalArgumentException("Nothing to undo.");

        for (String x : b.seats)
            if (b.show.seats[row(x)][col(x)])
                throw new IllegalArgumentException(
                    "Seat rebooked; cannot undo."
                );

        data.undo.pop();

        for (String x : b.seats)
            b.show.seats[row(x)][col(x)] = true;

        b.active = true;
        bookingId.setText(b.id);
        changed();
        details.setText(receipt(b.id));
    }

    // GENERATE COMBINED RECEIPT
    String receipt(String id) {
        Booking b = data.hash.get(id);
        Order one = data.order(id);

        if (b == null && one == null)
            throw new IllegalArgumentException("ID not found.");

        if (b == null && one.booking != null)
            return receipt(one.booking.id);

        int total = 0;
        StringBuilder text = new StringBuilder(
            "CINEMA RECEIPT\n------------------------\n"
        );

        if (b != null) {
            int price = b.active ? b.seats.size() * b.show.price : 0;
            total += price;

            text.append("Customer: ").append(b.name)
                .append("\nMovie: ").append(b.show.movie.name)
                .append("\nSeats: ").append(b.seats)
                .append("\nTicket: Rs. ").append(price).append("\n");
        }

        for (Order o : data.orders) {
            if (b != null ? o.booking == b : o == one) {
                text.append("\nFood ").append(o.id)
                    .append(" [").append(o.status).append("]\n");

                for (Cart x : o.items) {
                    text.append(x.food.name).append(" x ")
                        .append(x.qty).append(" = Rs. ")
                        .append(x.total()).append("\n");
                }

                total += o.total();
            }
        }

        return text.append("\nTOTAL: Rs. ").append(total)
            .append("\nDemo payment only.").toString();
    }

    void history() {
        StringBuilder t = new StringBuilder("BOOKING HISTORY\n\n");

        for (BookingList.Node n = data.history.head;
             n != null; n = n.next) {
            Booking b = n.value;
            t.append(b.id).append(" | ")
                .append(b.name).append(" | ")
                .append(b.active ? "Active" : "Cancelled")
                .append("\n");
        }

        details.setText(t.toString());
    }

    void foodStatus() {
        StringBuilder t = new StringBuilder("FOOD ORDERS\n\n");

        for (Order o : data.orders) {
            t.append(o.id).append(" | ")
                .append(o.status).append(" | Rs. ")
                .append(o.total()).append("\n");
        }

        details.setText(t.toString());
    }

    void export() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("receipt.txt"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        try (PrintWriter w = new PrintWriter(chooser.getSelectedFile())) {
            w.print(details.getText());
        } catch (IOException ex) {
            throw new IllegalArgumentException("Could not save receipt.");
        }
    }

    // ADMIN OPERATIONS
    String ask(String prompt) {
        return JOptionPane.showInputDialog(this, prompt);
    }

    void addMovie() {
        String name = ask("Movie title:");

        if (name == null || name.trim().isEmpty()) return;

        data.movies.add(new Movie(name.trim()));
        changed();
    }

    void addShow() {
        Movie m = (Movie) JOptionPane.showInputDialog(
            this, "Movie:", "Add show", 3,
            null, data.movies.toArray(), null
        );

        if (m == null) return;

        String time = ask("Show time:");
        if (time == null) return;

        int price = Integer.parseInt(ask("Ticket price:"));

        if (price <= 0)
            throw new IllegalArgumentException("Price must be positive.");

        data.shows.add(new Show(m, time, price));
        changed();
    }

    void addFood() {
        String name = ask("Food name:");
        if (name == null) return;

        int price = Integer.parseInt(ask("Price:"));
        int stock = Integer.parseInt(ask("Stock:"));

        if (price <= 0 || stock < 0)
            throw new IllegalArgumentException("Invalid price or stock.");

        data.foods.add(new Food(name, price, stock));
        changed();
    }

    // MERGE SORT: O(n log n)
    void mergeSort(int l, int r) {
        if (l >= r) return;

        int m = (l + r) / 2;
        mergeSort(l, m);
        mergeSort(m + 1, r);

        ArrayList<Movie> a = new ArrayList<>();
        int i = l, j = m + 1;

        while (i <= m && j <= r) {
            a.add(data.movies.get(i).name.compareToIgnoreCase(
                data.movies.get(j).name
            ) <= 0 ? data.movies.get(i++) : data.movies.get(j++));
        }

        while (i <= m) a.add(data.movies.get(i++));
        while (j <= r) a.add(data.movies.get(j++));

        for (int k = 0; k < a.size(); k++)
            data.movies.set(l + k, a.get(k));
    }

    void sortMovies() {
        mergeSort(0, data.movies.size() - 1);
        changed();
        JOptionPane.showMessageDialog(this, "Movies sorted A-Z.");
    }

    // BINARY SEARCH: O(log n)
    void searchMovie() {
        sortMovies();

        String target = ask("Movie title to search:");
        if (target == null) return;

        int l = 0, r = data.movies.size() - 1;

        while (l <= r) {
            int m = (l + r) / 2;
            int diff = data.movies.get(m).name.compareToIgnoreCase(target);

            if (diff == 0) {
                JOptionPane.showMessageDialog(
                    this, "Found: " + data.movies.get(m)
                );
                return;
            }

            if (diff < 0) l = m + 1;
            else r = m - 1;
        }

        JOptionPane.showMessageDialog(this, "Not found.");
    }

    // SAVE AND LOAD
    void save() {
        try (ObjectOutputStream out =
                 new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            out.writeObject(data);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save data.");
        }
    }

    static Store load() {
        try (ObjectInputStream in =
                 new ObjectInputStream(new FileInputStream(SAVE_FILE))) {
            return (Store) in.readObject();
        } catch (Exception ex) {
            return Store.sample();
        }
    }

    // DATA MODELS
    static class Movie implements Serializable {
        String name;

        Movie(String n) { name = n; }

        public String toString() { return name; }
    }

    static class Show implements Serializable {
        Movie movie;
        String time;
        int price;
        boolean[][] seats = new boolean[5][8];

        Show(Movie m, String t, int p) {
            movie = m;
            time = t;
            price = p;
        }

        public String toString() {
            return movie.name + " | " + time + " | Rs. " + price;
        }
    }

    static class Food implements Serializable {
        String name;
        int price, stock;

        Food(String n, int p, int s) {
            name = n;
            price = p;
            stock = s;
        }

        public String toString() {
            return name + " (Rs. " + price + ", stock " + stock + ")";
        }
    }

    static class Booking implements Serializable {
        String id, name;
        Show show;
        ArrayList<String> seats;
        boolean active = true;

        Booking(String id, String name, Show s, ArrayList<String> seats) {
            this.id = id;
            this.name = name;
            show = s;
            this.seats = seats;
        }
    }

    static class Cart implements Serializable {
        Food food;
        int qty;

        Cart(Food f, int n) {
            food = f;
            qty = n;
        }

        int total() {
            return food.price * qty;
        }
    }

    static class Order implements Serializable {
        String id, status = "Pending";
        Booking booking;
        ArrayList<Cart> items;

        Order(String id, Booking b, ArrayList<Cart> list) {
            this.id = id;
            booking = b;
            items = list;
        }

        int total() {
            int sum = 0;
            for (Cart x : items) sum += x.total();
            return sum;
        }
    }

    // HASH TABLE: AVERAGE O(1) LOOKUP
    static class BookingHash implements Serializable {
        static class Node implements Serializable {
            Booking b;
            Node next;

            Node(Booking b, Node n) {
                this.b = b;
                next = n;
            }
        }

        Node[] bucket = new Node[53];

        int index(String id) {
            return (id.hashCode() & 0x7fffffff) % bucket.length;
        }

        void put(Booking b) {
            int i = index(b.id);
            bucket[i] = new Node(b, bucket[i]);
        }

        Booking get(String id) {
            for (Node n = bucket[index(id)]; n != null; n = n.next)
                if (n.b.id.equals(id)) return n.b;
            return null;
        }
    }

    // SINGLY LINKED LIST: BOOKING HISTORY
    static class BookingList implements Serializable {
        static class Node implements Serializable {
            Booking value;
            Node next;

            Node(Booking b, Node n) {
                value = b;
                next = n;
            }
        }

        Node head;

        void add(Booking b) {
            head = new Node(b, head);
        }
    }

    // QUEUE: FIFO FOOD ORDERS
    static class FoodQueue implements Serializable {
        static class Node implements Serializable {
            Order value;
            Node next;

            Node(Order o) { value = o; }
        }

        Node first, last;

        void add(Order o) {
            Node n = new Node(o);

            if (last == null)
                first = last = n;
            else {
                last.next = n;
                last = n;
            }
        }

        Order poll() {
            if (first == null) return null;

            Order o = first.value;
            first = first.next;

            if (first == null) last = null;

            return o;
        }
    }

    // STACK: LIFO CANCELLATION UNDO
    static class UndoStack implements Serializable {
        static class Node implements Serializable {
            Booking b;
            Node next;

            Node(Booking b, Node n) {
                this.b = b;
                next = n;
            }
        }

        Node top;

        void push(Booking b) {
            top = new Node(b, top);
        }

        Booking peek() {
            return top == null ? null : top.b;
        }

        Booking pop() {
            Booking b = peek();
            if (top != null) top = top.next;
            return b;
        }
    }

    // MAIN DATA STORAGE
    static class Store implements Serializable {
        ArrayList<Movie> movies = new ArrayList<>();
        ArrayList<Show> shows = new ArrayList<>();
        ArrayList<Food> foods = new ArrayList<>();
        ArrayList<Order> orders = new ArrayList<>();

        BookingHash hash = new BookingHash();
        BookingList history = new BookingList();
        FoodQueue queue = new FoodQueue();
        UndoStack undo = new UndoStack();

        int bookingNumber = 1000, orderNumber = 500;

        Order order(String id) {
            for (Order o : orders)
                if (o.id.equals(id)) return o;
            return null;
        }

        static Store sample() {
            Store s = new Store();

            Movie a = new Movie("The Last Journey");
            Movie b = new Movie("Code of Tomorrow");

            s.movies.add(a);
            s.movies.add(b);

            s.shows.add(new Show(a, "4:00 PM", 800));
            s.shows.add(new Show(a, "7:00 PM", 950));
            s.shows.add(new Show(b, "6:00 PM", 900));

            s.foods.add(new Food("Popcorn", 450, 100));
            s.foods.add(new Food("Cold Drink", 200, 100));
            s.foods.add(new Food("Nachos", 500, 50));

            return s;
        }
    }

    // RUN APPLICATION
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                "javax.swing.plaf.nimbus.NimbusLookAndFeel"
            );
        } catch (Exception ignored) { }

        SwingUtilities.invokeLater(() ->
            new CinemaBookingManager().setVisible(true)
        );
    }
}
