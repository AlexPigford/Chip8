import java.nio.file.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.Timer;

public class Chip8 implements ActionListener{
    int[] memory, registers;
    int regIndex, PC;
    int[] stack;
    int SP;
    int Dtimer, Stimer;
    boolean[][] screen;
    boolean[] pressed;
    boolean waiting;
    Screen s;
    int mscReg;
    Timer timer;
    Timer clock;
    public Chip8(){
        memory = new int[4096];
        registers = new int[16];
        stack = new int[16];
        screen = new boolean[64][32];
        pressed = new boolean[16];
        PC = 0x200;
        s = new Screen(this);
        setChars();
        clock = new Timer(0,this);
        timer = new Timer(1000/60,this);
        //clock.start();
        timer.start();
    }

    public Chip8(String file) throws Exception{

        memory = new int[4096];
        registers = new int[16];
        stack = new int[16];
        screen = new boolean[64][32];
        pressed = new boolean[16];
        PC = 0x200;
        s = new Screen(this);
        setChars();
        readFile(file);
        clock = new Timer(0,this);
        timer = new Timer(1000/60,this);
        //clock.start();
        timer.start();
    }

    public void actionPerformed(ActionEvent e){
        if(e.getSource() == timer){
            updateTimers();
        }
        else if(e.getSource() == clock){
            if(!waiting){
                cycle();
            }
        }
    }

    public void updateTimers(){
        if(Dtimer > 0){
            Dtimer--;
        }
        if(Stimer > 0){
            Stimer--;
        }

    }
    
    public void start(){
        System.out.println("Starting");
        startCycle();
    }
    
    public void startCycle(){
        clock.start();
        /*
        while(!waiting){
            cycle();
        }*/
    }

    public void cycle(){
        int instruction = fetchInstruction();

        

        doInstruction(instruction);

    }

    public void readFile(String name) throws Exception {
        Path p = Paths.get(name);
        if(name.substring(name.length()-4).equals(".ch8")){
            byte[] instructs = Files.readAllBytes(p);

            if(instructs.length + 0x200 > memory.length){
                throw new IllegalArgumentException("ROM is too large!");
            }

            for(int i = 0; i < instructs.length; i++){
                memory[0x200 + i] = Byte.toUnsignedInt(instructs[i]);
            }
        }
        else if(name.substring(name.length()-4).equals(".css")){
            String text = Files.readString(p);
            String[] bytes = text.trim().split("\\s+");

            int index = 0x200;

            for(String b : bytes){
                if(index >= memory.length){
                    throw new IllegalArgumentException("Program too large!");
                }

                memory[index++] = Integer.parseInt(b, 16);
            }
        }
        else{
            throw new IllegalArgumentException("Unsupported file type");
        }
    }

    public int fetchInstruction(){
        return memory[PC++]<<8|memory[PC++];
    }

    public void doInstruction(int instruction){
        if(instruction==0x00E0){
            clear();
            return;
        }
        if(instruction==0x00EE){
            endSub();
            return;
        }
        int first = instruction>>12;
        if(first == 1){
            int lastDigs = instruction&0x0FFF;
            jump(lastDigs);
            return;
        }
        if(first == 2){
            int lastDigs = instruction&0x0FFF;
            callSub(lastDigs);
            return;            
        }
        if(first == 0xA){
            int lastDigs = instruction&0x0FFF;
            setI(lastDigs);
            return;
        }
        if(first == 0xB){
            int lastDigs = instruction&0x0FFF;
            jumpOff(lastDigs);
            return;
        }
        int second = instruction>>8&0x0F;
        if(first == 3){
            int lastDigs = instruction&0x00FF;
            skipIfEqual(second,lastDigs);
            return;
        }
        if(first == 4){
            int lastDigs = instruction&0x00FF;
            skipIfNotEqual(second,lastDigs);
            return;
        }
        if(first == 6){
            int lastDigs = instruction&0x00FF;
            set(second,lastDigs);
            return;
        }
        if(first == 7){
            int lastDigs = instruction&0x00FF;
            add(second,lastDigs);
            return;
        }
        if(first == 0xC){
            int lastDigs = instruction&0x00FF;
            rand(second,lastDigs);
            return;
        }

        int third = instruction>>4&0x00F;

        int last = instruction&0x000F;
        if(first == 5 && last == 0){
            skipIfEqualR(second,third);
            return;
        }
        if(first == 8){
            if(last == 0){
                copyReg(second,third);
                return;
            }
            else if(last == 1){
                or(second,third);
                return;
            }
            else if(last == 2){
                and(second,third);
                return;
            }
            else if(last == 3){
                xor(second,third);
                return;
            }
            else if(last == 4){
                addReg(second,third);
                return;
            }
            else if(last == 5){
                subReg(second,third);
                return;
            }
            else if(last == 6){

                shiftRight(second);
                return;
            }
            else if(last == 7){
                subn(second,third);
                return;
            }
            else if(last == 0xE){
                shiftLeft(second);
                return;
            }

        }
        if(first == 9 && last == 0){
            skipIfNotEqualR(second,third);
            return;
        }
        if(first == 0xD){
            drawSprite(second,third,last);
            return;
        }
        if(first == 0xE){
            if(third == 9 && last == 0xE){
                skipIfPressed(second);
                return;
            }
            else if(third == 0xA && last == 1){
                skipIfNotPressed(second);
                return;
            }

        }
        if(first == 0xF){
            if(third == 0){
                if(last == 7){
                    setRegD(second);
                    return;
                }
                else if(last == 0xA){
                    waitForKeyPress(second);
                    return;
                }
            }
            else if(third == 1){
                if(last == 5){
                    setDReg(second);
                    return;
                }
                else if(last == 8){
                    setSReg(second);
                    return;
                }
                else if(last == 0xE){
                    addI(second);
                    return;
                }
            }
            else if(third == 2){
                if(last == 9){
                    setIToChar(second);
                    return;
                }
            }
            else if(third == 3){
                if(last == 3){
                    moveToMem(second);
                    return;
                }
            }
            else if(third == 5){
                if(last == 5){
                    copyToMem(second);
                    return;
                }
            }
            else if(third == 6){
                if(last == 5){
                    copyToReg(second);
                    return;
                }
            }

        }
        System.out.println("Unknown Instruction: " + instruction);
    }

