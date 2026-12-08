import java.util.Objects;

public class Pair {
    private int ciudad1;
    private int ciudad2;
    private int posicion1;
    private int posicion2;

    public Pair(int ciudad1, int ciudad2, int posicion1, int posicion2) {
            this.ciudad1 = ciudad2;
            this.posicion1 = posicion2;
            this.ciudad2 = ciudad1;
            this.posicion2 = posicion1;
    }

    // Getters
    public int getCiudad1() {
        return ciudad1;
    }

    public int getCiudad2() {
        return ciudad2;
    }

    public int getPosicion1() {
        return posicion1;
    }

    public int getPosicion2() {
        return posicion2;
    }

    // Sobrescribir equals() para comparar correctamente los objetos
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pair pair = (Pair) o;
        return (ciudad1 == pair.ciudad1 && ciudad2 == pair.ciudad2) ||
                (posicion1 == pair.posicion1 && posicion2 == pair.posicion2);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ciudad1, ciudad2, posicion1, posicion2);
    }

    @Override
    public String toString() {
        return "Ciudad 1: " + ciudad1 + " (Posición: " + posicion1 + "), Ciudad 2: " + ciudad2 + " (Posición: " + posicion2 + ")";
    }
    public void swapC() {
        int aux=ciudad2;
        ciudad2=ciudad1;
        ciudad1=aux;
    }
    public void swapP() {
        int aux=posicion2;
        posicion2=posicion1;
        posicion1=aux;
    }
}
