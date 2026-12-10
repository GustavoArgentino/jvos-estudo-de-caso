package testes;

import Deitel.ch6.CircularBuffer;
import Deitel.ch6.Consumer;
import Deitel.ch6.Producer;

// Versao da Fig. 6.7 dos slides do Deitel (CircularBufferTest).
// Usa as classes do JvOS sem alteracao, mas inicia Producer e Consumer
// direto com start() (como nos slides), e nao embrulhados em new Thread(...)
// como o GuestKernel faz. Serve para comparar a saida com a amostra dos slides.
public class CircularBufferTest {
    public static void main(String[] args) {
        CircularBuffer sharedLocation = new CircularBuffer();

        // estado inicial do buffer, igual ao slide
        System.err.println(sharedLocation.createStateOutput());

        Producer producer = new Producer(sharedLocation);
        Consumer consumer = new Consumer(sharedLocation);

        producer.start();
        consumer.start();
    }
}
