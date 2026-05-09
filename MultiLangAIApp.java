import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URI;
import java.net.http.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

public class MultiLangAIApp extends JFrame {

    // IMPORTANT: Replace this with your actual Unsplash Access Key
    private static final String UNSPLASH_KEY = "YOUR_UNSPLASH_ACCESS_KEY_HERE";

    // Pink Colour Palette
    private static final Color BG_TOP = new Color(255, 228, 236);
    private static final Color BG_BOTTOM = new Color(255, 182, 213);
    private static final Color ACCENT = new Color(219, 39, 119);
    private static final Color ACCENT_HOVER = new Color(190, 24, 93);
    private static final Color ACCENT_LIGHT = new Color(251, 207, 232);
    private static final Color TEXT_DARK = new Color(74, 0, 48);
    private static final Color TEXT_MED = new Color(157, 23, 77);
    private static final Color FIELD_BG = new Color(255, 240, 247);

    private JTextField englishInput, translatedOutput;
    private JButton generateImgBtn, translateBtn, downloadBtn;
    private JLabel imageDisplay, statusLabel;
    private JComboBox<String> languageSelector;
    private JTextArea descriptionArea;
    private RoundedPanel leftCard;
    private byte[] lastImageData;

    // Supported languages map (display name -> language code)
    private static final java.util.Map<String, String> LANGUAGES;
    static {
        LANGUAGES = new java.util.HashMap<>();
        LANGUAGES.put("Malayalam", "ml");
        LANGUAGES.put("Hindi", "hi");
        LANGUAGES.put("Tamil", "ta");
        LANGUAGES.put("Telugu", "te");
        LANGUAGES.put("Kannada", "kn");
        LANGUAGES.put("Bengali", "bn");
        LANGUAGES.put("Gujarati", "gu");
        LANGUAGES.put("Marathi", "mr");
        LANGUAGES.put("Punjabi", "pa");
        LANGUAGES.put("Urdu", "ur");
        LANGUAGES.put("Spanish", "es");
        LANGUAGES.put("French", "fr");
        LANGUAGES.put("German", "de");
        LANGUAGES.put("Italian", "it");
        LANGUAGES.put("Portuguese", "pt");
        LANGUAGES.put("Russian", "ru");
        LANGUAGES.put("Japanese", "ja");
        LANGUAGES.put("Chinese (Simplified)", "zh-CN");
        LANGUAGES.put("Chinese (Traditional)", "zh-TW");
        LANGUAGES.put("Korean", "ko");
        LANGUAGES.put("Arabic", "ar");
        LANGUAGES.put("Dutch", "nl");
        LANGUAGES.put("Swedish", "sv");
        LANGUAGES.put("Norwegian", "no");
        LANGUAGES.put("Danish", "da");
        LANGUAGES.put("Finnish", "fi");
        LANGUAGES.put("Polish", "pl");
        LANGUAGES.put("Czech", "cs");
        LANGUAGES.put("Hungarian", "hu");
        LANGUAGES.put("Romanian", "ro");
        LANGUAGES.put("Bulgarian", "bg");
        LANGUAGES.put("Croatian", "hr");
        LANGUAGES.put("Serbian", "sr");
        LANGUAGES.put("Ukrainian", "uk");
        LANGUAGES.put("Greek", "el");
        LANGUAGES.put("Hebrew", "he");
        LANGUAGES.put("Thai", "th");
        LANGUAGES.put("Vietnamese", "vi");
        LANGUAGES.put("Indonesian", "id");
        LANGUAGES.put("Malay", "ms");
        LANGUAGES.put("Turkish", "tr");
    }

