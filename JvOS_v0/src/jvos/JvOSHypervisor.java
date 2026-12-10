package jvos;

import Deitel.ch6.CircularBuffer;
import SilberSchatz.ch11.Disk;
import SilberSchatz.ch11.JavaFileSystem;
import SilberSchatz.ch3.message.MessageQueue; // Ajuste o nome do pacote se necessário

public class JvOSHypervisor {
    private final String vmName;
    private Disk virtualDisk;
    private CircularBuffer systemBus; // Barramento de E/S e interrupções (Base Deitel)
    private GuestKernel guestOS;
    private boolean running;

    public JvOSHypervisor(String vmName) {
        this.vmName = vmName;
        this.systemBus = new CircularBuffer(); // Buffer sincronizado para eventos de hardware
    }

    public void powerOn() {
        System.out.println("[JvOS Hypervisor] Inicializando VM: " + vmName);
        
        // 1. Inicializa o Hardware Virtual (Disco de 1000 blocos, por exemplo)
        this.virtualDisk = new Disk(); 
        System.out.println("[Hardware Virtual] Disco e Barramento inicializados.");

        // 2. Carrega e inicializa o Kernel Convidado (Base Silberschatz)
        this.guestOS = new GuestKernel(this.virtualDisk, this.systemBus);
        this.guestOS.boot();

        this.running = true;
    }

    public void powerOff() {
        System.out.println("[JvOS Hypervisor] Desligando VM: " + vmName);
        this.running = false;
    }

    public GuestKernel getGuestOS() {
        return guestOS;
    }
}

