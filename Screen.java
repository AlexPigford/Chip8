import java.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Screen extends JPanel implements KeyListener{
    JFrame frame;
    boolean[][] screen;
    Chip8 c;
    public Screen(Chip8 c){
        screen = new boolean[64][32];
        this.c = c;
        setBackground(Color.BLACK);
        frame = new JFrame("Chip8");
        frame.setSize(640,320);
        frame.add(this);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(640, 320));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        
        addKeyListener(this);
        setFocusable(true);
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        g.setColor(Color.WHITE);
        for(int i = 0;i<64;i++){
            for(int j = 0;j<32;j++){
                if(screen[i][j]){
                    g.fillRect(i*10,j*10,10,10);
                }
            }
        }
    }

    public void set(boolean[][] newScreen){
        screen = newScreen;
    }

    public void keyPressed(KeyEvent e){
        if(e.getKeyCode() == KeyEvent.VK_0){
            c.pressKey(0);
        }
        else if(e.getKeyCode() == KeyEvent.VK_1){
            c.pressKey(1);
        }
        else if(e.getKeyCode() == KeyEvent.VK_2){
            c.pressKey(2);
        }
        else if(e.getKeyCode() == KeyEvent.VK_3){
            c.pressKey(3);
        }
        else if(e.getKeyCode() == KeyEvent.VK_4){
            c.pressKey(4);
        }
        else if(e.getKeyCode() == KeyEvent.VK_5){
            c.pressKey(5);
        }
        else if(e.getKeyCode() == KeyEvent.VK_6){
            c.pressKey(6);
        }
        else if(e.getKeyCode() == KeyEvent.VK_7){
            c.pressKey(7);
        }
        else if(e.getKeyCode() == KeyEvent.VK_8){
            c.pressKey(8);
        }
        else if(e.getKeyCode() == KeyEvent.VK_9){
            c.pressKey(9);
        }
        else if(e.getKeyCode() == KeyEvent.VK_A){
            c.pressKey(10);
        }
        else if(e.getKeyCode() == KeyEvent.VK_B){
            c.pressKey(11);
        }
        else if(e.getKeyCode() == KeyEvent.VK_C){
            c.pressKey(12);
        }
        else if(e.getKeyCode() == KeyEvent.VK_D){
            c.pressKey(13);
        }
        else if(e.getKeyCode() == KeyEvent.VK_E){
            c.pressKey(14);
        }
        else if(e.getKeyCode() == KeyEvent.VK_F){
            c.pressKey(15);
        }
    }

    @Override
    public void keyReleased(KeyEvent e){
        if(e.getKeyCode() == KeyEvent.VK_0){
            c.releaseKey(0);
        }
        else if(e.getKeyCode() == KeyEvent.VK_1){
            c.releaseKey(1);
        }
        else if(e.getKeyCode() == KeyEvent.VK_2){
            c.releaseKey(2);
        }
        else if(e.getKeyCode() == KeyEvent.VK_3){
            c.releaseKey(3);
        }
        else if(e.getKeyCode() == KeyEvent.VK_4){
            c.releaseKey(4);
        }
        else if(e.getKeyCode() == KeyEvent.VK_5){
            c.releaseKey(5);
        }
        else if(e.getKeyCode() == KeyEvent.VK_6){
            c.releaseKey(6);
        }
        else if(e.getKeyCode() == KeyEvent.VK_7){
            c.releaseKey(7);
        }
        else if(e.getKeyCode() == KeyEvent.VK_8){
            c.releaseKey(8);
        }
        else if(e.getKeyCode() == KeyEvent.VK_9){
            c.releaseKey(9);
        }
        else if(e.getKeyCode() == KeyEvent.VK_A){
            c.releaseKey(10);
        }
        else if(e.getKeyCode() == KeyEvent.VK_B){
            c.releaseKey(11);
        }
        else if(e.getKeyCode() == KeyEvent.VK_C){
            c.releaseKey(12);
        }
        else if(e.getKeyCode() == KeyEvent.VK_D){
            c.releaseKey(13);
        }
        else if(e.getKeyCode() == KeyEvent.VK_E){
            c.releaseKey(14);
        }
        else if(e.getKeyCode() == KeyEvent.VK_F){
            c.releaseKey(15);
        }
    }

    public void keyTyped(KeyEvent e){

    }
}