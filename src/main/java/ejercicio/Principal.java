package ejercicio;

import java.util.concurrent.Semaphore;

/**
 * Programa principal: La cena de los filósofos con semáforos.
 *
 * - 5 filósofos, 5 palillos. Cada palillo es un Semaphore(1, true):
 *   - permiso único => exclusión mutua sobre el palillo.
 *   - fair = true => los hilos en espera se atienden en orden FIFO,
 *     lo que evita la inanición (ningún filósofo espera indefinidamente).
 * - Interbloqueo evitado mediante orden de adquisición (ver Filosofo).
 */
public class Principal {

    private static final int NUM_FILOSOFOS = 5;
    private static final int COMIDAS_POR_FILOSOFO = 3;

    public static void main(String[] args) throws InterruptedException {
        // Un semáforo por palillo. Fair = true para evitar inanición.
        Semaphore[] palillos = new Semaphore[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            palillos[i] = new Semaphore(1, true);
        }

        // Un hilo por filósofo. Filósofo i tiene a su izquierda el palillo i
        // y a su derecha el palillo (i+1) % N.
        Thread[] hilos = new Thread[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            int izquierdo = i;
            int derecho = (i + 1) % NUM_FILOSOFOS;
            Filosofo filosofo = new Filosofo(i + 1, palillos, izquierdo, derecho, COMIDAS_POR_FILOSOFO);
            hilos[i] = new Thread(filosofo, "Filosofo-" + (i + 1));
        }

        for (Thread hilo : hilos) {
            hilo.start();
        }
        for (Thread hilo : hilos) {
            hilo.join();
        }

        System.out.println("Todos los filosofos han terminado de comer.");
    }
}
