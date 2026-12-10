package jvos;

public class Main {
    public static void main(String[] args) {
        // Cria uma instância do hipervisor JvOS
        JvOSHypervisor hypervisor = new JvOSHypervisor("JvOS-Didatico-VM1");
        
        // Liga a máquina virtual e dá boot no SO convidado
        hypervisor.powerOn();
        
        // Encerra ao sair do shell
        hypervisor.powerOff();
    }
}