    public void copyToReg(int last){
        int index = regIndex;
        for(int i = 0;i<=last;i++){
            registers[i] = memory[index++];
        }
    }

    public void copyToMem(int last){
        int index = regIndex;
        for(int i = 0;i<=last;i++){
            memory[index++] = registers[i];
        }
    }

    public void moveToMem(int reg){
        int index = regIndex;
        int num = registers[reg];
        memory[index++] = num/100;
        memory[index++] = num/10%10;
        memory[index++] = num%10;
    }

    public void setIToChar(int reg){
        regIndex = reg*5+0x50;
    }

    public void addI(int reg){
        regIndex += registers[reg];
    }

    public void waitForKeyPress(int reg){
        waiting = true;
        mscReg = reg;
    }

    public void pressKey(int key){
        pressed[key] = true;
        
        if(waiting){
            waiting = false;
            registers[mscReg] = key;
            //startCycle();
        }
        
    }

    public void releaseKey(int key){
        pressed[key] = false;
    }

    public void setSReg(int reg){
        Stimer = registers[reg];
    }

    public void setDReg(int reg){
        Dtimer = registers[reg];
    }

    public void setRegD(int reg){

        registers[reg] = Dtimer;

    }

    public void skipIfPressed(int reg){
        if(reg > 15 || registers[reg]>15){
            throw new Error();
        }
        if(pressed[registers[reg]]){
            PC+=2;
        }
    }

    public void skipIfNotPressed(int reg){
        if(reg > 15 || registers[reg]>15){
            throw new Error();
        }
        if(!pressed[registers[reg]]){
            PC+=2;
        }
    }

    public void drawSprite(int reg1, int reg2, int h){
        registers[15] = 0;
        int x = registers[reg1];
        int y = registers[reg2];
        int I = regIndex;
        for(int j = 0;j<h;j++){
            int temp = memory[I++];
            for(int i = 7;i>=0;i--){
                int cur = temp&1;
                temp>>=1;
                if(cur == 1){
                    if(screen[(i+x)%64][(j+y)%32] == true){
                        registers[15] = 1;
                    }
                    screen[(i+x)%64][(j+y)%32]^=true;
                }
            }
        } 
        s.set(screen);
        s.repaint();
    }

    public void clear(){
        for(int i = 0;i<64;i++){
            for(int j = 0;j<32;j++){
                screen[i][j] = false;
            }
        }
        s.set(screen);
        s.repaint();
    }

    public void rand(int reg, int num){
        int rand = (int)(Math.random()*256);
        registers[reg] = rand&num;
    }

    public void jumpOff(int num){
        PC = registers[0]+num;
        if(PC > 4095){
            throw new OutOfMemoryError("wrong index");
        }
    }

    public void shiftLeft(int reg){

        registers[reg] <<= 1;
        int change = registers[reg]/256;
        registers[reg]%=256;
        registers[15 ] = change;
    }

    public void subn(int reg1, int reg2){
        registers[reg1] = registers[reg2]-registers[reg1];
        if(registers[reg1] < 0){
            registers[15] = 0;
            registers[reg1] += 256;
        }
        else{
            registers[15] = 1;
        }
    }

    public void shiftRight(int reg){
        registers[15] = registers[reg]&1;
        registers[reg] >>= 1;
    }

    public void subReg(int reg1, int reg2){
        registers[reg1] -= registers[reg2];
        if(registers[reg1] < 0){
            registers[15] = 0;
            registers[reg1] += 256;
        }
        else{
            registers[15] = 1;
        }
    }

    public void addReg(int reg1, int reg2){
        registers[reg1] += registers[reg2];
        if(registers[reg1] > 255){
            registers[15] = 1;
            registers[reg1]-=256;
        }
        else{
            registers[15] = 0;
        }

    }

