import java.nio.file.*;
public class Chip8{
    int[] memory, registers;
    int regIndex, PC;
    int[] stack;
    int SP;
    int Dtimer, Stimer;
    boolean[][] screen;
    public Chip8(){
        memory = new int[4096];
        registers = new int[16];
        stack = new int[16];
        screen = new boolean[64][32];
        PC = 0x200;
    }

    public void readFile(String name) throws Exception{
        Path p = Paths.get(name);
        byte[] instructs = Files.readAllBytes(p);
        if(instructs.length + 512 > 4096){
            throw new OutOfMemoryError();
        }
        for(int i = 0;i<instructs.length;i++){
            memory[i+512] = Byte.toUnsignedInt(instructs[i]);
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
            }
            else if(last == 1){
                or(second,third);

            }
            else if(last == 2){
                and(second,third);

            }
            else if(last == 3){
                xor(second,third);

            }
            else if(last == 4){
                addReg(second,third);

            }
            else if(last == 5){
                subReg(second,third);

            }
            else if(last == 6){
                shiftRight(second);
            }
            else if(last == 7){
                subn(second,third);
            }
            else if(last == 0xE){
                shiftLeft(second);
            }
            return;
        }
        if(first == 9 && last == 0){
            skipIfNotEqualR(second,third);
            return;
        }
        if(first == 0xD){
            drawSprite(second,third,last);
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
    }

    public void clear(){
        for(int i = 0;i<64;i++){
            for(int j = 0;j<32;j++){
                screen[i][j] = false;
            }
        }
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
            throw new StackOverflowError();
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
}