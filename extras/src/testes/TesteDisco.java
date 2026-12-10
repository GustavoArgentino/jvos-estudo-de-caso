package testes;

import SilberSchatz.ch11.Disk;
import SilberSchatz.ch11.JavaFileSystem;

// Testa as classes do sistema de arquivos (Silberschatz cap. 12, projeto
// "Designing a File System") que o JvOS usa.
// 1) O disco simulado (Disk) funciona: grava e le blocos de 512 bytes no arquivo DISK.
// 2) O JavaFileSystem ainda e so um esqueleto: os metodos lancam "not implemented".
public class TesteDisco {
    public static void main(String[] args) {
        Disk disk = new Disk();
        System.out.println("Disco simulado: " + Disk.NUM_BLOCKS + " blocos de "
                + Disk.BLOCK_SIZE + " bytes (arquivo DISK)");

        byte[] escrita = new byte[Disk.BLOCK_SIZE];
        byte[] texto = "Ola JvOS, bloco 5 do disco simulado".getBytes();
        System.arraycopy(texto, 0, escrita, 0, texto.length);
        disk.write(5, escrita);
        System.out.println("Gravei no bloco 5: \"" + new String(texto) + "\"");

        byte[] leitura = new byte[Disk.BLOCK_SIZE];
        disk.read(5, leitura);
        System.out.println("Li do bloco 5:     \"" + new String(leitura, 0, texto.length) + "\"");

        try {
            disk.read(1000, leitura);
        } catch (RuntimeException e) {
            System.out.println("Ler o bloco 1000 -> " + e.getMessage());
        }

        disk.stop(false); // mostra as estatisticas de leitura/escrita

        JavaFileSystem fs = new JavaFileSystem();
        String[] metodos = {"formatDisk", "create", "open", "shutdown"};
        for (String m : metodos) {
            try {
                switch (m) {
                    case "formatDisk": fs.formatDisk(100, 10); break;
                    case "create": fs.create(); break;
                    case "open": fs.open(1); break;
                    case "shutdown": fs.shutdown(); break;
                }
                System.out.println("JavaFileSystem." + m + "() -> ok");
            } catch (RuntimeException e) {
                System.out.println("JavaFileSystem." + m + "() -> RuntimeException: " + e.getMessage());
            }
        }
    }
}
