package gamesuite.client.view;

import javax.swing.*;

import gamesuite.client.control.ClientManager;
import gamesuite.core.ui.UIListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainGUI {
    private JFrame window;
    private ClientManager cmg;
    private JList<String> gamesList;
    private JScrollPane listpane;
    private JPanel centerPanel;
    private JPanel btnPanel;
    private JButton selectBtn;
    private JButton createGameBtn;
    private JLabel nameLbl;
    private JTextField name;
    private JButton refreshBtn;
    private UIListener listener;
    private Map<String, String> gamesMap;
    private String game;
    private JTextPane turnLabel;

    private int playerTurn;

    public MainGUI(ClientManager cmg, UIListener listener) {
        this.cmg = cmg;
        this.listener = listener;
        this.gamesMap = new HashMap<>();
        this.window = new JFrame("GameSuite");
        this.window.setSize(800, 800);
        this.window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        this.window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                MainGUI.this.cmg.quitGame(true);
                window.dispose();
                System.exit(0);
            }
        });

        this.window.setLayout(new BorderLayout());
        this.gamesList = new JList<>();
        this.listpane = new JScrollPane(this.gamesList);
        this.listpane.setPreferredSize(new Dimension(200,400));
        this.centerPanel = new JPanel();
        this.centerPanel.add(this.listpane);

        this.centerPanel.setPreferredSize(new Dimension(600, 600));
        this.selectBtn = new JButton("Select Game");
        this.selectBtn.setPreferredSize(new Dimension(120, 30));
        
        this.selectBtn.addActionListener(a -> {
            String val = this.gamesList.getSelectedValue();
                this.listener.initActiveList(val);
        });

        JPanel btnPanel = new JPanel(new GridLayout(2, 1));
        btnPanel.add(this.selectBtn);
        this.refreshBtn = new JButton("Refresh List");
        this.refreshBtn.setPreferredSize(new Dimension(120, 30));

        this.refreshBtn.addActionListener(e -> {
            this.listener.refreshGamesList();
        });
        btnPanel.add(this.refreshBtn);
        this.centerPanel.add(btnPanel);
        this.window.add(this.centerPanel, BorderLayout.CENTER);
        this.window.setMinimumSize(new Dimension(800, 500));
        this.window.setResizable(true);
    }

    public void setJoinList(String[] list) {
        this.window.remove(this.centerPanel);
        //this.listener = listener;
        //this.window = new JFrame("GameSuite");
        //this.window.setSize(800, 800);
        //this.window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.turnLabel = new JTextPane();

        //this.window.addWindowListener(new WindowAdapter() {
        //    @Override
        //    public void windowClosing(WindowEvent e) {
        //        GameGUI.this.listener.quitGame(true);
        //        window.dispose();
        //        System.exit(0);
        //    }
        //});
        //this.window.setLayout(new BorderLayout());
        this.gamesList = new JList<>();
        this.gamesList.setListData(list);
        this.listpane = new JScrollPane(this.gamesList);
        this.listpane.setPreferredSize(new Dimension(200,400));
        this.centerPanel = new JPanel();
        this.centerPanel.add(this.listpane);

        this.centerPanel.setPreferredSize(new Dimension(800, 800));

        this.name = new JTextField();
        this.name.setPreferredSize(new Dimension(120, 30));
        this.nameLbl = new JLabel("Name");
        this.selectBtn = new JButton("Join Game");
        this.selectBtn.setPreferredSize(new Dimension(120, 30));

        this.selectBtn.addActionListener(a -> {
            String val = this.gamesList.getSelectedValue();
            System.out.println(this.name.getText());
            if(val != null && !this.name.getText().equals("")) {
                System.out.println("joining");
                this.listener.joinGame(game, this.name.getText(), val);
            }
        });
        this.createGameBtn = new JButton("Create Game");
        this.createGameBtn.setPreferredSize(new Dimension(120, 30));
        this.createGameBtn.addActionListener(e -> {
            if(!this.name.getText().equals("")) {
                this.listener.createGame(game, this.gamesMap.get(game), name.getText());
            }
        });

        JPanel btnPanel = new JPanel(new GridLayout(6, 1));
        this.refreshBtn = new JButton("Refresh List");

        this.refreshBtn.addActionListener(e -> {
            this.listener.refreshActiveList(this.game);
        });

        btnPanel.add(this.nameLbl);
        btnPanel.add(this.name);
        btnPanel.add(this.createGameBtn);
        btnPanel.add(this.selectBtn);
        btnPanel.add(this.refreshBtn);
        this.centerPanel.add(btnPanel);
        this.turnLabel.setEditable(false);
        this.centerPanel.add(this.turnLabel);
        this.window.add(this.centerPanel, BorderLayout.CENTER);
        this.window.revalidate();
        this.window.repaint();
        //this.window.setMinimumSize(new Dimension(1000, 800));
        //this.window.setResizable(true);
    }

    public Map<String, String> getGamesMap() {
        return this.gamesMap;
    }

    public void setGamesList(Map<String, ArrayList<String>> gamesList) {
        SwingUtilities.invokeLater(() -> {
            ArrayList<String> tmp = new ArrayList<>();
            for(String game : gamesList.keySet()) {
                if(gamesList.get(game) == null) {
                    tmp.add(game);
                    this.gamesMap.put(game, null);
                } else {
                    ArrayList<String> tmp2 = gamesList.get(game);

                    for(String name : tmp2) {
                        tmp.add(name);
                        this.gamesMap.put(name, game);
                    }
                }
            }
            this.gamesList.setListData(tmp.toArray(new String[0]));
        });
    }

    public void setTurnLabel(String label) {
        this.turnLabel.setText(label);
    }

    public void disableGUI() {
        this.centerPanel.setEnabled(false);
    }

    public void enableGUI() {
        this.centerPanel.setEnabled(true);
    }


    public void setPlayerTurn(int turn) {
        this.playerTurn = turn;
    }

    public void setGame(String game) {
        this.game = game;
    }

    public void setGamesMap(Map<String, String> map) {
        this.gamesMap = map;
    }
    public void hideGUI() {
        this.window.setEnabled(false);
        this.window.setVisible(false);
    }

    public void showGUI() {
        this.window.setEnabled(true);
        this.window.setVisible(true);
    }
    public boolean isEnabled() {
        return this.window.isEnabled();
    }
    public void closeWindow() {
        this.window.dispose();
    }

    public void setErrorMsg(String error) {
        
    }

    public int getPlayerTurn() {
        return this.playerTurn;
    }

    public void activateJoinList() {
        this.window.pack();
    }
    public void activate() {
        SwingUtilities.invokeLater(() -> {
            this.window.pack();
            this.window.setVisible(true);    
            new Thread(() -> {
               
                    
                    List<String> games = this.cmg.getAvailableGames();
             
            }).start();
        });
    }
}
