package SilberSchatz.ch11;

// Teste proprio: grava um bloco de inodes com Disk.write(int, InodeBlock) e le de volta
// com Disk.read(int, InodeBlock). Fica no mesmo pacote porque Inode e InodeBlock nao sao
// publicas. O write() nao grava o campo owner (linha comentada no Disk.java), mas o
// read() le o owner, entao os campos saem deslocados na leitura.
public class TesteInode {
    public static void main(String[] args) {
        Disk disk = new Disk();
        // com o argumento "preencher" o bloco 2 e gravado antes, para o arquivo DISK
        // ter tamanho suficiente; sem ele a leitura do bloco 1 passa do fim do arquivo
        if (args.length > 0 && args[0].equals("preencher")) {
            disk.write(2, new byte[Disk.BLOCK_SIZE]);
            System.out.println("(bloco 2 preenchido com zeros antes do teste)");
        }
        InodeBlock gravado = new InodeBlock();
        Inode n = gravado.node[0];
        n.flags = 1;
        n.owner = 7;
        n.fileSize = 1500;
        n.pointer[0] = 20;
        n.pointer[1] = 21;
        n.pointer[2] = 22;
        disk.write(1, gravado);

        InodeBlock lido = new InodeBlock();
        disk.read(1, lido);
        Inode m = lido.node[0];

        System.out.println("Inode gravado: flags=" + n.flags + " owner=" + n.owner + " fileSize=" + n.fileSize
                + " pointer[0..2]=" + n.pointer[0] + "," + n.pointer[1] + "," + n.pointer[2]);
        System.out.println("Inode lido:    flags=" + m.flags + " owner=" + m.owner + " fileSize=" + m.fileSize
                + " pointer[0..2]=" + m.pointer[0] + "," + m.pointer[1] + "," + m.pointer[2]);
        disk.stop(false);
    }
}
