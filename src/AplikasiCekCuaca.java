import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import org.json.*;

public class AplikasiCekCuaca extends JFrame {

    private JComboBox<String> comboKota;
    private JTextField txtKotaBaru;
    private JButton btnCekCuaca, btnTambahFavorit, btnSimpanCSV, btnMuatCSV;
    private JLabel lblKota, lblSuhu, lblKondisi, lblGambar;
    private JTable tabelData;
    private DefaultTableModel model;

    // Ganti dengan API key OpenWeatherMap kamu
    private final String API_KEY = "YOUR_API_KEY_HERE";

    public AplikasiCekCuaca() {
        setTitle("Aplikasi Cek Cuaca Sederhana");
        setSize(750, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(230, 240, 255));
        setLayout(new BorderLayout(10, 10));

        // ==== PANEL ATAS ====
        JPanel panelAtas = new JPanel();
        panelAtas.setBackground(new Color(225, 240, 255));
        panelAtas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelAtas.add(new JLabel("Pilih Kota: "));
        comboKota = new JComboBox<>(new String[]{"Jakarta", "Bandung", "Surabaya"});
        txtKotaBaru = new JTextField(10);
        btnTambahFavorit = new JButton("Tambah Favorit");
        btnCekCuaca = new JButton("Cek Cuaca");
        panelAtas.add(comboKota);
        panelAtas.add(txtKotaBaru);
        panelAtas.add(btnTambahFavorit);
        panelAtas.add(btnCekCuaca);
        add(panelAtas, BorderLayout.NORTH);

        // ==== PANEL TENGAH ====
        JPanel panelTengah = new JPanel(new BorderLayout());
        panelTengah.setBackground(Color.WHITE);
        panelTengah.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JPanel panelInfo = new JPanel(new GridLayout(3, 1, 5, 5));
        panelInfo.setBackground(Color.WHITE);
        lblKota = new JLabel("Kota: -", SwingConstants.CENTER);
        lblSuhu = new JLabel("Suhu: - °C", SwingConstants.CENTER);
        lblKondisi = new JLabel("Kondisi: -", SwingConstants.CENTER);
        lblKota.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSuhu.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblKondisi.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        panelInfo.add(lblKota);
        panelInfo.add(lblSuhu);
        panelInfo.add(lblKondisi);

        lblGambar = new JLabel("", SwingConstants.CENTER);
        lblGambar.setPreferredSize(new Dimension(120, 120));
        lblGambar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panelTengah.add(panelInfo, BorderLayout.CENTER);
        panelTengah.add(lblGambar, BorderLayout.EAST);
        add(panelTengah, BorderLayout.CENTER);

        // ==== PANEL BAWAH ====
        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelBawah.setBackground(new Color(240, 250, 255));

        model = new DefaultTableModel(new String[]{"Kota", "Suhu (°C)", "Kondisi"}, 0);
        tabelData = new JTable(model);
        tabelData.setRowHeight(25);
        tabelData.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(tabelData);

        JPanel panelTombol = new JPanel();
        panelTombol.setBackground(new Color(240, 250, 255));
        btnSimpanCSV = new JButton("Simpan ke CSV");
        btnMuatCSV = new JButton("Muat Data");
        panelTombol.add(btnSimpanCSV);
        panelTombol.add(btnMuatCSV);

        panelBawah.add(scroll, BorderLayout.CENTER);
        panelBawah.add(panelTombol, BorderLayout.SOUTH);
        add(panelBawah, BorderLayout.SOUTH);

        // ==== EVENT HANDLER ====
        btnCekCuaca.addActionListener(e -> cekCuaca());
        btnTambahFavorit.addActionListener(e -> tambahFavorit());
        btnSimpanCSV.addActionListener(e -> simpanKeCSV());
        btnMuatCSV.addActionListener(e -> muatDariCSV());
        comboKota.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                lblKota.setText("Kota: " + comboKota.getSelectedItem());
            }
        });
    }

    // === LOGIKA CEK CUACA ===
    private void cekCuaca() {
        String kota = comboKota.getSelectedItem().toString();
        try {
            String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" + kota +
                    "&units=metric&appid=" + API_KEY + "&lang=id";
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder jsonStr = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) jsonStr.append(line);
            br.close();

            JSONObject json = new JSONObject(jsonStr.toString());
            double suhu = json.getJSONObject("main").getDouble("temp");
            String kondisi = json.getJSONArray("weather").getJSONObject(0).getString("description");

            lblKota.setText("Kota: " + kota);
            lblSuhu.setText("Suhu: " + suhu + " °C");
            lblKondisi.setText("Kondisi: " + kondisi);
            tampilkanIkonCuaca(kondisi);

            model.addRow(new Object[]{kota, suhu, kondisi});
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data cuaca:\n" + ex.getMessage());
        }
    }

    // === TAMPILKAN GAMBAR SESUAI KONDISI ===
    private void tampilkanIkonCuaca(String kondisi) {
        String path = "";
        kondisi = kondisi.toLowerCase();
        if (kondisi.contains("cerah")) path = "icons/sunny.png";
        else if (kondisi.contains("awan")) path = "icons/cloudy.png";
        else if (kondisi.contains("hujan")) path = "icons/rainy.png";
        else path = "icons/default.png";

        try {
            ImageIcon img = new ImageIcon(new ImageIcon(path).getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH));
            lblGambar.setIcon(img);
            lblGambar.setText("");
        } catch (Exception e) {
            lblGambar.setIcon(null);
            lblGambar.setText("[Gambar tidak tersedia]");
        }
    }

    // === TAMBAH KOTA FAVORIT ===
    private void tambahFavorit() {
        String kotaBaru = txtKotaBaru.getText().trim();
        if (!kotaBaru.isEmpty()) {
            comboKota.addItem(kotaBaru);
            txtKotaBaru.setText("");
            JOptionPane.showMessageDialog(this, "Kota " + kotaBaru + " ditambahkan ke favorit!");
        }
    }

    // === SIMPAN KE CSV ===
    private void simpanKeCSV() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("data_cuaca.csv"))) {
            for (int i = 0; i < model.getRowCount(); i++) {
                pw.println(model.getValueAt(i, 0) + "," + model.getValueAt(i, 1) + "," + model.getValueAt(i, 2));
            }
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan ke file CSV.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan file: " + e.getMessage());
        }
    }

    // === MUAT DARI CSV ===
    private void muatDariCSV() {
        try (BufferedReader br = new BufferedReader(new FileReader("data_cuaca.csv"))) {
            model.setRowCount(0);
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                model.addRow(data);
            }
            JOptionPane.showMessageDialog(this, "Data berhasil dimuat dari CSV.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AplikasiCekCuaca().setVisible(true));
    }
}
