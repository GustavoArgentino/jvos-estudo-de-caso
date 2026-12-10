package testes;

import java.util.Date;
import SilberSchatz.ch3.message.Channel;
import SilberSchatz.ch3.message.MessageQueue;

// Produtor e consumidor das Figs. 3.9 e 3.10 (Silberschatz cap. 3) rodando
// em threads separadas e usando a MessageQueue do JvOS como caixa de correio.
// O send() e o receive() nao bloqueiam: quando a fila esta vazia o receive()
// devolve null e o consumidor tem que tentar de novo.
public class MensagensProdCons {
    public static void main(String[] args) throws InterruptedException {
        Channel<Date> mailBox = new MessageQueue<Date>();

        Thread produtor = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                try {
                    Thread.sleep((int) (Math.random() * 1001));
                } catch (InterruptedException e) {
                    return;
                }
                Date msg = new Date();
                mailBox.send(msg);
                System.out.println("Produtor enviou mensagem " + i + ": " + msg);
            }
        }, "Produtor");

        Thread consumidor = new Thread(() -> {
            int recebidas = 0;
            long tentativasVazias = 0;
            while (recebidas < 5) {
                Date msg = mailBox.receive();
                if (msg == null) {
                    tentativasVazias++; // caixa vazia: receive() nao bloqueia
                    continue;
                }
                recebidas++;
                System.out.println("Consumidor recebeu mensagem " + recebidas + ": " + msg
                        + "  (receive() devolveu null " + tentativasVazias + " vezes antes)");
                tentativasVazias = 0;
            }
        }, "Consumidor");

        produtor.start();
        consumidor.start();
        produtor.join();
        consumidor.join();
        System.out.println("Fim: 5 mensagens trocadas pela MessageQueue.");
    }
}
