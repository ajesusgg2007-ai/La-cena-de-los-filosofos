package ejercicio;

import java.util.Random;
import java.util.concurrent.Semaphore;

/**
 * Un filósofo es un hilo que alterna entre pensar y comer.
 *
 * Para comer necesita dos palillos (semáforos). Para evitar interbloqueo,
 * siempre adquiere primero el palillo con índice menor y después el de
 * índice mayor (orden global de recursos). Así nunca se forma un ciclo de
 * espera circular.
 */
public class Filosofo implements Runnable {

    private final int numero;          // número visible del filósofo
    private final Semaphore primero;   // palillo con índice menor
    private final Semaphore segundo;   // palillo con índice mayor
    private final int indicePrimero;
    private final int indiceSegundo;
    private final int comidas;         // cuántas veces come antes de terminar
    private final Random random = new Random();

    public Filosofo(int numero, Semaphore[] palillos, int izquierdo, int derecho, int comidas) {
        this.numero = numero;
        this.comidas = comidas;

        //  siempre el palillo de menor índice primero.
        this.indicePrimero = Math.min(izquierdo, derecho);
        this.indiceSegundo = Math.max(izquierdo, derecho);
        this.primero = palillos[indicePrimero];
        this.segundo = palillos[indiceSegundo];
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < comidas; i++) {
                pensar();

                System.out.println("Filosofo " + numero + " esta hambriento");

                // Bloquea hasta que ambos palillos estén libres.
                primero.acquire();
                segundo.acquire();

                System.out.println("Filosofo " + numero + " esta comiendo");
                dormir(100, 300);

                // Liberar ambos palillos.
                segundo.release();
                primero.release();

                System.out.println("Filosofo " + numero + " ha terminado de comer, palillos libres: "
                        + (indicePrimero + 1) + ", " + (indiceSegundo + 1));
            }
            System.out.println("Filosofo " + numero + " se marcha de la mesa");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void pensar() throws InterruptedException {
        System.out.println("Filosofo " + numero + " esta pensando");
        dormir(100, 300);
    }

    private void dormir(int minMs, int maxMs) throws InterruptedException {
        Thread.sleep(minMs + random.nextInt(maxMs - minMs + 1));
    }
}