    public void xor(int reg1, int reg2){
        registers[reg1] ^= registers[reg2];
    }

    public void and(int reg1, int reg2){
        registers[reg1] &= registers[reg2];
    }

    public void or(int reg1, int reg2){
        registers[reg1] |= registers[reg2];
    }

    public void endSub(){
        if(SP <= 0){
            throw new Error("Stack under 0");
        }
        PC = stack[--SP];

    }

    public void copyReg(int reg1, int reg2){
        registers[reg1] = registers[reg2];
    }

    public void callSub(int num){
        if(SP >= 16){
            throw new Error();
        }
        stack[SP++] = PC;
        PC = num;
    }

    public void skipIfNotEqualR(int reg1, int reg2){
        if(registers[reg1] != registers[reg2]){
            PC+=2;
        }
    }

    public void skipIfEqualR(int reg1, int reg2){
        if(registers[reg1] == registers[reg2]){
            PC+=2;
        }
    }

    public void skipIfNotEqual(int reg, int num){
        if(registers[reg] != num){
            PC+=2;
        }
    }

    public void skipIfEqual(int reg, int num){
        
        if(registers[reg] == num){
            PC+=2;
        }
    }

    public void jump(int num){
        PC = num;
    }

    public void setI(int num){
        regIndex = num;
    }

    public void set(int reg, int num){
        registers[reg] = num;
    }

    public void add(int reg, int num){
        registers[reg] += num;
        registers[reg]%=256;
    }

    public void setChars(){
        memory[0x50] = 0b11110000;
        memory[0x51] = 0b10010000;
        memory[0x52] = 0b10010000;
        memory[0x53] = 0b10010000;
        memory[0x54] = 0b11110000;
        memory[0x55] = 0b00100000;
        memory[0x56] = 0b01100000;
        memory[0x57] = 0b00100000;
        memory[0x58] = 0b00100000;
        memory[0x59] = 0b01110000;
        memory[0x5A] = 0b11110000;
        memory[0x5B] = 0b00010000;
        memory[0x5C] = 0b11110000;
        memory[0x5D] = 0b10000000;
        memory[0x5E] = 0b11110000;
        memory[0x5F] = 0b11110000;
        memory[0x60] = 0b00010000;
        memory[0x61] = 0b11110000;
        memory[0x62] = 0b00010000;
        memory[0x63] = 0b11110000;
        memory[0x64] = 0b10010000;
        memory[0x65] = 0b10010000;
        memory[0x66] = 0b11110000;
        memory[0x67] = 0b00010000;
        memory[0x68] = 0b00010000;
        memory[0x69] = 0b11110000;
        memory[0x6A] = 0b10000000;
        memory[0x6B] = 0b11110000;
        memory[0x6C] = 0b00010000;
        memory[0x6D] = 0b11110000;
        memory[0x6E] = 0b11110000;
        memory[0x6F] = 0b10000000;
        memory[0x70] = 0b11110000;
        memory[0x71] = 0b10010000;
        memory[0x72] = 0b11110000;
        memory[0x73] = 0b11110000;
        memory[0x74] = 0b00010000;
        memory[0x75] = 0b00100000;
        memory[0x76] = 0b01000000;
        memory[0x77] = 0b01000000;
        memory[0x78] = 0b11110000;
        memory[0x79] = 0b10010000;
        memory[0x7A] = 0b11110000;
        memory[0x7B] = 0b10010000;
        memory[0x7C] = 0b11110000;
        memory[0x7D] = 0b11110000;
        memory[0x7E] = 0b10010000;
        memory[0x7F] = 0b11110000;
        memory[0x80] = 0b00010000;
        memory[0x81] = 0b11110000;
        memory[0x82] = 0b11110000;
        memory[0x83] = 0b10010000;
        memory[0x84] = 0b11110000;
        memory[0x85] = 0b10010000;
        memory[0x86] = 0b10010000;
        memory[0x87] = 0b11100000;
        memory[0x88] = 0b10010000;
        memory[0x89] = 0b11100000;
        memory[0x8A] = 0b10010000;
        memory[0x8B] = 0b11100000;
        memory[0x8C] = 0b11110000;
        memory[0x8D] = 0b10000000;
        memory[0x8E] = 0b10000000;
        memory[0x8F] = 0b10000000;
        memory[0x90] = 0b11110000;
        memory[0x91] = 0b11100000;
        memory[0x92] = 0b10010000;
        memory[0x93] = 0b10010000;
        memory[0x94] = 0b10010000;
        memory[0x95] = 0b11100000;
        memory[0x96] = 0b11110000;
        memory[0x97] = 0b10000000;
        memory[0x98] = 0b11110000;
        memory[0x99] = 0b10000000;
        memory[0x9A] = 0b11110000;
        memory[0x9B] = 0b11110000;
        memory[0x9C] = 0b10000000;
        memory[0x9D] = 0b11110000;
        memory[0x9E] = 0b10000000;
        memory[0x9F] = 0b10000000;

    }
}