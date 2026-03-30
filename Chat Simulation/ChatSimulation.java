import javax.swing.*; 
import java.awt.*; 
interface IMessageService { 
    void sendMessage(String sender, String message, IChatUI ui); 
} 
class MessageService implements IMessageService { 
    @Override 
    public void sendMessage(String sender, String message, IChatUI ui) { 
        new Thread(() -> { 
            try { 
                Thread.sleep(500);  
            } catch (InterruptedException ignored) {} 
            ui.appendMessage(sender + ": " + message); 
        }).start(); 
    } 
} 
interface IChatUI { 
    void appendMessage(String message); 
} 
public class ChatSimulation implements IChatUI { 
    private JFrame frame; 
    private JTextArea chatArea; 
    private JTextField inputFieldUser1; 
    private JTextField inputFieldUser2; 
    private JButton sendButton1; 
    private JButton sendButton2; 
    private IMessageService messageService; 
    private boolean isUser1Turn = true;  
    public ChatSimulation() { 
        messageService = new MessageService(); 
        setupUI(); 
    } 
    private void setupUI() { 
        frame = new JFrame("Chat Simulation (Multi-threaded, Swing, SOLID)"); 
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        frame.setSize(400, 350); 
        chatArea = new JTextArea(); 
        chatArea.setEditable(false); 
        JScrollPane scrollPane = new JScrollPane(chatArea); 
        inputFieldUser1 = new JTextField(); 
        sendButton1 = new JButton("User 1 Send"); 
        JPanel panel1 = new JPanel(new BorderLayout()); 
        panel1.add(new JLabel("User 1:"), BorderLayout.WEST); 
        panel1.add(inputFieldUser1, BorderLayout.CENTER); 
        panel1.add(sendButton1, BorderLayout.EAST); 
        inputFieldUser2 = new JTextField(); 
        sendButton2 = new JButton("User 2 Send"); 
        JPanel panel2 = new JPanel(new BorderLayout()); 
        panel2.add(new JLabel("User 2:"), BorderLayout.WEST); 
        panel2.add(inputFieldUser2, BorderLayout.CENTER); 
        panel2.add(sendButton2, BorderLayout.EAST); 
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1)); 
        bottomPanel.add(panel1); 
        bottomPanel.add(panel2); 
        frame.setLayout(new BorderLayout()); 
        frame.add(scrollPane, BorderLayout.CENTER); 
        frame.add(bottomPanel, BorderLayout.SOUTH);
        sendButton1.addActionListener(e -> handleSend("User 1", inputFieldUser1)); 
        sendButton2.addActionListener(e -> handleSend("User 2", inputFieldUser2)); 
        updateButtonStates(); 
        frame.setVisible(true); 
    } 
    private void updateButtonStates() { 
        sendButton1.setEnabled(isUser1Turn); 
        sendButton2.setEnabled(!isUser1Turn); 
        inputFieldUser1.setEditable(isUser1Turn); 
        inputFieldUser2.setEditable(!isUser1Turn); 
    } 
    private void handleSend(String user, JTextField field) { 
        String message = field.getText().trim(); 
        if (!message.isEmpty()) { 
            if (user.equals("User 1") && !isUser1Turn) { 
                // Optionally, show message or beep 
                Toolkit.getDefaultToolkit().beep(); 
                return; 
            } 
            if (user.equals("User 2") && isUser1Turn) { 
                Toolkit.getDefaultToolkit().beep(); 
                return; 
            } 
            messageService.sendMessage(user, message, this); 
            field.setText(""); 
            isUser1Turn = !isUser1Turn; 
            updateButtonStates(); 
        } 
    } 
    @Override 
    public void appendMessage(String message) { 
        SwingUtilities.invokeLater(() -> { 
            chatArea.append(message + "\n"); 
        }); 
    } 
    public static void main(String[] args) { 
        SwingUtilities.invokeLater(ChatSimulation::new); 
    } 
} 