    public MultiLangAIApp() {
        setTitle("WORD LENS — MULTILINGUAL IMAGE RETRIVAL AND CREATIVE TEXT GENERATION APPLICATION");
        setSize(1250, 880);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        GradientPanel root = new GradientPanel(BG_TOP, BG_BOTTOM);
        root.setLayout(new BorderLayout(20, 20));
        root.setBorder(new EmptyBorder(30, 35, 30, 35));
        setContentPane(root);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("WORD LENS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 40));
        title.setForeground(ACCENT);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Multilingual Image Retrever and Creative Text Generator", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.ITALIC, 15));
        sub.setForeground(TEXT_MED);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(sub);

        // Left Card with fixed sizing to prevent layout issues
        leftCard = new RoundedPanel(24);
        leftCard.setLayout(new BoxLayout(leftCard, BoxLayout.Y_AXIS));
        leftCard.setBorder(new EmptyBorder(28, 24, 28, 24));
        
        // Fixed width to prevent resizing issues during typing
        leftCard.setPreferredSize(new Dimension(340, 0));
        leftCard.setMinimumSize(new Dimension(340, 0));
        leftCard.setMaximumSize(new Dimension(340, Integer.MAX_VALUE));

        englishInput = makeField("e.g. blue kite in the sky");
        translatedOutput = makeField("");
        translatedOutput.setEditable(false);
        
        // FIX: Using SansSerif logical font so it automatically falls back for ALL languages (Arabic, Chinese, Malayalam, etc.)
        translatedOutput.setFont(new Font("SansSerif", Font.PLAIN, 18));

        languageSelector = new JComboBox<>(LANGUAGES.keySet().toArray(new String[0]));
        languageSelector.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        languageSelector.setForeground(TEXT_DARK);
        languageSelector.setBackground(FIELD_BG);
        languageSelector.setBorder(new RoundedBorder(12, ACCENT_LIGHT));
        
        // Strict language selector sizing to prevent layout issues
        languageSelector.setMaximumSize(new Dimension(280, 40));
        languageSelector.setMinimumSize(new Dimension(280, 40));
        languageSelector.setPreferredSize(new Dimension(280, 40));
        languageSelector.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Set Malayalam as default selection
        languageSelector.setSelectedItem("Malayalam");
        
        // Create description area
        descriptionArea = new JTextArea();
        descriptionArea.setOpaque(false);
        descriptionArea.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        descriptionArea.setForeground(TEXT_MED);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setEditable(false);
        descriptionArea.setText("✨ Enter a prompt above to unveil its magical description...");
        
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setOpaque(false);
        descScroll.getViewport().setOpaque(false);
        descScroll.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(12, ACCENT_LIGHT),
                new EmptyBorder(8, 10, 8, 10)));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        descScroll.setMaximumSize(new Dimension(280, 100));
        descScroll.setMinimumSize(new Dimension(280, 100));
        descScroll.setPreferredSize(new Dimension(280, 100));
        
        translateBtn = makePinkButton("Translate");
        generateImgBtn = makePinkButton("Find Image");
        downloadBtn = makePinkButton("Download Image");
        downloadBtn.setEnabled(false);

        statusLabel = new JLabel(" ", SwingConstants.LEFT);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setForeground(TEXT_MED);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel.setMaximumSize(new Dimension(280, 20));

        leftCard.add(sectionLabel("Enter your prompt"));
        leftCard.add(Box.createVerticalStrut(8));
        leftCard.add(englishInput);
        leftCard.add(Box.createVerticalStrut(14));
        leftCard.add(sectionLabel("✨ Magical Description"));
        leftCard.add(Box.createVerticalStrut(8));
        leftCard.add(descScroll); 
        leftCard.add(Box.createVerticalStrut(14));
        leftCard.add(sectionLabel("Select target language"));
        leftCard.add(Box.createVerticalStrut(8));
        leftCard.add(languageSelector);
        leftCard.add(Box.createVerticalStrut(14));
        leftCard.add(translateBtn);
        leftCard.add(Box.createVerticalStrut(18));
        leftCard.add(sep());
        leftCard.add(Box.createVerticalStrut(18));
        leftCard.add(sectionLabel("Translation"));
        leftCard.add(Box.createVerticalStrut(8));
        leftCard.add(translatedOutput);
        leftCard.add(Box.createVerticalStrut(30));
        leftCard.add(sep());
        leftCard.add(Box.createVerticalStrut(20));
        leftCard.add(generateImgBtn);
        leftCard.add(Box.createVerticalStrut(10));
        leftCard.add(downloadBtn);
        leftCard.add(Box.createVerticalStrut(14));
        leftCard.add(statusLabel);
        leftCard.add(Box.createVerticalGlue()); 

        // Image Card
        RoundedPanel imageCard = new RoundedPanel(24);
        imageCard.setLayout(new BorderLayout());
        imageCard.setBorder(new EmptyBorder(10, 10, 10, 10));

        imageDisplay = new JLabel("Your image will appear here", SwingConstants.CENTER);
        imageDisplay.setFont(new Font("Segoe UI", Font.ITALIC, 17));
        imageDisplay.setForeground(TEXT_MED);

        JScrollPane scroll = new JScrollPane(imageDisplay);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        imageCard.add(scroll, BorderLayout.CENTER);

        root.add(headerPanel, BorderLayout.NORTH);
        root.add(leftCard, BorderLayout.WEST);
        root.add(imageCard, BorderLayout.CENTER);

