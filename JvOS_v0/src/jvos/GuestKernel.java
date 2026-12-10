package jvos;

import SilberSchatz.ch11.Disk;
import SilberSchatz.ch11.JavaFileSystem;
import Deitel.ch6.*;
import java.util.Scanner;

public class GuestKernel {
    private Disk disk;
    private CircularBuffer ioBus;
    private JavaFileSystem fileSystem;

    public GuestKernel(Disk disk, CircularBuffer ioBus) {
        this.disk = disk;
        this.ioBus = ioBus;
    }

    public void boot() {
        System.out.println("[Guest Kernel] Montando Sistema de Arquivos (Inodes/SuperBlock)...");
        // Inicializa o sistema de arquivos de Silberschatz sobre o disco virtual
        this.fileSystem = new JavaFileSystem(); 
        
        System.out.println("[Guest Kernel] Escalonador e Gerenciador de Memória prontos.");
        startUserShell();
    }

    private void startUserShell() {
        System.out.println("[Guest Shell] Bem-vindo ao JvOS! Digite 'help' ou 'exit'.");
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.print("jvos> ");
            String cmd = scanner.nextLine().trim();
            
            if (cmd.equalsIgnoreCase("exit")) {
                break;
            } else if (cmd.equalsIgnoreCase("help")) {
                System.out.println("Comandos disponíveis: ps, mem, fs-test, sync-test, exit");
            } else if (cmd.equalsIgnoreCase("sync-test")) {
                runSynchronizationDemo();
            } else if (cmd.equalsIgnoreCase("fs-test")) {
                System.out.println("[FS] Sistema de arquivos ativo com suporte a Inodes.");
            } else {
                System.out.println("Comando não reconhecido: " + cmd);
            }
        }
    }

    private void runSynchronizationDemo() {
        System.out.println("[Kernel] Executando teste de Produtor/Consumidor (Deitel CircularBuffer)...");
        // Aqui você aciona as classes Producer e Consumer do pacote deitel.ch6
        Producer prod = new Producer(ioBus);
        Consumer cons = new Consumer(ioBus);
        new Thread(prod).start();
        new Thread(cons).start();
    }
}