        setupLogic();
    }

    // Helpers
    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        return l;
    }

    private JTextField makeField(String placeholder) {
        JTextField f = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(FIELD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setOpaque(false);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setForeground(TEXT_DARK);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(12, ACCENT_LIGHT),
                new EmptyBorder(9, 14, 9, 14)));
        
        f.setMaximumSize(new Dimension(280, 46));
        f.setMinimumSize(new Dimension(280, 46));
        f.setPreferredSize(new Dimension(280, 46));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        return f;
    }

    private JButton makePinkButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color top = getModel().isPressed() ? ACCENT_HOVER.darker()
                        : getModel().isRollover() ? ACCENT_HOVER : ACCENT;
                GradientPaint gp = new GradientPaint(0, 0, top.brighter(), 0, getHeight(), top);
                g2.setPaint(isEnabled() ? gp : new GradientPaint(0, 0, Color.LIGHT_GRAY, 0, getHeight(), Color.GRAY));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(11, 20, 11, 20));
        
        btn.setMaximumSize(new Dimension(280, 44));
        btn.setMinimumSize(new Dimension(280, 44));
        btn.setPreferredSize(new Dimension(280, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private JSeparator sep() {
        JSeparator s = new JSeparator();
        s.setForeground(ACCENT_LIGHT);
        s.setMaximumSize(new Dimension(280, 1));
        s.setMinimumSize(new Dimension(280, 1));
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        return s;
    }

    // Logic
    private void setupLogic() {
        englishInput.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateDescription(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateDescription(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateDescription(); }
        });

        translateBtn.addActionListener(e -> {
            String text = englishInput.getText().trim();
            if (!text.isEmpty()) {
                statusLabel.setText("Translating…");
                new Thread(() -> performTranslation(text)).start();
            }
        });

        generateImgBtn.addActionListener(e -> {
            String prompt = englishInput.getText().trim();
            if (!prompt.isEmpty()) {
                imageDisplay.setIcon(null);
                imageDisplay.setText("Searching for image…");
                statusLabel.setText("Connecting to Unsplash…");
                new Thread(() -> performImageSearch(prompt)).start();
            }
        });

        downloadBtn.addActionListener(e -> saveImage());
    }

    private void updateDescription() {
        String prompt = englishInput.getText().trim();
        if (prompt.isEmpty()) {
            descriptionArea.setText("✨ Enter a prompt above to unveil its magical description...");
            return;
        }

        String description = generateCreativeDescription(prompt);
        SwingUtilities.invokeLater(() -> descriptionArea.setText(description));
    }

    private String generateCreativeDescription(String prompt) {
        String lowerPrompt = prompt.toLowerCase();
        
        if (lowerPrompt.contains("sky") || lowerPrompt.contains("cloud") || lowerPrompt.contains("blue")) {
            return "🌌 " + prompt + " - Where dreams dance among cotton-candy clouds, painting the heavens with strokes of azure bliss. A canvas of infinite possibilities awaits your imagination.";
        }
        if (lowerPrompt.contains("tree") || lowerPrompt.contains("forest") || lowerPrompt.contains("green")) {
            return "🌳 " + prompt + " - Nature's gentle giants reaching for the stars, their leaves whispering ancient secrets. Each branch holds a story, each root connects to Mother Earth's heart.";
        }
        if (lowerPrompt.contains("ocean") || lowerPrompt.contains("sea") || lowerPrompt.contains("water")) {
            return "🌊 " + prompt + " - Liquid poetry in motion, where waves sing lullabies and horizons kiss the infinite. The ocean holds memories of every tear and every dream.";
        }
        if (lowerPrompt.contains("flower") || lowerPrompt.contains("garden") || lowerPrompt.contains("bloom")) {
            return "🌸 " + prompt + " - Nature's jewelry box opened wide, each petal a masterpiece painted with dawn's first light. Flowers are Earth's way of smiling.";
        }
        if (lowerPrompt.contains("mountain") || lowerPrompt.contains("peak") || lowerPrompt.contains("snow")) {
            return "🏔️ " + prompt + " - Sentinels of stone standing proud, kissing the clouds with snowy crowns. Mountains remind us that challenges are just stepping stones to heaven.";
        }
        if (lowerPrompt.contains("bird") || lowerPrompt.contains("eagle") || lowerPrompt.contains("fly")) {
            return "🦅 " + prompt + " - Wings of freedom carrying dreams across boundless skies. Each feather holds the promise of new horizons and the courage to soar.";
        }
        if (lowerPrompt.contains("cat") || lowerPrompt.contains("kitten")) {
            return "🐱 " + prompt + " - Graceful mysteries wrapped in fur, purring the ancient rhythm of contentment. Cats are the soul's way of showing us how to be both wild and gentle.";
        }
        if (lowerPrompt.contains("dog") || lowerPrompt.contains("puppy")) {
            return "🐕 " + prompt + " - Unconditional love with a wagging tail, teaching humanity the meaning of loyalty and joy. Dogs are angels disguised in fur coats.";
        }
        if (lowerPrompt.contains("butterfly") || lowerPrompt.contains("wing")) {
            return "🦋 " + prompt + " - Transformation made beautiful, proving that change can be breathtaking. Each butterfly is a flying flower, each wing a painted prayer.";
        }
        if (lowerPrompt.contains("kite")) {
            return "🪁 " + prompt + " - Colorful dreams dancing with the wind, tethered to Earth but reaching for clouds. Kites teach us that with the right string, even gravity can be defied.";
        }
        if (lowerPrompt.contains("book") || lowerPrompt.contains("read")) {
            return "📚 " + prompt + " - Portable magic between covers, each page a doorway to infinite worlds. Books are time machines that transport minds across centuries.";
        }
        if (lowerPrompt.contains("star") || lowerPrompt.contains("moon") || lowerPrompt.contains("night")) {
            return "⭐ " + prompt + " - Celestial diamonds scattered on velvet black, each star a wish waiting to be born. The night sky is humanity's first and greatest artwork.";
        }
        if (lowerPrompt.contains("sun") || lowerPrompt.contains("sunrise") || lowerPrompt.contains("sunset")) {
            return "☀️ " + prompt + " - Golden promises painted across the sky, each sunrise a new beginning, each sunset a beautiful ending. The sun is Earth's daily dose of gold.";
        }
        if (lowerPrompt.contains("house") || lowerPrompt.contains("home")) {
            return "🏠 " + prompt + " - More than walls and a roof, it's where hearts nest and memories bloom. Home is the compass that always points to love.";
        }
        if (lowerPrompt.contains("red") || lowerPrompt.contains("crimson")) {
            return "❤️ " + prompt + " - The color of passion, courage, and life's vibrant pulse. Red is the heartbeat of the rainbow, the fire of determination.";
        }
        if (lowerPrompt.contains("yellow") || lowerPrompt.contains("gold")) {
            return "💛 " + prompt + " - Sunshine captured in color, happiness made visible. Yellow is the smile of the spectrum, optimism in its purest form.";
        }
        if (lowerPrompt.contains("love") || lowerPrompt.contains("heart")) {
            return "💖 " + prompt + " - The universe's most powerful force, invisible yet stronger than anything. Love is the music that makes the dance of life worthwhile.";
        }
        if (lowerPrompt.contains("peace") || lowerPrompt.contains("calm")) {
            return "🕊️ " + prompt + " - Serenity's gentle embrace, the quiet strength within stillness. Peace is not the absence of trouble, but the presence of harmony.";
        }
        if (lowerPrompt.contains("dream") || lowerPrompt.contains("wish")) {
            return "💫 " + prompt + " - Stardust and possibility woven together, the language of the soul speaking to the future. Dreams are reality's rough drafts.";
        }
        
        return "✨ " + prompt + " - A unique tapestry woven from imagination's finest threads, where ordinary transforms into extraordinary. Every prompt holds a universe waiting to be discovered.";
    }

    private void performImageSearch(String prompt) {
        try {
            if (prompt == null || prompt.trim().isEmpty()) {
                SwingUtilities.invokeLater(() -> {
                    imageDisplay.setText("Please enter a search term");
                    statusLabel.setText("Input required");
                });
                return;
            }

            String encoded = java.net.URLEncoder.encode(prompt.trim(), "UTF-8");
            String url = "https://api.unsplash.com/search/photos?page=1&per_page=1&query=" + encoded;

            URI searchUri;
            try {
                searchUri = URI.create(url);
            } catch (IllegalArgumentException ex) {
                SwingUtilities.invokeLater(() -> {
                    imageDisplay.setText("Invalid search term");
                    statusLabel.setText("Use simple keywords");
                });
                return;
            }

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(java.time.Duration.ofSeconds(10))
                    .build();
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(searchUri)
                    .header("Authorization", "Client-ID " + UNSPLASH_KEY)
                    .header("Accept", "application/json")
                    .timeout(java.time.Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"regular\":\"([^\"]+)\"").matcher(response.body());
                if (m.find()) {
                    // FIX: Replaces escaped ampersands (\u0026) so Java's URI parser doesn't crash
                    String imgUrl = m.group(1).replace("\\/", "/").replace("\\u0026", "&");
                    
                    URI imageUri;
                    try {
                        imageUri = URI.create(imgUrl);
                    } catch (IllegalArgumentException ex) {
                        SwingUtilities.invokeLater(() -> {
                            imageDisplay.setText("Invalid image URL Format");
                            statusLabel.setText("API format error");
                        });
                        return;
                    }
                    
                    HttpRequest imgReq = HttpRequest.newBuilder()
                            .uri(imageUri)
                            .timeout(java.time.Duration.ofSeconds(20))
                            .build();
                    HttpResponse<byte[]> imgRes = client.send(imgReq, HttpResponse.BodyHandlers.ofByteArray());

                    if (imgRes.body() == null || imgRes.body().length == 0) {
                        SwingUtilities.invokeLater(() -> {
                            imageDisplay.setText("Empty image data");
                            statusLabel.setText("Try different search");
                        });
                        return;
                    }

                    lastImageData = imgRes.body();
                    ImageIcon icon = new ImageIcon(lastImageData);
                    
                    Image scaled = icon.getImage().getScaledInstance(600, 600, Image.SCALE_SMOOTH);

                    SwingUtilities.invokeLater(() -> {
                        imageDisplay.setIcon(new ImageIcon(scaled));
                        imageDisplay.setText("");
                        downloadBtn.setEnabled(true);
                        statusLabel.setText("Image Found!");
                    });
                } else {
                    SwingUtilities.invokeLater(() -> {
                        imageDisplay.setText("No image found for this prompt.");
                        statusLabel.setText("Try different keywords");
                    });
                }
            } else {
                SwingUtilities.invokeLater(() -> {
                    imageDisplay.setText("API Error: " + response.statusCode());
                    statusLabel.setText("Check API key or connection");
                });
            }
        } catch (java.net.ConnectException ex) {
            SwingUtilities.invokeLater(() -> {
                imageDisplay.setText("Network Connection Error");
                statusLabel.setText("Check internet connection");
            });
        } catch (java.net.SocketTimeoutException ex) {
            SwingUtilities.invokeLater(() -> {
                imageDisplay.setText("Request Timeout");
                statusLabel.setText("Slow connection, try again");
            });
        } catch (java.lang.IllegalArgumentException ex) {
            SwingUtilities.invokeLater(() -> {
                imageDisplay.setText("Invalid URL format");
                statusLabel.setText("Error: " + ex.getMessage());
            });
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> {
                imageDisplay.setText("Error: " + ex.getClass().getSimpleName());
                statusLabel.setText("Details: " + ex.getMessage());
            });
        }
    }

    private void performTranslation(String text) {
        try {
            String selectedLanguage = (String) languageSelector.getSelectedItem();
            String targetLangCode = LANGUAGES.get(selectedLanguage);
            
            String encoded = java.net.URLEncoder.encode(text, "UTF-8");
            String url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=" + targetLangCode + "&dt=t&q=" + encoded;

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "Mozilla/5.0")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("^\\[\\[\\[\"(.*?)\"").matcher(response.body());
            
            if (m.find()) {
                final String result = m.group(1).replace("\\n", "\n").replace("\\\"", "\"");
                SwingUtilities.invokeLater(() -> {
                    translatedOutput.setText(result);
                    statusLabel.setText("Translation complete (" + selectedLanguage + ")");
                });
            }
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> statusLabel.setText("Translation failed"));
        }
    }

    private void saveImage() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Files.write(chooser.getSelectedFile().toPath(), lastImageData);
                statusLabel.setText("Saved!");
            } catch (Exception ex) {
                statusLabel.setText("Save failed");
            }
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new MultiLangAIApp().setVisible(true));
    }

    // Support Classes
    static class GradientPanel extends JPanel {
        private final Color top, bottom;
        GradientPanel(Color t, Color b) { this.top = t; this.bottom = b; }
        @Override protected void paintComponent(Graphics g) {
            ((Graphics2D)g).setPaint(new GradientPaint(0,0,top,0,getHeight(),bottom));
            g.fillRect(0,0,getWidth(),getHeight());
        }
    }

    static class RoundedPanel extends JPanel {
        private final int r;
        RoundedPanel(int r) { this.r = r; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255,255,255,220));
            g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,r,r);
            g2.dispose();
        }
    }

    static class RoundedBorder extends AbstractBorder {
        private final int r; private final Color c;
        RoundedBorder(int r, Color c) { this.r = r; this.c = c; }
        @Override public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(comp.hasFocus() ? new Color(219,39,119) : c);
            g2.drawRoundRect(x,y,w-1,h-1,r,r);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(4,4,4,4); }
    }
}